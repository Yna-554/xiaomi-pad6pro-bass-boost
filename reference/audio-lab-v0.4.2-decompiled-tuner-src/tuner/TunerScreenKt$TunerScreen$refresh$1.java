package com.folkshell.shell.tuner;

import kotlin.Metadata;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.jvm.internal.ContinuationImpl;
import kotlin.coroutines.jvm.internal.DebugMetadata;

/* compiled from: TunerScreen.kt */
@Metadata(k = 3, mv = {2, 0, 0}, xi = 48)
@DebugMetadata(c = "com.folkshell.shell.tuner.TunerScreenKt", f = "TunerScreen.kt", i = {0, 0, 0, 0, 1, 1, 1, 1, 2, 2, 2, 2}, l = {162, 164, 165}, m = "TunerScreen$refresh", n = {"xmlText$delegate", "mountedHash$delegate", "paramsHash$delegate", "statusLine$delegate", "mountedHash$delegate", "paramsHash$delegate", "statusLine$delegate", "t", "mountedHash$delegate", "paramsHash$delegate", "statusLine$delegate", "t"}, s = {"L$0", "L$1", "L$2", "L$3", "L$0", "L$1", "L$2", "L$3", "L$0", "L$1", "L$2", "L$3"})
/* loaded from: classes2.dex */
final class TunerScreenKt$TunerScreen$refresh$1 extends ContinuationImpl {
    Object L$0;
    Object L$1;
    Object L$2;
    Object L$3;
    Object L$4;
    int label;
    /* synthetic */ Object result;

    TunerScreenKt$TunerScreen$refresh$1(Continuation<? super TunerScreenKt$TunerScreen$refresh$1> continuation) {
        super(continuation);
    }

    @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
    public final Object invokeSuspend(Object obj) {
        Object TunerScreen$refresh;
        this.result = obj;
        this.label |= Integer.MIN_VALUE;
        TunerScreen$refresh = TunerScreenKt.TunerScreen$refresh(null, null, null, null, this);
        return TunerScreen$refresh;
    }
}
