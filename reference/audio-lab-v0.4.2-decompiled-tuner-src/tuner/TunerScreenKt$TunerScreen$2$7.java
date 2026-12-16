package com.folkshell.shell.tuner;

import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.snapshots.SnapshotStateMap;
import com.folkshell.shell.ui.components.WidgetsKt;
import java.util.Iterator;
import java.util.List;
import kotlin.Metadata;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.ClosedFloatingPointRange;
import kotlin.ranges.RangesKt;

/* compiled from: TunerScreen.kt */
@Metadata(k = 3, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes2.dex */
final class TunerScreenKt$TunerScreen$2$7 implements Function3<ColumnScope, Composer, Integer, Unit> {
    final /* synthetic */ MutableState<Boolean> $busy$delegate;
    final /* synthetic */ SnapshotStateMap<String, TunerEdits> $edits;
    final /* synthetic */ String $groupNote;
    final /* synthetic */ List<String> $present;
    final /* synthetic */ MutableState<String> $selected$delegate;
    final /* synthetic */ TuningSnapshot $snapshot;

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

    TunerScreenKt$TunerScreen$2$7(String str, List<String> list, TuningSnapshot tuningSnapshot, MutableState<String> mutableState, SnapshotStateMap<String, TunerEdits> snapshotStateMap, MutableState<Boolean> mutableState2) {
        this.$groupNote = str;
        this.$present = list;
        this.$snapshot = tuningSnapshot;
        this.$selected$delegate = mutableState;
        this.$edits = snapshotStateMap;
        this.$busy$delegate = mutableState2;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit invoke$lambda$10$lambda$9$lambda$8(String str, int i, TuningSnapshot tuningSnapshot, MutableState mutableState, SnapshotStateMap snapshotStateMap, float f) {
        TunerScreenKt.TunerScreen$setVal(tuningSnapshot, mutableState, snapshotStateMap, str, i, (int) f);
        return Unit.INSTANCE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit invoke$lambda$3$lambda$2(String str, TuningSnapshot tuningSnapshot, MutableState mutableState, SnapshotStateMap snapshotStateMap, boolean z) {
        TunerScreenKt.TunerScreen$setVal(tuningSnapshot, mutableState, snapshotStateMap, str, 0, z ? 1 : 0);
        return Unit.INSTANCE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit invoke$lambda$5$lambda$4(String str, TuningSnapshot tuningSnapshot, MutableState mutableState, SnapshotStateMap snapshotStateMap, float f) {
        TunerScreenKt.TunerScreen$setVal(tuningSnapshot, mutableState, snapshotStateMap, str, 0, (int) f);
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
        Object obj;
        List TunerScreen$curVals;
        boolean TunerScreen$lambda$26;
        List TunerScreen$curVals2;
        List TunerScreen$curVals3;
        boolean TunerScreen$lambda$262;
        List TunerScreen$curVals4;
        boolean TunerScreen$lambda$263;
        float f;
        final SnapshotStateMap<String, TunerEdits> snapshotStateMap;
        MutableState<String> mutableState;
        MutableState<Boolean> mutableState2;
        Intrinsics.checkNotNullParameter(FolkCard, "$this$FolkCard");
        if ((i & 17) == 16 && composer.getSkipping()) {
            composer.skipToGroupEnd();
            return;
        }
        if (ComposerKt.isTraceInProgress()) {
            ComposerKt.traceEventStart(183858991, i, -1, "com.folkshell.shell.tuner.TunerScreen.<anonymous>.<anonymous> (TunerScreen.kt:404)");
        }
        composer.startReplaceGroup(-638104288);
        if (this.$groupNote.length() > 0) {
            WidgetsKt.SettingRow("说明", this.$groupNote, null, false, null, null, composer, 6, 60);
        }
        composer.endReplaceGroup();
        for (final String str : this.$present) {
            composer.startReplaceGroup(1693837046);
            Iterator<T> it = Dax.INSTANCE.getSPECS().iterator();
            while (true) {
                if (it.hasNext()) {
                    obj = it.next();
                    if (Intrinsics.areEqual(((FSpec) obj).getTag(), str)) {
                        break;
                    }
                } else {
                    obj = null;
                    break;
                }
            }
            FSpec fSpec = (FSpec) obj;
            if (fSpec == null) {
                composer.endReplaceGroup();
            } else {
                int i2 = WhenMappings.$EnumSwitchMapping$0[fSpec.getKind().ordinal()];
                int i3 = 0;
                if (i2 == 1) {
                    composer.startReplaceGroup(-638092473);
                    String label = fSpec.getLabel();
                    String note = fSpec.getNote();
                    String str2 = note.length() != 0 ? note : null;
                    TunerScreen$curVals = TunerScreenKt.TunerScreen$curVals(this.$snapshot, this.$selected$delegate, this.$edits, str);
                    boolean z = ((Number) CollectionsKt.first(TunerScreen$curVals)).intValue() != 0;
                    TunerScreen$lambda$26 = TunerScreenKt.TunerScreen$lambda$26(this.$busy$delegate);
                    boolean z2 = true ^ TunerScreen$lambda$26;
                    composer.startReplaceGroup(-638082557);
                    boolean changedInstance = composer.changedInstance(this.$snapshot) | composer.changed(str);
                    final TuningSnapshot tuningSnapshot = this.$snapshot;
                    final MutableState<String> mutableState3 = this.$selected$delegate;
                    final SnapshotStateMap<String, TunerEdits> snapshotStateMap2 = this.$edits;
                    Object rememberedValue = composer.rememberedValue();
                    if (changedInstance || rememberedValue == Composer.INSTANCE.getEmpty()) {
                        rememberedValue = new Function1() { // from class: com.folkshell.shell.tuner.TunerScreenKt$TunerScreen$2$7$$ExternalSyntheticLambda0
                            @Override // kotlin.jvm.functions.Function1
                            public final Object invoke(Object obj2) {
                                Unit invoke$lambda$3$lambda$2;
                                invoke$lambda$3$lambda$2 = TunerScreenKt$TunerScreen$2$7.invoke$lambda$3$lambda$2(str, tuningSnapshot, mutableState3, snapshotStateMap2, ((Boolean) obj2).booleanValue());
                                return invoke$lambda$3$lambda$2;
                            }
                        };
                        composer.updateRememberedValue(rememberedValue);
                    }
                    composer.endReplaceGroup();
                    WidgetsKt.SwitchRow(label, str2, null, z, z2, (Function1) rememberedValue, composer, 0, 4);
                    composer.endReplaceGroup();
                } else if (i2 == 2) {
                    composer.startReplaceGroup(-638078257);
                    String label2 = fSpec.getLabel();
                    TunerScreen$curVals2 = TunerScreenKt.TunerScreen$curVals(this.$snapshot, this.$selected$delegate, this.$edits, str);
                    float intValue = ((Number) CollectionsKt.first(TunerScreen$curVals2)).intValue();
                    TunerScreen$curVals3 = TunerScreenKt.TunerScreen$curVals(this.$snapshot, this.$selected$delegate, this.$edits, str);
                    String valueOf = String.valueOf(((Number) CollectionsKt.first(TunerScreen$curVals3)).intValue());
                    ClosedFloatingPointRange<Float> rangeTo = RangesKt.rangeTo(fSpec.getRange().getStart().intValue(), fSpec.getRange().getEndInclusive().intValue());
                    TunerScreen$lambda$262 = TunerScreenKt.TunerScreen$lambda$26(this.$busy$delegate);
                    boolean z3 = !TunerScreen$lambda$262;
                    composer.startReplaceGroup(-638064931);
                    boolean changedInstance2 = composer.changedInstance(this.$snapshot) | composer.changed(str);
                    final TuningSnapshot tuningSnapshot2 = this.$snapshot;
                    final MutableState<String> mutableState4 = this.$selected$delegate;
                    final SnapshotStateMap<String, TunerEdits> snapshotStateMap3 = this.$edits;
                    Object rememberedValue2 = composer.rememberedValue();
                    if (changedInstance2 || rememberedValue2 == Composer.INSTANCE.getEmpty()) {
                        rememberedValue2 = new Function1() { // from class: com.folkshell.shell.tuner.TunerScreenKt$TunerScreen$2$7$$ExternalSyntheticLambda1
                            @Override // kotlin.jvm.functions.Function1
                            public final Object invoke(Object obj2) {
                                Unit invoke$lambda$5$lambda$4;
                                invoke$lambda$5$lambda$4 = TunerScreenKt$TunerScreen$2$7.invoke$lambda$5$lambda$4(str, tuningSnapshot2, mutableState4, snapshotStateMap3, ((Float) obj2).floatValue());
                                return invoke$lambda$5$lambda$4;
                            }
                        };
                        composer.updateRememberedValue(rememberedValue2);
                    }
                    composer.endReplaceGroup();
                    WidgetsKt.SliderRow(label2, intValue, valueOf, rangeTo, z3, (Function1) rememberedValue2, composer, 0, 0);
                    composer.endReplaceGroup();
                } else {
                    if (i2 != 3 && i2 != 4) {
                        composer.startReplaceGroup(-638093031);
                        composer.endReplaceGroup();
                        throw new NoWhenBranchMatchedException();
                    }
                    composer.startReplaceGroup(1694972173);
                    TunerScreen$curVals4 = TunerScreenKt.TunerScreen$curVals(this.$snapshot, this.$selected$delegate, this.$edits, str);
                    List<String> subLabels = fSpec.getSubLabels();
                    TuningSnapshot tuningSnapshot3 = this.$snapshot;
                    MutableState<Boolean> mutableState5 = this.$busy$delegate;
                    final MutableState<String> mutableState6 = this.$selected$delegate;
                    SnapshotStateMap<String, TunerEdits> snapshotStateMap4 = this.$edits;
                    final int i4 = 0;
                    for (Object obj2 : subLabels) {
                        int i5 = i4 + 1;
                        if (i4 < 0) {
                            CollectionsKt.throwIndexOverflow();
                        }
                        String str3 = fSpec.getLabel() + " · " + ((String) obj2);
                        float intValue2 = ((Number) ((i4 < 0 || i4 >= TunerScreen$curVals4.size()) ? Integer.valueOf(i3) : TunerScreen$curVals4.get(i4))).intValue();
                        String valueOf2 = String.valueOf(((Number) ((i4 < 0 || i4 >= TunerScreen$curVals4.size()) ? Integer.valueOf(i3) : TunerScreen$curVals4.get(i4))).intValue());
                        ClosedFloatingPointRange<Float> rangeTo2 = RangesKt.rangeTo(fSpec.getRange().getStart().intValue(), fSpec.getRange().getEndInclusive().intValue());
                        TunerScreen$lambda$263 = TunerScreenKt.TunerScreen$lambda$26(mutableState5);
                        boolean z4 = !TunerScreen$lambda$263;
                        composer.startReplaceGroup(354715292);
                        boolean changedInstance3 = composer.changedInstance(tuningSnapshot3) | composer.changed(str) | composer.changed(i4);
                        Object rememberedValue3 = composer.rememberedValue();
                        if (changedInstance3 || rememberedValue3 == Composer.INSTANCE.getEmpty()) {
                            f = intValue2;
                            snapshotStateMap = snapshotStateMap4;
                            final TuningSnapshot tuningSnapshot4 = tuningSnapshot3;
                            mutableState = mutableState6;
                            mutableState2 = mutableState5;
                            rememberedValue3 = new Function1() { // from class: com.folkshell.shell.tuner.TunerScreenKt$TunerScreen$2$7$$ExternalSyntheticLambda2
                                @Override // kotlin.jvm.functions.Function1
                                public final Object invoke(Object obj3) {
                                    Unit invoke$lambda$10$lambda$9$lambda$8;
                                    invoke$lambda$10$lambda$9$lambda$8 = TunerScreenKt$TunerScreen$2$7.invoke$lambda$10$lambda$9$lambda$8(str, i4, tuningSnapshot4, mutableState6, snapshotStateMap, ((Float) obj3).floatValue());
                                    return invoke$lambda$10$lambda$9$lambda$8;
                                }
                            };
                            composer.updateRememberedValue(rememberedValue3);
                        } else {
                            f = intValue2;
                            snapshotStateMap = snapshotStateMap4;
                            mutableState = mutableState6;
                            mutableState2 = mutableState5;
                        }
                        composer.endReplaceGroup();
                        WidgetsKt.SliderRow(str3, f, valueOf2, rangeTo2, z4, (Function1) rememberedValue3, composer, 0, 0);
                        tuningSnapshot3 = tuningSnapshot3;
                        TunerScreen$curVals4 = TunerScreen$curVals4;
                        i4 = i5;
                        snapshotStateMap4 = snapshotStateMap;
                        mutableState6 = mutableState;
                        mutableState5 = mutableState2;
                        i3 = 0;
                    }
                    composer.endReplaceGroup();
                }
                composer.endReplaceGroup();
            }
        }
        if (ComposerKt.isTraceInProgress()) {
            ComposerKt.traceEventEnd();
        }
    }
}
