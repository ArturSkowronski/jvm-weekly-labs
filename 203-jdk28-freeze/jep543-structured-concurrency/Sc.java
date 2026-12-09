import java.util.concurrent.*;

public class Sc {
    static String slow() throws InterruptedException {
        try { Thread.sleep(5_000); return "slow done"; }
        catch (InterruptedException e) { System.out.println("slow: interrupted after " + ms() + " ms"); throw e; }
    }
    static String failing() throws Exception {
        Thread.sleep(100);
        throw new IllegalStateException("boom");
    }
    static long t0;
    static long ms() { return (System.nanoTime() - t0) / 1_000_000; }

    public static void main(String[] args) throws Exception {
        System.out.println(Runtime.version());
        t0 = System.nanoTime();
        try (var scope = StructuredTaskScope.open()) {
            var a = scope.fork(Sc::slow);
            var b = scope.fork(Sc::failing);
            scope.join();
            System.out.println(a.get() + " " + b.get());
        } catch (ExecutionException e) {
            System.out.println("join threw " + e.getClass().getSimpleName() + " cause=" + e.getCause() + " after " + ms() + " ms");
        }
    }
}
