package com.folkshell.shell.tuner;

import androidx.compose.foundation.ScrollKt;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.PaddingKt;
import androidx.compose.foundation.layout.SizeKt;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.foundation.layout.WindowInsets;
import androidx.compose.foundation.layout.WindowInsetsKt;
import androidx.compose.foundation.layout.WindowInsets_androidKt;
import androidx.compose.material3.MaterialTheme;
import androidx.compose.material3.MenuKt;
import androidx.compose.material3.TextKt;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.ComposablesKt;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.CompositionScopedCoroutineScopeCanceller;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.SnapshotStateKt__SnapshotStateKt;
import androidx.compose.runtime.Updater;
import androidx.compose.runtime.internal.ComposableLambda;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.runtime.snapshots.SnapshotStateMap;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.ComposedModifierKt;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.node.ComposeUiNode;
import androidx.compose.ui.text.TextLayoutResult;
import androidx.compose.ui.text.font.FontFamily;
import androidx.compose.ui.text.font.FontStyle;
import androidx.compose.ui.text.font.FontWeight;
import androidx.compose.ui.text.style.TextAlign;
import androidx.compose.ui.text.style.TextDecoration;
import androidx.compose.ui.unit.Dp;
import androidx.core.location.LocationRequestCompat;
import androidx.core.os.EnvironmentCompat;
import com.folkshell.shell.ui.components.PageScaffoldKt;
import com.folkshell.shell.ui.components.WidgetsKt;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import kotlin.Metadata;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.Triple;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.EmptyCoroutineContext;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlinx.coroutines.CoroutineScope;

