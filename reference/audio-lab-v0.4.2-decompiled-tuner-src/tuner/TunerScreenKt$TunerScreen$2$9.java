package com.folkshell.shell.tuner;

import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.PaddingKt;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.layout.SizeKt;
import androidx.compose.material3.ButtonKt;
import androidx.compose.material3.TextKt;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.ComposablesKt;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.Updater;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.runtime.snapshots.SnapshotStateMap;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.ComposedModifierKt;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.node.ComposeUiNode;
import androidx.compose.ui.text.TextLayoutResult;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.font.FontFamily;
import androidx.compose.ui.text.font.FontStyle;
import androidx.compose.ui.text.font.FontWeight;
import androidx.compose.ui.text.style.TextAlign;
import androidx.compose.ui.text.style.TextDecoration;
import androidx.compose.ui.unit.Dp;
import com.folkshell.shell.ui.components.WidgetsKt;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import kotlin.Metadata;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.ClosedFloatingPointRange;
import kotlin.ranges.RangesKt;

/* compiled from: TunerScreen.kt */
@Metadata(k = 3, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes2.dex */
final class TunerScreenKt$TunerScreen$2$9 implements Function3<ColumnScope, Composer, Integer, Unit> {
    final /* synthetic */ MutableState<Boolean> $busy$delegate;
    final /* synthetic */ SnapshotStateMap<String, Map<String, String>> $pEdits;
    final /* synthetic */ Map<String, String> $profileFields;
    final /* synthetic */ MutableState<Integer> $profilePid$delegate;

    /* compiled from: TunerScreen.kt */
    @Metadata(k = 3, mv = {2, 0, 0}, xi = 48)
    public /* synthetic */ class WhenMappings {
        public static final /* synthetic */ int[] $EnumSwitchMapping$0;

        static {
            int[] iArr = new int[FKind.values().length];
            try {
                iArr[FKind.BOOL.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                iArr[FKind.SCALAR.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                iArr[FKind.LIST.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                iArr[FKind.ATTRS.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            $EnumSwitchMapping$0 = iArr;
        }
    }

    TunerScreenKt$TunerScreen$2$9(Map<String, String> map, MutableState<Boolean> mutableState, MutableState<Integer> mutableState2, SnapshotStateMap<String, Map<String, String>> snapshotStateMap) {
        this.$profileFields = map;
        this.$busy$delegate = mutableState;
        this.$profilePid$delegate = mutableState2;
        this.$pEdits = snapshotStateMap;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit invoke$lambda$11$lambda$10(FSpec fSpec, Map map, String str, Map map2, boolean z) {
        invoke$pSet(fSpec, map, str, map2, 0, z ? 1 : 0);
        return Unit.INSTANCE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit invoke$lambda$13$lambda$12(FSpec fSpec, Map map, String str, Map map2, float f) {
        invoke$pSet(fSpec, map, str, map2, 0, (int) f);
        return Unit.INSTANCE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit invoke$lambda$18$lambda$17$lambda$16(int i, FSpec fSpec, Map map, String str, Map map2, float f) {
        invoke$pSet(fSpec, map, str, map2, i, (int) f);
        return Unit.INSTANCE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit invoke$lambda$3$lambda$2$lambda$1$lambda$0(int i, MutableState mutableState) {
        TunerScreenKt.TunerScreen$lambda$15(mutableState, i);
        return Unit.INSTANCE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit invoke$lambda$7$lambda$6$lambda$5$lambda$4(int i, MutableState mutableState) {
        TunerScreenKt.TunerScreen$lambda$15(mutableState, i);
        return Unit.INSTANCE;
    }

    private static final void invoke$pSet(FSpec fSpec, Map<String, String> map, String str, Map<String, String> map2, int i, int i2) {
        List parseAttrs;
        String str2 = map.get(str);
        if (str2 == null) {
            str2 = map2.get(str);
        }
        parseAttrs = TunerScreenKt.parseAttrs(fSpec, str2);
        List mutableList = CollectionsKt.toMutableList((Collection) parseAttrs);
        while (mutableList.size() <= i) {
            mutableList.add(0);
        }
        mutableList.set(i, Integer.valueOf(i2));
        map.put(str, DaxTunerKt.buildAttrs(fSpec, mutableList));
    }

    /* JADX DEBUG: Method arguments types fixed to match base method, original types: [java.lang.Object, java.lang.Object, java.lang.Object] */
    /* JADX DEBUG: Return type fixed from 'java.lang.Object' to match base method */
    @Override // kotlin.jvm.functions.Function3
    public /* bridge */ /* synthetic */ Unit invoke(ColumnScope columnScope, Composer composer, Integer num) {
        invoke(columnScope, composer, num.intValue());
        return Unit.INSTANCE;
    }

    /* JADX DEBUG: Failed to insert an additional move for type inference into block B:53:0x0336 */
    /* JADX WARN: Code restructure failed: missing block: B:119:0x05df, code lost:
    
        if (r8 == androidx.compose.runtime.Composer.INSTANCE.getEmpty()) goto L114;
     */
    /* JADX WARN: Code restructure failed: missing block: B:131:0x065e, code lost:
    
        if (r7 == androidx.compose.runtime.Composer.INSTANCE.getEmpty()) goto L127;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public final void invoke(ColumnScope FolkCard, Composer composer, int i) {
        int i2;
        int TunerScreen$lambda$14;
        final Map TunerScreen$pedOf;
        List<String> list;
        Object obj;
        List parseAttrs;
        boolean TunerScreen$lambda$26;
        Object obj2;
        boolean TunerScreen$lambda$262;
        Object obj3;
        boolean TunerScreen$lambda$263;
        float f;
        MutableState<Boolean> mutableState;
        Map<String, String> map;
        boolean TunerScreen$lambda$264;
        boolean TunerScreen$lambda$265;
        Composer composer2 = composer;
        Intrinsics.checkNotNullParameter(FolkCard, "$this$FolkCard");
        if ((i & 17) == 16 && composer.getSkipping()) {
            composer.skipToGroupEnd();
            return;
        }
        if (ComposerKt.isTraceInProgress()) {
            ComposerKt.traceEventStart(920353996, i, -1, "com.folkshell.shell.tuner.TunerScreen.<anonymous>.<anonymous> (TunerScreen.kt:447)");
        }
        boolean z = true;
        float f2 = 16;
        Modifier m682paddingVpY3zN4 = PaddingKt.m682paddingVpY3zN4(SizeKt.fillMaxWidth$default(Modifier.INSTANCE, 0.0f, 1, null), Dp.m6300constructorimpl(f2), Dp.m6300constructorimpl(10));
        float f3 = 8;
        Arrangement.HorizontalOrVertical m561spacedBy0680j_4 = Arrangement.INSTANCE.m561spacedBy0680j_4(Dp.m6300constructorimpl(f3));
        MutableState<Boolean> mutableState2 = this.$busy$delegate;
        final MutableState<Integer> mutableState3 = this.$profilePid$delegate;
        String str = "CC(Row)P(2,1,3)99@5018L58,100@5081L130:Row.kt#2w3rfo";
        ComposerKt.sourceInformationMarkerStart(composer2, 693286680, "CC(Row)P(2,1,3)99@5018L58,100@5081L130:Row.kt#2w3rfo");
        MeasurePolicy rowMeasurePolicy = RowKt.rowMeasurePolicy(m561spacedBy0680j_4, Alignment.INSTANCE.getTop(), composer2, 6);
        String str2 = "CC(Layout)P(!1,2)79@3208L23,82@3359L411:Layout.kt#80mrfh";
        ComposerKt.sourceInformationMarkerStart(composer2, -1323940314, "CC(Layout)P(!1,2)79@3208L23,82@3359L411:Layout.kt#80mrfh");
        int currentCompositeKeyHash = ComposablesKt.getCurrentCompositeKeyHash(composer2, 0);
        CompositionLocalMap currentCompositionLocalMap = composer.getCurrentCompositionLocalMap();
        Modifier materializeModifier = ComposedModifierKt.materializeModifier(composer2, m682paddingVpY3zN4);
        Function0<ComposeUiNode> constructor = ComposeUiNode.INSTANCE.getConstructor();
        String str3 = "CC(ReusableComposeNode)P(1,2)376@14062L9:Composables.kt#9igjgp";
        ComposerKt.sourceInformationMarkerStart(composer2, -692256719, "CC(ReusableComposeNode)P(1,2)376@14062L9:Composables.kt#9igjgp");
        if (!(composer.getApplier() instanceof Applier)) {
            ComposablesKt.invalidApplier();
        }
        composer.startReusableNode();
        if (composer.getInserting()) {
            composer2.createNode(constructor);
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
        String str4 = "C101@5126L9:Row.kt#2w3rfo";
        ComposerKt.sourceInformationMarkerStart(composer2, -407840262, "C101@5126L9:Row.kt#2w3rfo");
        RowScopeInstance rowScopeInstance = RowScopeInstance.INSTANCE;
        composer2.startReplaceGroup(354739693);
        Iterator it = CollectionsKt.take(Dax.INSTANCE.getPROFILES(), 5).iterator();
        while (true) {
            i2 = 54;
            if (!it.hasNext()) {
                break;
            }
            Pair pair = (Pair) it.next();
            final int intValue = ((Number) pair.component1()).intValue();
            final String str5 = (String) pair.component2();
            TunerScreen$lambda$265 = TunerScreenKt.TunerScreen$lambda$26(mutableState2);
            boolean z2 = !TunerScreen$lambda$265;
            Modifier weight$default = RowScope.weight$default(rowScopeInstance, Modifier.INSTANCE, 1.0f, false, 2, null);
            composer2.startReplaceGroup(1943070577);
            boolean changed = composer2.changed(intValue);
            Object rememberedValue = composer.rememberedValue();
            if (changed || rememberedValue == Composer.INSTANCE.getEmpty()) {
                rememberedValue = new Function0() { // from class: com.folkshell.shell.tuner.TunerScreenKt$TunerScreen$2$9$$ExternalSyntheticLambda0
                    @Override // kotlin.jvm.functions.Function0
                    public final Object invoke() {
                        Unit invoke$lambda$3$lambda$2$lambda$1$lambda$0;
                        invoke$lambda$3$lambda$2$lambda$1$lambda$0 = TunerScreenKt$TunerScreen$2$9.invoke$lambda$3$lambda$2$lambda$1$lambda$0(intValue, mutableState3);
                        return invoke$lambda$3$lambda$2$lambda$1$lambda$0;
                    }
                };
                composer2.updateRememberedValue(rememberedValue);
            }
            composer.endReplaceGroup();
            ButtonKt.OutlinedButton((Function0) rememberedValue, weight$default, z2, null, null, null, null, null, null, ComposableLambdaKt.rememberComposableLambda(-601387049, z, new Function3<RowScope, Composer, Integer, Unit>() { // from class: com.folkshell.shell.tuner.TunerScreenKt$TunerScreen$2$9$1$1$2
                /* JADX DEBUG: Method arguments types fixed to match base method, original types: [java.lang.Object, java.lang.Object, java.lang.Object] */
                /* JADX DEBUG: Return type fixed from 'java.lang.Object' to match base method */
                @Override // kotlin.jvm.functions.Function3
                public /* bridge */ /* synthetic */ Unit invoke(RowScope rowScope, Composer composer3, Integer num) {
                    invoke(rowScope, composer3, num.intValue());
                    return Unit.INSTANCE;
                }

                public final void invoke(RowScope OutlinedButton, Composer composer3, int i3) {
                    int TunerScreen$lambda$142;
                    String str6;
                    Intrinsics.checkNotNullParameter(OutlinedButton, "$this$OutlinedButton");
                    if ((i3 & 17) == 16 && composer3.getSkipping()) {
                        composer3.skipToGroupEnd();
                        return;
                    }
                    if (ComposerKt.isTraceInProgress()) {
                        ComposerKt.traceEventStart(-601387049, i3, -1, "com.folkshell.shell.tuner.TunerScreen.<anonymous>.<anonymous>.<anonymous>.<anonymous>.<anonymous> (TunerScreen.kt:456)");
                    }
                    TunerScreen$lambda$142 = TunerScreenKt.TunerScreen$lambda$14(mutableState3);
                    if (TunerScreen$lambda$142 == intValue) {
                        str6 = "●" + str5;
                    } else {
                        str6 = str5;
                    }
                    TextKt.m2373Text4IGK_g(str6, (Modifier) null, 0L, 0L, (FontStyle) null, (FontWeight) null, (FontFamily) null, 0L, (TextDecoration) null, (TextAlign) null, 0L, 0, false, 1, 0, (Function1<? super TextLayoutResult, Unit>) null, (TextStyle) null, composer3, 0, 3072, 122878);
                    if (ComposerKt.isTraceInProgress()) {
                        ComposerKt.traceEventEnd();
                    }
                }
            }, composer2, 54), composer, 805306368, 504);
            z = z;
            f2 = f2;
            mutableState3 = mutableState3;
            mutableState2 = mutableState2;
            f3 = f3;
            str4 = str4;
            str = str;
            str2 = str2;
            str3 = str3;
            composer2 = composer;
        }
        String str6 = str2;
        String str7 = str4;
        String str8 = str3;
        boolean z3 = z;
        composer.endReplaceGroup();
        ComposerKt.sourceInformationMarkerEnd(composer);
        composer.endNode();
        ComposerKt.sourceInformationMarkerEnd(composer);
        ComposerKt.sourceInformationMarkerEnd(composer);
        ComposerKt.sourceInformationMarkerEnd(composer);
        String str9 = null;
        Modifier m682paddingVpY3zN42 = PaddingKt.m682paddingVpY3zN4(SizeKt.fillMaxWidth$default(Modifier.INSTANCE, 0.0f, z3 ? 1 : 0, null), Dp.m6300constructorimpl(f2), Dp.m6300constructorimpl(2));
        Arrangement.HorizontalOrVertical m561spacedBy0680j_42 = Arrangement.INSTANCE.m561spacedBy0680j_4(Dp.m6300constructorimpl(f3));
        MutableState<Boolean> mutableState4 = this.$busy$delegate;
        final MutableState<Integer> mutableState5 = this.$profilePid$delegate;
        boolean z4 = z3 ? 1 : 0;
        ComposerKt.sourceInformationMarkerStart(composer, 693286680, str);
        MeasurePolicy rowMeasurePolicy2 = RowKt.rowMeasurePolicy(m561spacedBy0680j_42, Alignment.INSTANCE.getTop(), composer, 6);
        ComposerKt.sourceInformationMarkerStart(composer, -1323940314, str6);
        int currentCompositeKeyHash2 = ComposablesKt.getCurrentCompositeKeyHash(composer, 0);
        CompositionLocalMap currentCompositionLocalMap2 = composer.getCurrentCompositionLocalMap();
        Modifier materializeModifier2 = ComposedModifierKt.materializeModifier(composer, m682paddingVpY3zN42);
        Function0<ComposeUiNode> constructor2 = ComposeUiNode.INSTANCE.getConstructor();
        ComposerKt.sourceInformationMarkerStart(composer, -692256719, str8);
        if (!(composer.getApplier() instanceof Applier)) {
            ComposablesKt.invalidApplier();
        }
        composer.startReusableNode();
        if (composer.getInserting()) {
            composer.createNode(constructor2);
        } else {
            composer.useNode();
        }
        Composer m3333constructorimpl2 = Updater.m3333constructorimpl(composer);
        Updater.m3340setimpl(m3333constructorimpl2, rowMeasurePolicy2, ComposeUiNode.INSTANCE.getSetMeasurePolicy());
        Updater.m3340setimpl(m3333constructorimpl2, currentCompositionLocalMap2, ComposeUiNode.INSTANCE.getSetResolvedCompositionLocals());
        Function2<ComposeUiNode, Integer, Unit> setCompositeKeyHash2 = ComposeUiNode.INSTANCE.getSetCompositeKeyHash();
        if (m3333constructorimpl2.getInserting() || !Intrinsics.areEqual(m3333constructorimpl2.rememberedValue(), Integer.valueOf(currentCompositeKeyHash2))) {
            m3333constructorimpl2.updateRememberedValue(Integer.valueOf(currentCompositeKeyHash2));
            m3333constructorimpl2.apply(Integer.valueOf(currentCompositeKeyHash2), setCompositeKeyHash2);
        }
        Updater.m3340setimpl(m3333constructorimpl2, materializeModifier2, ComposeUiNode.INSTANCE.getSetModifier());
        ComposerKt.sourceInformationMarkerStart(composer, -407840262, str7);
        RowScopeInstance rowScopeInstance2 = RowScopeInstance.INSTANCE;
        composer.startReplaceGroup(354760973);
        for (Pair pair2 : CollectionsKt.drop(Dax.INSTANCE.getPROFILES(), 5)) {
            final int intValue2 = ((Number) pair2.component1()).intValue();
            final String str10 = (String) pair2.component2();
            TunerScreen$lambda$264 = TunerScreenKt.TunerScreen$lambda$26(mutableState4);
            boolean z5 = !TunerScreen$lambda$264;
            Modifier weight$default2 = RowScope.weight$default(rowScopeInstance2, Modifier.INSTANCE, 1.0f, false, 2, null);
            composer.startReplaceGroup(1943091857);
            boolean changed2 = composer.changed(intValue2);
            Object rememberedValue2 = composer.rememberedValue();
            if (changed2 || rememberedValue2 == Composer.INSTANCE.getEmpty()) {
                rememberedValue2 = new Function0() { // from class: com.folkshell.shell.tuner.TunerScreenKt$TunerScreen$2$9$$ExternalSyntheticLambda1
                    @Override // kotlin.jvm.functions.Function0
                    public final Object invoke() {
                        Unit invoke$lambda$7$lambda$6$lambda$5$lambda$4;
                        invoke$lambda$7$lambda$6$lambda$5$lambda$4 = TunerScreenKt$TunerScreen$2$9.invoke$lambda$7$lambda$6$lambda$5$lambda$4(intValue2, mutableState5);
                        return invoke$lambda$7$lambda$6$lambda$5$lambda$4;
                    }
                };
                composer.updateRememberedValue(rememberedValue2);
            }
            composer.endReplaceGroup();
            ButtonKt.OutlinedButton((Function0) rememberedValue2, weight$default2, z5, null, null, null, null, null, null, ComposableLambdaKt.rememberComposableLambda(-1910940850, z4, new Function3<RowScope, Composer, Integer, Unit>() { // from class: com.folkshell.shell.tuner.TunerScreenKt$TunerScreen$2$9$2$1$2
                /* JADX DEBUG: Method arguments types fixed to match base method, original types: [java.lang.Object, java.lang.Object, java.lang.Object] */
                /* JADX DEBUG: Return type fixed from 'java.lang.Object' to match base method */
                @Override // kotlin.jvm.functions.Function3
                public /* bridge */ /* synthetic */ Unit invoke(RowScope rowScope, Composer composer3, Integer num) {
                    invoke(rowScope, composer3, num.intValue());
                    return Unit.INSTANCE;
                }

                public final void invoke(RowScope OutlinedButton, Composer composer3, int i3) {
                    int TunerScreen$lambda$142;
                    String str11;
                    Intrinsics.checkNotNullParameter(OutlinedButton, "$this$OutlinedButton");
                    if ((i3 & 17) == 16 && composer3.getSkipping()) {
                        composer3.skipToGroupEnd();
                        return;
                    }
                    if (ComposerKt.isTraceInProgress()) {
                        ComposerKt.traceEventStart(-1910940850, i3, -1, "com.folkshell.shell.tuner.TunerScreen.<anonymous>.<anonymous>.<anonymous>.<anonymous>.<anonymous> (TunerScreen.kt:468)");
                    }
                    TunerScreen$lambda$142 = TunerScreenKt.TunerScreen$lambda$14(mutableState5);
                    if (TunerScreen$lambda$142 == intValue2) {
                        str11 = "●" + str10;
                    } else {
                        str11 = str10;
                    }
                    TextKt.m2373Text4IGK_g(str11, (Modifier) null, 0L, 0L, (FontStyle) null, (FontWeight) null, (FontFamily) null, 0L, (TextDecoration) null, (TextAlign) null, 0L, 0, false, 1, 0, (Function1<? super TextLayoutResult, Unit>) null, (TextStyle) null, composer3, 0, 3072, 122878);
                    if (ComposerKt.isTraceInProgress()) {
                        ComposerKt.traceEventEnd();
                    }
                }
            }, composer, i2), composer, 805306368, 504);
            z4 = z4;
            mutableState5 = mutableState5;
            mutableState4 = mutableState4;
            str9 = str9;
            i2 = i2;
        }
        boolean z6 = z4;
        String str11 = str9;
        composer.endReplaceGroup();
        ComposerKt.sourceInformationMarkerEnd(composer);
        composer.endNode();
        ComposerKt.sourceInformationMarkerEnd(composer);
        ComposerKt.sourceInformationMarkerEnd(composer);
        ComposerKt.sourceInformationMarkerEnd(composer);
        SnapshotStateMap<String, Map<String, String>> snapshotStateMap = this.$pEdits;
        TunerScreen$lambda$14 = TunerScreenKt.TunerScreen$lambda$14(this.$profilePid$delegate);
        TunerScreen$pedOf = TunerScreenKt.TunerScreen$pedOf(snapshotStateMap, TunerScreen$lambda$14);
        list = TunerScreenKt.PROFILE_TAGS;
        for (final String str12 : list) {
            composer.startReplaceGroup(1697581908);
            Iterator<T> it2 = Dax.INSTANCE.getSPECS().iterator();
            while (true) {
                if (it2.hasNext()) {
                    obj = it2.next();
                    if (Intrinsics.areEqual(((FSpec) obj).getTag(), str12)) {
                        break;
                    }
                } else {
                    obj = str11;
                    break;
                }
            }
            final FSpec fSpec = (FSpec) obj;
            if (fSpec == null) {
                composer.endReplaceGroup();
            } else {
                String str13 = (String) TunerScreen$pedOf.get(str12);
                if (str13 == null) {
                    str13 = this.$profileFields.get(str12);
                }
                composer.startReplaceGroup(-637972584);
                if (str13 == null) {
                    WidgetsKt.SettingRow(fSpec.getLabel(), "本 Profile 无此参数", null, false, null, null, composer, 3120, 52);
                    composer.endReplaceGroup();
                    composer.endReplaceGroup();
                } else {
                    composer.endReplaceGroup();
                    parseAttrs = TunerScreenKt.parseAttrs(fSpec, str13);
                    int i3 = WhenMappings.$EnumSwitchMapping$0[fSpec.getKind().ordinal()];
                    if (i3 != z6) {
                        char c = 2;
                        if (i3 == 2) {
                            composer.startReplaceGroup(-637937988);
                            String label = fSpec.getLabel();
                            float intValue3 = ((Number) CollectionsKt.first(parseAttrs)).intValue();
                            String valueOf = String.valueOf(((Number) CollectionsKt.first(parseAttrs)).intValue());
                            ClosedFloatingPointRange<Float> rangeTo = RangesKt.rangeTo(fSpec.getRange().getStart().intValue(), fSpec.getRange().getEndInclusive().intValue());
                            TunerScreen$lambda$262 = TunerScreenKt.TunerScreen$lambda$26(this.$busy$delegate);
                            boolean z7 = TunerScreen$lambda$262 ^ z6;
                            composer.startReplaceGroup(-637925898);
                            boolean changedInstance = composer.changedInstance(fSpec) | composer.changedInstance(TunerScreen$pedOf) | composer.changed(str12) | composer.changedInstance(this.$profileFields);
                            final Map<String, String> map2 = this.$profileFields;
                            Object rememberedValue3 = composer.rememberedValue();
                            if (!changedInstance) {
                                obj3 = rememberedValue3;
                            }
                            Object obj4 = new Function1() { // from class: com.folkshell.shell.tuner.TunerScreenKt$TunerScreen$2$9$$ExternalSyntheticLambda3
                                @Override // kotlin.jvm.functions.Function1
                                public final Object invoke(Object obj5) {
                                    Unit invoke$lambda$13$lambda$12;
                                    invoke$lambda$13$lambda$12 = TunerScreenKt$TunerScreen$2$9.invoke$lambda$13$lambda$12(FSpec.this, TunerScreen$pedOf, str12, map2, ((Float) obj5).floatValue());
                                    return invoke$lambda$13$lambda$12;
                                }
                            };
                            composer.updateRememberedValue(obj4);
                            obj3 = obj4;
                            composer.endReplaceGroup();
                            WidgetsKt.SliderRow(label, intValue3, valueOf, rangeTo, z7, (Function1) obj3, composer, 0, 0);
                            composer.endReplaceGroup();
                            Unit unit = Unit.INSTANCE;
                        } else {
                            if (i3 != 3 && i3 != 4) {
                                composer.startReplaceGroup(-637951424);
                                composer.endReplaceGroup();
                                throw new NoWhenBranchMatchedException();
                            }
                            composer.startReplaceGroup(1699264092);
                            List<String> subLabels = fSpec.getSubLabels();
                            final Map<String, String> map3 = this.$profileFields;
                            MutableState<Boolean> mutableState6 = this.$busy$delegate;
                            final int i4 = 0;
                            for (Object obj5 : subLabels) {
                                int i5 = i4 + 1;
                                if (i4 < 0) {
                                    CollectionsKt.throwIndexOverflow();
                                }
                                String str14 = fSpec.getLabel() + " · " + ((String) obj5);
                                float intValue4 = ((Number) ((i4 < 0 || i4 >= parseAttrs.size()) ? 0 : parseAttrs.get(i4))).intValue();
                                String valueOf2 = String.valueOf(((Number) ((i4 < 0 || i4 >= parseAttrs.size()) ? 0 : parseAttrs.get(i4))).intValue());
                                ClosedFloatingPointRange<Float> rangeTo2 = RangesKt.rangeTo(fSpec.getRange().getStart().intValue(), fSpec.getRange().getEndInclusive().intValue());
                                TunerScreen$lambda$263 = TunerScreenKt.TunerScreen$lambda$26(mutableState6);
                                boolean z8 = !TunerScreen$lambda$263;
                                composer.startReplaceGroup(354850901);
                                boolean changedInstance2 = composer.changedInstance(fSpec) | composer.changedInstance(TunerScreen$pedOf) | composer.changed(str12) | composer.changedInstance(map3) | composer.changed(i4);
                                Object rememberedValue4 = composer.rememberedValue();
                                if (changedInstance2 || rememberedValue4 == Composer.INSTANCE.getEmpty()) {
                                    f = intValue4;
                                    mutableState = mutableState6;
                                    map = map3;
                                    Object obj6 = new Function1() { // from class: com.folkshell.shell.tuner.TunerScreenKt$TunerScreen$2$9$$ExternalSyntheticLambda4
                                        @Override // kotlin.jvm.functions.Function1
                                        public final Object invoke(Object obj7) {
                                            Unit invoke$lambda$18$lambda$17$lambda$16;
                                            invoke$lambda$18$lambda$17$lambda$16 = TunerScreenKt$TunerScreen$2$9.invoke$lambda$18$lambda$17$lambda$16(i4, fSpec, TunerScreen$pedOf, str12, map3, ((Float) obj7).floatValue());
                                            return invoke$lambda$18$lambda$17$lambda$16;
                                        }
                                    };
                                    composer.updateRememberedValue(obj6);
                                    rememberedValue4 = obj6;
                                } else {
                                    f = intValue4;
                                    mutableState = mutableState6;
                                    map = map3;
                                }
                                composer.endReplaceGroup();
                                WidgetsKt.SliderRow(str14, f, valueOf2, rangeTo2, z8, (Function1) rememberedValue4, composer, 0, 0);
                                i4 = i5;
                                parseAttrs = parseAttrs;
                                mutableState6 = mutableState;
                                map3 = map;
                                c = 2;
                            }
                            composer.endReplaceGroup();
                            Unit unit2 = Unit.INSTANCE;
                        }
                    } else {
                        composer.startReplaceGroup(-637950816);
                        String label2 = fSpec.getLabel();
                        String note = fSpec.getNote();
                        if (note.length() == 0) {
                            note = str11;
                        }
                        String str15 = note;
                        boolean z9 = ((Number) CollectionsKt.first(parseAttrs)).intValue() != 0 ? z6 : false;
                        TunerScreen$lambda$26 = TunerScreenKt.TunerScreen$lambda$26(this.$busy$delegate);
                        boolean z10 = !TunerScreen$lambda$26;
                        composer.startReplaceGroup(-637941764);
                        boolean changedInstance3 = composer.changedInstance(fSpec) | composer.changedInstance(TunerScreen$pedOf) | composer.changed(str12) | composer.changedInstance(this.$profileFields);
                        final Map<String, String> map4 = this.$profileFields;
                        Object rememberedValue5 = composer.rememberedValue();
                        if (!changedInstance3) {
                            obj2 = rememberedValue5;
                        }
                        Object obj7 = new Function1() { // from class: com.folkshell.shell.tuner.TunerScreenKt$TunerScreen$2$9$$ExternalSyntheticLambda2
                            @Override // kotlin.jvm.functions.Function1
                            public final Object invoke(Object obj8) {
                                Unit invoke$lambda$11$lambda$10;
                                invoke$lambda$11$lambda$10 = TunerScreenKt$TunerScreen$2$9.invoke$lambda$11$lambda$10(FSpec.this, TunerScreen$pedOf, str12, map4, ((Boolean) obj8).booleanValue());
                                return invoke$lambda$11$lambda$10;
                            }
                        };
                        composer.updateRememberedValue(obj7);
                        obj2 = obj7;
                        composer.endReplaceGroup();
                        WidgetsKt.SwitchRow(label2, str15, null, z9, z10, (Function1) obj2, composer, 0, 4);
                        composer.endReplaceGroup();
                        Unit unit3 = Unit.INSTANCE;
                    }
                    composer.endReplaceGroup();
                }
            }
        }
        if (ComposerKt.isTraceInProgress()) {
            ComposerKt.traceEventEnd();
        }
    }
}
