"""Liczy metody z kodem załadowanym z cache AOT w logu -XX:+PrintCompilation.

Kolumna flag zawiera `A` (kod z cache AOT), czasem z `P`. Pomija linie
"made not entrant" (wycofanie kodu, nie ładowanie). Metoda bywa w cache
w dwóch wersjach (A i AP), dlatego liczymy też unikalne nazwy.

Użycie: python3 count_aot_methods.py pc-code.log [prefiks-aplikacji]
"""
import sys

log = sys.argv[1]
app_prefix = sys.argv[2] if len(sys.argv) > 2 else "demo.App"

loads = []
for line in open(log):
    p = line.split()
    if len(p) >= 5 and not p[2].isdigit() and "A" in p[2] and "made not entrant" not in line:
        loads.append(p[4])

methods = set(loads)
app = {m for m in methods if m.startswith(app_prefix)}
print(f"załadowania z flagą A: {len(loads)}")
print(f"unikalne metody: {len(methods)}")
print(f"w tym z {app_prefix}: {len(app)}")
for m in sorted(app):
    print(f"  {m}")
