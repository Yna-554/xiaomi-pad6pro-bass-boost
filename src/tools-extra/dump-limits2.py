import re, sys

def find_blocks(text, tag):
    """返回 (name, body) 列表，包含嵌套子块线索"""
    out = []
    for m in re.finditer(r'<' + tag + r'\b([^>]*)>(.*?)</' + tag + '>', text, re.S):
        attrs = m.group(1)
        nm = re.search(r'name="([^"]+)"', attrs)
        out.append((nm.group(1) if nm else attrs.strip()[:40], m.group(2)))
    return out

def enclosing(text, pos):
    """找 pos 之前最近的 <xxx ...> 开标签（粗略定位归属）"""
    opens = [(m.start(), m.group(1), (re.search(r'name="([^"]+)"', m.group(0)) or re.search(r'id="([^"]+)"', m.group(0)))) for m in re.finditer(r'<([a-zA-Z0-9_-]+)[^>]*>', text[:pos])]
    trail = []
    for start, tag, nm in opens[-14:]:
        label = tag + (':' + nm.group(1) if nm else '')
        trail.append(label)
    return ' < '.join(trail[-6:])

for f in sys.argv[1:]:
    t = open(f, encoding='utf-8').read()
    print('=' * 24, f)
    for kw in ['volume-leveler-enable', 'hearing-protection-enable', 'volmax-boost', 'volume-leveler-amount']:
        for m in re.finditer(r'<' + kw + r'\b[^>]*>', t):
            line = m.group(0)
            val = re.search(r'value="([^"]*)"', line)
            v = val.group(1) if val else '?'
            flag = '  <== 非零/开启' if v not in ('false', '0') else ''
            print(kw, '=', v, '|', enclosing(t, m.start()), flag)
    print()
