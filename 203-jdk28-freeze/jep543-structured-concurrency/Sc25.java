import java.util.concurrent.*;

public class Sc25 {
    public static void main(String[] args) throws InterruptedException {
        try (var scope = StructuredTaskScope.open()) {
            var a = scope.fork(() -> "a");
            scope.join();
            System.out.println(a.get());
        } catch (StructuredTaskScope.FailedException e) {
            System.out.println("failed " + e.getCause());
        }
    }
}
