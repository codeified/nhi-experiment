#!/usr/bin/env python3
"""Pseudonymised extract of the unanchored expert round (P-077, Q140 option A).

Run on the researcher's machine only, on the raw rating files:
    python3 -I extract_unanchored.py --names-file NAMES.txt --out OUT.csv RAW1 [RAW2 ...]

Keeps only: card, rater (Expert A / Expert B), overall_rating, rating_index,
nei_flag, nei_reason_present. Never prints a name, an input file name or a rating value.
Standard library only.
"""
import argparse
import csv
import hashlib
import io
import json
import os
import re
import sys

SCALE = ["Very low", "Low", "Moderate", "High", "Very high"]
CARDS = ["S%02d" % i for i in range(1, 31)]
COLUMNS = ["card", "rater", "overall_rating", "rating_index", "nei_flag", "nei_reason_present"]
CSV_HEAD = {"reviewer", "scenario", "rating", "nei", "nei_reason", "submitted"}


class ExtractError(Exception):
    """Message must never contain a name, an input file name or a rating value."""


def norm(s):
    return " ".join(str(s).split()).casefold()


def sha256_bytes(b):
    return hashlib.sha256(b).hexdigest()


def truthy(v):
    return str(v).strip().lower() in ("true", "1", "yes")


def _response_from_csv(rows):
    """Group CSV export rows (one per reviewer-scenario) into response dicts."""
    out = {}
    for r in rows:
        key = r.get("reviewer", "")
        resp = out.setdefault(key, {"name": key, "ratings": {}, "submitted": truthy(r.get("submitted", ""))})
        rating = (r.get("rating") or "").strip()
        resp["ratings"][(r.get("scenario") or "").strip()] = {
            "rating": rating if rating else None,
            "nei": truthy(r.get("nei", "")),
            "neiReason": r.get("nei_reason") or "",
        }
    return list(out.values())


def parse_responses(raw):
    """Return list of response dicts from admin JSON, single-reviewer JSON or CSV export."""
    text = raw.decode("utf-8-sig")
    try:
        data = json.loads(text)
    except ValueError:
        data = None
    if data is None:
        try:
            rd = csv.DictReader(io.StringIO(text))
            if not rd.fieldnames or not CSV_HEAD.issubset(set(rd.fieldnames)):
                raise ValueError
            return _response_from_csv(list(rd))
        except (ValueError, csv.Error):
            raise ExtractError("an input file is neither valid JSON nor the known CSV export")
    if isinstance(data, dict) and isinstance(data.get("responses"), list):
        scale = data.get("scale")
        if scale is not None and scale != SCALE:
            raise ExtractError("export scale differs from the expected 5-level scale")
        resp = data["responses"]
    elif isinstance(data, dict) and isinstance(data.get("ratings"), dict):
        resp = [data]
    elif isinstance(data, list):
        resp = data
    else:
        raise ExtractError("an input file has an unrecognised structure")
    if not all(isinstance(r, dict) for r in resp):
        raise ExtractError("an input file has a malformed response entry")
    return resp


def build_rows(resp, pseudonym):
    ratings = resp.get("ratings")
    if not isinstance(ratings, dict):
        raise ExtractError("%s: ratings object missing" % pseudonym)
    extra = set(ratings) - set(CARDS)
    if extra:
        raise ExtractError("%s: %d unexpected card id(s)" % (pseudonym, len(extra)))
    missing = [c for c in CARDS if c not in ratings]
    if missing:
        raise ExtractError("%s: %d card(s) absent from the file: %s" % (pseudonym, len(missing), ",".join(missing)))
    rows = []
    for c in CARDS:
        e = ratings[c]
        if not isinstance(e, dict):
            raise ExtractError("%s: malformed entry for %s" % (pseudonym, c))
        r = e.get("rating")
        if r is None or (isinstance(r, str) and r.strip() == ""):
            level, idx = "", ""
        elif isinstance(r, str) and r.strip() in SCALE:
            level = r.strip()
            idx = SCALE.index(level) + 1
        else:
            raise ExtractError("%s: rating for %s is not on the 5-level scale" % (pseudonym, c))
        nei = e.get("nei", False)
        if nei is None:
            nei = False
        if not isinstance(nei, bool):
            raise ExtractError("%s: nei flag for %s is not boolean" % (pseudonym, c))
        reason = e.get("neiReason")
        present = isinstance(reason, str) and reason.strip() != ""
        rows.append([c, pseudonym, level, idx, "true" if nei else "false", "true" if present else "false"])
    return rows


def name_tokens(names):
    toks = set()
    for n in names:
        n = norm(n)
        toks.add(n)
        toks.update(t for t in re.split(r"[^\w]+", n) if len(t) >= 3)
    return toks


def name_scan(text, names):
    """Return number of hits (never which). Case-insensitive substring scan."""
    low = text.casefold()
    return sum(1 for t in name_tokens(names) if t and t in low)


