package com.folkshell.shell.tuner;

import java.util.List;
import kotlin.Metadata;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.IntRange;

/* compiled from: DaxTuner.kt */
@Metadata(d1 = {"\u00008\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010 \n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0017\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\b\u0087\b\u0018\u00002\u00020\u0001BS\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\u000e\b\u0002\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\u00030\b\u0012\u000e\b\u0002\u0010\t\u001a\b\u0012\u0004\u0012\u00020\u00030\b\u0012\b\b\u0002\u0010\n\u001a\u00020\u000b\u0012\b\b\u0002\u0010\f\u001a\u00020\u0003¢\u0006\u0004\b\r\u0010\u000eJ\t\u0010\u001a\u001a\u00020\u0003HÆ\u0003J\t\u0010\u001b\u001a\u00020\u0003HÆ\u0003J\t\u0010\u001c\u001a\u00020\u0006HÆ\u0003J\u000f\u0010\u001d\u001a\b\u0012\u0004\u0012\u00020\u00030\bHÆ\u0003J\u000f\u0010\u001e\u001a\b\u0012\u0004\u0012\u00020\u00030\bHÆ\u0003J\t\u0010\u001f\u001a\u00020\u000bHÆ\u0003J\t\u0010 \u001a\u00020\u0003HÆ\u0003J[\u0010!\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00062\u000e\b\u0002\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\u00030\b2\u000e\b\u0002\u0010\t\u001a\b\u0012\u0004\u0012\u00020\u00030\b2\b\b\u0002\u0010\n\u001a\u00020\u000b2\b\b\u0002\u0010\f\u001a\u00020\u0003HÆ\u0001J\u0013\u0010\"\u001a\u00020#2\b\u0010$\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010%\u001a\u00020&HÖ\u0001J\t\u0010'\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000f\u0010\u0010R\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0011\u0010\u0010R\u0011\u0010\u0005\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\u0012\u0010\u0013R\u0017\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\u00030\b¢\u0006\b\n\u0000\u001a\u0004\b\u0014\u0010\u0015R\u0017\u0010\t\u001a\b\u0012\u0004\u0012\u00020\u00030\b¢\u0006\b\n\u0000\u001a\u0004\b\u0016\u0010\u0015R\u0011\u0010\n\u001a\u00020\u000b¢\u0006\b\n\u0000\u001a\u0004\b\u0017\u0010\u0018R\u0011\u0010\f\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0019\u0010\u0010¨\u0006("}, d2 = {"Lcom/folkshell/shell/tuner/FSpec;", "", "tag", "", "label", "kind", "Lcom/folkshell/shell/tuner/FKind;", "attrNames", "", "subLabels", "range", "Lkotlin/ranges/IntRange;", "note", "<init>", "(Ljava/lang/String;Ljava/lang/String;Lcom/folkshell/shell/tuner/FKind;Ljava/util/List;Ljava/util/List;Lkotlin/ranges/IntRange;Ljava/lang/String;)V", "getTag", "()Ljava/lang/String;", "getLabel", "getKind", "()Lcom/folkshell/shell/tuner/FKind;", "getAttrNames", "()Ljava/util/List;", "getSubLabels", "getRange", "()Lkotlin/ranges/IntRange;", "getNote", "component1", "component2", "component3", "component4", "component5", "component6", "component7", "copy", "equals", "", "other", "hashCode", "", "toString", "app_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes2.dex */
public final /* data */ class FSpec {
    public static final int $stable = 8;
    private final List<String> attrNames;
    private final FKind kind;
    private final String label;
    private final String note;
    private final IntRange range;
    private final List<String> subLabels;
    private final String tag;

    public FSpec(String tag, String label, FKind kind, List<String> attrNames, List<String> subLabels, IntRange range, String note) {
        Intrinsics.checkNotNullParameter(tag, "tag");
        Intrinsics.checkNotNullParameter(label, "label");
        Intrinsics.checkNotNullParameter(kind, "kind");
        Intrinsics.checkNotNullParameter(attrNames, "attrNames");
        Intrinsics.checkNotNullParameter(subLabels, "subLabels");
        Intrinsics.checkNotNullParameter(range, "range");
        Intrinsics.checkNotNullParameter(note, "note");
        this.tag = tag;
        this.label = label;
        this.kind = kind;
        this.attrNames = attrNames;
        this.subLabels = subLabels;
        this.range = range;
        this.note = note;
    }

    public /* synthetic */ FSpec(String str, String str2, FKind fKind, List list, List list2, IntRange intRange, String str3, int i, DefaultConstructorMarker defaultConstructorMarker) {
        this(str, str2, fKind, (i & 8) != 0 ? CollectionsKt.listOf("value") : list, (i & 16) != 0 ? CollectionsKt.emptyList() : list2, (i & 32) != 0 ? new IntRange(-2048, 2047) : intRange, (i & 64) != 0 ? "" : str3);
    }

    public static /* synthetic */ FSpec copy$default(FSpec fSpec, String str, String str2, FKind fKind, List list, List list2, IntRange intRange, String str3, int i, Object obj) {
        if ((i & 1) != 0) {
            str = fSpec.tag;
        }
        if ((i & 2) != 0) {
            str2 = fSpec.label;
        }
        String str4 = str2;
        if ((i & 4) != 0) {
            fKind = fSpec.kind;
        }
        FKind fKind2 = fKind;
        if ((i & 8) != 0) {
            list = fSpec.attrNames;
        }
        List list3 = list;
        if ((i & 16) != 0) {
            list2 = fSpec.subLabels;
        }
        List list4 = list2;
        if ((i & 32) != 0) {
            intRange = fSpec.range;
        }
        IntRange intRange2 = intRange;
        if ((i & 64) != 0) {
            str3 = fSpec.note;
        }
        return fSpec.copy(str, str4, fKind2, list3, list4, intRange2, str3);
    }

    /* renamed from: component1, reason: from getter */
    public final String getTag() {
        return this.tag;
    }

    /* renamed from: component2, reason: from getter */
    public final String getLabel() {
        return this.label;
    }

    /* renamed from: component3, reason: from getter */
    public final FKind getKind() {
        return this.kind;
    }

    public final List<String> component4() {
        return this.attrNames;
    }

    public final List<String> component5() {
        return this.subLabels;
    }

    /* renamed from: component6, reason: from getter */
    public final IntRange getRange() {
        return this.range;
    }

    /* renamed from: component7, reason: from getter */
    public final String getNote() {
        return this.note;
    }

    public final FSpec copy(String tag, String label, FKind kind, List<String> attrNames, List<String> subLabels, IntRange range, String note) {
        Intrinsics.checkNotNullParameter(tag, "tag");
        Intrinsics.checkNotNullParameter(label, "label");
        Intrinsics.checkNotNullParameter(kind, "kind");
        Intrinsics.checkNotNullParameter(attrNames, "attrNames");
        Intrinsics.checkNotNullParameter(subLabels, "subLabels");
        Intrinsics.checkNotNullParameter(range, "range");
        Intrinsics.checkNotNullParameter(note, "note");
        return new FSpec(tag, label, kind, attrNames, subLabels, range, note);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof FSpec)) {
            return false;
        }
        FSpec fSpec = (FSpec) other;
        return Intrinsics.areEqual(this.tag, fSpec.tag) && Intrinsics.areEqual(this.label, fSpec.label) && this.kind == fSpec.kind && Intrinsics.areEqual(this.attrNames, fSpec.attrNames) && Intrinsics.areEqual(this.subLabels, fSpec.subLabels) && Intrinsics.areEqual(this.range, fSpec.range) && Intrinsics.areEqual(this.note, fSpec.note);
    }

    public final List<String> getAttrNames() {
        return this.attrNames;
    }

    public final FKind getKind() {
        return this.kind;
    }

    public final String getLabel() {
        return this.label;
    }

    public final String getNote() {
        return this.note;
    }

    public final IntRange getRange() {
        return this.range;
    }

    public final List<String> getSubLabels() {
        return this.subLabels;
    }

    public final String getTag() {
        return this.tag;
    }

    public int hashCode() {
        return (((((((((((this.tag.hashCode() * 31) + this.label.hashCode()) * 31) + this.kind.hashCode()) * 31) + this.attrNames.hashCode()) * 31) + this.subLabels.hashCode()) * 31) + this.range.hashCode()) * 31) + this.note.hashCode();
    }

    public String toString() {
        return "FSpec(tag=" + this.tag + ", label=" + this.label + ", kind=" + this.kind + ", attrNames=" + this.attrNames + ", subLabels=" + this.subLabels + ", range=" + this.range + ", note=" + this.note + ")";
    }
}
