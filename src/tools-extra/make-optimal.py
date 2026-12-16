# 理论优解配置生成器（v3-optimal）
# 从原厂 stock XML 生成，路线=v2 实听有效的谐波合成 + 针对两个遗留痛点定向加强：
#   ① 小音量鼓点被削 -> volume-modeler-calibration 160->240 + 关 volume-leveler
#   ② 真放低频（对标米10s降保护）-> regulator 应力小幅放宽但保留失真保护
# 4 个 speaker tuning 统一下发；9 个 profile 的 speaker 端点统一改开关。
import re

SRC = r"C:\Users\Administrator\Doubao\chats\2026-12-15\new-chat\pad-audio-config\dax-default.stock.xml"
DST = r"C:\Users\Administrator\Doubao\chats\2026-12-15\new-chat\params-optimal.xml"

TUNINGS = ["speaker_volume_low", "speaker_volume_high", "speaker_landscape", "speaker_portrait"]

# EQ：v2 实听有效的小台阶（+5.0 / +3.0 / +1.0 dB），其余归零
BANDS = {47: 50, 141: 30, 234: 10}

TUNING_EDITS = {
    "virtual-bass-src-freqs": 'frequency_low="35" frequency_high="160"',   # 基频提取 35~160Hz
    "virtual-bass-mix-freqs": 'frequency_low="100" frequency_high="400"',  # 谐波混入 100~400Hz（扬声器高效区）
    "virtual-bass-mix-frequency": '120,320',
    "virtual-bass-harmgains": '-320,64,80,96',
    "virtual-bass-subgains": 'harmonic_2="-24" harmonic_3="-96" harmonic_4="-120"',
    "virtual-bass-overall-gain": '32',
    "virtual-bass-blend-linear-gain": '-8',
    "volume-modeler-calibration": '240',           # 小音量响度补偿（160 -> 240）
    "regulator-stress-amount": '280,280,128,128',  # 原厂 240,240,96,96：保护小幅放宽
    "regulator-speaker-dist-enable": 'true',       # 失真保护保留=安全边界
}

PROFILE_EDITS = {
    "virtual-bass-process-enable": "true",
    "bass-enhancer-enable": "false",
    "volume-leveler-enable": "false",   # 动态压限是「小音量被削」主嫌疑
    "volume-leveler-amount": "0",
}

text = open(SRC, encoding="utf-8").read()

def edit_tag(block, tag, val):
    # 属性型（无 value=）
    if 'frequency_low' in val or 'harmonic_' in val:
        pat = r'<%s [^/]*/>' % re.escape(tag)
        if re.search(pat, block):
            return re.sub(pat, '<%s %s/>' % (tag, val), block), True
        return block, False
    # value 型（数值/逗号/布尔）
    pat = r'<%s value="[^"]*"/>' % re.escape(tag)
    if re.search(pat, block):
        return re.sub(pat, '<%s value="%s"/>' % (tag, val), block), True
    return block, False

# ---- tuning 段 ----
for t in TUNINGS:
    s = text.index('<tuning name="%s"' % t)
    e = text.index("</tuning>", s)
    block = text[s:e]

    def band_sub(m):
        f = int(m.group(1))
        g = BANDS.get(f, 0)
        return '<band_optimizer frequency="%d" gain_left="%d" gain_right="%d"/>' % (f, g, g)
    block = re.sub(r'<band_optimizer frequency="(\d+)" gain_left="-?\d+" gain_right="-?\d+"/>', band_sub, block)

    for tag, val in TUNING_EDITS.items():
        block, ok = edit_tag(block, tag, val)
        print("[%s] %s -> %s" % (t, tag, val if ok else "不存在(跳过)"))

    text = text[:s] + block + text[e:]

# ---- profile / endpoint_type 段（9 个 profile 的 speaker 端点）----
for pid in range(9):
    ps = text.index('<profile id="%d"' % pid)
    pe = text.index("</profile>", ps)
    seg = text[ps:pe]
    es = seg.index('<endpoint_type id="speaker">')
    ee = seg.index("</endpoint_type>", es)
    eb = seg[es:ee]
    for tag, val in PROFILE_EDITS.items():
        eb, ok = edit_tag(eb, tag, val)
        print("[profile %d] %s -> %s" % (pid, tag, val if ok else "不存在(跳过)"))
    seg = seg[:es] + eb + seg[ee:]
    text = text[:ps] + seg + text[pe:]

open(DST, "w", encoding="utf-8", newline="\n").write(text)
print("written:", DST, len(text), "bytes")
