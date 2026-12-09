import java.lang.management.ManagementFactory;
import java.time.LocalDate;
public class MemBase {
    record RPoint(int x, int y) {}
    static long used() { for (int i = 0; i < 5; i++) System.gc(); return ManagementFactory.getMemoryMXBean().getHeapMemoryUsage().getUsed(); }
    public static void main(String[] args) {
        String kind = args[0]; int n = Integer.parseInt(args[1]);
        long before = used(); Object keep;
        switch (kind) {
            case "Integer" -> { var a = new Integer[n]; for (int i = 0; i < n; i++) a[i] = Integer.valueOf(i + 1000); keep = a; }
            case "LocalDate" -> { var a = new LocalDate[n]; var d = LocalDate.of(1996, 1, 23); for (int i = 0; i < n; i++) a[i] = d.plusDays(i % 3_000_000); keep = a; }
            default -> { var a = new RPoint[n]; for (int i = 0; i < n; i++) a[i] = new RPoint(i, -i); keep = a; }
        }
        long after = used();
        System.out.printf("%-9s n=%d bytes_per_elem=%.1f%n", kind, n, (after - before) / (double) n);
        if (keep.hashCode() == 42) System.out.println();
    }
}
