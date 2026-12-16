import sqlite3
db = sqlite3.connect(r'C:\Users\Administrator\Doubao\chats\2026-12-15\new-chat\dax-live.db')
print('tables:', [r[0] for r in db.execute("SELECT name FROM sqlite_master WHERE type='table'")])
for t in ['configuration', 'device_tunings', 'tunings', 'profiles', 'profile_endpoints']:
    try:
        cols = [c[1] for c in db.execute(f'PRAGMA table_info({t})')]
        n = db.execute(f'SELECT COUNT(*) FROM {t}').fetchone()[0]
        print(f'\n== {t} ({n} rows) cols={cols}')
        if t in ('configuration', 'device_tunings', 'tunings', 'profiles'):
            for r in db.execute(f'SELECT * FROM {t} LIMIT 12'):
                print(' ', r)
    except Exception as e:
        print(f'\n== {t}: {e}')
