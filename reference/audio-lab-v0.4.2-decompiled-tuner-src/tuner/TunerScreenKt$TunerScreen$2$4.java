package com.folkshell.shell.tuner;

import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.snapshots.SnapshotStateMap;
import java.util.Map;
import kotlin.Metadata;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.jvm.functions.Function3;

/* compiled from: TunerScreen.kt */
@Metadata(k = 3, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes2.dex */
final class TunerScreenKt$TunerScreen$2$4 implements Function3<ColumnScope, Composer, Integer, Unit> {
    final /* synthetic */ MutableState<Boolean> $busy$delegate;
    final /* synthetic */ SnapshotStateMap<String, TunerEdits> $edits;
    final /* synthetic */ SnapshotStateMap<String, Map<String, String>> $pEdits;
    final /* synthetic */ Map<String, String> $profileFields;
    final /* synthetic */ MutableState<String> $selected$delegate;
    final /* synthetic */ TuningSnapshot $snapshot;
    final /* synthetic */ String $text;

    TunerScreenKt$TunerScreen$2$4(TuningSnapshot tuningSnapshot, String str, MutableState<String> mutableState, SnapshotStateMap<String, TunerEdits> snapshotStateMap, MutableState<Boolean> mutableState2, Map<String, String> map, SnapshotStateMap<String, Map<String, String>> snapshotStateMap2) {
        this.$snapshot = tuningSnapshot;
        this.$text = str;
        this.$selected$delegate = mutableState;
        this.$edits = snapshotStateMap;
        this.$busy$delegate = mutableState2;
        this.$profileFields = map;
        this.$pEdits = snapshotStateMap2;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit invoke$lambda$10$lambda$9(String str, SnapshotStateMap snapshotStateMap, boolean z) {
        TunerScreenKt.TunerScreen$pSetAll(str, snapshotStateMap, "virtual-bass-process-enable", 0, z ? 1 : 0);
        return Unit.INSTANCE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit invoke$lambda$12$lambda$11(String str, SnapshotStateMap snapshotStateMap, boolean z) {
        TunerScreenKt.TunerScreen$pSetAll(str, snapshotStateMap, "volume-leveler-enable", 0, z ? 1 : 0);
        return Unit.INSTANCE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit invoke$lambda$14$lambda$13(TuningSnapshot tuningSnapshot, MutableState mutableState, SnapshotStateMap snapshotStateMap, boolean z) {
        TunerScreenKt.TunerScreen$setVal(tuningSnapshot, mutableState, snapshotStateMap, "regulator-speaker-dist-enable", 0, z ? 1 : 0);
        return Unit.INSTANCE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit invoke$lambda$3$lambda$2$lambda$1(int i, MutableState mutableState, SnapshotStateMap snapshotStateMap, float f) {
        String TunerScreen$lambda$11;
        TunerEdits TunerScreen$edOf;
        int i2 = (int) (f * 10);
        Integer valueOf = Integer.valueOf(i);
        TunerScreen$lambda$11 = TunerScreenKt.TunerScreen$lambda$11(mutableState);
        TunerScreen$edOf = TunerScreenKt.TunerScreen$edOf(snapshotStateMap, TunerScreen$lambda$11);
        TunerScreen$edOf.getBands().put(valueOf, TuplesKt.to(Integer.valueOf(i2), Integer.valueOf(i2)));
        return Unit.INSTANCE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit invoke$lambda$8$lambda$7(String str, int i, TuningSnapshot tuningSnapshot, MutableState mutableState, SnapshotStateMap snapshotStateMap, float f) {
        TunerScreenKt.TunerScreen$setVal(tuningSnapshot, mutableState, snapshotStateMap, str, i, (int) f);
        return Unit.INSTANCE;
    }

    /* JADX DEBUG: Method arguments types fixed to match base method, original types: [java.lang.Object, java.lang.Object, java.lang.Object] */
    /* JADX DEBUG: Return type fixed from 'java.lang.Object' to match base method */
    @Override // kotlin.jvm.functions.Function3
    public /* bridge */ /* synthetic */ Unit invoke(ColumnScope columnScope, Composer composer, Integer num) {
        invoke(columnScope, composer, num.intValue());
        return Unit.INSTANCE;
    }

    /*  JADX ERROR: JadxRuntimeException in pass: ConstructorVisitor
        jadx.core.utils.exceptions.JadxRuntimeException: Can't remove SSA var: r2v40 ??, still in use, count: 1, list:
          (r2v40 ?? I:java.lang.Object) from 0x022f: INVOKE (r22v0 ?? I:androidx.compose.runtime.Composer), (r2v40 ?? I:java.lang.Object) INTERFACE call: androidx.compose.runtime.Composer.updateRememberedValue(java.lang.Object):void A[MD:(java.lang.Object):void (m)]
        	at jadx.core.utils.InsnRemover.removeSsaVar(InsnRemover.java:162)
        	at jadx.core.utils.InsnRemover.unbindResult(InsnRemover.java:127)
        	at jadx.core.utils.InsnRemover.lambda$unbindInsns$1(InsnRemover.java:99)
        	at java.base/java.util.ArrayList.forEach(ArrayList.java:1541)
        	at jadx.core.utils.InsnRemover.unbindInsns(InsnRemover.java:98)
        	at jadx.core.utils.InsnRemover.perform(InsnRemover.java:73)
        	at jadx.core.dex.visitors.ConstructorVisitor.replaceInvoke(ConstructorVisitor.java:59)
        	at jadx.core.dex.visitors.ConstructorVisitor.visit(ConstructorVisitor.java:42)
        */
    public final void invoke(
    /*  JADX ERROR: JadxRuntimeException in pass: ConstructorVisitor
        jadx.core.utils.exceptions.JadxRuntimeException: Can't remove SSA var: r2v40 ??, still in use, count: 1, list:
          (r2v40 ?? I:java.lang.Object) from 0x022f: INVOKE (r22v0 ?? I:androidx.compose.runtime.Composer), (r2v40 ?? I:java.lang.Object) INTERFACE call: androidx.compose.runtime.Composer.updateRememberedValue(java.lang.Object):void A[MD:(java.lang.Object):void (m)]
        	at jadx.core.utils.InsnRemover.removeSsaVar(InsnRemover.java:162)
        	at jadx.core.utils.InsnRemover.unbindResult(InsnRemover.java:127)
        	at jadx.core.utils.InsnRemover.lambda$unbindInsns$1(InsnRemover.java:99)
        	at java.base/java.util.ArrayList.forEach(ArrayList.java:1541)
        	at jadx.core.utils.InsnRemover.unbindInsns(InsnRemover.java:98)
        	at jadx.core.utils.InsnRemover.perform(InsnRemover.java:73)
        	at jadx.core.dex.visitors.ConstructorVisitor.replaceInvoke(ConstructorVisitor.java:59)
        */
    /*  JADX ERROR: Method generation error
        jadx.core.utils.exceptions.JadxRuntimeException: Code variable not set in r21v0 ??
        	at jadx.core.dex.instructions.args.SSAVar.getCodeVar(SSAVar.java:238)
        	at jadx.core.codegen.MethodGen.addMethodArguments(MethodGen.java:223)
        	at jadx.core.codegen.MethodGen.addDefinition(MethodGen.java:168)
        	at jadx.core.codegen.ClassGen.addMethodCode(ClassGen.java:401)
        	at jadx.core.codegen.ClassGen.addMethod(ClassGen.java:335)
        	at jadx.core.codegen.ClassGen.lambda$addInnerClsAndMethods$3(ClassGen.java:301)
        	at java.base/java.util.stream.ForEachOps$ForEachOp$OfRef.accept(ForEachOps.java:183)
        	at java.base/java.util.ArrayList.forEach(ArrayList.java:1541)
        	at java.base/java.util.stream.SortedOps$RefSortingSink.end(SortedOps.java:395)
        	at java.base/java.util.stream.Sink$ChainedReference.end(Sink.java:258)
        */
}
