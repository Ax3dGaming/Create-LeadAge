package com.axedgaming.leadage.common.attachment;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public class SaturnismData {

    public static final Codec<SaturnismData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.optionalFieldOf("value", 0).forGetter(SaturnismData::get),
            Codec.INT.optionalFieldOf("minute_ticks", 0).forGetter(SaturnismData::getMinuteTicks)
    ).apply(instance, SaturnismData::new));

    private int value;
    private int minuteTicks;

    public SaturnismData() {
        this(0, 0);
    }

    public SaturnismData(int value, int minuteTicks) {
        this.value = Math.max(0, value);
        this.minuteTicks = Math.max(0, minuteTicks);
    }

    public int get() {
        return value;
    }

    public void set(int value) {
        this.value = Math.max(0, value);
    }

    public void add(int amount) {
        set(this.value + amount);
    }

    public int getMinuteTicks() {
        return minuteTicks;
    }

    public void setMinuteTicks(int ticks) {
        this.minuteTicks = Math.max(0, ticks);
    }
}
