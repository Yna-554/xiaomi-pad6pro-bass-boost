# -*- coding: utf-8 -*-
# 对比两个 dax-default.xml：按 tuning 段输出 band_optimizer 增益矩阵 + 其余参数差异
import sys, re
import xml.etree.ElementTree as ET

def load(path):
    tree = ET.parse(path)
    root = tree.getroot()
    tunings = {}
    for t in root.iter('tuning'):
        name = t.get('name')
        eq = {}
        others = {}
        # band_optimizer 嵌套在 data/audio-optimizer-bands 下，用全子孙搜索
        for child in t.iter('band_optimizer'):
            eq[child.get('frequency')] = (child.get('gain_left'), child.get('gain_right'))
        # 其余叶子元素（virtual-bass-* 等）也按全子孙收集
        for child in t.iter():
            if child.tag in ('tuning', 'data', 'audio-optimizer-bands', 'band_optimizer'):
                continue
            if len(child) == 0:
                key = child.tag
                if child.attrib:
                    key += ' ' + ' '.join(f'{k}={v}' for k, v in sorted(child.attrib.items()))
                others[key] = (child.text or '').strip()
        tunings[name] = (eq, others)
    return tunings

a = load(sys.argv[1])  # optimal
b = load(sys.argv[2])  # now
label_a = sys.argv[3] if len(sys.argv) > 3 else 'A'
label_b = sys.argv[4] if len(sys.argv) > 4 else 'B'

print(f'=== tuning 段清单: {label_a}={sorted(a)} | {label_b}={sorted(b)} ===')
for name in sorted(set(a) | set(b)):
    if name not in a or name not in b:
        print(f'[{name}] 仅存在于一侧')
        continue
    eqa, otha = a[name]
    eqb, othb = b[name]
    freqs = sorted(set(eqa) | set(eqb), key=lambda f: int(f))
    eq_diff = [(f, eqa.get(f), eqb.get(f)) for f in freqs if eqa.get(f) != eqb.get(f)]
    keys = sorted(set(otha) | set(othb))
    oth_diff = [(k, otha.get(k), othb.get(k)) for k in keys if otha.get(k) != othb.get(k)]
    if not eq_diff and not oth_diff:
        print(f'[{name}] 完全一致 (EQ {len(eqa)} 段)')
        continue
    print(f'[{name}] EQ差异 {len(eq_diff)} 处, 其他参数差异 {len(oth_diff)} 处:')
    for f, va, vb in eq_diff:
        print(f'  EQ {f:>6}Hz: {label_a}={va}  {label_b}={vb}')
    for k, va, vb in oth_diff:
        print(f'  {k}: {label_a}={va}  {label_b}={vb}')
