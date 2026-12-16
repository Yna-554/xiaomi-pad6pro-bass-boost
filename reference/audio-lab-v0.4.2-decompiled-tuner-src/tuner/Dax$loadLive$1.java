package com.folkshell.shell.tuner;

import kotlin.Metadata;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.jvm.internal.ContinuationImpl;
import kotlin.coroutines.jvm.internal.DebugMetadata;

/* compiled from: DaxTuner.kt */
@Metadata(k = 3, mv = {2, 0, 0}, xi = 48)
@DebugMetadata(c = "com.folkshell.shell.tuner.Dax", f = "DaxTuner.kt", i = {}, l = {249}, m = "loadLive", n = {}, s = {})
/* loaded from: classes2.dex */
final class Dax$loadLive$1 extends ContinuationImpl {
    int label;
    /* synthetic */ Object result;
    final /* synthetic */ Dax this$0;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    Dax$loadLive$1(Dax dax, Continuation<? super Dax$loadLive$1> continuation) {
        super(continuation);
        this.this$0 = dax;
    }

    @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
    public final Object invokeSuspend(Object obj) {
        this.result = obj;
        this.label |= Integer.MIN_VALUE;
        return this.this$0.loadLive(this);
    }
}
