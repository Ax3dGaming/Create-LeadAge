package com.axedgaming.leadage.client;

import com.axedgaming.leadage.LeadAge;
import com.axedgaming.leadage.client.render.LeadSoldierRenderer;
import com.axedgaming.leadage.client.render.blockentity.RadioAnalyserRenderer;
import com.axedgaming.leadage.client.render.blockentity.StainedGlassTableRenderer;
import com.axedgaming.leadage.client.render.layer.MaskingLayer;
import com.axedgaming.leadage.client.screen.DiffusionStationScreen;
import com.axedgaming.leadage.common.ModBlockEntities;
import com.axedgaming.leadage.common.ModBlocks;
import com.axedgaming.leadage.common.ModEntities;
import com.axedgaming.leadage.common.ModMenus;
import com.axedgaming.leadage.common.ModSpriteShifts;
import com.simibubi.create.content.kinetics.base.ShaftRenderer;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(
        modid = LeadAge.MOD_ID,
        value = Dist.CLIENT,
        bus = Mod.EventBusSubscriber.Bus.MOD
)
public class ClientSetup {

    @SubscribeEvent
    public static void addLayers(EntityRenderersEvent.AddLayers event) {
        for (String skin : event.getSkins()) {
            PlayerRenderer renderer = event.getSkin(skin);
            if (renderer != null) {
                renderer.addLayer(new MaskingLayer(renderer));
            }
        }

        System.out.println("MaskingLayer REGISTERED");
    }

    @SubscribeEvent
    @SuppressWarnings("removal")
    public static void clientSetup(FMLClientSetupEvent event) {
        ModSpriteShifts.register();

        event.enqueueWork(() -> {
            ItemBlockRenderTypes.setRenderLayer(
                    ModBlocks.LEAD_GLASS.get(),
                    RenderType.translucent()
            );
        });

        event.enqueueWork(() -> {
            ItemBlockRenderTypes.setRenderLayer(
                    ModBlocks.POLISHED_LEAD_GLASS.get(),
                    RenderType.translucent()
            );
        });

        event.enqueueWork(() -> {
            ItemBlockRenderTypes.setRenderLayer(
                    ModBlocks.TILED_LEAD_GLASS.get(),
                    RenderType.translucent()
            );
        });

        event.enqueueWork(() -> {
            ItemBlockRenderTypes.setRenderLayer(
                    ModBlocks.LEAD_SOLDIER_HEAD.get(),
                    RenderType.cutout()
            );
        });

        event.enqueueWork(() -> {
            ItemBlockRenderTypes.setRenderLayer(
                    ModBlocks.LEAD_BARS.get(),
                    RenderType.cutoutMipped()
            );
            ItemBlockRenderTypes.setRenderLayer(
                    ModBlocks.RADIO.get(),
                    RenderType.translucent()
            );
            ItemBlockRenderTypes.setRenderLayer(
                    ModBlocks.LEAD_ENCASED_COGWHEEL.get(),
                    RenderType.cutoutMipped()
            );
            ItemBlockRenderTypes.setRenderLayer(
                    ModBlocks.LEAD_ENCASED_LARGE_COGWHEEL.get(),
                    RenderType.cutoutMipped()
            );
            ItemBlockRenderTypes.setRenderLayer(
                    ModBlocks.STAINED_GLASS_BASIC.get(),
                    RenderType.translucent()
            );
            ItemBlockRenderTypes.setRenderLayer(
                    ModBlocks.STAINED_GLASS_DIAMOND.get(),
                    RenderType.translucent()
            );
            ItemBlockRenderTypes.setRenderLayer(
                    ModBlocks.STAINED_GLASS_CROSS.get(),
                    RenderType.translucent()
            );
            ItemBlockRenderTypes.setRenderLayer(
                    ModBlocks.STAINED_GLASS_ROSETTE.get(),
                    RenderType.translucent()
            );
            ItemBlockRenderTypes.setRenderLayer(
                    ModBlocks.STAINED_GLASS_CATHEDRAL.get(),
                    RenderType.translucent()
            );
            MenuScreens.register(ModMenus.DIFFUSION_STATION.get(), DiffusionStationScreen::new);
        });
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.LEAD_SOLDIER.get(), LeadSoldierRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.RADIO_ANALYSER_BE.get(),
                RadioAnalyserRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.DIFFUSION_STATION_BE.get(),
                ShaftRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.STAINED_GLASS_TABLE_BE.get(),
                StainedGlassTableRenderer::new);
    }
}