package com.example.extendedcraft;

import com.example.extendedcraft.init.ModBlockEntities;
import com.example.extendedcraft.init.ModBlocks;
import com.example.extendedcraft.init.ModCreativeTabs;
import com.example.extendedcraft.init.ModItems;
import com.example.extendedcraft.init.ModMenuTypes;
import com.example.extendedcraft.init.ModRecipes;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(ExtendedCraft.MOD_ID)
public class ExtendedCraft {
    public static final String MOD_ID = "extendedcraft";

    public ExtendedCraft() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        ModBlocks.register(modEventBus);
        ModItems.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        ModMenuTypes.register(modEventBus);
        ModRecipes.register(modEventBus);
        ModCreativeTabs.register(modEventBus);
    }
}
