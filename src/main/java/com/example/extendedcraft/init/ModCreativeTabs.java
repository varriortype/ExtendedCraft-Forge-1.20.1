package com.example.extendedcraft.init;

import com.example.extendedcraft.ExtendedCraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ExtendedCraft.MOD_ID);

    public static final RegistryObject<CreativeModeTab> EXTENDED_CRAFT_TAB = CREATIVE_TABS.register("main_tab",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("creativetab.extendedcraft.main_tab"))
                    .icon(() -> new ItemStack(Items.CRAFTING_TABLE))
                    .displayItems((parameters, output) -> {
                        output.accept(ModBlocks.EXTENDED_WORKBENCH.get());

                        // Блоки
                        output.accept(ModBlocks.AETHER_STONE.get());
                        output.accept(ModBlocks.VOID_BRICK.get());
                        output.accept(ModBlocks.SOLAR_TILE.get());
                        output.accept(ModBlocks.LUNAR_PLANKS.get());
                        output.accept(ModBlocks.CRIMSON_ALLOY_BLOCK.get());
                        output.accept(ModBlocks.OBSIDIAN_GLASS.get());
                        output.accept(ModBlocks.RUNIC_PILLAR.get());
                        output.accept(ModBlocks.CELESTIAL_MARBLE.get());
                        output.accept(ModBlocks.NETHER_CORE_BLOCK.get());
                        output.accept(ModBlocks.EMERALD_MESH.get());

                        // Предметы
                        output.accept(ModItems.AETHER_CATALYST.get());
                        output.accept(ModItems.VOID_RELIC.get());
                    })
                    .build());

    public static void register(IEventBus eventBus) {
        CREATIVE_TABS.register(eventBus);
    }
}
