package com.axedgaming.leadage.common;

import com.axedgaming.leadage.LeadAge;
import com.axedgaming.leadage.common.menu.DiffusionStationMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModMenus {

    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(ForgeRegistries.MENU_TYPES, LeadAge.MOD_ID);

    public static final RegistryObject<MenuType<DiffusionStationMenu>> DIFFUSION_STATION =
            MENUS.register("diffusion_station", () -> IForgeMenuType.create(DiffusionStationMenu::new));

    public static void register() {}
}
