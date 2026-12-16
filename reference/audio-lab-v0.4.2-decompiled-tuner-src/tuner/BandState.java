package com.folkshell.shell.tuner;

import kotlin.Metadata;

/* compiled from: DaxTuner.kt */
@Metadata(d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0002\b\r\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0000\b\u0087\b\u0018\u00002\u00020\u0001B\u001f\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0003¢\u0006\u0004\b\u0006\u0010\u0007J\t\u0010\f\u001a\u00020\u0003HÆ\u0003J\t\u0010\r\u001a\u00020\u0003HÆ\u0003J\t\u0010\u000e\u001a\u00020\u0003HÆ\u0003J'\u0010\u000f\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u0003HÆ\u0001J\u0013\u0010\u0010\u001a\u00020\u00112\b\u0010\u0012\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u0013\u001a\u00020\u0003HÖ\u0001J\t\u0010\u0014\u001a\u00020\u0015HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\b\u0010\tR\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\n\u0010\tR\u0011\u0010\u0005\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000b\u0010\t¨\u0006\u0016"}, d2 = {"Lcom/folkshell/shell/tuner/BandState;", "", "frequency", "", "gainLeft", "gainRight", "<init>", "(III)V", "getFrequency", "()I", "getGainLeft", "getGainRight", "component1", "component2", "component3", "copy", "equals", "", "other", "hashCode", "toString", "", "app_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
/* loaded from: classes2.dex */
public final /* data */ class BandState {
    public static final int $stable = 0;
    private final int frequency;
    private final int gainLeft;
    private final int gainRight;

    public BandState(int i, int i2, int i3) {
        this.frequency = i;
        this.gainLeft = i2;
        this.gainRight = i3;
    }

    public static /* synthetic */ BandState copy$default(BandState bandState, int i, int i2, int i3, int i4, Object obj) {
        if ((i4 & 1) != 0) {
            i = bandState.frequency;
        }
        if ((i4 & 2) != 0) {
            i2 = bandState.gainLeft;
        }
        if ((i4 & 4) != 0) {
            i3 = bandState.gainRight;
        }
        return bandState.copy(i, i2, i3);
    }

    /* renamed from: component1, reason: from getter */
    public final int getFrequency() {
        return this.frequency;
    }

    /* renamed from: component2, reason: from getter */
    public final int getGainLeft() {
        return this.gainLeft;
    }

    /* renamed from: component3, reason: from getter */
    public final int getGainRight() {
        return this.gainRight;
    }

    public final BandState copy(int frequency, int gainLeft, int gainRight) {
        return new BandState(frequency, gainLeft, gainRight);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof BandState)) {
            return false;
        }
        BandState bandState = (BandState) other;
        return this.frequency == bandState.frequency && this.gainLeft == bandState.gainLeft && this.gainRight == bandState.gainRight;
    }

    public final int getFrequency() {
        return this.frequency;
    }

    public final int getGainLeft() {
        return this.gainLeft;
    }

    public final int getGainRight() {
        return this.gainRight;
    }

    public int hashCode() {
        return (((Integer.hashCode(this.frequency) * 31) + Integer.hashCode(this.gainLeft)) * 31) + Integer.hashCode(this.gainRight);
    }

    public String toString() {
        return "BandState(frequency=" + this.frequency + ", gainLeft=" + this.gainLeft + ", gainRight=" + this.gainRight + ")";
    }
}
