"""Tests with synthetic fixtures and fake names only. Run: python3 -I test_extract_unanchored.py"""
import csv, importlib.util, io, json, os, subprocess, sys, tempfile, unittest

HERE = os.path.dirname(os.path.abspath(__file__))
SCRIPT = os.path.join(HERE, "extract_unanchored.py")
spec = importlib.util.spec_from_file_location("ex", SCRIPT)
ex = importlib.util.module_from_spec(spec); spec.loader.exec_module(ex)

CARDS = ex.CARDS
SCALE = ex.SCALE


def resp(name, levels=None, nei=(), submitted=True, reason="private free text zzq"):
    r = {}
    for i, c in enumerate(CARDS):
        lv = SCALE[i % 5] if levels is None else levels.get(c, SCALE[i % 5])
        r[c] = {"rating": lv, "nei": c in nei, "neiReason": reason if c in nei else ""}
    return {"_id": "id-" + name, "name": name, "role": "Fake Role", "ratings": r,
            "reflection": {"definition": "d", "factors": "f", "gaps": "g"},
            "submitted": submitted, "submittedAt": "2026-01-01", "startedAt": "x", "updatedAt": "y"}


def admin(*rs):
    return {"exportedAt": "2026-01-01", "scale": SCALE, "scenarios": [], "responses": list(rs)}


