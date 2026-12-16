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
import kotlin.text.StringsKt;
import kotlinx.coroutines.CoroutineScope;

/* compiled from: TunerScreen.kt */
@Metadata(d1 = {"\u0000\n\n\u0000\n\u0002\u0010\u0002\n\u0002\u0018\u0002\u0010\u0000\u001a\u00020\u0001*\u00020\u0002H\n"}, d2 = {"<anonymous>", "", "Lkotlinx/coroutines/CoroutineScope;"}, k = 3, mv = {2, 0, 0}, xi = 48)
@DebugMetadata(c = "com.folkshell.shell.tuner.TunerScreenKt$TunerScreen$2$10$1$3$1$1", f = "TunerScreen.kt", i = {2, 3, 3, 4, 4}, l = {591, 592, 597, 599, 600}, m = "invokeSuspend", n = {"r", "r", "live", "r", "live"}, s = {"L$0", "L$0", "L$1", "L$0", "L$1"})
/* loaded from: classes2.dex */
final class TunerScreenKt$TunerScreen$2$10$1$3$1$1 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super Unit>, Object> {
    final /* synthetic */ MutableState<Boolean> $busy$delegate;
    final /* synthetic */ SnapshotStateMap<String, TunerEdits> $edits;
    final /* synthetic */ MutableState<String> $mountedHash$delegate;
    final /* synthetic */ SnapshotStateMap<String, Map<String, String>> $pEdits;
    final /* synthetic */ MutableState<String> $paramsHash$delegate;
    final /* synthetic */ MutableState<String> $statusLine$delegate;
    final /* synthetic */ MutableState<String> $xmlText$delegate;
    Object L$0;
    Object L$1;
    Object L$2;
    int label;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    TunerScreenKt$TunerScreen$2$10$1$3$1$1(SnapshotStateMap<String, TunerEdits> snapshotStateMap, SnapshotStateMap<String, Map<String, String>> snapshotStateMap2, MutableState<Boolean> mutableState, MutableState<String> mutableState2, MutableState<String> mutableState3, MutableState<String> mutableState4, MutableState<String> mutableState5, Continuation<? super TunerScreenKt$TunerScreen$2$10$1$3$1$1> continuation) {
        super(2, continuation);
        this.$edits = snapshotStateMap;
        this.$pEdits = snapshotStateMap2;
        this.$busy$delegate = mutableState;
        this.$statusLine$delegate = mutableState2;
        this.$xmlText$delegate = mutableState3;
        this.$mountedHash$delegate = mutableState4;
        this.$paramsHash$delegate = mutableState5;
    }

