// JEP 547: what happens when the supplier throws. Run: java --enable-preview LazyFail.java
import java.util.concurrent.atomic.AtomicInteger;
public class LazyFail {
    public static void main(String[] a) {
        AtomicInteger tries = new AtomicInteger();
        var c = LazyConstant.of(() -> { if (tries.incrementAndGet() == 1) throw new IllegalStateException("db down"); return "ok"; });
        for (int i = 1; i <= 2; i++) {
            try { System.out.println("get " + i + ": " + c.get()); }
            catch (Exception e) { System.out.println("get " + i + ": " + e + " | cause: " + e.getCause()); }
        }
        System.out.println("supplier calls: " + tries.get() + ", toString: " + c);
        try { LazyConstant.of(() -> null).get(); } catch (Exception e) { System.out.println("null: " + e); }
    }
}
