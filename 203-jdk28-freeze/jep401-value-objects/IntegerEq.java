public class IntegerEq {
    public static void main(String[] a) {
        Integer x = 1996, y = 1996;
        System.out.println("x == y: " + (x == y) + ", hasIdentity(x): " + java.util.Objects.hasIdentity(x));
    }
}
