package com.folkshell.shell.tuner;

import androidx.compose.material3.MenuKt;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import kotlin.Metadata;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.IntRange;
import kotlin.sequences.SequencesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;

/* compiled from: DaxTuner.kt */
@Metadata(d1 = {"\u0000L\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010 \n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0010\b\n\u0002\b\b\n\u0002\u0010$\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\u000b\n\u0002\b\u0006\bÇ\u0002\u0018\u00002\u00020\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J&\u0010\r\u001a\u0010\u0012\u0004\u0012\u00020\u000f\u0012\u0004\u0012\u00020\u000f\u0018\u00010\u000e2\u0006\u0010\u0010\u001a\u00020\u00052\u0006\u0010\u0011\u001a\u00020\u0005H\u0002J.\u0010\u0014\u001a\u0010\u0012\u0004\u0012\u00020\u000f\u0012\u0004\u0012\u00020\u000f\u0018\u00010\u000e2\u0006\u0010\u0010\u001a\u00020\u00052\u0006\u0010\u0015\u001a\u00020\u000f2\u0006\u0010\u0016\u001a\u00020\u0005H\u0002J,\u0010\u0017\u001a\u000e\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\u00050\u00182\u0006\u0010\u0010\u001a\u00020\u00052\u0006\u0010\u0015\u001a\u00020\u000f2\b\b\u0002\u0010\u0016\u001a\u00020\u0005J4\u0010\u0019\u001a\u0004\u0018\u00010\u00052\u0006\u0010\u0010\u001a\u00020\u00052\u0006\u0010\u0015\u001a\u00020\u000f2\u0006\u0010\u0016\u001a\u00020\u00052\u0012\u0010\u001a\u001a\u000e\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\u00050\u0018J\u0018\u0010\u001b\u001a\u0004\u0018\u00010\u001c2\u0006\u0010\u0010\u001a\u00020\u00052\u0006\u0010\u0011\u001a\u00020\u0005J \u0010\u001d\u001a\u0004\u0018\u00010\u00052\u0006\u0010\u0010\u001a\u00020\u00052\u0006\u0010\u0011\u001a\u00020\u00052\u0006\u0010\u001a\u001a\u00020\u001eJ\u0010\u0010\u001f\u001a\u0004\u0018\u00010\u0005H\u0086@¢\u0006\u0002\u0010 J\u0010\u0010!\u001a\u0004\u0018\u00010\u0005H\u0086@¢\u0006\u0002\u0010 J\u000e\u0010\"\u001a\u00020\u0005H\u0086@¢\u0006\u0002\u0010 J\u0016\u0010#\u001a\u00020$2\u0006\u0010\u0010\u001a\u00020\u0005H\u0086@¢\u0006\u0002\u0010%J\u000e\u0010&\u001a\u00020\u0005H\u0086@¢\u0006\u0002\u0010 J\u000e\u0010'\u001a\u00020\u0005H\u0086@¢\u0006\u0002\u0010 J\u000e\u0010(\u001a\u00020\u0005H\u0086@¢\u0006\u0002\u0010 J\u000e\u0010)\u001a\u00020\u0005H\u0086@¢\u0006\u0002\u0010 R\u000e\u0010\u0004\u001a\u00020\u0005X\u0086T¢\u0006\u0002\n\u0000R\u0017\u0010\u0006\u001a\b\u0012\u0004\u0012\u00020\u00050\u0007¢\u0006\b\n\u0000\u001a\u0004\b\b\u0010\tR\u0017\u0010\n\u001a\b\u0012\u0004\u0012\u00020\u000b0\u0007¢\u0006\b\n\u0000\u001a\u0004\b\f\u0010\tR#\u0010\u0012\u001a\u0014\u0012\u0010\u0012\u000e\u0012\u0004\u0012\u00020\u000f\u0012\u0004\u0012\u00020\u00050\u000e0\u0007¢\u0006\b\n\u0000\u001a\u0004\b\u0013\u0010\t¨\u0006*"}, d2 = {"Lcom/folkshell/shell/tuner/Dax;", "", "<init>", "()V", "PARAMS_PATH", "", "SPEAKER_TUNINGS", "", "getSPEAKER_TUNINGS", "()Ljava/util/List;", "SPECS", "Lcom/folkshell/shell/tuner/FSpec;", "getSPECS", "blockOf", "Lkotlin/Pair;", "", "text", "tuning", "PROFILES", "getPROFILES", "profileBlockOf", "pid", "endpoint", "parseProfile", "", "editProfile", "edits", "parse", "Lcom/folkshell/shell/tuner/TuningSnapshot;", "edit", "Lcom/folkshell/shell/tuner/TunerEdits;", "load", "(Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "loadLive", "backupParams", "save", "", "(Ljava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "apply", "restore", "mountedHash", "paramsHash", "app_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes2.dex */
public final class Dax {
    public static final int $stable;
    public static final String PARAMS_PATH = "/data/adb/audio-lab/params/dax-default.xml";
    private static final List<Pair<Integer, String>> PROFILES;
    private static final List<FSpec> SPECS;
    public static final Dax INSTANCE = new Dax();
    private static final List<String> SPEAKER_TUNINGS = CollectionsKt.listOf((Object[]) new String[]{"speaker_volume_low", "speaker_volume_high", "speaker_landscape", "speaker_portrait"});

    static {
        List createListBuilder = CollectionsKt.createListBuilder();
        createListBuilder.add(new FSpec("virtual-bass-src-freqs", "基频提取范围", FKind.ATTRS, CollectionsKt.listOf((Object[]) new String[]{"frequency_low", "frequency_high"}), CollectionsKt.listOf((Object[]) new String[]{"提取下限 Hz", "提取上限 Hz"}), new IntRange(20, 500), "从信号里提取多低的基频来合成谐波"));
        createListBuilder.add(new FSpec("virtual-bass-mix-freqs", "谐波混入范围", FKind.ATTRS, CollectionsKt.listOf((Object[]) new String[]{"frequency_low", "frequency_high"}), CollectionsKt.listOf((Object[]) new String[]{"混入下限 Hz", "混入上限 Hz"}), new IntRange(20, 2000), "合成的谐波混回哪个频段"));
        createListBuilder.add(new FSpec("virtual-bass-mix-frequency", "混入频率点", FKind.LIST, null, CollectionsKt.listOf((Object[]) new String[]{"低点 Hz", "高点 Hz"}), new IntRange(20, 4000), null, 72, null));
        createListBuilder.add(new FSpec("virtual-bass-harmgains", "谐波增益 harmgains", FKind.LIST, null, CollectionsKt.listOf((Object[]) new String[]{"基波", "2 次", "3 次", "4 次"}), new IntRange(-2048, 512), "越大谐波越强，低音听感越厚", 8, null));
        createListBuilder.add(new FSpec("virtual-bass-subgains", "子谐波增益 subgains", FKind.ATTRS, CollectionsKt.listOf((Object[]) new String[]{"harmonic_2", "harmonic_3", "harmonic_4"}), CollectionsKt.listOf((Object[]) new String[]{"谐波 2", "谐波 3", "谐波 4"}), new IntRange(-512, 64), null, 64, null));
        createListBuilder.add(new FSpec("virtual-bass-hybgains", "混合增益 hybgains", FKind.LIST, null, CollectionsKt.listOf((Object[]) new String[]{"h1", "h2", "h3", "h4", "h5", "h6"}), new IntRange(-512, 512), null, 72, null));
        createListBuilder.add(new FSpec("virtual-bass-blend-linear-gain", "混合线性增益", FKind.SCALAR, null, null, new IntRange(-128, 32), null, 88, null));
        createListBuilder.add(new FSpec("virtual-bass-overall-gain", "虚拟低音总增益", FKind.SCALAR, null, null, new IntRange(-64, 256), null, 88, null));
        createListBuilder.add(new FSpec("virtual-bass-rolloff-gain", "滚降增益", FKind.SCALAR, null, null, new IntRange(-64, 256), null, 88, null));
        createListBuilder.add(new FSpec("virtual-bass-slope-gain", "斜率增益", FKind.SCALAR, null, null, new IntRange(-64, 256), null, 88, null));
        createListBuilder.add(new FSpec("virtual-bass-mode", "虚拟低音模式", FKind.SCALAR, null, null, new IntRange(0, 4), null, 88, null));
        createListBuilder.add(new FSpec("virtual-bass-compressor-tuning", "虚拟低音压缩器", FKind.LIST, null, CollectionsKt.listOf((Object[]) new String[]{"en", "a", "b", "c", "d", "e", "f"}), new IntRange(-4096, 4096), null, 72, null));
        createListBuilder.add(new FSpec("bass-enhancer-boost", "低音增强强度", FKind.SCALAR, null, null, new IntRange(0, 512), null, 88, null));
        createListBuilder.add(new FSpec("bass-enhancer-cutoff-frequency", "低音增强截止 Hz", FKind.SCALAR, null, null, new IntRange(50, 500), null, 88, null));
        createListBuilder.add(new FSpec("bass-enhancer-width", "低音增强宽度", FKind.SCALAR, null, null, new IntRange(0, 64), null, 88, null));
        createListBuilder.add(new FSpec("bass-enhancer-enable", "低音增强开关", FKind.BOOL, null, null, null, null, MenuKt.InTransitionDuration, null));
        createListBuilder.add(new FSpec("bass-extraction-cutoff-frequency", "低频提取截止 Hz", FKind.SCALAR, null, null, new IntRange(50, 500), null, 88, null));
        createListBuilder.add(new FSpec("bass-extraction-enable", "低频提取开关", FKind.BOOL, null, null, null, null, MenuKt.InTransitionDuration, null));
        createListBuilder.add(new FSpec("regulator-enable", "扬声器保护总开关", FKind.BOOL, null, null, null, null, MenuKt.InTransitionDuration, null));
        createListBuilder.add(new FSpec("regulator-speaker-dist-enable", "失真保护开关", FKind.BOOL, null, null, null, "关闭后低频不再被失真限制器压回，音量别开太大", 56, null));
        createListBuilder.add(new FSpec("regulator-stress-amount", "保护应力限额 ×4", FKind.LIST, null, CollectionsKt.listOf((Object[]) new String[]{"应力 1", "应力 2", "应力 3", "应力 4"}), new IntRange(0, 512), "越大越放开（保护越弱），原厂 240,240,96,96", 8, null));
        createListBuilder.add(new FSpec("regulator-overdrive", "保护过载量", FKind.SCALAR, null, null, new IntRange(0, 256), null, 88, null));
        createListBuilder.add(new FSpec("regulator-distortion-slope", "失真斜率", FKind.SCALAR, null, null, new IntRange(0, 64), null, 88, null));
        createListBuilder.add(new FSpec("regulator-timbre-preservation", "音色保持", FKind.SCALAR, null, null, new IntRange(0, 32), null, 88, null));
        createListBuilder.add(new FSpec("volmax-boost", "最大音量增益", FKind.SCALAR, null, null, new IntRange(0, 256), null, 88, null));
        createListBuilder.add(new FSpec("volume-leveler-amount", "音量均衡量", FKind.SCALAR, null, null, new IntRange(0, 240), null, 88, null));
        createListBuilder.add(new FSpec("volume-leveler-enable", "音量均衡开关", FKind.BOOL, null, null, null, "DAX 动态响度均衡；会把大音量压小、小音量抬高，关闭后音量依赖更线性", 56, null));
        createListBuilder.add(new FSpec("volume-modeler-calibration", "小音量响度补偿", FKind.SCALAR, null, null, new IntRange(0, 512), "低音量鼓点被削就调大它", 24, null));
        createListBuilder.add(new FSpec("virtual-bass-process-enable", "虚拟低音总开关", FKind.BOOL, null, null, null, "关掉则 harmgains 等全部失效", 56, null));
        createListBuilder.add(new FSpec("bass-enhancer-enable", "低音增强总开关", FKind.BOOL, null, null, null, null, MenuKt.InTransitionDuration, null));
        createListBuilder.add(new FSpec("ieq-enable", "IEQ 开关", FKind.BOOL, null, null, null, null, MenuKt.InTransitionDuration, null));
        createListBuilder.add(new FSpec("ieq-amount", "IEQ 强度", FKind.SCALAR, null, null, new IntRange(0, 240), null, 88, null));
        createListBuilder.add(new FSpec("calibration-boost", "校准增益", FKind.SCALAR, null, null, new IntRange(0, 256), null, 88, null));
        createListBuilder.add(new FSpec("virtualizer-enable", "虚拟环绕开关", FKind.BOOL, null, null, null, null, MenuKt.InTransitionDuration, null));
        createListBuilder.add(new FSpec("hearing-protection-enable", "听力保护开关", FKind.BOOL, null, null, null, "关闭后大音量不限幅，注意保护耳朵和扬声器", 56, null));
        SPECS = CollectionsKt.build(createListBuilder);
        PROFILES = CollectionsKt.listOf((Object[]) new Pair[]{TuplesKt.to(0, "Dynamic"), TuplesKt.to(1, "Movie"), TuplesKt.to(2, "Music"), TuplesKt.to(3, "Custom"), TuplesKt.to(4, "Mobility_default"), TuplesKt.to(5, "Mobility_on_the_go"), TuplesKt.to(6, "Mobility_commute"), TuplesKt.to(7, "Mobility_travel"), TuplesKt.to(8, "Voice")});
        $stable = 8;
    }

    private Dax() {
    }

    private final Pair<Integer, Integer> blockOf(String text, String tuning) {
        int indexOf$default;
        String str = text;
        int indexOf$default2 = StringsKt.indexOf$default((CharSequence) str, "<tuning name=\"" + tuning + "\"", 0, false, 6, (Object) null);
        if (indexOf$default2 >= 0 && (indexOf$default = StringsKt.indexOf$default((CharSequence) str, "</tuning>", indexOf$default2, false, 4, (Object) null)) >= 0) {
            return TuplesKt.to(Integer.valueOf(indexOf$default2), Integer.valueOf(indexOf$default));
        }
        return null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final CharSequence edit$lambda$2(int i, Pair pair, MatchResult it) {
        Intrinsics.checkNotNullParameter(it, "it");
        return "<band_optimizer frequency=\"" + i + "\" gain_left=\"" + pair.getFirst() + "\" gain_right=\"" + pair.getSecond() + "\"/>";
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final BandState parse$lambda$1(MatchResult it) {
        Intrinsics.checkNotNullParameter(it, "it");
        return new BandState(Integer.parseInt(it.getGroupValues().get(1)), Integer.parseInt(it.getGroupValues().get(2)), Integer.parseInt(it.getGroupValues().get(3)));
    }

    public static /* synthetic */ Map parseProfile$default(Dax dax, String str, int i, String str2, int i2, Object obj) {
        if ((i2 & 4) != 0) {
            str2 = "speaker";
        }
        return dax.parseProfile(str, i, str2);
    }

    private final Pair<Integer, Integer> profileBlockOf(String text, int pid, String endpoint) {
        int indexOf$default;
        int indexOf$default2;
        int indexOf$default3;
        String str = text;
        int indexOf$default4 = StringsKt.indexOf$default((CharSequence) str, "<profile id=\"" + pid + "\"", 0, false, 6, (Object) null);
        if (indexOf$default4 >= 0 && (indexOf$default = StringsKt.indexOf$default((CharSequence) str, "</profile>", indexOf$default4, false, 4, (Object) null)) >= 0 && (indexOf$default2 = StringsKt.indexOf$default((CharSequence) str, "<endpoint_type id=\"" + endpoint + "\">", indexOf$default4, false, 4, (Object) null)) >= 0 && indexOf$default2 <= indexOf$default && (indexOf$default3 = StringsKt.indexOf$default((CharSequence) str, "</endpoint_type>", indexOf$default2, false, 4, (Object) null)) >= 0 && indexOf$default3 <= indexOf$default) {
            return TuplesKt.to(Integer.valueOf(indexOf$default2), Integer.valueOf(indexOf$default3));
        }
        return null;
    }

    public final Object apply(Continuation<? super String> continuation) {
        return Root.INSTANCE.run("sh /data/adb/modules/audio_lab/apply.sh 2>&1", continuation);
    }

    public final Object backupParams(Continuation<? super String> continuation) {
        return Root.INSTANCE.run("cp -f /data/adb/audio-lab/params/dax-default.xml /data/adb/audio-lab/params/dax-default.xml.bak-$(date +%H%M%S) 2>&1", continuation);
    }

    public final String edit(String text, String tuning, TunerEdits edits) {
        Intrinsics.checkNotNullParameter(text, "text");
        Intrinsics.checkNotNullParameter(tuning, "tuning");
        Intrinsics.checkNotNullParameter(edits, "edits");
        Pair<Integer, Integer> blockOf = blockOf(text, tuning);
        if (blockOf == null) {
            return null;
        }
        int intValue = blockOf.component1().intValue();
        int intValue2 = blockOf.component2().intValue();
        String substring = text.substring(intValue, intValue2);
        Intrinsics.checkNotNullExpressionValue(substring, "substring(...)");
        for (Map.Entry<Integer, Pair<Integer, Integer>> entry : edits.getBands().entrySet()) {
            final int intValue3 = entry.getKey().intValue();
            final Pair<Integer, Integer> value = entry.getValue();
            substring = new Regex("<band_optimizer frequency=\"" + intValue3 + "\" gain_left=\"-?\\d+\" gain_right=\"-?\\d+\"/>").replace(substring, new Function1() { // from class: com.folkshell.shell.tuner.Dax$$ExternalSyntheticLambda0
                @Override // kotlin.jvm.functions.Function1
                public final Object invoke(Object obj) {
                    CharSequence edit$lambda$2;
                    edit$lambda$2 = Dax.edit$lambda$2(intValue3, value, (MatchResult) obj);
                    return edit$lambda$2;
                }
            });
        }
        for (Map.Entry<String, String> entry2 : edits.getFields().entrySet()) {
            String key = entry2.getKey();
            substring = new Regex("<" + key + " [^/]*?/>").replace(substring, "<" + key + " " + entry2.getValue() + "/>");
        }
        String substring2 = text.substring(0, intValue);
        Intrinsics.checkNotNullExpressionValue(substring2, "substring(...)");
        String substring3 = text.substring(intValue2);
        Intrinsics.checkNotNullExpressionValue(substring3, "substring(...)");
        return substring2 + substring + substring3;
    }

    public final String editProfile(String text, int pid, String endpoint, Map<String, String> edits) {
        Intrinsics.checkNotNullParameter(text, "text");
        Intrinsics.checkNotNullParameter(endpoint, "endpoint");
        Intrinsics.checkNotNullParameter(edits, "edits");
        Pair<Integer, Integer> profileBlockOf = profileBlockOf(text, pid, endpoint);
        if (profileBlockOf == null) {
            return null;
        }
        int intValue = profileBlockOf.component1().intValue();
        int intValue2 = profileBlockOf.component2().intValue();
        String substring = text.substring(intValue, intValue2);
        Intrinsics.checkNotNullExpressionValue(substring, "substring(...)");
        for (Map.Entry<String, String> entry : edits.entrySet()) {
            String key = entry.getKey();
            substring = new Regex("<" + key + " [^/]*?/>").replace(substring, "<" + key + " " + entry.getValue() + "/>");
        }
        String substring2 = text.substring(0, intValue);
        Intrinsics.checkNotNullExpressionValue(substring2, "substring(...)");
        String substring3 = text.substring(intValue2);
        Intrinsics.checkNotNullExpressionValue(substring3, "substring(...)");
        return substring2 + substring + substring3;
    }

    public final List<Pair<Integer, String>> getPROFILES() {
        return PROFILES;
    }

    public final List<String> getSPEAKER_TUNINGS() {
        return SPEAKER_TUNINGS;
    }

    public final List<FSpec> getSPECS() {
        return SPECS;
    }

    /* JADX WARN: Removed duplicated region for block: B:20:0x0032  */
    /* JADX WARN: Removed duplicated region for block: B:8:0x0024  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public final Object load(Continuation<? super String> continuation) {
        Dax$load$1 dax$load$1;
        int i;
        String str;
        if (continuation instanceof Dax$load$1) {
            dax$load$1 = (Dax$load$1) continuation;
            if ((dax$load$1.label & Integer.MIN_VALUE) != 0) {
                dax$load$1.label -= Integer.MIN_VALUE;
                Object obj = dax$load$1.result;
                Object coroutine_suspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                i = dax$load$1.label;
                if (i != 0) {
                    ResultKt.throwOnFailure(obj);
                    Root root = Root.INSTANCE;
                    dax$load$1.label = 1;
                    obj = root.run("cat /data/adb/audio-lab/params/dax-default.xml", dax$load$1);
                    if (obj == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                } else {
                    if (i != 1) {
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                    }
                    ResultKt.throwOnFailure(obj);
                }
                str = (String) obj;
                if (!StringsKt.startsWith$default(str, "ERR:", false, 2, (Object) null) || str.length() <= 0) {
                    return null;
                }
                return obj;
            }
        }
        dax$load$1 = new Dax$load$1(this, continuation);
        Object obj2 = dax$load$1.result;
        Object coroutine_suspended2 = IntrinsicsKt.getCOROUTINE_SUSPENDED();
        i = dax$load$1.label;
        if (i != 0) {
        }
        str = (String) obj2;
        if (StringsKt.startsWith$default(str, "ERR:", false, 2, (Object) null)) {
        }
        return null;
    }

    /* JADX WARN: Removed duplicated region for block: B:20:0x0032  */
    /* JADX WARN: Removed duplicated region for block: B:8:0x0024  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public final Object loadLive(Continuation<? super String> continuation) {
        Dax$loadLive$1 dax$loadLive$1;
        int i;
        String str;
        if (continuation instanceof Dax$loadLive$1) {
            dax$loadLive$1 = (Dax$loadLive$1) continuation;
            if ((dax$loadLive$1.label & Integer.MIN_VALUE) != 0) {
                dax$loadLive$1.label -= Integer.MIN_VALUE;
                Object obj = dax$loadLive$1.result;
                Object coroutine_suspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                i = dax$loadLive$1.label;
                if (i != 0) {
                    ResultKt.throwOnFailure(obj);
                    Root root = Root.INSTANCE;
                    dax$loadLive$1.label = 1;
                    obj = root.run("cat /vendor/etc/dolby/dax-default.xml", dax$loadLive$1);
                    if (obj == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                } else {
                    if (i != 1) {
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                    }
                    ResultKt.throwOnFailure(obj);
                }
                str = (String) obj;
                if (!StringsKt.startsWith$default(str, "ERR:", false, 2, (Object) null) || str.length() <= 0) {
                    return null;
                }
                return obj;
            }
        }
        dax$loadLive$1 = new Dax$loadLive$1(this, continuation);
        Object obj2 = dax$loadLive$1.result;
        Object coroutine_suspended2 = IntrinsicsKt.getCOROUTINE_SUSPENDED();
        i = dax$loadLive$1.label;
        if (i != 0) {
        }
        str = (String) obj2;
        if (StringsKt.startsWith$default(str, "ERR:", false, 2, (Object) null)) {
        }
        return null;
    }

    public final Object mountedHash(Continuation<? super String> continuation) {
        return Root.INSTANCE.run("sha256sum /vendor/etc/dolby/dax-default.xml | cut -c1-16", continuation);
    }

    public final Object paramsHash(Continuation<? super String> continuation) {
        return Root.INSTANCE.run("sha256sum /data/adb/audio-lab/params/dax-default.xml | cut -c1-16", continuation);
    }

    public final TuningSnapshot parse(String text, String tuning) {
        Intrinsics.checkNotNullParameter(text, "text");
        Intrinsics.checkNotNullParameter(tuning, "tuning");
        Pair<Integer, Integer> blockOf = blockOf(text, tuning);
        if (blockOf == null) {
            return null;
        }
        String substring = text.substring(blockOf.component1().intValue(), blockOf.component2().intValue());
        Intrinsics.checkNotNullExpressionValue(substring, "substring(...)");
        String str = substring;
        List list = SequencesKt.toList(SequencesKt.map(Regex.findAll$default(new Regex("<band_optimizer frequency=\"(\\d+)\" gain_left=\"(-?\\d+)\" gain_right=\"(-?\\d+)\"/>"), str, 0, 2, null), new Function1() { // from class: com.folkshell.shell.tuner.Dax$$ExternalSyntheticLambda1
            @Override // kotlin.jvm.functions.Function1
            public final Object invoke(Object obj) {
                BandState parse$lambda$1;
                parse$lambda$1 = Dax.parse$lambda$1((MatchResult) obj);
                return parse$lambda$1;
            }
        }));
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        for (FSpec fSpec : SPECS) {
            MatchResult find$default = Regex.find$default(new Regex("<" + fSpec.getTag() + " ([^/]*?)/>"), str, 0, 2, null);
            if (find$default != null) {
                linkedHashMap.put(fSpec.getTag(), StringsKt.trim((CharSequence) find$default.getGroupValues().get(1)).toString());
            }
        }
        return new TuningSnapshot(tuning, list, linkedHashMap);
    }

    public final Map<String, String> parseProfile(String text, int pid, String endpoint) {
        Intrinsics.checkNotNullParameter(text, "text");
        Intrinsics.checkNotNullParameter(endpoint, "endpoint");
        Pair<Integer, Integer> profileBlockOf = profileBlockOf(text, pid, endpoint);
        if (profileBlockOf == null) {
            return MapsKt.emptyMap();
        }
        String substring = text.substring(profileBlockOf.component1().intValue(), profileBlockOf.component2().intValue());
        Intrinsics.checkNotNullExpressionValue(substring, "substring(...)");
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        for (FSpec fSpec : SPECS) {
            MatchResult find$default = Regex.find$default(new Regex("<" + fSpec.getTag() + " ([^/]*?)/>"), substring, 0, 2, null);
            if (find$default != null) {
                linkedHashMap.put(fSpec.getTag(), StringsKt.trim((CharSequence) find$default.getGroupValues().get(1)).toString());
            }
        }
        return linkedHashMap;
    }

    public final Object restore(Continuation<? super String> continuation) {
        return Root.INSTANCE.run("sh /data/adb/modules/audio_lab/restore.sh 2>&1", continuation);
    }

    public final Object save(String str, Continuation<? super Boolean> continuation) {
        return Root.INSTANCE.writeRoot(PARAMS_PATH, str, continuation);
    }
}
