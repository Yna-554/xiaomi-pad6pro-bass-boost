import sqlite3, re

XML = r'C:\Users\Administrator\Doubao\chats\2026-12-15\new-chat\params-now.xml'
DB = r'C:\Users\Administrator\Doubao\chats\2026-12-15\new-chat\dax-live2.db'

xml = open(XML, encoding='utf-8').read()

def blk(tuning):
    m = re.search(r'<tuning name="%s"(.*?)</tuning>' % tuning, xml, re.S)
    return m.group(1) if m else ''

def xval(block, tag):
    m = re.search(r'<%s ([^/]*?)/>' % tag, block)
    return m.group(1).strip() if m else None

b = blk('speaker_volume_low')
print('== XML params-now.xml / speaker_volume_low')
for t in ['virtual-bass-harmgains', 'virtual-bass-mix-freqs', 'virtual-bass-src-freqs',
          'virtual-bass-overall-gain', 'volume-modeler-calibration', 'regulator-stress-amount']:
    print('  ', t, '=', xval(b, t))
bands = re.findall(r'<band_optimizer frequency="(\d+)" gain_left="(-?\d+)"', b)
print('   bands(47/141/234/328):', [x for x in bands if x[0] in ('47', '141', '234', '328')])

db = sqlite3.connect(DB)
cols = [c[1] for c in db.execute('PRAGMA table_info(tunings)')]
print('\n== DB dax-live2.db / tunings cols:', cols)
row = db.execute("SELECT * FROM tunings WHERE name LIKE 'speaker_volume_low%'").fetchone()
if row is None:
    names = [r[0] for r in db.execute('SELECT name FROM tunings')]
    print('  no row; names =', names)
else:
    d = dict(zip(cols, row))
    for k, v in d.items():
        if any(s in k for s in ('harm', 'mix', 'overall', 'calib', 'stress', 'eq', 'band', 'low', 'high', 'name')):
            print('  ', k, '=', v)
