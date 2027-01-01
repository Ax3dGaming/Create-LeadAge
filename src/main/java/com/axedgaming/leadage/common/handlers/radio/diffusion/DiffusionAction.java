package com.axedgaming.leadage.common.handlers.radio.diffusion;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public class DiffusionAction {

    public static final int MAX_MESSAGE_LENGTH = 120;
    public static final int MIN_DURATION = 1;
    public static final int MAX_DURATION = 60;

    public static final StreamCodec<FriendlyByteBuf, DiffusionAction> STREAM_CODEC = StreamCodec.of(
            (buf, action) -> action.writeToBuffer(buf),
            DiffusionAction::readFromBuffer
    );

    public enum Type {
        SEND_MESSAGE,
        WAIT,
        AWAIT_POWERED,
        AWAIT_PULSE
    }

    public enum TimeUnit {
        SECONDS,
        MINUTES
    }

    private Type type;
    private int duration;
    private TimeUnit timeUnit;
    private String message;

    public DiffusionAction(Type type, int duration, TimeUnit timeUnit, String message) {
        this.type = type != null ? type : Type.SEND_MESSAGE;
        this.duration = Math.max(MIN_DURATION, Math.min(MAX_DURATION, duration));
        this.timeUnit = timeUnit != null ? timeUnit : TimeUnit.SECONDS;
        this.message = clampMessage(message);
    }

    public static DiffusionAction sendMessageAction(String message) {
        return new DiffusionAction(Type.SEND_MESSAGE, 1, TimeUnit.SECONDS, message);
    }

    public static DiffusionAction waitAction(int duration, TimeUnit unit) {
        return new DiffusionAction(Type.WAIT, duration, unit, "");
    }

    public static DiffusionAction awaitPoweredAction() {
        return new DiffusionAction(Type.AWAIT_POWERED, 1, TimeUnit.SECONDS, "");
    }

    public static DiffusionAction awaitPulseAction() {
        return new DiffusionAction(Type.AWAIT_PULSE, 1, TimeUnit.SECONDS, "");
    }

    private static String clampMessage(String text) {
        if (text == null) {
            return "";
        }
        return text.length() > MAX_MESSAGE_LENGTH ? text.substring(0, MAX_MESSAGE_LENGTH) : text;
    }

    public Type getType() {
        return type;
    }

    public void setType(Type type) {
        this.type = type != null ? type : Type.SEND_MESSAGE;
    }

    public int getDuration() {
        return duration;
    }

    public void setDuration(int duration) {
        this.duration = Math.max(MIN_DURATION, Math.min(MAX_DURATION, duration));
    }

    public TimeUnit getTimeUnit() {
        return timeUnit;
    }

    public void setTimeUnit(TimeUnit timeUnit) {
        this.timeUnit = timeUnit != null ? timeUnit : TimeUnit.SECONDS;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = clampMessage(message);
    }

    public int getDurationTicks() {
        int seconds = timeUnit == TimeUnit.MINUTES ? duration * 60 : duration;
        return Math.max(1, seconds) * 20;
    }

    public DiffusionAction copy() {
        return new DiffusionAction(type, duration, timeUnit, message);
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putString("Type", type.name());
        tag.putInt("Duration", duration);
        tag.putString("TimeUnit", timeUnit.name());
        tag.putString("Message", message);
        return tag;
    }

    public static DiffusionAction load(CompoundTag tag) {
        Type type = Type.SEND_MESSAGE;
        try {
            type = Type.valueOf(tag.getString("Type"));
        } catch (IllegalArgumentException ignored) {
        }

        TimeUnit unit = TimeUnit.SECONDS;
        try {
            unit = TimeUnit.valueOf(tag.getString("TimeUnit"));
        } catch (IllegalArgumentException ignored) {
        }

        int duration = tag.contains("Duration") ? tag.getInt("Duration") : 1;
        String message = tag.getString("Message");
        return new DiffusionAction(type, duration, unit, message);
    }

    public void writeToBuffer(FriendlyByteBuf buf) {
        buf.writeEnum(type);
        buf.writeInt(duration);
        buf.writeEnum(timeUnit);
        buf.writeUtf(message, MAX_MESSAGE_LENGTH);
    }

    public static DiffusionAction readFromBuffer(FriendlyByteBuf buf) {
        return new DiffusionAction(
                buf.readEnum(Type.class),
                buf.readInt(),
                buf.readEnum(TimeUnit.class),
                buf.readUtf(MAX_MESSAGE_LENGTH)
        );
    }
}