def load_names(args):
    if args.names_file and args.expert_name:
        raise ExtractError("give names either on the command line or in a names file, not both")
    if args.names_file:
        try:
            with open(args.names_file, encoding="utf-8-sig") as f:
                names = [ln.strip() for ln in f if ln.strip()]
        except OSError:
            raise ExtractError("cannot read the names file")
    else:
        names = [n.strip() for n in (args.expert_name or []) if n.strip()]
    if len(names) != 2:
        raise ExtractError("exactly two expert names are required")
    if norm(names[0]) == norm(names[1]):
        raise ExtractError("the two expert names are identical")
    return names


def run(args, out=sys.stdout):
    names = load_names(args)
    ordered = sorted(names, key=norm)
    pseudo = {norm(ordered[0]): "Expert A", norm(ordered[1]): "Expert B"}

    hashes, all_resp = [], []
    for p in args.inputs:
        try:
            with open(p, "rb") as f:
                raw = f.read()
        except OSError:
            raise ExtractError("cannot read an input file")
        hashes.append(sha256_bytes(raw))
        all_resp.extend(parse_responses(raw))

    matches = {"Expert A": [], "Expert B": []}
    ignored = 0
    for r in all_resp:
        k = norm(r.get("name", ""))
        if k in pseudo:
            matches[pseudo[k]].append(r)
        else:
            ignored += 1
    for ps in ("Expert A", "Expert B"):
        if len(matches[ps]) == 0:
            raise ExtractError("%s not found in the inputs" % ps)
        if len(matches[ps]) > 1:
            raise ExtractError("%s matched %d responses; remove the duplicate/draft and rerun" % (ps, len(matches[ps])))

    rows, stats = [], {}
    for ps in ("Expert A", "Expert B"):
        resp = matches[ps][0]
        r = build_rows(resp, ps)
        rows.extend(r)
        sub = resp.get("submitted")
        stats[ps] = {
            "cards": len(r),
            "rated": sum(1 for x in r if x[2] != ""),
            "blank": [x[0] for x in r if x[2] == ""],
            "nei_flags": sum(1 for x in r if x[4] == "true"),
            "nei_reason_present": sum(1 for x in r if x[5] == "true"),
            "submitted": "true" if sub is True else "false",
        }

    buf = io.StringIO()
    w = csv.writer(buf, lineterminator="\n")
    w.writerow(COLUMNS)
    w.writerows(rows)
    content = buf.getvalue()
    if name_scan(content, names):
        raise ExtractError("NAME SCAN FAILED: the extract would contain a supplied name or name token; nothing written")

    outp = args.out
    if os.path.exists(outp) and not args.force:
        raise ExtractError("output file exists; use --force to overwrite")
    d = os.path.dirname(os.path.abspath(outp))
    os.makedirs(d, exist_ok=True)
    with open(outp, "wb") as f:
        f.write(content.encode("utf-8"))
    with open(outp, "rb") as f:
        written = f.read()
    if name_scan(written.decode("utf-8"), names):
        os.remove(outp)
        raise ExtractError("NAME SCAN FAILED on the written file; file removed")

    p = lambda s: print(s, file=out)
    p("inputs: %d file(s); responses seen: %d; non-expert responses ignored: %d" % (len(hashes), len(all_resp), ignored))
    for i, h in enumerate(hashes, 1):
        p("input_%d_sha256: %s" % (i, h))
    for ps in ("Expert A", "Expert B"):
        s = stats[ps]
        p("%s: cards=%d rated=%d blank=%d%s nei_flags=%d nei_reason_present=%d submitted=%s" % (
            ps, s["cards"], s["rated"], len(s["blank"]),
            (" (" + ",".join(s["blank"]) + ")") if s["blank"] else "",
            s["nei_flags"], s["nei_reason_present"], s["submitted"]))
    p("rows: %d" % len(rows))
    p("name_scan: PASS (0 hits)")
    p("output_sha256: %s" % sha256_bytes(written))


def main(argv=None):
    ap = argparse.ArgumentParser(description="Pseudonymised extract of the unanchored expert round")
    ap.add_argument("inputs", nargs="+", help="raw rating file(s): admin JSON, single-reviewer JSON or CSV")
    ap.add_argument("--names-file", help="local file, one expert name per line (never commit)")
    ap.add_argument("--expert-name", action="append", help="expert name (give twice); the names file is safer")
    ap.add_argument("--out", default=os.path.join(os.path.dirname(os.path.abspath(__file__)), "out", "unanchored_extract.csv"))
    ap.add_argument("--force", action="store_true", help="overwrite an existing output file")
    args = ap.parse_args(argv)
    try:
        run(args)
    except ExtractError as e:
        print("ERROR: %s" % e, file=sys.stderr)
        return 1
    except Exception as e:  # never show a traceback: it could echo file content
        print("ERROR: unexpected %s (details suppressed to avoid printing names)" % type(e).__name__, file=sys.stderr)
        return 2
    return 0


if __name__ == "__main__":
    sys.exit(main())
