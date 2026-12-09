import subprocess, time, statistics, sys, re, json
J = sys.argv[1]; J25 = sys.argv[2]; N = int(sys.argv[3]); rounds = sys.argv[4]
modes = {
  "JDK 25, bez cache":                   [J25 + "/bin/java", "-cp", "app.jar", "demo.App", rounds],
  "JDK 25, cache AOT (JEP 483/515)":     [J25 + "/bin/java", "-XX:AOTCache=app25.aot", "-cp", "app.jar", "demo.App", rounds],
  "JDK 28 EA, bez cache":                [J + "/bin/java", "-cp", "app.jar", "demo.App", rounds],
  "JDK 28 EA, cache bez kodu":           [J + "/bin/java", "-XX:AOTCache=app28-nocode.aot", "-cp", "app.jar", "demo.App", rounds],
  "JDK 28 EA, cache z kodem (JEP 544)":  [J + "/bin/java", "-XX:AOTCache=app28-code.aot", "-cp", "app.jar", "demo.App", rounds],
}
res = {}
for _ in range(2):  # warm the OS file cache
    for cmd in modes.values(): subprocess.run(cmd, capture_output=True)
for name in modes: res[name] = {"wall": [], "first": [], "all": []}
for i in range(N):
    for name, cmd in modes.items():   # interleaved to spread out noise
        t = time.perf_counter(); out = subprocess.run(cmd, capture_output=True, text=True).stdout; w = (time.perf_counter() - t) * 1000
        m = re.search(r"first_round_ms=([\d.]+) all_rounds_ms=([\d.]+)", out)
        res[name]["wall"].append(w); res[name]["first"].append(float(m[1])); res[name]["all"].append(float(m[2]))
print(f"rounds={rounds}, N={N}, mediany w ms")
print(f"{'tryb':38} {'proces':>8} {'1. runda':>9} {'wszystkie':>10}")
for name, r in res.items():
    print(f"{name:38} {statistics.median(r['wall']):8.1f} {statistics.median(r['first']):9.1f} {statistics.median(r['all']):10.1f}")
json.dump(res, open(f"results-rounds{rounds}.json", "w"), indent=1)
