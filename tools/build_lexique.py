"""Réduit Lexique 3.83 (CC BY-SA 4.0, lexique.org) à app/src/main/assets/lexique.db.

Usage : python3 tools/build_lexique.py Lexique383.tsv
Une ligne par mot (la prononciation la plus fréquente) : mot, phonèmes, syllabes, fréquence,
et `rev` (phonèmes inversés) indexé pour trouver les rimes par préfixe.
"""
import csv, os, sqlite3, sys

src = sys.argv[1]
out = os.path.join(os.path.dirname(__file__), "..", "app", "src", "main", "assets", "lexique.db")
best = {}
with open(src, encoding="utf-8") as f:
    for r in csv.DictReader(f, delimiter="\t", quoting=csv.QUOTE_NONE):
        word = r["ortho"].strip().lower()
        if not word or " " in word:
            continue
        freq = float(r["freqfilms2"] or 0) + float(r["freqlivres"] or 0)
        if word not in best or freq > best[word][2]:
            best[word] = (r["phon"], int(r["nbsyll"]), freq)

os.makedirs(os.path.dirname(out), exist_ok=True)
if os.path.exists(out):
    os.remove(out)
db = sqlite3.connect(out)
db.execute("CREATE TABLE words (word TEXT PRIMARY KEY NOT NULL, phon TEXT NOT NULL, syll INTEGER NOT NULL, freq REAL NOT NULL, rev TEXT NOT NULL) WITHOUT ROWID")
db.executemany("INSERT INTO words VALUES (?,?,?,?,?)",
               ((w, p, s, round(fr, 2), p[::-1]) for w, (p, s, fr) in best.items()))
db.execute("CREATE INDEX words_rev ON words(rev)")
db.commit()
db.execute("VACUUM")
db.close()
print(len(best), "mots ->", os.path.getsize(out) // 1024, "Ko")
