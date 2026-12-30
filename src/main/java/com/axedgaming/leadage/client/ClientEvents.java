package com.axedgaming.leadage.client;

import com.axedgaming.leadage.CreateLeadAge;
import com.axedgaming.leadage.client.render.LeadSoldierRenderer;
import com.axedgaming.leadage.client.render.layer.MaskingLayer;
import com.axedgaming.leadage.common.ModAttachments;
import com.axedgaming.leadage.common.ModEntities;
import com.axedgaming.leadage.common.ModSpriteShifts;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RenderNameTagEvent;
import net.neoforged.neoforge.common.util.TriState;

@EventBusSubscriber(modid = CreateLeadAge.MODID, value = Dist.CLIENT)
public final class ClientEvents {

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        ModSpriteShifts.register();
    }

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.LEAD_SOLDIER.get(), LeadSoldierRenderer::new);
    }

    @SubscribeEvent
    public static void onAddLayers(EntityRenderersEvent.AddLayers event) {
        for (PlayerSkin.Model skin : event.getSkins()) {
            if (event.getSkin(skin) instanceof PlayerRenderer renderer) {
                renderer.addLayer(new MaskingLayer(renderer));
            }
        }
        CreateLeadAge.LOGGER.debug("MaskingLayer registered on player renderers.");
    }

    @SubscribeEvent
    public static void onRenderNameTag(RenderNameTagEvent event) {
        if (event.getEntity() instanceof Player player && player.getData(ModAttachments.MASKED)) {
            event.setCanRender(TriState.FALSE);
        }
    }

    private ClientEvents() {}
}
