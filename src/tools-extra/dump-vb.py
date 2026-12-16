# -*- coding: utf-8 -*-
import xml.etree.ElementTree as ET, sys
root = ET.parse(sys.argv[1]).getroot()
KEYS = ['virtual-bass-harmgains','virtual-bass-subgains','virtual-bass-overall-gain',
        'virtual-bass-blend-linear-gain','virtual-bass-mix-freqs','virtual-bass-mix-frequency',
        'virtual-bass-src-freqs','volume-modeler-calibration','regulator-stress-amount',
        'virtual-bass-process-enable','volume-leveler-enable']
for t in root.iter('tuning'):
    name = t.get('name')
    if not name.startswith('speaker') and name != 'headphone':
        continue
    print(f'--- {name} ---')
    bands = {c.get('frequency'): c.get('gain_left') for c in t.iter('band_optimizer')}
    print('  EQ 47/141/234/328/469:', [bands.get(f) for f in ['47','141','234','328','469']])
    for c in t.iter():
        if c.tag in KEYS:
            v = ' '.join(f'{k}={x}' for k, x in sorted(c.attrib.items())) if c.attrib else (c.text or '')
            print(f'  {c.tag}: {v}')
