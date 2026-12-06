import com.nhi.experiment.azure.LabReport5Runner;
import com.nhi.experiment.models.common.RangeDecision;
import java.nio.file.*; import java.util.*; import java.util.stream.*;
/** v2 (Report 5, F18 for R cells) on every replay file plus base and telemetry-only; shared policy via RangeDecision. */
public class V2Replays { public static void main(String[] a) throws Exception {
  List<String> cat = List.of("LOW","MONITOR_REMEDIATE","INVESTIGATE","HIGH","CRITICAL");
  List<Path> files = new ArrayList<>();
  files.add(Path.of(a[0])); files.add(Path.of(a[1]));
  try (var st = Files.list(Path.of(a[2]))) { files.addAll(st.filter(p->p.toString().endsWith(".json")).sorted().toList()); }
  StringBuilder sb = new StringBuilder("view_or_replay,identity,arm,lowest,highest,decision_shared,gap_flag,final_action_own_reference,changed_vs_primary\n");
  Map<String,String> base = new HashMap<>();
  for (Path f : files) { String n = f.getFileName().toString().replace("lab_cards_","").replace(".json","");
    for (var w : LabReport5Runner.score(f)) { if (!w.arm().equals("arm2")) continue;
      int lo = cat.indexOf(String.valueOf(w.r().possibleCategoryMin())), hi = cat.indexOf(String.valueOf(w.r().possibleCategoryMax()));
      if (lo<0||hi<0) throw new IllegalStateException("category "+w.range());
      String key = w.range()+"|"+w.r().finalAction();
      if (n.equals("telemetry_plus_declared")) base.put(w.card(), key);
      sb.append(String.join(",", n, w.card(), w.arm(), cat.get(lo), cat.get(hi), RangeDecision.decide(lo,hi).toString(), String.valueOf(RangeDecision.gap(lo,hi)),
        "\""+w.r().finalAction()+"\"", String.valueOf(!key.equals(base.get(w.card()))))).append('\n'); } }
  Files.writeString(Path.of(a[3]), sb.toString()); } }
