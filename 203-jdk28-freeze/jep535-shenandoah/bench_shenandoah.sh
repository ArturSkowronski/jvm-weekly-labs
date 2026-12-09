#!/bin/sh
# JEP 535: Shenandoah generational (new default) vs satb, Alloc.java, 7 runs each, 1 GB heap.
# Usage: ./bench_shenandoah.sh <JDK 28 bin dir with Shenandoah, e.g. Temurin 28 EA>
# The jdk.java.net EA build has no Shenandoah: "Option -XX:+UseShenandoahGC not supported".
J=${1:?path to JDK 28 bin}
mkdir -p classes && "$J/javac" -d classes Alloc.java
"$J/java" -XX:+UseShenandoahGC -Xlog:gc+init -version 2>&1 | grep Mode
for m in generational satb; do
  for i in 1 2 3 4 5 6 7; do
    "$J/java" -Xmx1g -XX:+UseShenandoahGC -XX:ShenandoahGCMode=$m -Xlog:gc -cp classes Alloc 2>&1 \
      | awk -v m=$m '/Concurrent GC/{c++} /total_ms=/{split($2,a,"="); t=a[2]} END{print m, "total_ms=" t, "gc_cycles=" c}'
  done
done
