package com.example.extendedcraft.init;

import com.example.extendedcraft.ExtendedCraft;
import com.example.extendedcraft.item.CustomActionItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, ExtendedCraft.MOD_ID);

    public static final RegistryObject<Item> AETHER_CATALYST = ITEMS.register("aether_catalyst",
            () -> new CustomActionItem(new Item.Properties().stacksTo(16)));

    public static final RegistryObject<Item> VOID_RELIC = ITEMS.register("void_relic",
            () -> new CustomActionItem(new Item.Properties().stacksTo(1)));

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
