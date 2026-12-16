package com.folkshell.shell.tuner;

import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.PaddingKt;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.layout.SizeKt;
import androidx.compose.material3.ButtonKt;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.ComposablesKt;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.Updater;
import androidx.compose.runtime.snapshots.SnapshotStateMap;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.ComposedModifierKt;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.node.ComposeUiNode;
import androidx.compose.ui.unit.Dp;
import com.folkshell.shell.ui.components.WidgetsKt;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import kotlin.Metadata;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: TunerScreen.kt */
@Metadata(k = 3, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes2.dex */
final class TunerScreenKt$TunerScreen$2$2 implements Function3<ColumnScope, Composer, Integer, Unit> {
    final /* synthetic */ MutableState<Boolean> $busy$delegate;
    final /* synthetic */ SnapshotStateMap<String, TunerEdits> $edits;
    final /* synthetic */ SnapshotStateMap<String, Map<String, String>> $pEdits;
    final /* synthetic */ MutableState<String> $statusLine$delegate;
    final /* synthetic */ String $text;

    TunerScreenKt$TunerScreen$2$2(String str, MutableState<Boolean> mutableState, SnapshotStateMap<String, TunerEdits> snapshotStateMap, SnapshotStateMap<String, Map<String, String>> snapshotStateMap2, MutableState<String> mutableState2) {
        this.$text = str;
        this.$busy$delegate = mutableState;
        this.$edits = snapshotStateMap;
        this.$pEdits = snapshotStateMap2;
        this.$statusLine$delegate = mutableState2;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit invoke$lambda$8$lambda$4$lambda$3(SnapshotStateMap snapshotStateMap, SnapshotStateMap snapshotStateMap2, MutableState mutableState) {
        TunerEdits presetTuningEdits;
        Map presetProfileEdits;
        Map TunerScreen$pedOf;
        TunerEdits TunerScreen$edOf;
        presetTuningEdits = TunerScreenKt.presetTuningEdits();
        Iterator<String> it = Dax.INSTANCE.getSPEAKER_TUNINGS().iterator();
        while (it.hasNext()) {
            TunerScreen$edOf = TunerScreenKt.TunerScreen$edOf(snapshotStateMap, it.next());
            for (Map.Entry<Integer, Pair<Integer, Integer>> entry : presetTuningEdits.getBands().entrySet()) {
                int intValue = entry.getKey().intValue();
                Pair<Integer, Integer> value = entry.getValue();
                TunerScreen$edOf.getBands().put(Integer.valueOf(intValue), value);
            }
            for (Map.Entry<String, String> entry2 : presetTuningEdits.getFields().entrySet()) {
                TunerScreen$edOf.getFields().put(entry2.getKey(), entry2.getValue());
            }
        }
        presetProfileEdits = TunerScreenKt.presetProfileEdits();
        Iterator<Pair<Integer, String>> it2 = Dax.INSTANCE.getPROFILES().iterator();
        while (it2.hasNext()) {
            TunerScreen$pedOf = TunerScreenKt.TunerScreen$pedOf(snapshotStateMap2, it2.next().component1().intValue());
            for (Map.Entry entry3 : presetProfileEdits.entrySet()) {
                TunerScreen$pedOf.put((String) entry3.getKey(), (String) entry3.getValue());
            }
        }
        mutableState.setValue("已载入理论优解 v4（未保存）· EQ 残留已清零，检查后点「保存并生效」");
        return Unit.INSTANCE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit invoke$lambda$8$lambda$7$lambda$6(String str, SnapshotStateMap snapshotStateMap, MutableState mutableState) {
        TunerEdits TunerScreen$edOf;
        List<BandState> bands;
        for (String str2 : Dax.INSTANCE.getSPEAKER_TUNINGS()) {
            TunerScreen$edOf = TunerScreenKt.TunerScreen$edOf(snapshotStateMap, str2);
            TuningSnapshot parse = Dax.INSTANCE.parse(str == null ? "" : str, str2);
            if (parse != null && (bands = parse.getBands()) != null) {
                Iterator<T> it = bands.iterator();
                while (it.hasNext()) {
                    TunerScreen$edOf.getBands().put(Integer.valueOf(((BandState) it.next()).getFrequency()), TuplesKt.to(0, 0));
                }
            }
        }
        mutableState.setValue("EQ 已全部归零（未保存）");
        return Unit.INSTANCE;
    }

    /* JADX DEBUG: Method arguments types fixed to match base method, original types: [java.lang.Object, java.lang.Object, java.lang.Object] */
    /* JADX DEBUG: Return type fixed from 'java.lang.Object' to match base method */
    @Override // kotlin.jvm.functions.Function3
    public /* bridge */ /* synthetic */ Unit invoke(ColumnScope columnScope, Composer composer, Integer num) {
        invoke(columnScope, composer, num.intValue());
        return Unit.INSTANCE;
    }

    public final void invoke(ColumnScope FolkCard, Composer composer, int i) {
        boolean TunerScreen$lambda$26;
        boolean TunerScreen$lambda$262;
        Intrinsics.checkNotNullParameter(FolkCard, "$this$FolkCard");
        if ((i & 17) == 16 && composer.getSkipping()) {
            composer.skipToGroupEnd();
            return;
        }
        if (ComposerKt.isTraceInProgress()) {
            ComposerKt.traceEventStart(136068365, i, -1, "com.folkshell.shell.tuner.TunerScreen.<anonymous>.<anonymous> (TunerScreen.kt:247)");
        }
        WidgetsKt.SettingRow("理论优解 v4（推荐）", "EQ 小台阶 + 其余频段归零（清残留）+ 虚拟低频谐波加强（补贝斯）+ 小音量响度补偿 + 关音量均衡 + 保护小幅放宽（保留失真保护）", null, false, null, null, composer, 54, 60);
        float f = 8;
        Modifier m682paddingVpY3zN4 = PaddingKt.m682paddingVpY3zN4(SizeKt.fillMaxWidth$default(Modifier.INSTANCE, 0.0f, 1, null), Dp.m6300constructorimpl(16), Dp.m6300constructorimpl(f));
        Arrangement.HorizontalOrVertical m561spacedBy0680j_4 = Arrangement.INSTANCE.m561spacedBy0680j_4(Dp.m6300constructorimpl(f));
        final String str = this.$text;
        MutableState<Boolean> mutableState = this.$busy$delegate;
        final SnapshotStateMap<String, TunerEdits> snapshotStateMap = this.$edits;
        final SnapshotStateMap<String, Map<String, String>> snapshotStateMap2 = this.$pEdits;
        final MutableState<String> mutableState2 = this.$statusLine$delegate;
        ComposerKt.sourceInformationMarkerStart(composer, 693286680, "CC(Row)P(2,1,3)99@5018L58,100@5081L130:Row.kt#2w3rfo");
        MeasurePolicy rowMeasurePolicy = RowKt.rowMeasurePolicy(m561spacedBy0680j_4, Alignment.INSTANCE.getTop(), composer, 6);
        ComposerKt.sourceInformationMarkerStart(composer, -1323940314, "CC(Layout)P(!1,2)79@3208L23,82@3359L411:Layout.kt#80mrfh");
        int currentCompositeKeyHash = ComposablesKt.getCurrentCompositeKeyHash(composer, 0);
        CompositionLocalMap currentCompositionLocalMap = composer.getCurrentCompositionLocalMap();
        Modifier materializeModifier = ComposedModifierKt.materializeModifier(composer, m682paddingVpY3zN4);
        Function0<ComposeUiNode> constructor = ComposeUiNode.INSTANCE.getConstructor();
        ComposerKt.sourceInformationMarkerStart(composer, -692256719, "CC(ReusableComposeNode)P(1,2)376@14062L9:Composables.kt#9igjgp");
        if (!(composer.getApplier() instanceof Applier)) {
            ComposablesKt.invalidApplier();
        }
        composer.startReusableNode();
        if (composer.getInserting()) {
            composer.createNode(constructor);
        } else {
            composer.useNode();
        }
        Composer m3333constructorimpl = Updater.m3333constructorimpl(composer);
        Updater.m3340setimpl(m3333constructorimpl, rowMeasurePolicy, ComposeUiNode.INSTANCE.getSetMeasurePolicy());
        Updater.m3340setimpl(m3333constructorimpl, currentCompositionLocalMap, ComposeUiNode.INSTANCE.getSetResolvedCompositionLocals());
        Function2<ComposeUiNode, Integer, Unit> setCompositeKeyHash = ComposeUiNode.INSTANCE.getSetCompositeKeyHash();
        if (m3333constructorimpl.getInserting() || !Intrinsics.areEqual(m3333constructorimpl.rememberedValue(), Integer.valueOf(currentCompositeKeyHash))) {
            m3333constructorimpl.updateRememberedValue(Integer.valueOf(currentCompositeKeyHash));
            m3333constructorimpl.apply(Integer.valueOf(currentCompositeKeyHash), setCompositeKeyHash);
        }
        Updater.m3340setimpl(m3333constructorimpl, materializeModifier, ComposeUiNode.INSTANCE.getSetModifier());
        ComposerKt.sourceInformationMarkerStart(composer, -407840262, "C101@5126L9:Row.kt#2w3rfo");
        RowScopeInstance rowScopeInstance = RowScopeInstance.INSTANCE;
        TunerScreen$lambda$26 = TunerScreenKt.TunerScreen$lambda$26(mutableState);
        boolean z = (TunerScreen$lambda$26 || str == null) ? false : true;
        Modifier weight$default = RowScope.weight$default(rowScopeInstance, Modifier.INSTANCE, 1.0f, false, 2, null);
        composer.startReplaceGroup(354445634);
        Object rememberedValue = composer.rememberedValue();
        if (rememberedValue == Composer.INSTANCE.getEmpty()) {
            rememberedValue = new Function0() { // from class: com.folkshell.shell.tuner.TunerScreenKt$TunerScreen$2$2$$ExternalSyntheticLambda0
                @Override // kotlin.jvm.functions.Function0
                public final Object invoke() {
                    Unit invoke$lambda$8$lambda$4$lambda$3;
                    invoke$lambda$8$lambda$4$lambda$3 = TunerScreenKt$TunerScreen$2$2.invoke$lambda$8$lambda$4$lambda$3(SnapshotStateMap.this, snapshotStateMap2, mutableState2);
                    return invoke$lambda$8$lambda$4$lambda$3;
                }
            };
            composer.updateRememberedValue(rememberedValue);
        }
        composer.endReplaceGroup();
        ButtonKt.Button((Function0) rememberedValue, weight$default, z, null, null, null, null, null, null, ComposableSingletons$TunerScreenKt.INSTANCE.m6639getLambda1$app_release(), composer, 805306374, 504);
        TunerScreen$lambda$262 = TunerScreenKt.TunerScreen$lambda$26(mutableState);
        boolean z2 = (TunerScreen$lambda$262 || str == null) ? false : true;
        Modifier weight$default2 = RowScope.weight$default(rowScopeInstance, Modifier.INSTANCE, 1.0f, false, 2, null);
        composer.startReplaceGroup(354473493);
        boolean changed = composer.changed(str);
        Object rememberedValue2 = composer.rememberedValue();
        if (changed || rememberedValue2 == Composer.INSTANCE.getEmpty()) {
            rememberedValue2 = new Function0() { // from class: com.folkshell.shell.tuner.TunerScreenKt$TunerScreen$2$2$$ExternalSyntheticLambda1
                @Override // kotlin.jvm.functions.Function0
                public final Object invoke() {
                    Unit invoke$lambda$8$lambda$7$lambda$6;
                    invoke$lambda$8$lambda$7$lambda$6 = TunerScreenKt$TunerScreen$2$2.invoke$lambda$8$lambda$7$lambda$6(str, snapshotStateMap, mutableState2);
                    return invoke$lambda$8$lambda$7$lambda$6;
                }
            };
            composer.updateRememberedValue(rememberedValue2);
        }
        composer.endReplaceGroup();
        ButtonKt.OutlinedButton((Function0) rememberedValue2, weight$default2, z2, null, null, null, null, null, null, ComposableSingletons$TunerScreenKt.INSTANCE.m6640getLambda2$app_release(), composer, 805306368, 504);
        ComposerKt.sourceInformationMarkerEnd(composer);
        composer.endNode();
        ComposerKt.sourceInformationMarkerEnd(composer);
        ComposerKt.sourceInformationMarkerEnd(composer);
        ComposerKt.sourceInformationMarkerEnd(composer);
        if (ComposerKt.isTraceInProgress()) {
            ComposerKt.traceEventEnd();
        }
    }
}
