import re

def sections(text):
    out = []
    for m in re.finditer(r'<(profile|tuning)\b([^>]*)>(.*?)</\1>', text, re.S):
        kind = m.group(1)
        attrs = m.group(2)
        nm = re.search(r'name="([^"]+)"', attrs)
        out.append((kind, nm.group(1) if nm else attrs.strip(), m.group(3)))
    return out

def val(body, tag):
    m = re.search(r'<' + tag + r'\b([^/>]*)/?>', body)
    return m.group(1).strip() if m else None

TAGS_P = ['volume-leveler-enable','volume-leveler-amount','hearing-protection-enable','volmax-boost','virtual-bass-process-enable','bass-enhancer-enable']
TAGS_T = ['regulator-enable','regulator-speaker-dist-enable','regulator-stress-amount','volume-modeler-calibration']

for f in ['pad-audio-config/dax-default.stock.xml','params-v4.xml']:
    print('='*20, f)
    for kind, name, body in sections(open(f, encoding='utf-8').read()):
        tags = TAGS_P if kind == 'profile' else TAGS_T
        vals = {t: val(body, t) for t in tags}
        print('[' + kind + ':' + name + ']', ' '.join(t + '=' + str(vals[t]) for t in tags))
