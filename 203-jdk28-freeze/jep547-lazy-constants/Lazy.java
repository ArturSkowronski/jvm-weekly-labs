// JEP 547: Lazy Constants (Fourth Preview). Run: java --enable-preview Lazy.java
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class Lazy {
    static final AtomicInteger calls = new AtomicInteger();
    static final LazyConstant<String> CONFIG = LazyConstant.of(() -> {
        calls.incrementAndGet();
        try { Thread.sleep(50); } catch (InterruptedException e) {}
        return "loaded";
    });

    public static void main(String[] a) throws Exception {
        System.out.println("before get: " + CONFIG);
        try (var ex = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<String>> fs = new ArrayList<>();
            for (int i = 0; i < 1000; i++) fs.add(ex.submit(CONFIG::get));
            for (var f : fs) f.get();
        }
        System.out.println("1000 threads, supplier calls: " + calls.get() + ", after get: " + CONFIG);

        var nul = LazyConstant.of(() -> null);
        try { nul.get(); } catch (Exception e) { System.out.println("null value: " + e.getClass().getSimpleName()); }

        AtomicInteger tries = new AtomicInteger();
        var boom = LazyConstant.of(() -> { if (tries.incrementAndGet() == 1) throw new IllegalStateException("first"); return "second try"; });
        try { boom.get(); } catch (Exception e) { System.out.println("first get: " + e.getClass().getSimpleName()); }
        try { System.out.println("second get: " + boom.get() + " (supplier calls: " + tries.get() + ")"); }
        catch (Exception e) { System.out.println("second get: " + e.getClass().getSimpleName() + " (supplier calls: " + tries.get() + ")"); }

        AtomicInteger sq = new AtomicInteger();
        List<Integer> squares = List.ofLazy(1_000_000, i -> { sq.incrementAndGet(); return i * i; });
        System.out.println("List.ofLazy size " + squares.size() + ", computed so far: " + sq.get() + ", [999]=" + squares.get(999) + ", computed: " + sq.get());
        try { squares.set(0, 1); } catch (UnsupportedOperationException e) { System.out.println("set(): UnsupportedOperationException"); }

        AtomicInteger checks = new AtomicInteger();
        Set<String> enabled = Set.ofLazy(Set.of("json", "pem", "valhalla"), f -> { checks.incrementAndGet(); return !f.equals("valhalla"); });
        System.out.println("Set.ofLazy contains(json)=" + enabled.contains("json") + ", predicate calls: " + checks.get() + ", size=" + enabled.size() + ", predicate calls: " + checks.get());
    }
}
