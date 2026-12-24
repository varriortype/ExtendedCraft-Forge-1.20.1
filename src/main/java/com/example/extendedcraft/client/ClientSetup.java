package com.example.extendedcraft.client;

import com.example.extendedcraft.ExtendedCraft;
import com.example.extendedcraft.init.ModMenuTypes;
import com.example.extendedcraft.screen.ExtendedWorkbenchScreen;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = ExtendedCraft.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> MenuScreens.register(
                ModMenuTypes.EXTENDED_WORKBENCH_MENU.get(), ExtendedWorkbenchScreen::new));
    }
}
