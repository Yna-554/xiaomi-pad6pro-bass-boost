package com.folkshell.shell.tuner;

import java.util.ArrayList;
import java.util.List;
import kotlin.Metadata;
import kotlin.NoWhenBranchMatchedException;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.Intrinsics;

/* compiled from: DaxTuner.kt */
@Metadata(d1 = {"\u0000\u0018\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010 \n\u0002\u0010\b\n\u0000\u001a\u001c\u0010\u0000\u001a\u00020\u00012\u0006\u0010\u0002\u001a\u00020\u00032\f\u0010\u0004\u001a\b\u0012\u0004\u0012\u00020\u00060\u0005¨\u0006\u0007"}, d2 = {"buildAttrs", "", "spec", "Lcom/folkshell/shell/tuner/FSpec;", "values", "", "", "app_release"}, k = 2, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes2.dex */
public final class DaxTunerKt {

    /* compiled from: DaxTuner.kt */
    @Metadata(k = 3, mv = {2, 0, 0}, xi = 48)
    public /* synthetic */ class WhenMappings {
        public static final /* synthetic */ int[] $EnumSwitchMapping$0;

        static {
            int[] iArr = new int[FKind.values().length];
            try {
                iArr[FKind.SCALAR.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                iArr[FKind.BOOL.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                iArr[FKind.LIST.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                iArr[FKind.ATTRS.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            $EnumSwitchMapping$0 = iArr;
        }
    }

    public static final String buildAttrs(FSpec spec, List<Integer> values) {
        Intrinsics.checkNotNullParameter(spec, "spec");
        Intrinsics.checkNotNullParameter(values, "values");
        int i = WhenMappings.$EnumSwitchMapping$0[spec.getKind().ordinal()];
        int i2 = 0;
        if (i == 1) {
            return "value=\"" + values.get(0) + "\"";
        }
        if (i == 2) {
            return "value=\"" + (values.get(0).intValue() != 0 ? "true" : "false") + "\"";
        }
        if (i == 3) {
            return "value=\"" + CollectionsKt.joinToString$default(values, ",", null, null, 0, null, null, 62, null) + "\"";
        }
        if (i != 4) {
            throw new NoWhenBranchMatchedException();
        }
        List<String> attrNames = spec.getAttrNames();
        ArrayList arrayList = new ArrayList(CollectionsKt.collectionSizeOrDefault(attrNames, 10));
        for (Object obj : attrNames) {
            int i3 = i2 + 1;
            if (i2 < 0) {
                CollectionsKt.throwIndexOverflow();
            }
            arrayList.add(((String) obj) + "=\"" + values.get(i2) + "\"");
            i2 = i3;
        }
        return CollectionsKt.joinToString$default(arrayList, " ", null, null, 0, null, null, 62, null);
    }
}
