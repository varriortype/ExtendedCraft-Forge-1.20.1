package com.example.extendedcraft.init;

import com.example.extendedcraft.ExtendedCraft;
import com.example.extendedcraft.screen.ExtendedWorkbenchMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModMenuTypes {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(ForgeRegistries.MENU_TYPES, ExtendedCraft.MOD_ID);

    public static final RegistryObject<MenuType<ExtendedWorkbenchMenu>> EXTENDED_WORKBENCH_MENU =
            MENUS.register("extended_workbench",
                    () -> IForgeMenuType.create(ExtendedWorkbenchMenu::new));

    public static void register(IEventBus eventBus) {
        MENUS.register(eventBus);
    }
}
