package com.folkshell.shell.tuner;

import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.snapshots.SnapshotStateMap;
import kotlin.Metadata;
import kotlin.Pair;

/* compiled from: DaxTuner.kt */
@Metadata(d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\u0010\b\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\b\u0007\u0018\u00002\u00020\u0001B\u0007¢\u0006\u0004\b\u0002\u0010\u0003J\u0006\u0010\r\u001a\u00020\u000eR)\u0010\u0004\u001a\u001a\u0012\u0004\u0012\u00020\u0006\u0012\u0010\u0012\u000e\u0012\u0004\u0012\u00020\u0006\u0012\u0004\u0012\u00020\u00060\u00070\u0005¢\u0006\b\n\u0000\u001a\u0004\b\b\u0010\tR\u001d\u0010\n\u001a\u000e\u0012\u0004\u0012\u00020\u000b\u0012\u0004\u0012\u00020\u000b0\u0005¢\u0006\b\n\u0000\u001a\u0004\b\f\u0010\t¨\u0006\u000f"}, d2 = {"Lcom/folkshell/shell/tuner/TunerEdits;", "", "<init>", "()V", "bands", "Landroidx/compose/runtime/snapshots/SnapshotStateMap;", "", "Lkotlin/Pair;", "getBands", "()Landroidx/compose/runtime/snapshots/SnapshotStateMap;", "fields", "", "getFields", "clear", "", "app_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes2.dex */
public final class TunerEdits {
    public static final int $stable = 0;
    private final SnapshotStateMap<Integer, Pair<Integer, Integer>> bands = SnapshotStateKt.mutableStateMapOf();
    private final SnapshotStateMap<String, String> fields = SnapshotStateKt.mutableStateMapOf();

    public final void clear() {
        this.bands.clear();
        this.fields.clear();
    }

    public final SnapshotStateMap<Integer, Pair<Integer, Integer>> getBands() {
        return this.bands;
    }

    public final SnapshotStateMap<String, String> getFields() {
        return this.fields;
    }
}
