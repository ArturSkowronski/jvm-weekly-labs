// Rozgrzewanie pod alokacja: 20 rund po 200 MB krotko zyjacych tablic + 300 MB zywych danych.
public class Alloc {
    public static void main(String[] a) {
        long t0 = System.nanoTime();
        byte[][] live = new byte[300][];
        for (int i = 0; i < live.length; i++) live[i] = new byte[1 << 20];
        long first = 0, sink = 0;
        for (int r = 0; r < 20; r++) {
            long t = System.nanoTime();
            for (int i = 0; i < 200 * 16; i++) { byte[] b = new byte[64 * 1024]; b[i % b.length] = 1; sink += b[7]; }
            if (r == 0) first = System.nanoTime() - t;
        }
        var h = java.lang.management.ManagementFactory.getMemoryMXBean().getHeapMemoryUsage();
        System.out.printf("first_round_ms=%.1f total_ms=%.1f committed_MB=%.0f sink=%d live=%d%n",
            first / 1e6, (System.nanoTime() - t0) / 1e6, h.getCommitted() / 1048576.0, sink, live.length);
    }
}
