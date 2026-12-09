# JVM Weekly 203: JDK 28 feature freeze

Tests for the twelve JEPs of JDK 28, run on a Mac mini (Apple M5 Pro, 64 GB, macOS).

JDKs used:

- **JDK 28 EA build 27** from [jdk.java.net/28](https://jdk.java.net/28/) (`28-ea+27-2330`).
- **Temurin 28 EA build 27** (`28-beta+27-ea`) from [Adoptium](https://github.com/adoptium/temurin28-binaries/releases), only for Shenandoah. The jdk.java.net build does not include Shenandoah.
- **Temurin 25.0.2** as the baseline.

Set these before running the commands below:

```sh
J28=/path/to/jdk-28/Contents/Home/bin     # jdk.java.net EA build
J25=/path/to/jdk-25/Contents/Home/bin
T28=/path/to/temurin-28/Contents/Home/bin # only for jep535-shenandoah
```

`jep544-aot/bench.py` takes the JDK home directories (without `/bin`). The other scripts take the `bin` directories.

## Tests

| Directory | JEP | What it checks |
|---|---|---|
| [jep401-value-objects](jep401-value-objects/) | 401 | `value record` equality, `Integer == Integer` with and without preview, `synchronized` on a value |
| [jep401-memory](jep401-memory/) | 401 | Bytes per element in arrays of 10 million values, with and without preview |
| [jep544-aot](jep544-aot/) | 544 | First round of work with no cache, with an AOT cache, and with an AOT cache that includes compiled code |
| [jep545-546-zgc](jep545-546-zgc/) | 545, 546 | ZGC initial heap, startup and an allocation-heavy run, with and without `-XX:+ZAdaptiveHeapSizing` |
| [jep535-shenandoah](jep535-shenandoah/) | 535 | Shenandoah default mode, then generational vs `satb` on the same allocation run |
| [jep540-json](jep540-json/) | 540 | Parsing a real file and edge cases (duplicate keys, number conversion, line numbers in errors) |
| [jep542-pem](jep542-pem/) | 542 | Reading `openssl` keys and certificates with `PEMDecoder`, writing them with `PEMEncoder` |
| [jep543-structured-concurrency](jep543-structured-concurrency/) | 543 | Cancelling a slow subtask when its sibling fails, and JDK 25 preview code on JDK 28 |
| [jep547-lazy-constants](jep547-lazy-constants/) | 547 | `LazyConstant` under 1000 threads, `null`, a throwing supplier, `List.ofLazy`, `Set.ofLazy` |
| [jep548-vector-float16](jep548-vector-float16/) | 548 | `Float16Vector`: lane count and a short timing against a plain loop |

JEP 539 (strict field initialization) is for compilers that generate class files, and JEP 541 deprecates the macOS/x64 port. Neither has a test here.

## Commands

### jep401-value-objects

```sh
$J28/java --enable-preview --source 28 ValueDemo.java       # out.txt
$J28/java --source 28 ValueDemo.java                        # out-nopreview.txt (compile error)
$J28/java --enable-preview --source 28 IntegerEq.java
$J28/java IntegerEq25.java
$J25/java IntegerEq25.java                                  # out-integer.txt has all three
```

### jep401-memory

```sh
mkdir -p classes classes-base
$J28/javac --release 28 --enable-preview -d classes Mem.java Hist.java
$J25/javac --release 25 -d classes-base MemBase.java
for k in int VPoint RPoint VShort RShort Integer LocalDate; do
  $J28/java --enable-preview -Xmx4g -XX:+UseParallelGC -cp classes Mem $k 10000000
done                                                        # out-preview.txt
for k in Integer LocalDate RPoint; do
  $J28/java -Xmx4g -XX:+UseParallelGC -cp classes-base MemBase $k 10000000
done                                                        # out-nopreview.txt
```

### jep544-aot

```sh
mkdir -p out
$J25/javac --release 25 -d out src/demo/App.java
$J25/jar --create --file app.jar -C out .
$J28/java -XX:AOTCacheOutput=app28-code.aot -cp app.jar demo.App 50
$J28/java -XX:+UnlockDiagnosticVMOptions -XX:-AOTCodeCaching -XX:AOTCacheOutput=app28-nocode.aot -cp app.jar demo.App 50
$J25/java -XX:AOTCacheOutput=app25.aot -cp app.jar demo.App 50
python3 bench.py "$(dirname $J28)" "$(dirname $J25)" 15 5   # results-rounds5.*
$J28/java -XX:AOTCache=app28-code.aot -XX:+PrintCompilation -cp app.jar demo.App 5 > pc-code.log
python3 count_aot_methods.py pc-code.log                    # out-aot-methods.txt
```

### jep545-546-zgc

```sh
mkdir -p classes && $J25/javac --release 25 -d classes Committed.java Alloc.java
python3 bench.py $J28 $J25 15          # results-N15.*: process time, hello world
python3 bench_alloc.py $J28 $J25 11    # results-alloc-N11.*: Alloc.java + max RSS
```

### jep535-shenandoah

```sh
./bench_shenandoah.sh $T28             # out-shenandoah-temurin28.txt
$J28/java -XX:+UseShenandoahGC -version   # jdk.java.net build: "Option -XX:+UseShenandoahGC not supported"
```

### jep540-json

```sh
$J28/java --add-modules jdk.incubator.json JsonDemo.java sample.json   # out.txt
$J28/java --add-modules jdk.incubator.json LineNo.java                 # out-lineno.txt
```

### jep542-pem

```sh
./gen-keys.sh                          # throwaway EC key + self-signed certificate
$J28/java Pem.java                     # out-jdk28.txt
$J25/java Pem.java                     # out-jdk25-nopreview.txt (preview API error)
$J28/java OldWay.java                  # out-oldway.txt: Base64 + PKCS8EncodedKeySpec
$J28/java Diff.java                    # out-diff.txt
```

### jep543-structured-concurrency

```sh
$J28/java Sc.java                                   # out-jdk28.txt
$J25/java Sc.java                                   # out-jdk25-nopreview.txt
$J25/java --enable-preview --source 25 Sc25.java    # out-sc25-on-jdk25.txt
$J28/java Sc25.java                                 # out-sc25-on-jdk28.txt (compile error)
```

### jep547-lazy-constants

```sh
$J28/java --enable-preview Lazy.java       # out-lazy-jdk28.txt
$J28/java --enable-preview LazyFail.java   # out-lazyfail-jdk28.txt
```

### jep548-vector-float16

```sh
$J28/java --add-modules jdk.incubator.vector F16.java   # out-f16-jdk28.txt
```
