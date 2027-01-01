package com.axedgaming.leadage.common.handlers.radio;

import com.axedgaming.leadage.CreateLeadAge;
import com.axedgaming.leadage.common.blocks.entity.RadioAnalyserBlockEntity;
import com.axedgaming.leadage.common.blocks.entity.RadioBlockEntity;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@EventBusSubscriber(modid = CreateLeadAge.MODID)
public final class RadioWorldRegistry {

    private static final Map<ServerLevel, Set<RadioBlockEntity>> RADIOS = new HashMap<>();
    private static final Map<ServerLevel, Set<RadioAnalyserBlockEntity>> ANALYSERS = new HashMap<>();

    private RadioWorldRegistry() {}

    public static void addRadio(ServerLevel level, RadioBlockEntity be) {
        RADIOS.computeIfAbsent(level, l -> new HashSet<>()).add(be);
    }

    public static void removeRadio(ServerLevel level, RadioBlockEntity be) {
        Set<RadioBlockEntity> set = RADIOS.get(level);
        if (set != null) {
            set.remove(be);
        }
    }

    public static Set<RadioBlockEntity> getRadios(ServerLevel level) {
        return RADIOS.getOrDefault(level, Collections.emptySet());
    }

    public static void addAnalyser(ServerLevel level, RadioAnalyserBlockEntity be) {
        ANALYSERS.computeIfAbsent(level, l -> new HashSet<>()).add(be);
    }

    public static void removeAnalyser(ServerLevel level, RadioAnalyserBlockEntity be) {
        Set<RadioAnalyserBlockEntity> set = ANALYSERS.get(level);
        if (set != null) {
            set.remove(be);
        }
    }

    public static Set<RadioAnalyserBlockEntity> getAnalysers(ServerLevel level) {
        return ANALYSERS.getOrDefault(level, Collections.emptySet());
    }

    @SubscribeEvent
    public static void onLevelUnload(LevelEvent.Unload event) {
        if (event.getLevel() instanceof ServerLevel serverLevel) {
            RADIOS.remove(serverLevel);
            ANALYSERS.remove(serverLevel);
        }
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        RADIOS.clear();
        ANALYSERS.clear();
    }
}
