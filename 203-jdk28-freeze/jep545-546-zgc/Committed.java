import java.lang.management.ManagementFactory;
public class Committed { public static void main(String[] a) {
  var h = ManagementFactory.getMemoryMXBean().getHeapMemoryUsage();
  System.out.printf("%s committed=%.1fMB max=%.1fMB%n", Runtime.version(), h.getCommitted()/1048576.0, h.getMax()/1048576.0);
}}
