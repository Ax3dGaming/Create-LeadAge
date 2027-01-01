package com.axedgaming.leadage.common.utils;

import com.axedgaming.leadage.CreateLeadAge;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.core.Vec3i;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

/**
 * Coordinate and range helpers aware of Sable / Create Simulated & Aeronautics sublevels.
 * Binds directly to {@code dev.ryanhcode.sable.Sable.HELPER} via cached {@link MethodHandle}s
 * (since {@code sable-companion} is loaded via Sable's Jar-in-Jar at runtime).
 * If a block lies inside a Sable SubLevel (e.g. an airship or physics contraption),
 * positions and distances are projected into real world coordinates automatically.
 */
public final class SablePositionHelper {

    @Nullable
    private static final MethodHandle MH_PROJECT_OUT;
    @Nullable
    private static final MethodHandle MH_DISTANCE_SQR;
    @Nullable
    private static final MethodHandle MH_GET_CONTAINING;
    @Nullable
    private static final MethodHandle MH_IS_REMOVED;

    static {
        MethodHandle projectOut = null;
        MethodHandle distanceSqr = null;
        MethodHandle getContaining = null;
        MethodHandle isRemoved = null;

        try {
            Class<?> sableClass = Class.forName("dev.ryanhcode.sable.Sable");
            Object helper = sableClass.getField("HELPER").get(null);
            if (helper != null) {
                Class<?> helperClass = helper.getClass();
                Class<?> subLevelClass = Class.forName("dev.ryanhcode.sable.sublevel.SubLevel");
                MethodHandles.Lookup lookup = MethodHandles.publicLookup();

                projectOut = lookup.findVirtual(
                        helperClass,
                        "projectOutOfSubLevel",
                        MethodType.methodType(Vec3.class, Level.class, Vec3.class)
                ).bindTo(helper);

                distanceSqr = lookup.findVirtual(
                        helperClass,
                        "distanceSquaredWithSubLevels",
                        MethodType.methodType(double.class, Level.class, Position.class, Position.class)
                ).bindTo(helper);

                getContaining = lookup.findVirtual(
                        helperClass,
                        "getContaining",
                        MethodType.methodType(subLevelClass, Level.class, Vec3i.class)
                ).bindTo(helper);

                isRemoved = lookup.findVirtual(
                        subLevelClass,
                        "isRemoved",
                        MethodType.methodType(boolean.class)
                );

                CreateLeadAge.LOGGER.info("Sable / Simulated coordinate integration initialized.");
            }
        } catch (Throwable t) {
            CreateLeadAge.LOGGER.warn("Could not bind Sable.HELPER coordinate projection; falling back to root coordinates.", t);
        }

        MH_PROJECT_OUT = projectOut;
        MH_DISTANCE_SQR = distanceSqr;
        MH_GET_CONTAINING = getContaining;
        MH_IS_REMOVED = isRemoved;
    }

    private SablePositionHelper() {}

    public static boolean isSableAvailable() {
        return MH_PROJECT_OUT != null && MH_DISTANCE_SQR != null;
    }

    /**
     * Projects the center of a block position out of any containing Sable SubLevel
     * into real world coordinates.
     */
    public static Vec3 toWorldPos(Level level, BlockPos pos) {
        return toWorldPos(level, Vec3.atCenterOf(pos));
    }

    /**
     * Projects a position out of any containing Sable SubLevel into real world coordinates.
     */
    public static Vec3 toWorldPos(Level level, Vec3 pos) {
        if (level == null || MH_PROJECT_OUT == null) {
            return pos;
        }
        try {
            return (Vec3) MH_PROJECT_OUT.invokeExact(level, pos);
        } catch (Throwable t) {
            return pos;
        }
    }

    /**
     * Projects the center of a block position into its real-world integer BlockPos.
     */
    public static BlockPos toWorldBlockPos(Level level, BlockPos pos) {
        if (level == null) {
            return pos;
        }
        return BlockPos.containing(toWorldPos(level, pos));
    }

    /**
     * Computes real-world squared distance between a block center and a target position,
     * projecting both endpoints out of any Sable SubLevels they may belong to.
     */
    public static double distanceSquared(Level level, BlockPos blockPos, Vec3 targetPos) {
        return distanceSquared(level, Vec3.atCenterOf(blockPos), targetPos);
    }

    /**
     * Computes real-world squared distance between two arbitrary positions,
     * projecting both endpoints out of any Sable SubLevels.
     */
    public static double distanceSquared(Level level, Vec3 a, Vec3 b) {
        if (level == null || MH_DISTANCE_SQR == null) {
            return a.distanceToSqr(b);
        }
        try {
            return (double) MH_DISTANCE_SQR.invokeExact(level, (Position) a, (Position) b);
        } catch (Throwable t) {
            return a.distanceToSqr(b);
        }
    }

    /**
     * Checks whether a target position is within a spherical real-world radius of a block,
     * fully supporting blocks and/or targets located on Sable SubLevels.
     */
    public static boolean isWithinRange(Level level, BlockPos blockPos, Vec3 targetPos, double range) {
        if (range < 0.0D) {
            return false;
        }
        return distanceSquared(level, blockPos, targetPos) <= range * range;
    }

    /**
     * Checks if a block position is currently loaded, accounting for Sable SubLevel lifecycle.
     */
    public static boolean isBlockLoaded(ServerLevel level, BlockPos pos) {
        if (MH_GET_CONTAINING != null && MH_IS_REMOVED != null) {
            try {
                Object subLevel = MH_GET_CONTAINING.invoke(level, (Vec3i) pos);
                if (subLevel != null && (boolean) MH_IS_REMOVED.invoke(subLevel)) {
                    return false;
                }
            } catch (Throwable ignored) {
            }
        }
        return level.isLoaded(pos);
    }
}
