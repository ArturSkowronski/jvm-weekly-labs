public class Hist {
    value record VPoint(int x, int y) {}
    record RPoint(int x, int y) {}
    public static void main(String[] a) throws Exception {
        int n = 1_000_000;
        Object keep = a[0].equals("value") ? fillV(n) : fillR(n);
        System.out.println("ready " + ProcessHandle.current().pid());
        Thread.sleep(4000);
        System.out.println(keep.getClass());
    }
    static VPoint[] fillV(int n){ var x=new VPoint[n]; for(int i=0;i<n;i++) x[i]=new VPoint(i,-i); return x; }
    static RPoint[] fillR(int n){ var x=new RPoint[n]; for(int i=0;i<n;i++) x[i]=new RPoint(i,-i); return x; }
}
