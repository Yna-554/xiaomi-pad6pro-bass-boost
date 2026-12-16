package com.folkshell.shell.tuner;

import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.snapshots.SnapshotStateMap;
import java.util.List;
import java.util.Map;
import kotlin.Metadata;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.DebugMetadata;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function2;
import kotlin.text.StringsKt;
import kotlinx.coroutines.CoroutineScope;

/* compiled from: TunerScreen.kt */
@Metadata(d1 = {"\u0000\n\n\u0000\n\u0002\u0010\u0002\n\u0002\u0018\u0002\u0010\u0000\u001a\u00020\u0001*\u00020\u0002H\n"}, d2 = {"<anonymous>", "", "Lkotlinx/coroutines/CoroutineScope;"}, k = 3, mv = {2, 0, 0}, xi = 48)
@DebugMetadata(c = "com.folkshell.shell.tuner.TunerScreenKt$TunerScreen$2$10$1$1$1$1", f = "TunerScreen.kt", i = {2}, l = {548, 552, 553}, m = "invokeSuspend", n = {"r"}, s = {"L$0"})
/* loaded from: classes2.dex */
final class TunerScreenKt$TunerScreen$2$10$1$1$1$1 extends SuspendLambda implements Function2<CoroutineScope, Continuation<? super Unit>, Object> {
    final /* synthetic */ MutableState<Boolean> $busy$delegate;
    final /* synthetic */ SnapshotStateMap<String, TunerEdits> $edits;
    final /* synthetic */ MutableState<String> $mountedHash$delegate;
    final /* synthetic */ SnapshotStateMap<String, Map<String, String>> $pEdits;
    final /* synthetic */ MutableState<String> $paramsHash$delegate;
    final /* synthetic */ MutableState<String> $selected$delegate;
    final /* synthetic */ MutableState<String> $statusLine$delegate;
    final /* synthetic */ MutableState<Boolean> $syncAll$delegate;
    final /* synthetic */ String $text;
    final /* synthetic */ MutableState<String> $xmlText$delegate;
    Object L$0;
    int label;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    TunerScreenKt$TunerScreen$2$10$1$1$1$1(String str, SnapshotStateMap<String, TunerEdits> snapshotStateMap, SnapshotStateMap<String, Map<String, String>> snapshotStateMap2, MutableState<Boolean> mutableState, MutableState<Boolean> mutableState2, MutableState<String> mutableState3, MutableState<String> mutableState4, MutableState<String> mutableState5, MutableState<String> mutableState6, MutableState<String> mutableState7, Continuation<? super TunerScreenKt$TunerScreen$2$10$1$1$1$1> continuation) {
        super(2, continuation);
        this.$text = str;
        this.$edits = snapshotStateMap;
        this.$pEdits = snapshotStateMap2;
        this.$busy$delegate = mutableState;
        this.$syncAll$delegate = mutableState2;
        this.$selected$delegate = mutableState3;
        this.$statusLine$delegate = mutableState4;
        this.$xmlText$delegate = mutableState5;
        this.$mountedHash$delegate = mutableState6;
        this.$paramsHash$delegate = mutableState7;
    }

    @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
    public final Continuation<Unit> create(Object obj, Continuation<?> continuation) {
        return new TunerScreenKt$TunerScreen$2$10$1$1$1$1(this.$text, this.$edits, this.$pEdits, this.$busy$delegate, this.$syncAll$delegate, this.$selected$delegate, this.$statusLine$delegate, this.$xmlText$delegate, this.$mountedHash$delegate, this.$paramsHash$delegate, continuation);
    }

    /* JADX DEBUG: Method merged with bridge method: invoke(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object; */
    @Override // kotlin.jvm.functions.Function2
    public final Object invoke(CoroutineScope coroutineScope, Continuation<? super Unit> continuation) {
        return ((TunerScreenKt$TunerScreen$2$10$1$1$1$1) create(coroutineScope, continuation)).invokeSuspend(Unit.INSTANCE);
    }

