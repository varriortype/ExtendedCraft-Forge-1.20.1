package com.example.extendedcraft.recipe;

import com.example.extendedcraft.init.ModRecipes;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class ExtendedWorkbenchRecipe implements Recipe<SimpleContainer> {

    public static final int SIZE = 5;
    public static final int SLOTS = SIZE * SIZE;

    private final ResourceLocation id;
    private final NonNullList<Ingredient> ingredients; // всегда 25, пустые = Ingredient.EMPTY
    private final ItemStack result;

    public ExtendedWorkbenchRecipe(ResourceLocation id, NonNullList<Ingredient> ingredients, ItemStack result) {
        this.id = id;
        this.ingredients = ingredients;
        this.result = result;
    }

    @Override
    public boolean matches(SimpleContainer container, Level level) {
        if (container.getContainerSize() < SLOTS) {
            return false;
        }
        for (int slot = 0; slot < SLOTS; slot++) {
            // Ingredient.EMPTY совпадает только с пустым слотом
            if (!ingredients.get(slot).test(container.getItem(slot))) {
                return false;
            }
        }
        return true;
    }

    @Override
    public ItemStack assemble(SimpleContainer container, RegistryAccess registryAccess) {
        return result.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width >= SIZE && height >= SIZE;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess registryAccess) {
        return result.copy();
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        return ingredients;
    }

    /** Исключает рецепт из ванильной книги рецептов (иначе в логе будут предупреждения). */
    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.EXTENDED_WORKBENCH_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return Type.INSTANCE;
    }

    public static class Type implements RecipeType<ExtendedWorkbenchRecipe> {
        public static final Type INSTANCE = new Type();

        private Type() {
        }

        @Override
        public String toString() {
            return "extendedcraft:extended_crafting";
        }
    }

    public static class Serializer implements RecipeSerializer<ExtendedWorkbenchRecipe> {

        @Override
        public ExtendedWorkbenchRecipe fromJson(ResourceLocation id, JsonObject json) {
            Map<Character, Ingredient> key = new HashMap<>();
            for (Map.Entry<String, JsonElement> entry : GsonHelper.getAsJsonObject(json, "key").entrySet()) {
                String symbol = entry.getKey();
                if (symbol.length() != 1 || symbol.equals(" ")) {
                    throw new JsonSyntaxException("Invalid key symbol: '" + symbol + "'");
                }
                key.put(symbol.charAt(0), Ingredient.fromJson(entry.getValue()));
            }

            JsonArray pattern = GsonHelper.getAsJsonArray(json, "pattern");
            if (pattern.size() != SIZE) {
                throw new JsonSyntaxException("Pattern must have exactly 5 rows");
            }

            NonNullList<Ingredient> ingredients = NonNullList.withSize(SLOTS, Ingredient.EMPTY);
            Set<Character> unused = new HashSet<>(key.keySet());
            boolean hasIngredient = false;

            for (int row = 0; row < SIZE; row++) {
                String line = GsonHelper.convertToString(pattern.get(row), "pattern[" + row + "]");
                if (line.length() != SIZE) {
                    throw new JsonSyntaxException("Each pattern row must be exactly 5 characters");
                }
                for (int col = 0; col < SIZE; col++) {
                    char symbol = line.charAt(col);
                    if (symbol == ' ') {
                        continue;
                    }
                    Ingredient ingredient = key.get(symbol);
                    if (ingredient == null) {
                        throw new JsonSyntaxException("Undefined pattern symbol: '" + symbol + "'");
                    }
                    ingredients.set(col + row * SIZE, ingredient);
                    unused.remove(symbol);
                    hasIngredient = true;
                }
            }

            if (!hasIngredient) {
                throw new JsonSyntaxException("Pattern is empty");
            }
            if (!unused.isEmpty()) {
                throw new JsonSyntaxException("Unused key symbols: " + unused);
            }

            ItemStack result = ShapedRecipe.itemStackFromJson(GsonHelper.getAsJsonObject(json, "result"));
            return new ExtendedWorkbenchRecipe(id, ingredients, result);
        }

        @Nullable
        @Override
        public ExtendedWorkbenchRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
            NonNullList<Ingredient> ingredients = NonNullList.withSize(SLOTS, Ingredient.EMPTY);
            for (int slot = 0; slot < SLOTS; slot++) {
                ingredients.set(slot, Ingredient.fromNetwork(buffer));
            }
            ItemStack result = buffer.readItem();
            return new ExtendedWorkbenchRecipe(id, ingredients, result);
        }

        @Override
        public void toNetwork(FriendlyByteBuf buffer, ExtendedWorkbenchRecipe recipe) {
            for (Ingredient ingredient : recipe.ingredients) {
                ingredient.toNetwork(buffer);
            }
            buffer.writeItem(recipe.result);
        }
    }
}