class T(unittest.TestCase):
    def setUp(self):
        self.d = tempfile.TemporaryDirectory()
        self.names = self.w("names.txt", "Zelda Quux\nBartholomew Fnord\n", raw=True)
        self.out = os.path.join(self.d.name, "o", "x.csv")

    def tearDown(self):
        self.d.cleanup()

    def w(self, fn, obj, raw=False):
        p = os.path.join(self.d.name, fn)
        with open(p, "w") as f:
            f.write(obj if raw else json.dumps(obj))
        return p

    def cli(self, *inputs, names=None, extra=()):
        return subprocess.run([sys.executable, "-I", SCRIPT, "--names-file", names or self.names,
                               "--out", self.out, *extra, *inputs], capture_output=True, text=True)

    def rows(self):
        with open(self.out) as f:
            return list(csv.DictReader(f))

    def test_admin_format_and_pseudonyms(self):
        p = self.w("a.json", admin(resp("Zelda Quux", nei={"S03"}), resp("Bartholomew Fnord"), resp("Other Person")))
        r = self.cli(p)
        self.assertEqual(r.returncode, 0, r.stderr)
        rows = self.rows()
        self.assertEqual(list(rows[0].keys()), ex.COLUMNS)
        self.assertEqual(len(rows), 60)
        # Bartholomew sorts before Zelda -> Expert A
        self.assertEqual(rows[0]["rater"], "Expert A")
        self.assertEqual(rows[30]["rater"], "Expert B")
        b = [x for x in rows if x["rater"] == "Expert B" and x["card"] == "S03"][0]
        self.assertEqual((b["nei_flag"], b["nei_reason_present"]), ("true", "true"))
        self.assertEqual(rows[1]["rating_index"], "2")
        self.assertIn("non-expert responses ignored: 1", r.stdout)
        self.assertIn("name_scan: PASS", r.stdout)
        txt = open(self.out).read()
        self.assertNotIn("private free text", txt)
        self.assertNotIn("Fake Role", txt)

    def test_stdout_no_names_files_or_ratings(self):
        p = self.w("Zelda-Quux-secret.json", admin(resp("Zelda Quux"), resp("Bartholomew Fnord", submitted=False)))
        r = self.cli(p)
        out = r.stdout.lower()
        for bad in ("zelda", "quux", "bartholomew", "fnord", "secret", "very low", "moderate", "very high"):
            self.assertNotIn(bad, out)
        self.assertIn("Expert A: cards=30", r.stdout)
        self.assertIn("submitted=false", r.stdout)
        self.assertEqual(len([l for l in r.stdout.splitlines() if "sha256" in l]), 2)

    def test_single_reviewer_files(self):
        a = resp("Zelda Quux"); del a["_id"]
        b = resp("Bartholomew Fnord"); del b["_id"]
        r = self.cli(self.w("1.json", a), self.w("2.json", b))
        self.assertEqual(r.returncode, 0, r.stderr)
        self.assertEqual(len(self.rows()), 60)

    def test_csv_format(self):
        buf = io.StringIO(); w = csv.writer(buf)
        w.writerow("reviewer,role,submitted,submitted_at,scenario,title,rating,rating_index,nei,nei_reason".split(","))
        for n in ("Zelda Quux", "Bartholomew Fnord", "Someone Else"):
            for i, c in enumerate(CARDS):
                w.writerow([n, "R", "true", "t", c, "T", SCALE[i % 5], i % 5 + 1, "true" if c == "S02" else "false", "why" if c == "S02" else ""])
        r = self.cli(self.w("e.csv", buf.getvalue(), raw=True))
        self.assertEqual(r.returncode, 0, r.stderr)
        rows = self.rows()
        self.assertEqual(rows[1]["nei_flag"], "true")
        self.assertEqual(rows[1]["nei_reason_present"], "true")
        self.assertEqual(rows[0]["nei_flag"], "false")

    def test_missing_expert(self):
        r = self.cli(self.w("a.json", admin(resp("Zelda Quux"), resp("Other Person"))))
        self.assertEqual(r.returncode, 1)
        self.assertIn("Expert A not found", r.stderr)
        self.assertFalse(os.path.exists(self.out))
        self.assertNotIn("Bartholomew", r.stderr + r.stdout)

    def test_duplicate_match(self):
        r = self.cli(self.w("a.json", admin(resp("Zelda Quux"), resp("zelda  QUUX", submitted=False), resp("Bartholomew Fnord"))))
        self.assertEqual(r.returncode, 1)
        self.assertIn("matched 2", r.stderr)
        self.assertFalse(os.path.exists(self.out))

    def test_duplicate_across_files(self):
        a = self.w("a.json", admin(resp("Zelda Quux"), resp("Bartholomew Fnord")))
        r = self.cli(a, a)
        self.assertEqual(r.returncode, 1)

    def test_blank_rating_reported(self):
        z = resp("Zelda Quux", levels={"S05": None}, nei={"S05"})
        r = self.cli(self.w("a.json", admin(z, resp("Bartholomew Fnord"))))
        self.assertEqual(r.returncode, 0, r.stderr)
        self.assertIn("blank=1 (S05)", r.stdout)
        row = [x for x in self.rows() if x["rater"] == "Expert B" and x["card"] == "S05"][0]
        self.assertEqual((row["overall_rating"], row["rating_index"]), ("", ""))

    def test_bad_level_and_missing_card(self):
        r = self.cli(self.w("a.json", admin(resp("Zelda Quux", levels={"S01": "Medium"}), resp("Bartholomew Fnord"))))
        self.assertEqual(r.returncode, 1)
        self.assertNotIn("Medium", r.stderr)
        z = resp("Zelda Quux"); del z["ratings"]["S30"]
        r = self.cli(self.w("b.json", admin(z, resp("Bartholomew Fnord"))))
        self.assertEqual(r.returncode, 1)
        self.assertIn("S30", r.stderr)

    def test_name_scan_fails_loudly(self):
        # Direct unit checks of the scan
        self.assertEqual(ex.name_scan("card,rater\nS01,Expert A,High", ["Zelda Quux", "Bartholomew Fnord"]), 0)
        self.assertGreater(ex.name_scan("xx zelda yy", ["Zelda Quux", "B Fnord"]), 0)
        self.assertGreater(ex.name_scan("QUUX", ["Zelda Quux", "B Fnord"]), 0)
        # Token of length >=3 colliding with output content ("high") must abort and write nothing
        names = self.w("n2.txt", "High Zed\nBartholomew Fnord\n", raw=True)
        p = self.w("a.json", admin(resp("High Zed", levels={"S01": "High"}), resp("Bartholomew Fnord")))
        r = self.cli(p, names=names)
        self.assertEqual(r.returncode, 1)
        self.assertIn("NAME SCAN FAILED", r.stderr)
        self.assertFalse(os.path.exists(self.out))

    def test_names_on_command_line_and_overwrite(self):
        p = self.w("a.json", admin(resp("Zelda Quux"), resp("Bartholomew Fnord")))
        cmd = [sys.executable, "-I", SCRIPT, "--expert-name", "Zelda Quux", "--expert-name", "Bartholomew Fnord", "--out", self.out, p]
        self.assertEqual(subprocess.run(cmd, capture_output=True, text=True).returncode, 0)
        self.assertEqual(subprocess.run(cmd, capture_output=True, text=True).returncode, 1)  # exists
        self.assertEqual(subprocess.run(cmd + ["--force"], capture_output=True, text=True).returncode, 0)

    def test_garbage_input_no_traceback(self):
        r = self.cli(self.w("g.json", "not json at all", raw=True))
        self.assertEqual(r.returncode, 1)
        self.assertNotIn("Traceback", r.stderr)


if __name__ == "__main__":
    unittest.main(verbosity=1)
