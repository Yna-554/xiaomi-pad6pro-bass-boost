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
import kotlinx.coroutines.BuildersKt__Builders_commonKt;
import kotlinx.coroutines.CoroutineScope;

/* compiled from: TunerScreen.kt */
@Metadata(k = 3, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes2.dex */
final class TunerScreenKt$TunerScreen$2$1 implements Function3<ColumnScope, Composer, Integer, Unit> {
    final /* synthetic */ MutableState<Boolean> $busy$delegate;
    final /* synthetic */ MutableState<String> $mountedHash$delegate;
    final /* synthetic */ MutableState<String> $paramsHash$delegate;
    final /* synthetic */ CoroutineScope $scope;
    final /* synthetic */ MutableState<String> $statusLine$delegate;
    final /* synthetic */ MutableState<String> $xmlText$delegate;

    TunerScreenKt$TunerScreen$2$1(CoroutineScope coroutineScope, MutableState<String> mutableState, MutableState<String> mutableState2, MutableState<String> mutableState3, MutableState<Boolean> mutableState4, MutableState<String> mutableState5) {
        this.$scope = coroutineScope;
        this.$statusLine$delegate = mutableState;
        this.$mountedHash$delegate = mutableState2;
        this.$paramsHash$delegate = mutableState3;
        this.$busy$delegate = mutableState4;
        this.$xmlText$delegate = mutableState5;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit invoke$lambda$1$lambda$0(CoroutineScope coroutineScope, MutableState mutableState, MutableState mutableState2, MutableState mutableState3, MutableState mutableState4, MutableState mutableState5) {
        BuildersKt__Builders_commonKt.launch$default(coroutineScope, null, null, new TunerScreenKt$TunerScreen$2$1$1$1$1(mutableState, mutableState2, mutableState3, mutableState4, mutableState5, null), 3, null);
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
        String TunerScreen$lambda$17;
        String TunerScreen$lambda$20;
        String TunerScreen$lambda$23;
        Intrinsics.checkNotNullParameter(FolkCard, "$this$FolkCard");
        if ((i & 17) == 16 && composer.getSkipping()) {
            composer.skipToGroupEnd();
            return;
        }
        if (ComposerKt.isTraceInProgress()) {
            ComposerKt.traceEventStart(1389417430, i, -1, "com.folkshell.shell.tuner.TunerScreen.<anonymous>.<anonymous> (TunerScreen.kt:236)");
        }
        TunerScreen$lambda$17 = TunerScreenKt.TunerScreen$lambda$17(this.$statusLine$delegate);
        TunerScreen$lambda$20 = TunerScreenKt.TunerScreen$lambda$20(this.$mountedHash$delegate);
        TunerScreen$lambda$23 = TunerScreenKt.TunerScreen$lambda$23(this.$paramsHash$delegate);
        String str = "挂载 " + TunerScreen$lambda$20 + " · 参数 " + TunerScreen$lambda$23;
        composer.startReplaceGroup(-638329544);
        boolean changedInstance = composer.changedInstance(this.$scope);
        final CoroutineScope coroutineScope = this.$scope;
        final MutableState<Boolean> mutableState = this.$busy$delegate;
        final MutableState<String> mutableState2 = this.$xmlText$delegate;
        final MutableState<String> mutableState3 = this.$mountedHash$delegate;
        final MutableState<String> mutableState4 = this.$paramsHash$delegate;
        final MutableState<String> mutableState5 = this.$statusLine$delegate;
        Object rememberedValue = composer.rememberedValue();
        if (changedInstance || rememberedValue == Composer.INSTANCE.getEmpty()) {
            rememberedValue = new Function0() { // from class: com.folkshell.shell.tuner.TunerScreenKt$TunerScreen$2$1$$ExternalSyntheticLambda0
                @Override // kotlin.jvm.functions.Function0
                public final Object invoke() {
                    Unit invoke$lambda$1$lambda$0;
                    invoke$lambda$1$lambda$0 = TunerScreenKt$TunerScreen$2$1.invoke$lambda$1$lambda$0(CoroutineScope.this, mutableState, mutableState2, mutableState3, mutableState4, mutableState5);
                    return invoke$lambda$1$lambda$0;
                }
            };
            composer.updateRememberedValue(rememberedValue);
        }
        composer.endReplaceGroup();
        WidgetsKt.SettingRow(TunerScreen$lambda$17, str, null, false, (Function0) rememberedValue, null, composer, 0, 44);
        if (ComposerKt.isTraceInProgress()) {
            ComposerKt.traceEventEnd();
        }
    }
}
