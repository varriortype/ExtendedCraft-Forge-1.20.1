package com.example.extendedcraft.init;

import com.example.extendedcraft.ExtendedCraft;
import com.example.extendedcraft.recipe.ExtendedWorkbenchRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModRecipes {
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, ExtendedCraft.MOD_ID);

    public static final DeferredRegister<RecipeType<?>> TYPES =
            DeferredRegister.create(ForgeRegistries.RECIPE_TYPES, ExtendedCraft.MOD_ID);

    public static final RegistryObject<RecipeSerializer<ExtendedWorkbenchRecipe>> EXTENDED_WORKBENCH_SERIALIZER =
            SERIALIZERS.register("extended_crafting", ExtendedWorkbenchRecipe.Serializer::new);

    public static final RegistryObject<RecipeType<ExtendedWorkbenchRecipe>> EXTENDED_WORKBENCH_TYPE =
            TYPES.register("extended_crafting", () -> ExtendedWorkbenchRecipe.Type.INSTANCE);

    public static void register(IEventBus eventBus) {
        SERIALIZERS.register(eventBus);
        TYPES.register(eventBus);
    }
}