/* compiled from: TunerScreen.kt */
@Metadata(d1 = {"\u0000@\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010\b\n\u0002\b\u0007\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010$\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\t\n\u0002\u0010\u000b\n\u0002\b\u0002\u001a\u001e\u0010\n\u001a\u00020\u00032\u0006\u0010\u000b\u001a\u00020\u00032\f\u0010\f\u001a\b\u0012\u0004\u0012\u00020\u00060\u0001H\u0002\u001a\b\u0010\r\u001a\u00020\u000eH\u0002\u001a\u0014\u0010\u000f\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u00030\u0010H\u0002\u001a\u0010\u0010\u0011\u001a\u00020\u00032\u0006\u0010\u0012\u001a\u00020\u0006H\u0002\u001a \u0010\u0013\u001a\b\u0012\u0004\u0012\u00020\u00060\u00012\u0006\u0010\u0014\u001a\u00020\u00152\b\u0010\u0012\u001a\u0004\u0018\u00010\u0003H\u0002\u001a\r\u0010\u0016\u001a\u00020\u0017H\u0007¢\u0006\u0002\u0010\u0018\" \u0010\u0000\u001a\u0014\u0012\u0010\u0012\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u00030\u00020\u0001X\u0082\u0004¢\u0006\u0002\n\u0000\"&\u0010\u0004\u001a\u001a\u0012\u0016\u0012\u0014\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u0006\u0012\u0004\u0012\u00020\u00030\u00050\u0001X\u0082\u0004¢\u0006\u0002\n\u0000\",\u0010\u0007\u001a \u0012\u001c\u0012\u001a\u0012\u0004\u0012\u00020\u0003\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00030\u0001\u0012\u0004\u0012\u00020\u00030\u00050\u0001X\u0082\u0004¢\u0006\u0002\n\u0000\"\u0014\u0010\b\u001a\b\u0012\u0004\u0012\u00020\u00030\u0001X\u0082\u0004¢\u0006\u0002\n\u0000\"\u0014\u0010\t\u001a\b\u0012\u0004\u0012\u00020\u00060\u0001X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0019²\u0006\f\u0010\u001a\u001a\u0004\u0018\u00010\u0003X\u008a\u008e\u0002²\u0006\n\u0010\u001b\u001a\u00020\u0003X\u008a\u008e\u0002²\u0006\n\u0010\u001c\u001a\u00020\u0006X\u008a\u008e\u0002²\u0006\n\u0010\u001d\u001a\u00020\u0003X\u008a\u008e\u0002²\u0006\n\u0010\u001e\u001a\u00020\u0003X\u008a\u008e\u0002²\u0006\n\u0010\u001f\u001a\u00020\u0003X\u008a\u008e\u0002²\u0006\n\u0010 \u001a\u00020!X\u008a\u008e\u0002²\u0006\n\u0010\"\u001a\u00020!X\u008a\u008e\u0002²\u0006\n\u0010#\u001a\u00020!X\u008a\u008e\u0002"}, d2 = {"TUNINGS", "", "Lkotlin/Pair;", "", "CORE_SLIDERS", "Lkotlin/Triple;", "", "GROUPS", "PROFILE_TAGS", "BAND_FREQS", "attrsOf", "tag", "values", "presetTuningEdits", "Lcom/folkshell/shell/tuner/TunerEdits;", "presetProfileEdits", "", "fmtDb", "raw", "parseAttrs", "spec", "Lcom/folkshell/shell/tuner/FSpec;", "TunerScreen", "", "(Landroidx/compose/runtime/Composer;I)V", "app_release", "xmlText", "selected", "profilePid", "statusLine", "mountedHash", "paramsHash", "busy", "", "syncAll", "showAdvanced"}, k = 2, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes2.dex */
public final class TunerScreenKt {
    private static final List<Pair<String, String>> TUNINGS = CollectionsKt.listOf((Object[]) new Pair[]{TuplesKt.to("speaker_volume_low", "低音量档"), TuplesKt.to("speaker_volume_high", "高音量档"), TuplesKt.to("speaker_landscape", "横屏档"), TuplesKt.to("speaker_portrait", "竖屏档"), TuplesKt.to("headphone", "耳机"), TuplesKt.to(EnvironmentCompat.MEDIA_UNKNOWN, "未知输出")});
    private static final List<Triple<String, Integer, String>> CORE_SLIDERS = CollectionsKt.listOf((Object[]) new Triple[]{new Triple("virtual-bass-harmgains", 1, "谐波 2 次增益（低频听感主力）"), new Triple("virtual-bass-harmgains", 2, "谐波 3 次增益（让低频“有形”）"), new Triple("virtual-bass-overall-gain", 0, "虚拟低频总增益"), new Triple("virtual-bass-mix-freqs", 0, "低频点位 · 混入下限 Hz"), new Triple("virtual-bass-mix-freqs", 1, "低频点位 · 混入上限 Hz"), new Triple("volume-modeler-calibration", 0, "小音量响度补偿（低音量被削调它）")});
    private static final List<Triple<String, List<String>, String>> GROUPS = CollectionsKt.listOf((Object[]) new Triple[]{new Triple("虚拟低频合成 virtual-bass（完整参数）", CollectionsKt.listOf((Object[]) new String[]{"virtual-bass-src-freqs", "virtual-bass-mix-freqs", "virtual-bass-mix-frequency", "virtual-bass-harmgains", "virtual-bass-subgains", "virtual-bass-hybgains", "virtual-bass-blend-linear-gain", "virtual-bass-overall-gain", "virtual-bass-rolloff-gain", "virtual-bass-slope-gain", "virtual-bass-mode", "virtual-bass-compressor-tuning"}), "点位：提取范围=抓多低的基频；混入范围=谐波混回哪个频段"), new Triple("低音增强器 bass-enhancer", CollectionsKt.listOf((Object[]) new String[]{"bass-enhancer-boost", "bass-enhancer-cutoff-frequency", "bass-enhancer-width", "bass-extraction-cutoff-frequency", "bass-extraction-enable"}), "经典低音增强通路，与虚拟低音独立"), new Triple("扬声器保护 regulator", CollectionsKt.listOf((Object[]) new String[]{"regulator-enable", "regulator-speaker-dist-enable", "regulator-stress-amount", "regulator-overdrive", "regulator-distortion-slope", "regulator-timbre-preservation"}), "放宽保护=低频真出来；大音量有破音/损坏风险"), new Triple("音量与响度（tuning 层）", CollectionsKt.listOf("volume-modeler-calibration"), "")});
    private static final List<String> PROFILE_TAGS = CollectionsKt.listOf((Object[]) new String[]{"virtual-bass-process-enable", "bass-enhancer-enable", "volume-leveler-enable", "volume-leveler-amount", "volmax-boost", "ieq-enable", "ieq-amount", "calibration-boost", "virtualizer-enable", "hearing-protection-enable"});
    private static final List<Integer> BAND_FREQS = CollectionsKt.listOf((Object[]) new Integer[]{47, 141, 234, 328, 469, 656, 844, 1031, 1313, 1688, 2250, 3000, 3750, 4688, 5813, 7125, 9000, 11250, 13875, 19688});

    /* compiled from: TunerScreen.kt */
    @Metadata(k = 3, mv = {2, 0, 0}, xi = 48)
    public /* synthetic */ class WhenMappings {
        public static final /* synthetic */ int[] $EnumSwitchMapping$0;

        static {
            int[] iArr = new int[FKind.values().length];
            try {
                iArr[FKind.ATTRS.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            $EnumSwitchMapping$0 = iArr;
        }
    }

    /* JADX WARN: Removed duplicated region for block: B:114:0x0712  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public static final void TunerScreen(Composer composer, final int i) {
        MutableState mutableState;
        Unit unit;
        SnapshotStateMap snapshotStateMap;
        SnapshotStateMap snapshotStateMap2;
        MutableState mutableState2;
        int i2;
        Map emptyMap;
        Composer composer2;
        MutableState mutableState3;
        MutableState mutableState4;
        boolean z;
        SnapshotStateMap snapshotStateMap3;
        SnapshotStateMap snapshotStateMap4;
        int i3;
        Composer startRestartGroup = composer.startRestartGroup(-1722238327);
        if (i != 0 || !startRestartGroup.getSkipping()) {
            if (ComposerKt.isTraceInProgress()) {
                ComposerKt.traceEventStart(-1722238327, i, -1, "com.folkshell.shell.tuner.TunerScreen (TunerScreen.kt:143)");
            }
            ComposerKt.sourceInformationMarkerStart(startRestartGroup, 773894976, "CC(rememberCoroutineScope)482@20332L144:Effects.kt#9igjgp");
            ComposerKt.sourceInformationMarkerStart(startRestartGroup, -954367824, "CC(remember):Effects.kt#9igjgp");
            Object rememberedValue = startRestartGroup.rememberedValue();
            if (rememberedValue == Composer.INSTANCE.getEmpty()) {
                CompositionScopedCoroutineScopeCanceller compositionScopedCoroutineScopeCanceller = new CompositionScopedCoroutineScopeCanceller(EffectsKt.createCompositionCoroutineScope(EmptyCoroutineContext.INSTANCE, startRestartGroup));
                startRestartGroup.updateRememberedValue(compositionScopedCoroutineScopeCanceller);
                rememberedValue = compositionScopedCoroutineScopeCanceller;
            }
            ComposerKt.sourceInformationMarkerEnd(startRestartGroup);
            CoroutineScope coroutineScope = ((CompositionScopedCoroutineScopeCanceller) rememberedValue).getCoroutineScope();
            ComposerKt.sourceInformationMarkerEnd(startRestartGroup);
            startRestartGroup.startReplaceGroup(-702432789);
            Object rememberedValue2 = startRestartGroup.rememberedValue();
            if (rememberedValue2 == Composer.INSTANCE.getEmpty()) {
                rememberedValue2 = SnapshotStateKt__SnapshotStateKt.mutableStateOf$default(null, null, 2, null);
                startRestartGroup.updateRememberedValue(rememberedValue2);
            }
            MutableState mutableState5 = (MutableState) rememberedValue2;
            startRestartGroup.endReplaceGroup();
            startRestartGroup.startReplaceGroup(-702430766);
            Object rememberedValue3 = startRestartGroup.rememberedValue();
            if (rememberedValue3 == Composer.INSTANCE.getEmpty()) {
                rememberedValue3 = SnapshotStateKt__SnapshotStateKt.mutableStateOf$default("speaker_volume_low", null, 2, null);
                startRestartGroup.updateRememberedValue(rememberedValue3);
            }
            MutableState mutableState6 = (MutableState) rememberedValue3;
            startRestartGroup.endReplaceGroup();
            startRestartGroup.startReplaceGroup(-702428481);
            Object rememberedValue4 = startRestartGroup.rememberedValue();
            if (rememberedValue4 == Composer.INSTANCE.getEmpty()) {
                rememberedValue4 = SnapshotStateKt__SnapshotStateKt.mutableStateOf$default(0, null, 2, null);
                startRestartGroup.updateRememberedValue(rememberedValue4);
            }
            MutableState mutableState7 = (MutableState) rememberedValue4;
            startRestartGroup.endReplaceGroup();
            startRestartGroup.startReplaceGroup(-702426775);
            Object rememberedValue5 = startRestartGroup.rememberedValue();
            if (rememberedValue5 == Composer.INSTANCE.getEmpty()) {
                rememberedValue5 = SnapshotStateKt__SnapshotStateKt.mutableStateOf$default("正在读取参数文件…", null, 2, null);
                startRestartGroup.updateRememberedValue(rememberedValue5);
            }
            MutableState mutableState8 = (MutableState) rememberedValue5;
            startRestartGroup.endReplaceGroup();
            startRestartGroup.startReplaceGroup(-702424735);
            Object rememberedValue6 = startRestartGroup.rememberedValue();
            if (rememberedValue6 == Composer.INSTANCE.getEmpty()) {
                rememberedValue6 = SnapshotStateKt__SnapshotStateKt.mutableStateOf$default("-", null, 2, null);
                startRestartGroup.updateRememberedValue(rememberedValue6);
            }
            MutableState mutableState9 = (MutableState) rememberedValue6;
            startRestartGroup.endReplaceGroup();
            startRestartGroup.startReplaceGroup(-702422975);
            Object rememberedValue7 = startRestartGroup.rememberedValue();
            if (rememberedValue7 == Composer.INSTANCE.getEmpty()) {
                rememberedValue7 = SnapshotStateKt__SnapshotStateKt.mutableStateOf$default("-", null, 2, null);
                startRestartGroup.updateRememberedValue(rememberedValue7);
            }
            MutableState mutableState10 = (MutableState) rememberedValue7;
            startRestartGroup.endReplaceGroup();
            startRestartGroup.startReplaceGroup(-702421405);
            Object rememberedValue8 = startRestartGroup.rememberedValue();
            if (rememberedValue8 == Composer.INSTANCE.getEmpty()) {
                rememberedValue8 = SnapshotStateKt__SnapshotStateKt.mutableStateOf$default(false, null, 2, null);
                startRestartGroup.updateRememberedValue(rememberedValue8);
            }
            MutableState mutableState11 = (MutableState) rememberedValue8;
            startRestartGroup.endReplaceGroup();
            startRestartGroup.startReplaceGroup(-702419678);
            Object rememberedValue9 = startRestartGroup.rememberedValue();
            if (rememberedValue9 == Composer.INSTANCE.getEmpty()) {
                rememberedValue9 = SnapshotStateKt__SnapshotStateKt.mutableStateOf$default(true, null, 2, null);
                startRestartGroup.updateRememberedValue(rememberedValue9);
            }
            MutableState mutableState12 = (MutableState) rememberedValue9;
            startRestartGroup.endReplaceGroup();
            startRestartGroup.startReplaceGroup(-702417821);
            Object rememberedValue10 = startRestartGroup.rememberedValue();
            if (rememberedValue10 == Composer.INSTANCE.getEmpty()) {
                rememberedValue10 = SnapshotStateKt__SnapshotStateKt.mutableStateOf$default(false, null, 2, null);
                startRestartGroup.updateRememberedValue(rememberedValue10);
            }
            MutableState mutableState13 = (MutableState) rememberedValue10;
            startRestartGroup.endReplaceGroup();
            startRestartGroup.startReplaceGroup(-702416139);
            Object rememberedValue11 = startRestartGroup.rememberedValue();
            if (rememberedValue11 == Composer.INSTANCE.getEmpty()) {
                rememberedValue11 = SnapshotStateKt.mutableStateMapOf();
                startRestartGroup.updateRememberedValue(rememberedValue11);
            }
            SnapshotStateMap snapshotStateMap5 = (SnapshotStateMap) rememberedValue11;
            startRestartGroup.endReplaceGroup();
            startRestartGroup.startReplaceGroup(-702413883);
            Object rememberedValue12 = startRestartGroup.rememberedValue();
            if (rememberedValue12 == Composer.INSTANCE.getEmpty()) {
                rememberedValue12 = SnapshotStateKt.mutableStateMapOf();
                startRestartGroup.updateRememberedValue(rememberedValue12);
            }
            SnapshotStateMap snapshotStateMap6 = (SnapshotStateMap) rememberedValue12;
            startRestartGroup.endReplaceGroup();
            Unit unit2 = Unit.INSTANCE;
            startRestartGroup.startReplaceGroup(-702392658);
            TunerScreenKt$TunerScreen$1$1 rememberedValue13 = startRestartGroup.rememberedValue();
            if (rememberedValue13 == Composer.INSTANCE.getEmpty()) {
                unit = unit2;
                snapshotStateMap = snapshotStateMap6;
                snapshotStateMap2 = snapshotStateMap5;
                mutableState2 = mutableState13;
                mutableState = mutableState11;
                i2 = 1;
                rememberedValue13 = new TunerScreenKt$TunerScreen$1$1(mutableState5, mutableState9, mutableState10, mutableState8, null);
                startRestartGroup.updateRememberedValue(rememberedValue13);
            } else {
                mutableState = mutableState11;
                unit = unit2;
                snapshotStateMap = snapshotStateMap6;
                snapshotStateMap2 = snapshotStateMap5;
                mutableState2 = mutableState13;
                i2 = 1;
            }
            startRestartGroup.endReplaceGroup();
            EffectsKt.LaunchedEffect(unit, (Function2<? super CoroutineScope, ? super Continuation<? super Unit>, ? extends Object>) rememberedValue13, startRestartGroup, 6);
            String TunerScreen$lambda$8 = TunerScreen$lambda$8(mutableState5);
            TuningSnapshot parse = TunerScreen$lambda$8 != null ? Dax.INSTANCE.parse(TunerScreen$lambda$8, TunerScreen$lambda$11(mutableState6)) : null;
            if (TunerScreen$lambda$8 == null || (emptyMap = Dax.parseProfile$default(Dax.INSTANCE, TunerScreen$lambda$8, TunerScreen$lambda$14(mutableState7), null, 4, null)) == null) {
                emptyMap = MapsKt.emptyMap();
            }
            Map map = emptyMap;
            float f = 12;
            Modifier m685paddingqDBjuR0$default = PaddingKt.m685paddingqDBjuR0$default(PaddingKt.m683paddingVpY3zN4$default(PaddingKt.m685paddingqDBjuR0$default(ScrollKt.verticalScroll$default(SizeKt.fillMaxSize$default(Modifier.INSTANCE, 0.0f, i2, null), ScrollKt.rememberScrollState(0, startRestartGroup, 0, i2), false, null, false, 14, null), 0.0f, WindowInsetsKt.asPaddingValues(WindowInsets_androidKt.getStatusBars(WindowInsets.INSTANCE, startRestartGroup, 6), startRestartGroup, 0).getTop(), 0.0f, 0.0f, 13, null), Dp.m6300constructorimpl(f), 0.0f, 2, null), 0.0f, 0.0f, 0.0f, Dp.m6300constructorimpl(32), 7, null);
            ComposerKt.sourceInformationMarkerStart(startRestartGroup, -483455358, "CC(Column)P(2,3,1)86@4330L61,87@4396L133:Column.kt#2w3rfo");
            MeasurePolicy columnMeasurePolicy = ColumnKt.columnMeasurePolicy(Arrangement.INSTANCE.getTop(), Alignment.INSTANCE.getStart(), startRestartGroup, 0);
            ComposerKt.sourceInformationMarkerStart(startRestartGroup, -1323940314, "CC(Layout)P(!1,2)79@3208L23,82@3359L411:Layout.kt#80mrfh");
            int currentCompositeKeyHash = ComposablesKt.getCurrentCompositeKeyHash(startRestartGroup, 0);
            CompositionLocalMap currentCompositionLocalMap = startRestartGroup.getCurrentCompositionLocalMap();
            Modifier materializeModifier = ComposedModifierKt.materializeModifier(startRestartGroup, m685paddingqDBjuR0$default);
            Function0<ComposeUiNode> constructor = ComposeUiNode.INSTANCE.getConstructor();
            ComposerKt.sourceInformationMarkerStart(startRestartGroup, -692256719, "CC(ReusableComposeNode)P(1,2)376@14062L9:Composables.kt#9igjgp");
            if (!(startRestartGroup.getApplier() instanceof Applier)) {
                ComposablesKt.invalidApplier();
            }
            startRestartGroup.startReusableNode();
            if (startRestartGroup.getInserting()) {
                startRestartGroup.createNode(constructor);
            } else {
                startRestartGroup.useNode();
            }
            Composer m3333constructorimpl = Updater.m3333constructorimpl(startRestartGroup);
            Updater.m3340setimpl(m3333constructorimpl, columnMeasurePolicy, ComposeUiNode.INSTANCE.getSetMeasurePolicy());
            Updater.m3340setimpl(m3333constructorimpl, currentCompositionLocalMap, ComposeUiNode.INSTANCE.getSetResolvedCompositionLocals());
            Function2<ComposeUiNode, Integer, Unit> setCompositeKeyHash = ComposeUiNode.INSTANCE.getSetCompositeKeyHash();
            if (m3333constructorimpl.getInserting() || !Intrinsics.areEqual(m3333constructorimpl.rememberedValue(), Integer.valueOf(currentCompositeKeyHash))) {
                m3333constructorimpl.updateRememberedValue(Integer.valueOf(currentCompositeKeyHash));
                m3333constructorimpl.apply(Integer.valueOf(currentCompositeKeyHash), setCompositeKeyHash);
            }
            Updater.m3340setimpl(m3333constructorimpl, materializeModifier, ComposeUiNode.INSTANCE.getSetModifier());
            ComposerKt.sourceInformationMarkerStart(startRestartGroup, -384784025, "C88@4444L9:Column.kt#2w3rfo");
            ColumnScopeInstance columnScopeInstance = ColumnScopeInstance.INSTANCE;
            SpacerKt.Spacer(SizeKt.m712height3ABfNKs(Modifier.INSTANCE, Dp.m6300constructorimpl(f)), startRestartGroup, 6);
            MutableState mutableState14 = mutableState;
            TextKt.m2373Text4IGK_g("AudioLab 调音台", (Modifier) null, 0L, 0L, (FontStyle) null, FontWeight.INSTANCE.getBold(), (FontFamily) null, 0L, (TextDecoration) null, (TextAlign) null, 0L, 0, false, 0, 0, (Function1<? super TextLayoutResult, Unit>) null, MaterialTheme.INSTANCE.getTypography(startRestartGroup, MaterialTheme.$stable).getHeadlineSmall(), startRestartGroup, 196614, 0, 65502);
            SpacerKt.Spacer(SizeKt.m712height3ABfNKs(Modifier.INSTANCE, Dp.m6300constructorimpl(2)), startRestartGroup, 6);
            TextKt.m2373Text4IGK_g("保存并生效约 1 秒静音 · 调音段按音量自动切换（低音量→低音量档）", (Modifier) null, MaterialTheme.INSTANCE.getColorScheme(startRestartGroup, MaterialTheme.$stable).getOnSurfaceVariant(), 0L, (FontStyle) null, (FontWeight) null, (FontFamily) null, 0L, (TextDecoration) null, (TextAlign) null, 0L, 0, false, 0, 0, (Function1<? super TextLayoutResult, Unit>) null, MaterialTheme.INSTANCE.getTypography(startRestartGroup, MaterialTheme.$stable).getBodySmall(), startRestartGroup, 6, 0, 65530);
            composer2 = startRestartGroup;
            SpacerKt.Spacer(SizeKt.m712height3ABfNKs(Modifier.INSTANCE, Dp.m6300constructorimpl(f)), composer2, 6);
            WidgetsKt.FolkCard(null, null, ComposableLambdaKt.rememberComposableLambda(1389417430, true, new TunerScreenKt$TunerScreen$2$1(coroutineScope, mutableState8, mutableState9, mutableState10, mutableState14, mutableState5), composer2, 54), composer2, 384, 3);
            SpacerKt.Spacer(SizeKt.m712height3ABfNKs(Modifier.INSTANCE, Dp.m6300constructorimpl(f)), composer2, 6);
            PageScaffoldKt.GroupSectionHeader("一键预设", composer2, 6);
            WidgetsKt.FolkCard(null, null, ComposableLambdaKt.rememberComposableLambda(136068365, true, new TunerScreenKt$TunerScreen$2$2(TunerScreen$lambda$8, mutableState14, snapshotStateMap2, snapshotStateMap, mutableState8), composer2, 54), composer2, 384, 3);
            SpacerKt.Spacer(SizeKt.m712height3ABfNKs(Modifier.INSTANCE, Dp.m6300constructorimpl(f)), composer2, 6);
            Iterator<T> it = TUNINGS.iterator();
            while (it.hasNext()) {
                Pair pair = (Pair) it.next();
                if (Intrinsics.areEqual(pair.getFirst(), TunerScreen$lambda$11(mutableState6))) {
                    PageScaffoldKt.GroupSectionHeader("核心参数（" + pair.getSecond() + "）", composer2, 0);
                    ComposableLambda rememberComposableLambda = ComposableLambdaKt.rememberComposableLambda(1930253710, true, new TunerScreenKt$TunerScreen$2$4(parse, TunerScreen$lambda$8, mutableState6, snapshotStateMap2, mutableState14, map, snapshotStateMap), composer2, 54);
                    String str = "Collection contains no element matching the predicate.";
                    WidgetsKt.FolkCard(null, null, rememberComposableLambda, composer2, 384, 3);
                    SpacerKt.Spacer(SizeKt.m712height3ABfNKs(Modifier.INSTANCE, Dp.m6300constructorimpl(f)), composer2, 6);
                    PageScaffoldKt.GroupSectionHeader("调音段", composer2, 6);
                    MutableState mutableState15 = mutableState14;
                    MutableState mutableState16 = mutableState6;
                    MutableState mutableState17 = mutableState12;
                    WidgetsKt.FolkCard(null, null, ComposableLambdaKt.rememberComposableLambda(-570528241, true, new TunerScreenKt$TunerScreen$2$5(mutableState15, mutableState16, mutableState17), composer2, 54), composer2, 384, 3);
                    SpacerKt.Spacer(SizeKt.m712height3ABfNKs(Modifier.INSTANCE, Dp.m6300constructorimpl(f)), composer2, 6);
                    PageScaffoldKt.GroupSectionHeader("高级参数", composer2, 6);
                    MutableState mutableState18 = mutableState2;
                    WidgetsKt.FolkCard(null, null, ComposableLambdaKt.rememberComposableLambda(1223657104, true, new TunerScreenKt$TunerScreen$2$6(mutableState18, mutableState15), composer2, 54), composer2, 384, 3);
                    composer2.startReplaceGroup(83159312);
                    if (TunerScreen$lambda$32(mutableState18) && TunerScreen$lambda$8 != null) {
                        SpacerKt.Spacer(SizeKt.m712height3ABfNKs(Modifier.INSTANCE, Dp.m6300constructorimpl(f)), composer2, 6);
                        if (parse != null) {
                            SnapshotStateMap snapshotStateMap7 = snapshotStateMap2;
                            TunerEdits TunerScreen$edOf = TunerScreen$edOf(snapshotStateMap7, TunerScreen$lambda$11(mutableState16));
                            composer2.startReplaceGroup(83160404);
                            for (Triple<String, List<String>, String> triple : GROUPS) {
                                composer2.startReplaceGroup(-1716950564);
                                String component1 = triple.component1();
                                List<String> component2 = triple.component2();
                                String component3 = triple.component3();
                                ArrayList arrayList = new ArrayList();
                                for (Object obj : component2) {
                                    String str2 = (String) obj;
                                    if (parse.getFields().containsKey(str2) || TunerScreen$edOf.getFields().containsKey(str2)) {
                                        arrayList.add(obj);
                                    }
                                }
                                ArrayList arrayList2 = arrayList;
                                if (arrayList2.isEmpty()) {
                                    composer2.endReplaceGroup();
                                } else {
                                    PageScaffoldKt.GroupSectionHeader(component1, composer2, 0);
                                    MutableState mutableState19 = mutableState15;
                                    mutableState15 = mutableState19;
                                    WidgetsKt.FolkCard(null, null, ComposableLambdaKt.rememberComposableLambda(-200406989, true, new TunerScreenKt$TunerScreen$2$7(component3, arrayList2, parse, mutableState16, snapshotStateMap7, mutableState19), composer2, 54), composer2, 384, 3);
                                    SpacerKt.Spacer(SizeKt.m712height3ABfNKs(Modifier.INSTANCE, Dp.m6300constructorimpl(f)), composer2, 6);
                                    composer2.endReplaceGroup();
                                    snapshotStateMap7 = snapshotStateMap7;
                                    mutableState17 = mutableState17;
                                    mutableState16 = mutableState16;
                                    str = str;
                                }
                            }
                            mutableState3 = mutableState17;
                            mutableState4 = mutableState16;
                            String str3 = str;
                            snapshotStateMap4 = snapshotStateMap7;
                            composer2.endReplaceGroup();
                            Iterator<T> it2 = Dax.INSTANCE.getPROFILES().iterator();
                            while (it2.hasNext()) {
                                Pair pair2 = (Pair) it2.next();
                                if (((Number) pair2.getFirst()).intValue() == TunerScreen$lambda$14(mutableState7)) {
                                    PageScaffoldKt.GroupSectionHeader("Profile 层（当前：" + pair2.getSecond() + "）", composer2, 0);
                                    snapshotStateMap3 = snapshotStateMap;
                                    z = true;
                                    WidgetsKt.FolkCard(null, null, ComposableLambdaKt.rememberComposableLambda(920353996, true, new TunerScreenKt$TunerScreen$2$9(map, mutableState15, mutableState7, snapshotStateMap3), composer2, 54), composer2, 384, 3);
                                    i3 = 6;
                                    SpacerKt.Spacer(SizeKt.m712height3ABfNKs(Modifier.INSTANCE, Dp.m6300constructorimpl(f)), composer2, 6);
                                    composer2.endReplaceGroup();
                                    PageScaffoldKt.GroupSectionHeader("操作", composer2, i3);
                                    WidgetsKt.FolkCard(null, null, ComposableLambdaKt.rememberComposableLambda(-1277124847, z, new TunerScreenKt$TunerScreen$2$10(TunerScreen$lambda$8, coroutineScope, mutableState15, snapshotStateMap4, snapshotStateMap3, mutableState3, mutableState4, mutableState8, mutableState5, mutableState9, mutableState10), composer2, 54), composer2, 384, 3);
                                    ComposerKt.sourceInformationMarkerEnd(composer2);
                                    composer2.endNode();
                                    ComposerKt.sourceInformationMarkerEnd(composer2);
                                    ComposerKt.sourceInformationMarkerEnd(composer2);
                                    ComposerKt.sourceInformationMarkerEnd(composer2);
                                    if (ComposerKt.isTraceInProgress()) {
                                        ComposerKt.traceEventEnd();
                                    }
                                }
                            }
                            throw new NoSuchElementException(str3);
                        }
                    }
                    mutableState3 = mutableState17;
                    mutableState4 = mutableState16;
                    z = true;
                    snapshotStateMap3 = snapshotStateMap;
                    snapshotStateMap4 = snapshotStateMap2;
                    i3 = 6;
                    composer2.endReplaceGroup();
                    PageScaffoldKt.GroupSectionHeader("操作", composer2, i3);
                    WidgetsKt.FolkCard(null, null, ComposableLambdaKt.rememberComposableLambda(-1277124847, z, new TunerScreenKt$TunerScreen$2$10(TunerScreen$lambda$8, coroutineScope, mutableState15, snapshotStateMap4, snapshotStateMap3, mutableState3, mutableState4, mutableState8, mutableState5, mutableState9, mutableState10), composer2, 54), composer2, 384, 3);
                    ComposerKt.sourceInformationMarkerEnd(composer2);
                    composer2.endNode();
                    ComposerKt.sourceInformationMarkerEnd(composer2);
                    ComposerKt.sourceInformationMarkerEnd(composer2);
                    ComposerKt.sourceInformationMarkerEnd(composer2);
                    if (ComposerKt.isTraceInProgress()) {
                    }
                }
            }
            throw new NoSuchElementException("Collection contains no element matching the predicate.");
        }
        startRestartGroup.skipToGroupEnd();
        composer2 = startRestartGroup;
        ScopeUpdateScope endRestartGroup = composer2.endRestartGroup();
        if (endRestartGroup != null) {
            endRestartGroup.updateScope(new Function2() { // from class: com.folkshell.shell.tuner.TunerScreenKt$$ExternalSyntheticLambda0
                @Override // kotlin.jvm.functions.Function2
                public final Object invoke(Object obj2, Object obj3) {
                    Unit TunerScreen$lambda$50;
                    TunerScreen$lambda$50 = TunerScreenKt.TunerScreen$lambda$50(i, (Composer) obj2, ((Integer) obj3).intValue());
                    return TunerScreen$lambda$50;
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final List<Integer> TunerScreen$curVals(TuningSnapshot tuningSnapshot, MutableState<String> mutableState, SnapshotStateMap<String, TunerEdits> snapshotStateMap, String str) {
        String str2;
        Object obj;
        Map<String, String> fields;
        Iterator<T> it = Dax.INSTANCE.getSPECS().iterator();
        while (true) {
            str2 = null;
            if (!it.hasNext()) {
                obj = null;
                break;
            }
            obj = it.next();
            if (Intrinsics.areEqual(((FSpec) obj).getTag(), str)) {
                break;
            }
        }
        FSpec fSpec = (FSpec) obj;
        if (fSpec == null) {
            return CollectionsKt.listOf(0);
        }
        String str3 = TunerScreen$edOf(snapshotStateMap, TunerScreen$lambda$11(mutableState)).getFields().get(str);
        if (str3 != null) {
            str2 = str3;
        } else if (tuningSnapshot != null && (fields = tuningSnapshot.getFields()) != null) {
            str2 = fields.get(str);
        }
        return parseAttrs(fSpec, str2);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final TunerEdits TunerScreen$edOf(SnapshotStateMap<String, TunerEdits> snapshotStateMap, String str) {
        SnapshotStateMap<String, TunerEdits> snapshotStateMap2 = snapshotStateMap;
        TunerEdits tunerEdits = snapshotStateMap2.get(str);
        if (tunerEdits == null) {
            tunerEdits = new TunerEdits();
            snapshotStateMap2.put(str, tunerEdits);
        }
        return tunerEdits;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final String TunerScreen$lambda$11(MutableState<String> mutableState) {
        return mutableState.getValue();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final int TunerScreen$lambda$14(MutableState<Integer> mutableState) {
        return mutableState.getValue().intValue();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void TunerScreen$lambda$15(MutableState<Integer> mutableState, int i) {
        mutableState.setValue(Integer.valueOf(i));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final String TunerScreen$lambda$17(MutableState<String> mutableState) {
        return mutableState.getValue();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final String TunerScreen$lambda$20(MutableState<String> mutableState) {
        return mutableState.getValue();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final String TunerScreen$lambda$23(MutableState<String> mutableState) {
        return mutableState.getValue();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final boolean TunerScreen$lambda$26(MutableState<Boolean> mutableState) {
        return mutableState.getValue().booleanValue();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void TunerScreen$lambda$27(MutableState<Boolean> mutableState, boolean z) {
        mutableState.setValue(Boolean.valueOf(z));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final boolean TunerScreen$lambda$29(MutableState<Boolean> mutableState) {
        return mutableState.getValue().booleanValue();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void TunerScreen$lambda$30(MutableState<Boolean> mutableState, boolean z) {
        mutableState.setValue(Boolean.valueOf(z));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final boolean TunerScreen$lambda$32(MutableState<Boolean> mutableState) {
        return mutableState.getValue().booleanValue();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void TunerScreen$lambda$33(MutableState<Boolean> mutableState, boolean z) {
        mutableState.setValue(Boolean.valueOf(z));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit TunerScreen$lambda$50(int i, Composer composer, int i2) {
        TunerScreen(composer, RecomposeScopeImplKt.updateChangedFlags(i | 1));
        return Unit.INSTANCE;
    }

    private static final String TunerScreen$lambda$8(MutableState<String> mutableState) {
        return mutableState.getValue();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final List<Integer> TunerScreen$pCur(Map<String, String> map, SnapshotStateMap<String, Map<String, String>> snapshotStateMap, String str, int i) {
        Object obj;
        Iterator<T> it = Dax.INSTANCE.getSPECS().iterator();
        while (true) {
            if (!it.hasNext()) {
                obj = null;
                break;
            }
            obj = it.next();
            if (Intrinsics.areEqual(((FSpec) obj).getTag(), str)) {
                break;
            }
        }
        FSpec fSpec = (FSpec) obj;
        if (fSpec == null) {
            return CollectionsKt.listOf(0);
        }
        String str2 = TunerScreen$pedOf(snapshotStateMap, i).get(str);
        if (str2 == null) {
            str2 = map.get(str);
        }
        return parseAttrs(fSpec, str2);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void TunerScreen$pSetAll(String str, SnapshotStateMap<String, Map<String, String>> snapshotStateMap, String str2, int i, int i2) {
        Object obj;
        Iterator<T> it = Dax.INSTANCE.getSPECS().iterator();
        while (true) {
            if (!it.hasNext()) {
                obj = null;
                break;
            } else {
                obj = it.next();
                if (Intrinsics.areEqual(((FSpec) obj).getTag(), str2)) {
                    break;
                }
            }
        }
        FSpec fSpec = (FSpec) obj;
        if (fSpec == null) {
            return;
        }
        List<Pair<Integer, String>> profiles = Dax.INSTANCE.getPROFILES();
        ArrayList arrayList = new ArrayList(CollectionsKt.collectionSizeOrDefault(profiles, 10));
        Iterator<T> it2 = profiles.iterator();
        while (it2.hasNext()) {
            arrayList.add(Integer.valueOf(((Number) ((Pair) it2.next()).getFirst()).intValue()));
        }
        Iterator it3 = arrayList.iterator();
        while (it3.hasNext()) {
            int intValue = ((Number) it3.next()).intValue();
            Map<String, String> TunerScreen$pedOf = TunerScreen$pedOf(snapshotStateMap, intValue);
            String str3 = TunerScreen$pedOf.get(str2);
            if (str3 == null) {
                str3 = (String) Dax.parseProfile$default(Dax.INSTANCE, str == null ? "" : str, intValue, null, 4, null).get(str2);
            }
            List mutableList = CollectionsKt.toMutableList((Collection) parseAttrs(fSpec, str3));
            while (mutableList.size() <= i) {
                mutableList.add(0);
            }
            mutableList.set(i, Integer.valueOf(i2));
            TunerScreen$pedOf.put(str2, DaxTunerKt.buildAttrs(fSpec, mutableList));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Map<String, String> TunerScreen$pedOf(SnapshotStateMap<String, Map<String, String>> snapshotStateMap, int i) {
        SnapshotStateMap<String, Map<String, String>> snapshotStateMap2 = snapshotStateMap;
        String str = "P" + i;
        LinkedHashMap linkedHashMap = snapshotStateMap2.get(str);
        if (linkedHashMap == null) {
            linkedHashMap = new LinkedHashMap();
            snapshotStateMap2.put(str, linkedHashMap);
        }
        return linkedHashMap;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Removed duplicated region for block: B:14:0x00d8  */
    /* JADX WARN: Removed duplicated region for block: B:18:0x00db  */
    /* JADX WARN: Removed duplicated region for block: B:28:0x00cc A[RETURN] */
    /* JADX WARN: Removed duplicated region for block: B:29:0x00cd  */
    /* JADX WARN: Removed duplicated region for block: B:33:0x00ae A[RETURN] */
    /* JADX WARN: Removed duplicated region for block: B:34:0x00af  */
    /* JADX WARN: Removed duplicated region for block: B:35:0x007f  */
    /* JADX WARN: Removed duplicated region for block: B:8:0x0026  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public static final Object TunerScreen$refresh(MutableState<String> mutableState, MutableState<String> mutableState2, MutableState<String> mutableState3, MutableState<String> mutableState4, Continuation<? super Unit> continuation) {
        TunerScreenKt$TunerScreen$refresh$1 tunerScreenKt$TunerScreen$refresh$1;
        Object coroutine_suspended;
        int i;
        Object mountedHash;
        MutableState<String> mutableState5;
        String str;
        MutableState<String> mutableState6;
        MutableState<String> mutableState7;
        MutableState<String> mutableState8;
        MutableState<String> mutableState9;
        MutableState<String> mutableState10;
        String str2;
        if (continuation instanceof TunerScreenKt$TunerScreen$refresh$1) {
            tunerScreenKt$TunerScreen$refresh$1 = (TunerScreenKt$TunerScreen$refresh$1) continuation;
            if ((tunerScreenKt$TunerScreen$refresh$1.label & Integer.MIN_VALUE) != 0) {
                tunerScreenKt$TunerScreen$refresh$1.label -= Integer.MIN_VALUE;
                Object obj = tunerScreenKt$TunerScreen$refresh$1.result;
                coroutine_suspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                i = tunerScreenKt$TunerScreen$refresh$1.label;
                if (i != 0) {
                    ResultKt.throwOnFailure(obj);
                    Dax dax = Dax.INSTANCE;
                    tunerScreenKt$TunerScreen$refresh$1.L$0 = mutableState;
                    tunerScreenKt$TunerScreen$refresh$1.L$1 = mutableState2;
                    tunerScreenKt$TunerScreen$refresh$1.L$2 = mutableState3;
                    tunerScreenKt$TunerScreen$refresh$1.L$3 = mutableState4;
                    tunerScreenKt$TunerScreen$refresh$1.label = 1;
                    obj = dax.load(tunerScreenKt$TunerScreen$refresh$1);
                    if (obj == coroutine_suspended) {
                        return coroutine_suspended;
                    }
                } else {
                    if (i != 1) {
                        if (i != 2) {
                            if (i != 3) {
                                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                            }
                            mutableState7 = (MutableState) tunerScreenKt$TunerScreen$refresh$1.L$4;
                            str = (String) tunerScreenKt$TunerScreen$refresh$1.L$3;
                            mutableState9 = (MutableState) tunerScreenKt$TunerScreen$refresh$1.L$2;
                            mutableState10 = (MutableState) tunerScreenKt$TunerScreen$refresh$1.L$1;
                            mutableState8 = (MutableState) tunerScreenKt$TunerScreen$refresh$1.L$0;
                            ResultKt.throwOnFailure(obj);
                            mutableState7.setValue((String) obj);
                            if (str != null) {
                                str2 = "读取失败：确认 audio-lab 模块已安装且有 root";
                            } else {
                                str2 = "已读取 " + str.length() + " 字节 · " + (Intrinsics.areEqual(TunerScreen$lambda$20(mutableState8), TunerScreen$lambda$23(mutableState10)) ? "已生效 ✓" : "未挂载（未生效或已恢复原厂）");
                            }
                            mutableState9.setValue(str2);
                            return Unit.INSTANCE;
                        }
                        mutableState6 = (MutableState) tunerScreenKt$TunerScreen$refresh$1.L$4;
                        str = (String) tunerScreenKt$TunerScreen$refresh$1.L$3;
                        MutableState<String> mutableState11 = (MutableState) tunerScreenKt$TunerScreen$refresh$1.L$2;
                        MutableState<String> mutableState12 = (MutableState) tunerScreenKt$TunerScreen$refresh$1.L$1;
                        mutableState5 = (MutableState) tunerScreenKt$TunerScreen$refresh$1.L$0;
                        ResultKt.throwOnFailure(obj);
                        mutableState4 = mutableState11;
                        mutableState3 = mutableState12;
                        mutableState6.setValue((String) obj);
                        Dax dax2 = Dax.INSTANCE;
                        tunerScreenKt$TunerScreen$refresh$1.L$0 = mutableState5;
                        tunerScreenKt$TunerScreen$refresh$1.L$1 = mutableState3;
                        tunerScreenKt$TunerScreen$refresh$1.L$2 = mutableState4;
                        tunerScreenKt$TunerScreen$refresh$1.L$3 = str;
                        tunerScreenKt$TunerScreen$refresh$1.L$4 = mutableState3;
                        tunerScreenKt$TunerScreen$refresh$1.label = 3;
                        obj = dax2.paramsHash(tunerScreenKt$TunerScreen$refresh$1);
                        if (obj != coroutine_suspended) {
                            return coroutine_suspended;
                        }
                        mutableState7 = mutableState3;
                        mutableState8 = mutableState5;
                        mutableState9 = mutableState4;
                        mutableState10 = mutableState7;
                        mutableState7.setValue((String) obj);
                        if (str != null) {
                        }
                        mutableState9.setValue(str2);
                        return Unit.INSTANCE;
                    }
                    mutableState4 = (MutableState) tunerScreenKt$TunerScreen$refresh$1.L$3;
                    mutableState3 = (MutableState) tunerScreenKt$TunerScreen$refresh$1.L$2;
                    mutableState2 = (MutableState) tunerScreenKt$TunerScreen$refresh$1.L$1;
                    mutableState = (MutableState) tunerScreenKt$TunerScreen$refresh$1.L$0;
                    ResultKt.throwOnFailure(obj);
                }
                String str3 = (String) obj;
                mutableState.setValue(str3);
                Dax dax3 = Dax.INSTANCE;
                tunerScreenKt$TunerScreen$refresh$1.L$0 = mutableState2;
                tunerScreenKt$TunerScreen$refresh$1.L$1 = mutableState3;
                tunerScreenKt$TunerScreen$refresh$1.L$2 = mutableState4;
                tunerScreenKt$TunerScreen$refresh$1.L$3 = str3;
                tunerScreenKt$TunerScreen$refresh$1.L$4 = mutableState2;
                tunerScreenKt$TunerScreen$refresh$1.label = 2;
                mountedHash = dax3.mountedHash(tunerScreenKt$TunerScreen$refresh$1);
                if (mountedHash != coroutine_suspended) {
                    return coroutine_suspended;
                }
                mutableState5 = mutableState2;
                str = str3;
                obj = mountedHash;
                mutableState6 = mutableState5;
                mutableState6.setValue((String) obj);
                Dax dax22 = Dax.INSTANCE;
                tunerScreenKt$TunerScreen$refresh$1.L$0 = mutableState5;
                tunerScreenKt$TunerScreen$refresh$1.L$1 = mutableState3;
                tunerScreenKt$TunerScreen$refresh$1.L$2 = mutableState4;
                tunerScreenKt$TunerScreen$refresh$1.L$3 = str;
                tunerScreenKt$TunerScreen$refresh$1.L$4 = mutableState3;
                tunerScreenKt$TunerScreen$refresh$1.label = 3;
                obj = dax22.paramsHash(tunerScreenKt$TunerScreen$refresh$1);
                if (obj != coroutine_suspended) {
                }
            }
        }
        tunerScreenKt$TunerScreen$refresh$1 = new TunerScreenKt$TunerScreen$refresh$1(continuation);
        Object obj2 = tunerScreenKt$TunerScreen$refresh$1.result;
        coroutine_suspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
        i = tunerScreenKt$TunerScreen$refresh$1.label;
        if (i != 0) {
        }
        String str32 = (String) obj2;
        mutableState.setValue(str32);
        Dax dax32 = Dax.INSTANCE;
        tunerScreenKt$TunerScreen$refresh$1.L$0 = mutableState2;
        tunerScreenKt$TunerScreen$refresh$1.L$1 = mutableState3;
        tunerScreenKt$TunerScreen$refresh$1.L$2 = mutableState4;
        tunerScreenKt$TunerScreen$refresh$1.L$3 = str32;
        tunerScreenKt$TunerScreen$refresh$1.L$4 = mutableState2;
        tunerScreenKt$TunerScreen$refresh$1.label = 2;
        mountedHash = dax32.mountedHash(tunerScreenKt$TunerScreen$refresh$1);
        if (mountedHash != coroutine_suspended) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void TunerScreen$setVal(TuningSnapshot tuningSnapshot, MutableState<String> mutableState, SnapshotStateMap<String, TunerEdits> snapshotStateMap, String str, int i, int i2) {
        String str2;
        Object obj;
        Map<String, String> fields;
        Iterator<T> it = Dax.INSTANCE.getSPECS().iterator();
        while (true) {
            str2 = null;
            if (!it.hasNext()) {
                obj = null;
                break;
            } else {
                obj = it.next();
                if (Intrinsics.areEqual(((FSpec) obj).getTag(), str)) {
                    break;
                }
            }
        }
        FSpec fSpec = (FSpec) obj;
        if (fSpec == null) {
            return;
        }
        TunerEdits TunerScreen$edOf = TunerScreen$edOf(snapshotStateMap, TunerScreen$lambda$11(mutableState));
        String str3 = TunerScreen$edOf.getFields().get(str);
        if (str3 != null) {
            str2 = str3;
        } else if (tuningSnapshot != null && (fields = tuningSnapshot.getFields()) != null) {
            str2 = fields.get(str);
        }
        List mutableList = CollectionsKt.toMutableList((Collection) parseAttrs(fSpec, str2));
        while (mutableList.size() <= i) {
            mutableList.add(0);
        }
        mutableList.set(i, Integer.valueOf(i2));
        TunerScreen$edOf.getFields().put(str, DaxTunerKt.buildAttrs(fSpec, mutableList));
    }

    private static final String attrsOf(String str, List<Integer> list) {
        for (FSpec fSpec : Dax.INSTANCE.getSPECS()) {
            if (Intrinsics.areEqual(fSpec.getTag(), str)) {
                return DaxTunerKt.buildAttrs(fSpec, list);
            }
        }
        throw new NoSuchElementException("Collection contains no element matching the predicate.");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final String fmtDb(int i) {
        String format = String.format("%+.1f dB", Arrays.copyOf(new Object[]{Double.valueOf(i / 10.0d)}, 1));
        Intrinsics.checkNotNullExpressionValue(format, "format(...)");
        return format;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final List<Integer> parseAttrs(FSpec fSpec, String str) {
        String str2;
        ArrayList arrayList;
        List<String> groupValues;
        List<String> groupValues2;
        String str3;
        int i = 0;
        if (str == null) {
            int coerceAtLeast = RangesKt.coerceAtLeast(fSpec.getAttrNames().size(), 1);
            ArrayList arrayList2 = new ArrayList(coerceAtLeast);
            while (i < coerceAtLeast) {
                arrayList2.add(0);
                i++;
            }
            return arrayList2;
        }
        if (WhenMappings.$EnumSwitchMapping$0[fSpec.getKind().ordinal()] == 1) {
            List<String> attrNames = fSpec.getAttrNames();
            ArrayList arrayList3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(attrNames, 10));
            Iterator<T> it = attrNames.iterator();
            while (it.hasNext()) {
                MatchResult find$default = Regex.find$default(new Regex(((String) it.next()) + "=\"(-?\\d+)\""), str, 0, 2, null);
                arrayList3.add(Integer.valueOf((find$default == null || (groupValues2 = find$default.getGroupValues()) == null || (str3 = groupValues2.get(1)) == null) ? 0 : Integer.parseInt(str3)));
            }
            return arrayList3;
        }
        MatchResult find$default2 = Regex.find$default(new Regex("value=\"([^\"]*)\""), str, 0, 2, null);
        if (find$default2 == null || (groupValues = find$default2.getGroupValues()) == null || (str2 = groupValues.get(1)) == null) {
            str2 = "";
        }
        if (Intrinsics.areEqual(str2, "true")) {
            arrayList = CollectionsKt.listOf(1);
        } else if (Intrinsics.areEqual(str2, "false")) {
            arrayList = CollectionsKt.listOf(0);
        } else {
            List split$default = StringsKt.split$default((CharSequence) str2, new String[]{","}, false, 0, 6, (Object) null);
            ArrayList arrayList4 = new ArrayList();
            Iterator it2 = split$default.iterator();
            while (it2.hasNext()) {
                Integer intOrNull = StringsKt.toIntOrNull(StringsKt.trim((CharSequence) it2.next()).toString());
                if (intOrNull != null) {
                    arrayList4.add(intOrNull);
                }
            }
            arrayList = arrayList4;
        }
        int coerceAtLeast2 = fSpec.getKind() != FKind.BOOL ? RangesKt.coerceAtLeast(fSpec.getSubLabels().size(), 1) : 1;
        ArrayList arrayList5 = new ArrayList(coerceAtLeast2);
        while (i < coerceAtLeast2) {
            arrayList5.add(Integer.valueOf(((Number) ((i < 0 || i >= arrayList.size()) ? 0 : arrayList.get(i))).intValue()));
            i++;
        }
        return arrayList5;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Map<String, String> presetProfileEdits() {
        return MapsKt.mapOf(TuplesKt.to("virtual-bass-process-enable", attrsOf("virtual-bass-process-enable", CollectionsKt.listOf(1))), TuplesKt.to("bass-enhancer-enable", attrsOf("bass-enhancer-enable", CollectionsKt.listOf(0))), TuplesKt.to("volume-leveler-enable", attrsOf("volume-leveler-enable", CollectionsKt.listOf(0))), TuplesKt.to("volume-leveler-amount", attrsOf("volume-leveler-amount", CollectionsKt.listOf(0))));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final TunerEdits presetTuningEdits() {
        TunerEdits tunerEdits = new TunerEdits();
        Iterator<T> it = BAND_FREQS.iterator();
        while (it.hasNext()) {
            tunerEdits.getBands().put(Integer.valueOf(((Number) it.next()).intValue()), TuplesKt.to(0, 0));
        }
        tunerEdits.getBands().put(47, TuplesKt.to(50, 50));
        tunerEdits.getBands().put(141, TuplesKt.to(30, 30));
        tunerEdits.getBands().put(234, TuplesKt.to(10, 10));
        tunerEdits.getFields().put("virtual-bass-src-freqs", attrsOf("virtual-bass-src-freqs", CollectionsKt.listOf((Object[]) new Integer[]{35, 160})));
        tunerEdits.getFields().put("virtual-bass-mix-freqs", attrsOf("virtual-bass-mix-freqs", CollectionsKt.listOf((Object[]) new Integer[]{100, 400})));
        tunerEdits.getFields().put("virtual-bass-mix-frequency", attrsOf("virtual-bass-mix-frequency", CollectionsKt.listOf((Object[]) new Integer[]{Integer.valueOf(MenuKt.InTransitionDuration), 320})));
        tunerEdits.getFields().put("virtual-bass-harmgains", attrsOf("virtual-bass-harmgains", CollectionsKt.listOf((Object[]) new Integer[]{-320, 88, Integer.valueOf(LocationRequestCompat.QUALITY_LOW_POWER), Integer.valueOf(MenuKt.InTransitionDuration)})));
        tunerEdits.getFields().put("virtual-bass-subgains", attrsOf("virtual-bass-subgains", CollectionsKt.listOf((Object[]) new Integer[]{-24, -96, -120})));
        tunerEdits.getFields().put("virtual-bass-overall-gain", attrsOf("virtual-bass-overall-gain", CollectionsKt.listOf(44)));
        tunerEdits.getFields().put("virtual-bass-blend-linear-gain", attrsOf("virtual-bass-blend-linear-gain", CollectionsKt.listOf(-8)));
        tunerEdits.getFields().put("volume-modeler-calibration", attrsOf("volume-modeler-calibration", CollectionsKt.listOf(240)));
        tunerEdits.getFields().put("regulator-stress-amount", attrsOf("regulator-stress-amount", CollectionsKt.listOf((Object[]) new Integer[]{280, 280, 128, 128})));
        tunerEdits.getFields().put("regulator-speaker-dist-enable", attrsOf("regulator-speaker-dist-enable", CollectionsKt.listOf(1)));
        return tunerEdits;
    }
}
