package com.folkshell.shell.tuner;

import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.MutableState;
import com.folkshell.shell.ui.components.WidgetsKt;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: TunerScreen.kt */
@Metadata(k = 3, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes2.dex */
final class TunerScreenKt$TunerScreen$2$6 implements Function3<ColumnScope, Composer, Integer, Unit> {
    final /* synthetic */ MutableState<Boolean> $busy$delegate;
    final /* synthetic */ MutableState<Boolean> $showAdvanced$delegate;

    TunerScreenKt$TunerScreen$2$6(MutableState<Boolean> mutableState, MutableState<Boolean> mutableState2) {
        this.$showAdvanced$delegate = mutableState;
        this.$busy$delegate = mutableState2;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit invoke$lambda$1$lambda$0(MutableState mutableState) {
        boolean TunerScreen$lambda$32;
        TunerScreen$lambda$32 = TunerScreenKt.TunerScreen$lambda$32(mutableState);
        TunerScreenKt.TunerScreen$lambda$33(mutableState, !TunerScreen$lambda$32);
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
        boolean TunerScreen$lambda$32;
        boolean TunerScreen$lambda$26;
        Intrinsics.checkNotNullParameter(FolkCard, "$this$FolkCard");
        if ((i & 17) == 16 && composer.getSkipping()) {
            composer.skipToGroupEnd();
            return;
        }
        if (ComposerKt.isTraceInProgress()) {
            ComposerKt.traceEventStart(1223657104, i, -1, "com.folkshell.shell.tuner.TunerScreen.<anonymous>.<anonymous> (TunerScreen.kt:387)");
        }
        TunerScreen$lambda$32 = TunerScreenKt.TunerScreen$lambda$32(this.$showAdvanced$delegate);
        String str = TunerScreen$lambda$32 ? "▾ 收起高级参数" : "▸ 展开高级参数（完整 virtual-bass / regulator / Profile）";
        TunerScreen$lambda$26 = TunerScreenKt.TunerScreen$lambda$26(this.$busy$delegate);
        boolean z = !TunerScreen$lambda$26;
        composer.startReplaceGroup(-638122145);
        final MutableState<Boolean> mutableState = this.$showAdvanced$delegate;
        Object rememberedValue = composer.rememberedValue();
        if (rememberedValue == Composer.INSTANCE.getEmpty()) {
            rememberedValue = new Function0() { // from class: com.folkshell.shell.tuner.TunerScreenKt$TunerScreen$2$6$$ExternalSyntheticLambda0
                @Override // kotlin.jvm.functions.Function0
                public final Object invoke() {
                    Unit invoke$lambda$1$lambda$0;
                    invoke$lambda$1$lambda$0 = TunerScreenKt$TunerScreen$2$6.invoke$lambda$1$lambda$0(MutableState.this);
                    return invoke$lambda$1$lambda$0;
                }
            };
            composer.updateRememberedValue(rememberedValue);
        }
        composer.endReplaceGroup();
        WidgetsKt.SettingRow(str, "日常调音用上面的核心参数即可", null, z, (Function0) rememberedValue, null, composer, 24624, 36);
        if (ComposerKt.isTraceInProgress()) {
            ComposerKt.traceEventEnd();
        }
    }
}
