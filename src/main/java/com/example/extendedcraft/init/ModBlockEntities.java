package com.example.extendedcraft.init;

import com.example.extendedcraft.ExtendedCraft;
import com.example.extendedcraft.block.entity.ExtendedWorkbenchBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, ExtendedCraft.MOD_ID);

    public static final RegistryObject<BlockEntityType<ExtendedWorkbenchBlockEntity>> EXTENDED_WORKBENCH =
            BLOCK_ENTITIES.register("extended_workbench",
                    () -> BlockEntityType.Builder.of(ExtendedWorkbenchBlockEntity::new,
                            ModBlocks.EXTENDED_WORKBENCH.get()).build(null));

    public static void register(IEventBus eventBus) {
        BLOCK_ENTITIES.register(eventBus);
    }
}
