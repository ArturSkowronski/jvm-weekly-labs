import java.lang.management.ManagementFactory;
import java.time.LocalDate;

// Ile bajtów na element zajmuje tablica N referencji danego typu (wszystkie elementy niepuste, różne).
public class Mem {
    value record VPoint(int x, int y) {}      // 64 bity danych + flaga null > 64 bity
    record RPoint(int x, int y) {}
    value record VShort(short x, short y) {}  // 32 bity + flaga null, mieści się w 64
    record RShort(short x, short y) {}

    static long used() {
        for (int i = 0; i < 5; i++) System.gc();
        return ManagementFactory.getMemoryMXBean().getHeapMemoryUsage().getUsed();
    }

    static Object fill(String kind, int n) {
        switch (kind) {
            case "VPoint" -> { var a = new VPoint[n]; for (int i = 0; i < n; i++) a[i] = new VPoint(i, -i); return a; }
            case "RPoint" -> { var a = new RPoint[n]; for (int i = 0; i < n; i++) a[i] = new RPoint(i, -i); return a; }
            case "VShort" -> { var a = new VShort[n]; for (int i = 0; i < n; i++) a[i] = new VShort((short) i, (short) -i); return a; }
            case "RShort" -> { var a = new RShort[n]; for (int i = 0; i < n; i++) a[i] = new RShort((short) i, (short) -i); return a; }
            case "Integer" -> { var a = new Integer[n]; for (int i = 0; i < n; i++) a[i] = Integer.valueOf(i + 1000); return a; }
            case "LocalDate" -> { var a = new LocalDate[n]; var d = LocalDate.of(1996, 1, 23); for (int i = 0; i < n; i++) a[i] = d.plusDays(i % 3_000_000); return a; }
            case "int" -> { var a = new int[n]; for (int i = 0; i < n; i++) a[i] = i + 1000; return a; }
            default -> throw new IllegalArgumentException(kind);
        }
    }

    public static void main(String[] args) {
        String kind = args[0];
        int n = Integer.parseInt(args[1]);
        long before = used();
        Object keep = fill(kind, n);
        long after = used();
        System.out.printf("%-9s n=%d bytes_per_elem=%.1f hasIdentity(elem)=%s%n", kind, n,
            (after - before) / (double) n, elemIdentity(keep));
        if (keep.hashCode() == 42) System.out.println();
    }

    static String elemIdentity(Object arr) {
        return arr instanceof Object[] a ? String.valueOf(java.util.Objects.hasIdentity(a[0])) : "-";
    }
}
