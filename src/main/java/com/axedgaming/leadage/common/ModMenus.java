package com.axedgaming.leadage.common;

import com.axedgaming.leadage.CreateLeadAge;
import com.axedgaming.leadage.common.menu.DiffusionStationMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModMenus {

    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, CreateLeadAge.MODID);

    public static final DeferredHolder<MenuType<?>, MenuType<DiffusionStationMenu>> DIFFUSION_STATION =
            MENUS.register("diffusion_station", () -> IMenuTypeExtension.create(DiffusionStationMenu::new));

    public static void register(IEventBus bus) {
        MENUS.register(bus);
    }
}