    /* JADX WARN: Removed duplicated region for block: B:11:0x0138 A[Catch: all -> 0x002e, TryCatch #0 {all -> 0x002e, blocks: (B:8:0x0017, B:9:0x012e, B:11:0x0138, B:12:0x015f, B:16:0x014c, B:19:0x0024, B:20:0x0115, B:24:0x0029, B:25:0x00f0, B:27:0x00f8, B:28:0x0100, B:32:0x0039, B:34:0x0043, B:35:0x0054, B:36:0x0058, B:38:0x005e, B:41:0x006f, B:43:0x0079, B:52:0x0085, B:60:0x008e, B:61:0x009a, B:63:0x00a0, B:66:0x00b8, B:69:0x00c6, B:76:0x00cc, B:82:0x00d9, B:83:0x00e2, B:86:0x004a), top: B:2:0x000b }] */
    /* JADX WARN: Removed duplicated region for block: B:16:0x014c A[Catch: all -> 0x002e, TryCatch #0 {all -> 0x002e, blocks: (B:8:0x0017, B:9:0x012e, B:11:0x0138, B:12:0x015f, B:16:0x014c, B:19:0x0024, B:20:0x0115, B:24:0x0029, B:25:0x00f0, B:27:0x00f8, B:28:0x0100, B:32:0x0039, B:34:0x0043, B:35:0x0054, B:36:0x0058, B:38:0x005e, B:41:0x006f, B:43:0x0079, B:52:0x0085, B:60:0x008e, B:61:0x009a, B:63:0x00a0, B:66:0x00b8, B:69:0x00c6, B:76:0x00cc, B:82:0x00d9, B:83:0x00e2, B:86:0x004a), top: B:2:0x000b }] */
    /* JADX WARN: Removed duplicated region for block: B:22:0x012c A[RETURN] */
    /* JADX WARN: Removed duplicated region for block: B:23:0x012d  */
    @Override // kotlin.coroutines.jvm.internal.BaseContinuationImpl
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public final Object invokeSuspend(Object obj) {
        boolean TunerScreen$lambda$29;
        String TunerScreen$lambda$11;
        List<String> listOf;
        Integer intOrNull;
        Object TunerScreen$refresh;
        String str;
        Object coroutine_suspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
        int i = this.label;
        try {
            if (i == 0) {
                ResultKt.throwOnFailure(obj);
                TunerScreenKt.TunerScreen$lambda$27(this.$busy$delegate, true);
                String str2 = this.$text;
                TunerScreen$lambda$29 = TunerScreenKt.TunerScreen$lambda$29(this.$syncAll$delegate);
                if (TunerScreen$lambda$29) {
                    listOf = Dax.INSTANCE.getSPEAKER_TUNINGS();
                } else {
                    TunerScreen$lambda$11 = TunerScreenKt.TunerScreen$lambda$11(this.$selected$delegate);
                    listOf = CollectionsKt.listOf(TunerScreen$lambda$11);
                }
                for (String str3 : listOf) {
                    TunerEdits tunerEdits = this.$edits.get(str3);
                    if (tunerEdits != null && (!tunerEdits.getBands().isEmpty() || !tunerEdits.getFields().isEmpty())) {
                        str2 = str2 != null ? Dax.INSTANCE.edit(str2, str3, tunerEdits) : null;
                    }
                }
                for (Map.Entry<String, Map<String, String>> entry : this.$pEdits.entrySet()) {
                    String key = entry.getKey();
                    Map<String, String> value = entry.getValue();
                    if (!value.isEmpty() && (intOrNull = StringsKt.toIntOrNull(StringsKt.removePrefix(key, (CharSequence) "P"))) != null) {
                        str2 = str2 != null ? Dax.INSTANCE.editProfile(str2, intOrNull.intValue(), "speaker", value) : null;
                    }
                }
                if (str2 == null) {
                    this.$statusLine$delegate.setValue("合并失败：XML 丢失");
                    TunerScreenKt.TunerScreen$lambda$27(this.$busy$delegate, false);
                    return Unit.INSTANCE;
                }
                this.label = 1;
                obj = Dax.INSTANCE.save(str2, this);
                if (obj == coroutine_suspended) {
                    return coroutine_suspended;
                }
            } else {
                if (i != 1) {
                    if (i != 2) {
                        if (i != 3) {
                            throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                        }
                        str = (String) this.L$0;
                        ResultKt.throwOnFailure(obj);
                        this.$statusLine$delegate.setValue(!StringsKt.startsWith$default(str, "applied", false, 2, (Object) null) ? "已生效 ✓ · " + str : "生效失败 ✗ · " + str);
                        TunerScreenKt.TunerScreen$lambda$27(this.$busy$delegate, false);
                        return Unit.INSTANCE;
                    }
                    ResultKt.throwOnFailure(obj);
                    String str4 = (String) obj;
                    this.L$0 = str4;
                    this.label = 3;
                    TunerScreen$refresh = TunerScreenKt.TunerScreen$refresh(this.$xmlText$delegate, this.$mountedHash$delegate, this.$paramsHash$delegate, this.$statusLine$delegate, this);
                    if (TunerScreen$refresh != coroutine_suspended) {
                        return coroutine_suspended;
                    }
                    str = str4;
                    this.$statusLine$delegate.setValue(!StringsKt.startsWith$default(str, "applied", false, 2, (Object) null) ? "已生效 ✓ · " + str : "生效失败 ✗ · " + str);
                    TunerScreenKt.TunerScreen$lambda$27(this.$busy$delegate, false);
                    return Unit.INSTANCE;
                }
                ResultKt.throwOnFailure(obj);
            }
            if (!((Boolean) obj).booleanValue()) {
                this.$statusLine$delegate.setValue("写入参数文件失败");
                TunerScreenKt.TunerScreen$lambda$27(this.$busy$delegate, false);
                return Unit.INSTANCE;
            }
            this.$statusLine$delegate.setValue("已写入，正在热生效…");
            this.label = 2;
            obj = Dax.INSTANCE.apply(this);
            if (obj == coroutine_suspended) {
                return coroutine_suspended;
            }
            String str42 = (String) obj;
            this.L$0 = str42;
            this.label = 3;
            TunerScreen$refresh = TunerScreenKt.TunerScreen$refresh(this.$xmlText$delegate, this.$mountedHash$delegate, this.$paramsHash$delegate, this.$statusLine$delegate, this);
            if (TunerScreen$refresh != coroutine_suspended) {
            }
        } catch (Throwable th) {
            TunerScreenKt.TunerScreen$lambda$27(this.$busy$delegate, false);
            throw th;
        }
    }
}
