package com.axedgaming.leadage.client;

import com.axedgaming.leadage.CreateLeadAge;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = CreateLeadAge.MODID, dist = Dist.CLIENT)
public class CreateLeadAgeClient {

    public CreateLeadAgeClient(ModContainer modContainer) {
        modContainer.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }
}