    @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
    public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
        return new TunerScreenKt$TunerScreen$2$10$1$3$1$1(this.$edits, this.$pEdits, this.$busy$delegate, this.$statusLine$delegate, this.$xmlText$delegate, this.$mountedHash$delegate, this.$paramsHash$delegate, continuation);
    }

    /* JADX DEBUG: Method merged with bridge method: invoke(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object; */
    @Override // kotlin.jvm.functions.Function2
    public final Object invoke(CoroutineScope coroutineScope, Continuation<? super Unit> continuation) {
        return ((TunerScreenKt$TunerScreen$2$10$1$3$1$1) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
    }

    /* JADX WARN: Removed duplicated region for block: B:21:0x0140 A[Catch: all -> 0x0053, TryCatch #0 {all -> 0x0053, blocks: (B:10:0x0024, B:11:0x0118, B:14:0x012a, B:15:0x0167, B:21:0x0140, B:22:0x0154, B:26:0x003d, B:27:0x00f9, B:32:0x0046, B:33:0x00d6, B:37:0x004b, B:38:0x0081, B:39:0x0090, B:41:0x0096, B:43:0x00a0, B:44:0x00b1, B:46:0x00b7, B:48:0x00c1, B:51:0x004f, B:52:0x0073, B:56:0x005e), top: B:2:0x000c }] */
    /* JADX WARN: Removed duplicated region for block: B:22:0x0154 A[Catch: all -> 0x0053, TryCatch #0 {all -> 0x0053, blocks: (B:10:0x0024, B:11:0x0118, B:14:0x012a, B:15:0x0167, B:21:0x0140, B:22:0x0154, B:26:0x003d, B:27:0x00f9, B:32:0x0046, B:33:0x00d6, B:37:0x004b, B:38:0x0081, B:39:0x0090, B:41:0x0096, B:43:0x00a0, B:44:0x00b1, B:46:0x00b7, B:48:0x00c1, B:51:0x004f, B:52:0x0073, B:56:0x005e), top: B:2:0x000c }] */
    /* JADX WARN: Removed duplicated region for block: B:29:0x0113 A[RETURN] */
    /* JADX WARN: Removed duplicated region for block: B:30:0x0114  */
    /* JADX WARN: Removed duplicated region for block: B:35:0x00f2 A[RETURN] */
    /* JADX WARN: Removed duplicated region for block: B:36:0x00f3  */
    /* JADX WARN: Removed duplicated region for block: B:41:0x0096 A[Catch: all -> 0x0053, LOOP:0: B:39:0x0090->B:41:0x0096, LOOP_END, TryCatch #0 {all -> 0x0053, blocks: (B:10:0x0024, B:11:0x0118, B:14:0x012a, B:15:0x0167, B:21:0x0140, B:22:0x0154, B:26:0x003d, B:27:0x00f9, B:32:0x0046, B:33:0x00d6, B:37:0x004b, B:38:0x0081, B:39:0x0090, B:41:0x0096, B:43:0x00a0, B:44:0x00b1, B:46:0x00b7, B:48:0x00c1, B:51:0x004f, B:52:0x0073, B:56:0x005e), top: B:2:0x000c }] */
    /* JADX WARN: Removed duplicated region for block: B:46:0x00b7 A[Catch: all -> 0x0053, LOOP:1: B:44:0x00b1->B:46:0x00b7, LOOP_END, TryCatch #0 {all -> 0x0053, blocks: (B:10:0x0024, B:11:0x0118, B:14:0x012a, B:15:0x0167, B:21:0x0140, B:22:0x0154, B:26:0x003d, B:27:0x00f9, B:32:0x0046, B:33:0x00d6, B:37:0x004b, B:38:0x0081, B:39:0x0090, B:41:0x0096, B:43:0x00a0, B:44:0x00b1, B:46:0x00b7, B:48:0x00c1, B:51:0x004f, B:52:0x0073, B:56:0x005e), top: B:2:0x000c }] */
    /* JADX WARN: Removed duplicated region for block: B:50:0x00d5 A[RETURN] */
    @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public final Object invokeSuspend(Object obj) {
        String str;
        Iterator<T> it;
        Iterator<T> it2;
        Object mountedHash;
        String str2;
        String str3;
        MutableState<String> mutableState;
        Object paramsHash;
        MutableState<String> mutableState2;
        String str4;
        String str5;
        Object coroutine_suspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
        int i = this.label;
        try {
            if (i == 0) {
                ResultKt.throwOnFailure(obj);
                TunerScreenKt.TunerScreen$lambda$27(this.$busy$delegate, true);
                this.$statusLine$delegate.setValue("正在恢复原厂…");
                this.label = 1;
                if (Dax.INSTANCE.backupParams(this) == coroutine_suspended) {
                    return coroutine_suspended;
                }
            } else if (i == 1) {
                ResultKt.throwOnFailure(obj);
            } else if (i == 2) {
                ResultKt.throwOnFailure(obj);
                str = (String) obj;
                it = this.$edits.values().iterator();
                while (it.hasNext()) {
                    ((TunerEdits) it.next()).clear();
                }
                this.$edits.clear();
                it2 = this.$pEdits.values().iterator();
                while (it2.hasNext()) {
                    ((Map) it2.next()).clear();
                }
                this.$pEdits.clear();
                this.L$0 = str;
                this.label = 3;
                obj = Dax.INSTANCE.loadLive(this);
                if (obj == coroutine_suspended) {
                    return coroutine_suspended;
                }
                String str6 = (String) obj;
                this.$xmlText$delegate.setValue(str6);
                MutableState<String> mutableState3 = this.$mountedHash$delegate;
                this.L$0 = str;
                this.L$1 = str6;
                this.L$2 = mutableState3;
                this.label = 4;
                mountedHash = Dax.INSTANCE.mountedHash(this);
                if (mountedHash == coroutine_suspended) {
                }
            } else {
                if (i != 3) {
                    if (i != 4) {
                        if (i != 5) {
                            throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                        }
                        mutableState2 = (MutableState) this.L$2;
                        str4 = (String) this.L$1;
                        str5 = (String) this.L$0;
                        ResultKt.throwOnFailure(obj);
                        mutableState2.setValue((String) obj);
                        boolean startsWith$default = StringsKt.startsWith$default(str5, "restored", false, 2, (Object) null);
                        this.$statusLine$delegate.setValue((startsWith$default || str4 == null) ? !startsWith$default ? "已恢复原厂 ✓ · 但读取原厂文件失败: " + str5 : "回滚不完整 ✗ · " + str5 : "已恢复原厂 ✓（重启保持原厂，原调音已备份）· " + str5);
                        TunerScreenKt.TunerScreen$lambda$27(this.$busy$delegate, false);
                        return Unit.INSTANCE;
                    }
                    mutableState = (MutableState) this.L$2;
                    str2 = (String) this.L$1;
                    str3 = (String) this.L$0;
                    ResultKt.throwOnFailure(obj);
                    mutableState.setValue((String) obj);
                    MutableState<String> mutableState4 = this.$paramsHash$delegate;
                    this.L$0 = str3;
                    this.L$1 = str2;
                    this.L$2 = mutableState4;
                    this.label = 5;
                    paramsHash = Dax.INSTANCE.paramsHash(this);
                    if (paramsHash != coroutine_suspended) {
                        return coroutine_suspended;
                    }
                    mutableState2 = mutableState4;
                    obj = paramsHash;
                    str4 = str2;
                    str5 = str3;
                    mutableState2.setValue((String) obj);
                    boolean startsWith$default2 = StringsKt.startsWith$default(str5, "restored", false, 2, (Object) null);
                    this.$statusLine$delegate.setValue((startsWith$default2 || str4 == null) ? !startsWith$default2 ? "已恢复原厂 ✓ · 但读取原厂文件失败: " + str5 : "回滚不完整 ✗ · " + str5 : "已恢复原厂 ✓（重启保持原厂，原调音已备份）· " + str5);
                    TunerScreenKt.TunerScreen$lambda$27(this.$busy$delegate, false);
                    return Unit.INSTANCE;
                }
                str = (String) this.L$0;
                ResultKt.throwOnFailure(obj);
                String str62 = (String) obj;
                this.$xmlText$delegate.setValue(str62);
                MutableState<String> mutableState32 = this.$mountedHash$delegate;
                this.L$0 = str;
                this.L$1 = str62;
                this.L$2 = mutableState32;
                this.label = 4;
                mountedHash = Dax.INSTANCE.mountedHash(this);
                if (mountedHash == coroutine_suspended) {
                    return coroutine_suspended;
                }
                str2 = str62;
                obj = mountedHash;
                str3 = str;
                mutableState = mutableState32;
                mutableState.setValue((String) obj);
                MutableState<String> mutableState42 = this.$paramsHash$delegate;
                this.L$0 = str3;
                this.L$1 = str2;
                this.L$2 = mutableState42;
                this.label = 5;
                paramsHash = Dax.INSTANCE.paramsHash(this);
                if (paramsHash != coroutine_suspended) {
                }
            }
            this.label = 2;
            obj = Dax.INSTANCE.restore(this);
            if (obj == coroutine_suspended) {
                return coroutine_suspended;
            }
            str = (String) obj;
            it = this.$edits.values().iterator();
            while (it.hasNext()) {
            }
            this.$edits.clear();
            it2 = this.$pEdits.values().iterator();
            while (it2.hasNext()) {
            }
            this.$pEdits.clear();
            this.L$0 = str;
            this.label = 3;
            obj = Dax.INSTANCE.loadLive(this);
            if (obj == coroutine_suspended) {
            }
            String str622 = (String) obj;
            this.$xmlText$delegate.setValue(str622);
            MutableState<String> mutableState322 = this.$mountedHash$delegate;
            this.L$0 = str;
            this.L$1 = str622;
            this.L$2 = mutableState322;
            this.label = 4;
            mountedHash = Dax.INSTANCE.mountedHash(this);
            if (mountedHash == coroutine_suspended) {
            }
        } catch (Throwable th) {
            TunerScreenKt.TunerScreen$lambda$27(this.$busy$delegate, false);
            throw th;
        }
    }
}
