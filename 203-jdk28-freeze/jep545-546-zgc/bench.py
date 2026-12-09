"""Czas procesu (wall) dla Committed.java, N przeplatanych uruchomien, 2 rozgrzewki, mediana.
Uzycie: python3 bench.py <JDK28 bin> <JDK25 bin> <N>"""
import subprocess, sys, time, statistics, json
J28, J25, N = sys.argv[1], sys.argv[2], int(sys.argv[3])
modes = {
  "JDK 25, G1":                      [J25 + "/java", "-cp", "classes", "Committed"],
  "JDK 25, ZGC":                     [J25 + "/java", "-XX:+UseZGC", "-cp", "classes", "Committed"],
  "JDK 28 EA, G1":                   [J28 + "/java", "-cp", "classes", "Committed"],
  "JDK 28 EA, ZGC":                  [J28 + "/java", "-XX:+UseZGC", "-cp", "classes", "Committed"],
  "JDK 28 EA, ZGC + adaptive":       [J28 + "/java", "-XX:+UseZGC", "-XX:+ZAdaptiveHeapSizing", "-cp", "classes", "Committed"],
  "JDK 25, ZGC -Xms8g AlwaysPreTouch": [J25 + "/java", "-XX:+UseZGC", "-Xms8g", "-Xmx8g", "-XX:+AlwaysPreTouch", "-cp", "classes", "Committed"],
  "JDK 28 EA, ZGC -Xms8g AlwaysPreTouch": [J28 + "/java", "-XX:+UseZGC", "-Xms8g", "-Xmx8g", "-XX:+AlwaysPreTouch", "-cp", "classes", "Committed"],
}
res = {k: [] for k in modes}
def run(cmd):
    t = time.perf_counter(); subprocess.run(cmd, stdout=subprocess.DEVNULL, check=True); return (time.perf_counter() - t) * 1000
for _ in range(2):
    for c in modes.values(): run(c)
for _ in range(N):
    for k, c in modes.items(): res[k].append(run(c))
print(f"N={N}, mediana czasu procesu w ms (min-max)")
for k, v in res.items():
    print(f"{k:40s} {statistics.median(v):7.1f}  ({min(v):.1f}-{max(v):.1f})")
json.dump(res, open(f"results-N{N}.json", "w"), indent=1)
