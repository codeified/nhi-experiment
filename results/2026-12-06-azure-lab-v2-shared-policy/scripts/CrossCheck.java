import com.nhi.experiment.models.common.RangeDecision;
import java.nio.file.*;
/** Reads lo_idx,hi_idx from the CSV, prints "decision,gap" per row using the repository's RangeDecision. */
public class CrossCheck { public static void main(String[] a) throws Exception {
  var lines = Files.readAllLines(Path.of(a[0])); 
  for (int i=1;i<lines.size();i++){ var c=lines.get(i).split(","); int lo=Integer.parseInt(c[c.length-2]), hi=Integer.parseInt(c[c.length-1]);
    System.out.println(RangeDecision.decide(lo,hi)+","+RangeDecision.gap(lo,hi)); } } }
