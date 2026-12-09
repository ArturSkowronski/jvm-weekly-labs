"""Alloc.java: N przeplatanych uruchomien, 2 rozgrzewki, mediany; RSS z /usr/bin/time -l.
Uzycie: python3 bench_alloc.py <JDK28 bin> <JDK25 bin> <N>"""
import subprocess, sys, statistics, re, json
J28, J25, N = sys.argv[1], sys.argv[2], int(sys.argv[3])
modes = {
  "JDK 25, ZGC":               [J25 + "/java", "-XX:+UseZGC", "-cp", "classes", "Alloc"],
  "JDK 28 EA, ZGC":            [J28 + "/java", "-XX:+UseZGC", "-cp", "classes", "Alloc"],
  "JDK 28 EA, ZGC + adaptive": [J28 + "/java", "-XX:+UseZGC", "-XX:+ZAdaptiveHeapSizing", "-cp", "classes", "Alloc"],
}
def run(cmd):
    p = subprocess.run(["/usr/bin/time", "-l"] + cmd, capture_output=True, text=True, check=True)
    d = dict(re.findall(r"(\w+)=([\d.]+)", p.stdout))
    rss = int(re.search(r"(\d+)\s+maximum resident set size", p.stderr).group(1))
    return float(d["first_round_ms"]), float(d["total_ms"]), float(d["committed_MB"]), rss / 1048576
res = {k: [] for k in modes}
for _ in range(2):
    for c in modes.values(): run(c)
for _ in range(N):
    for k, c in modes.items(): res[k].append(run(c))
print(f"N={N}, mediany: 1. runda ms | caly program ms | committed heap MB na koncu | max RSS MB")
for k, v in res.items():
    col = list(zip(*v))
    print(f"{k:28s} {statistics.median(col[0]):7.1f} {statistics.median(col[1]):8.1f} {statistics.median(col[2]):8.0f} {statistics.median(col[3]):8.0f}")
json.dump(res, open(f"results-alloc-N{N}.json", "w"), indent=1)
