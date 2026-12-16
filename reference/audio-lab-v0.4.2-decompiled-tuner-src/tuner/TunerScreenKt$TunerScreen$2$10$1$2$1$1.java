package com.folkshell.shell.tuner;

import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.snapshots.SnapshotStateMap;
import java.util.Iterator;
import java.util.Map;
import kotlin.Metadata;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.DebugMetadata;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function2;
import kotlinx.coroutines.CoroutineScope;

/* compiled from: TunerScreen.kt */
@Metadata(d1 = {"\u0000\n\n\u0000\n\u0002\u0010\u0002\n\u0002\u0018\u0002\u0010\u0000\u001a\u00020\u0001*\u00020\u0002H\n"}, d2 = {"<anonymous>", "", "Lkotlinx/coroutines/CoroutineScope;"}, k = 3, mv = {2, 0, 0}, xi = 48)
@DebugMetadata(c = "com.folkshell.shell.tuner.TunerScreenKt$TunerScreen$2$10$1$2$1$1", f = "TunerScreen.kt", i = {}, l = {577}, m = "invokeSuspend", n = {}, s = {})
/* loaded from: classes2.dex */
final class TunerScreenKt$TunerScreen$2$10$1$2$1$1 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super Unit>, Object> {
    final /* synthetic */ MutableState<Boolean> $busy$delegate;
    final /* synthetic */ SnapshotStateMap<String, TunerEdits> $edits;
    final /* synthetic */ MutableState<String> $mountedHash$delegate;
    final /* synthetic */ SnapshotStateMap<String, Map<String, String>> $pEdits;
    final /* synthetic */ MutableState<String> $paramsHash$delegate;
    final /* synthetic */ MutableState<String> $statusLine$delegate;
    final /* synthetic */ MutableState<String> $xmlText$delegate;
    int label;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    TunerScreenKt$TunerScreen$2$10$1$2$1$1(SnapshotStateMap<String, TunerEdits> snapshotStateMap, SnapshotStateMap<String, Map<String, String>> snapshotStateMap2, MutableState<Boolean> mutableState, MutableState<String> mutableState2, MutableState<String> mutableState3, MutableState<String> mutableState4, MutableState<String> mutableState5, Continuation<? super TunerScreenKt$TunerScreen$2$10$1$2$1$1> continuation) {
        super(2, continuation);
        this.$edits = snapshotStateMap;
        this.$pEdits = snapshotStateMap2;
        this.$busy$delegate = mutableState;
        this.$xmlText$delegate = mutableState2;
        this.$mountedHash$delegate = mutableState3;
        this.$paramsHash$delegate = mutableState4;
        this.$statusLine$delegate = mutableState5;
    }

    @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
    public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
        return new TunerScreenKt$TunerScreen$2$10$1$2$1$1(this.$edits, this.$pEdits, this.$busy$delegate, this.$xmlText$delegate, this.$mountedHash$delegate, this.$paramsHash$delegate, this.$statusLine$delegate, continuation);
    }

    /* JADX DEBUG: Method merged with bridge method: invoke(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object; */
    @Override // kotlin.jvm.functions.Function2
    public final Object invoke(CoroutineScope coroutineScope, Continuation<? super Unit> continuation) {
        return ((TunerScreenKt$TunerScreen$2$10$1$2$1$1) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
    }

    @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
    public final Object invokeSuspend(Object obj) {
        Object TunerScreen$refresh;
        Object coroutine_suspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
        int i = this.label;
        try {
            if (i == 0) {
                ResultKt.throwOnFailure(obj);
                TunerScreenKt.TunerScreen$lambda$27(this.$busy$delegate, true);
                Iterator<T> it = this.$edits.values().iterator();
                while (it.hasNext()) {
                    ((TunerEdits) it.next()).clear();
                }
                this.$edits.clear();
                Iterator<T> it2 = this.$pEdits.values().iterator();
                while (it2.hasNext()) {
                    ((Map) it2.next()).clear();
                }
                this.$pEdits.clear();
                this.label = 1;
                TunerScreen$refresh = TunerScreenKt.TunerScreen$refresh(this.$xmlText$delegate, this.$mountedHash$delegate, this.$paramsHash$delegate, this.$statusLine$delegate, this);
                if (TunerScreen$refresh == coroutine_suspended) {
                    return coroutine_suspended;
                }
            } else {
                if (i != 1) {
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                ResultKt.throwOnFailure(obj);
            }
            TunerScreenKt.TunerScreen$lambda$27(this.$busy$delegate, false);
            return Unit.INSTANCE;
        } catch (Throwable th) {
            TunerScreenKt.TunerScreen$lambda$27(this.$busy$delegate, false);
            throw th;
        }
    }
}
