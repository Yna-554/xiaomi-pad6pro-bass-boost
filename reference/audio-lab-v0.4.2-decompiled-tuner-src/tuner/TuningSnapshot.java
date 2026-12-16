package com.folkshell.shell.tuner;

import androidx.autofill.HintConstants;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import kotlin.Metadata;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;

/* compiled from: DaxTuner.kt */
@Metadata(d1 = {"\u00006\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0010$\n\u0002\b\t\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u000b\b\u0087\b\u0018\u00002\u00020\u0001B1\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\f\u0010\u0004\u001a\b\u0012\u0004\u0012\u00020\u00060\u0005\u0012\u0012\u0010\u0007\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u00030\b¢\u0006\u0004\b\t\u0010\nJ\u000e\u0010\u0011\u001a\u00020\u00122\u0006\u0010\u0013\u001a\u00020\u0014J\u000e\u0010\u0015\u001a\u00020\u00162\u0006\u0010\u0013\u001a\u00020\u0014J\u0014\u0010\u0017\u001a\b\u0012\u0004\u0012\u00020\u00120\u00052\u0006\u0010\u0013\u001a\u00020\u0014J\u0014\u0010\u0018\u001a\b\u0012\u0004\u0012\u00020\u00120\u00052\u0006\u0010\u0013\u001a\u00020\u0014J\t\u0010\u0019\u001a\u00020\u0003HÆ\u0003J\u000f\u0010\u001a\u001a\b\u0012\u0004\u0012\u00020\u00060\u0005HÆ\u0003J\u0015\u0010\u001b\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u00030\bHÆ\u0003J9\u0010\u001c\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\u000e\b\u0002\u0010\u0004\u001a\b\u0012\u0004\u0012\u00020\u00060\u00052\u0014\b\u0002\u0010\u0007\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u00030\bHÆ\u0001J\u0013\u0010\u001d\u001a\u00020\u00162\b\u0010\u001e\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u001f\u001a\u00020\u0012HÖ\u0001J\t\u0010 \u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000b\u0010\fR\u0017\u0010\u0004\u001a\b\u0012\u0004\u0012\u00020\u00060\u0005¢\u0006\b\n\u0000\u001a\u0004\b\r\u0010\u000eR\u001d\u0010\u0007\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u00030\b¢\u0006\b\n\u0000\u001a\u0004\b\u000f\u0010\u0010¨\u0006!"}, d2 = {"Lcom/folkshell/shell/tuner/TuningSnapshot;", "", HintConstants.AUTOFILL_HINT_NAME, "", "bands", "", "Lcom/folkshell/shell/tuner/BandState;", "fields", "", "<init>", "(Ljava/lang/String;Ljava/util/List;Ljava/util/Map;)V", "getName", "()Ljava/lang/String;", "getBands", "()Ljava/util/List;", "getFields", "()Ljava/util/Map;", "scalar", "", "spec", "Lcom/folkshell/shell/tuner/FSpec;", "boolOf", "", "list", "attrs", "component1", "component2", "component3", "copy", "equals", "other", "hashCode", "toString", "app_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes2.dex */
public final /* data */ class TuningSnapshot {
    public static final int $stable = 8;
    private final List<BandState> bands;
    private final Map<String, String> fields;
    private final String name;

    public TuningSnapshot(String name, List<BandState> bands, Map<String, String> fields) {
        Intrinsics.checkNotNullParameter(name, "name");
        Intrinsics.checkNotNullParameter(bands, "bands");
        Intrinsics.checkNotNullParameter(fields, "fields");
        this.name = name;
        this.bands = bands;
        this.fields = fields;
    }

    /* JADX DEBUG: Multi-variable search result rejected for r0v0, resolved type: com.folkshell.shell.tuner.TuningSnapshot */
    /* JADX WARN: Multi-variable type inference failed */
    public static /* synthetic */ TuningSnapshot copy$default(TuningSnapshot tuningSnapshot, String str, List list, Map map, int i, Object obj) {
        if ((i & 1) != 0) {
            str = tuningSnapshot.name;
        }
        if ((i & 2) != 0) {
            list = tuningSnapshot.bands;
        }
        if ((i & 4) != 0) {
            map = tuningSnapshot.fields;
        }
        return tuningSnapshot.copy(str, list, map);
    }

    public final List<Integer> attrs(FSpec spec) {
        List<String> groupValues;
        String str;
        Intrinsics.checkNotNullParameter(spec, "spec");
        List<String> attrNames = spec.getAttrNames();
        ArrayList arrayList = new ArrayList(CollectionsKt.collectionSizeOrDefault(attrNames, 10));
        Iterator<T> it = attrNames.iterator();
        while (it.hasNext()) {
            Regex regex = new Regex(((String) it.next()) + "=\"(-?\\d+)\"");
            String str2 = this.fields.get(spec.getTag());
            if (str2 == null) {
                str2 = "";
            }
            int i = 0;
            MatchResult find$default = Regex.find$default(regex, str2, 0, 2, null);
            if (find$default != null && (groupValues = find$default.getGroupValues()) != null && (str = groupValues.get(1)) != null) {
                i = Integer.parseInt(str);
            }
            arrayList.add(Integer.valueOf(i));
        }
        return arrayList;
    }

    public final boolean boolOf(FSpec spec) {
        Intrinsics.checkNotNullParameter(spec, "spec");
        String str = this.fields.get(spec.getTag());
        return str != null && StringsKt.contains$default((CharSequence) str, (CharSequence) "true", false, 2, (Object) null);
    }

    /* renamed from: component1, reason: from getter */
    public final String getName() {
        return this.name;
    }

    public final List<BandState> component2() {
        return this.bands;
    }

    public final Map<String, String> component3() {
        return this.fields;
    }

    public final TuningSnapshot copy(String name, List<BandState> bands, Map<String, String> fields) {
        Intrinsics.checkNotNullParameter(name, "name");
        Intrinsics.checkNotNullParameter(bands, "bands");
        Intrinsics.checkNotNullParameter(fields, "fields");
        return new TuningSnapshot(name, bands, fields);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof TuningSnapshot)) {
            return false;
        }
        TuningSnapshot tuningSnapshot = (TuningSnapshot) other;
        return Intrinsics.areEqual(this.name, tuningSnapshot.name) && Intrinsics.areEqual(this.bands, tuningSnapshot.bands) && Intrinsics.areEqual(this.fields, tuningSnapshot.fields);
    }

    public final List<BandState> getBands() {
        return this.bands;
    }

    public final Map<String, String> getFields() {
        return this.fields;
    }

    public final String getName() {
        return this.name;
    }

    public int hashCode() {
        return (((this.name.hashCode() * 31) + this.bands.hashCode()) * 31) + this.fields.hashCode();
    }

    public final List<Integer> list(FSpec spec) {
        List<String> groupValues;
        String str;
        Intrinsics.checkNotNullParameter(spec, "spec");
        Regex regex = new Regex("value=\"([^\"]*)\"");
        String str2 = this.fields.get(spec.getTag());
        String str3 = "";
        if (str2 == null) {
            str2 = "";
        }
        MatchResult find$default = Regex.find$default(regex, str2, 0, 2, null);
        if (find$default != null && (groupValues = find$default.getGroupValues()) != null && (str = groupValues.get(1)) != null) {
            str3 = str;
        }
        List split$default = StringsKt.split$default((CharSequence) str3, new String[]{","}, false, 0, 6, (Object) null);
        ArrayList arrayList = new ArrayList();
        Iterator it = split$default.iterator();
        while (it.hasNext()) {
            Integer intOrNull = StringsKt.toIntOrNull(StringsKt.trim((CharSequence) it.next()).toString());
            if (intOrNull != null) {
                arrayList.add(intOrNull);
            }
        }
        ArrayList arrayList2 = arrayList;
        int coerceAtLeast = RangesKt.coerceAtLeast(spec.getSubLabels().size(), 1);
        ArrayList arrayList3 = new ArrayList(coerceAtLeast);
        int i = 0;
        while (i < coerceAtLeast) {
            arrayList3.add(Integer.valueOf(((Number) ((i < 0 || i >= arrayList2.size()) ? 0 : arrayList2.get(i))).intValue()));
            i++;
        }
        return arrayList3;
    }

    public final int scalar(FSpec spec) {
        List<String> groupValues;
        String str;
        Intrinsics.checkNotNullParameter(spec, "spec");
        Regex regex = new Regex("value=\"(-?\\d+)\"");
        String str2 = this.fields.get(spec.getTag());
        if (str2 == null) {
            str2 = "";
        }
        MatchResult find$default = Regex.find$default(regex, str2, 0, 2, null);
        if (find$default == null || (groupValues = find$default.getGroupValues()) == null || (str = groupValues.get(1)) == null) {
            return 0;
        }
        return Integer.parseInt(str);
    }

    public String toString() {
        return "TuningSnapshot(name=" + this.name + ", bands=" + this.bands + ", fields=" + this.fields + ")";
    }
}
