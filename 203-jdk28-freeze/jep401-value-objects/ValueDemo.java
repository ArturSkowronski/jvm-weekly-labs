import java.util.*;

public class ValueDemo {
    value record Point(int x, int y) {}
    record RefPoint(int x, int y) {}

    public static void main(String[] args) {
        var a = new Point(1, 2);
        var b = new Point(1, 2);
        var r1 = new RefPoint(1, 2);
        var r2 = new RefPoint(1, 2);
        System.out.println("value   a == b   : " + (a == b));
        System.out.println("record  r1 == r2 : " + (r1 == r2));
        Integer x = 1996, y = 1996;
        System.out.println("Integer 1996==1996: " + (x == y));
        try {
            Object o = a; synchronized (o) { System.out.println("synchronized on value: ok?"); }
        } catch (Throwable t) {
            System.out.println("synchronized on value: " + t.getClass().getSimpleName() + ": " + t.getMessage());
        }
        try {
            var m = new IdentityHashMap<Object, String>(); m.put(a, "x");
            System.out.println("IdentityHashMap.put: ok");
        } catch (Throwable t) {
            System.out.println("IdentityHashMap.put: " + t.getClass().getSimpleName() + ": " + t.getMessage());
        }
        System.out.println("Objects.hasIdentity(a)  = " + Objects.hasIdentity(a));
        System.out.println("Objects.hasIdentity(r1) = " + Objects.hasIdentity(r1));
    }
}
