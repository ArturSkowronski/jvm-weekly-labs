// JEP 548: Vector API (Thirteenth Incubator), Float16Vector. Run: java --add-modules jdk.incubator.vector F16.java
import jdk.incubator.vector.*;

public class F16 {
    public static void main(String[] a) {
        var S = Float16Vector.SPECIES_PREFERRED;
        System.out.println("preferred species: " + S + ", lanes: " + S.length() + ", float lanes: " + FloatVector.SPECIES_PREFERRED.length());
        int n = 1 << 20;
        short[] x = new short[n], y = new short[n], out = new short[n];
        for (int i = 0; i < n; i++) { x[i] = Float.floatToFloat16(i % 100 / 10f); y[i] = Float.floatToFloat16(0.5f); }
        for (int r = 0; r < 40; r++) {
            long t = System.nanoTime();
            int i = 0;
            for (; i < S.loopBound(n); i += S.length())
                Float16Vector.fromArray(S, x, i).add(Float16Vector.fromArray(S, y, i)).intoArray(out, i);
            for (; i < n; i++) out[i] = Float.floatToFloat16(Float.float16ToFloat(x[i]) + Float.float16ToFloat(y[i]));
            long v = System.nanoTime() - t;
            t = System.nanoTime();
            for (int j = 0; j < n; j++) out[j] = Float.floatToFloat16(Float.float16ToFloat(x[j]) + Float.float16ToFloat(y[j]));
            long s = System.nanoTime() - t;
            if (r < 3 || r >= 37) System.out.printf("round %d: vector %.2f ms, scalar %.2f ms%n", r, v / 1e6, s / 1e6);
        }
        System.out.println("0.1 + 0.5 in Float16 = " + Float.float16ToFloat(out[1]) + ", 2049 as Float16 = " + Float.float16ToFloat(Float.floatToFloat16(2049f)));
        System.out.println("bytes: short[] " + n * 2 / 1024 + " KB vs float[] " + n * 4 / 1024 + " KB");
    }
}
