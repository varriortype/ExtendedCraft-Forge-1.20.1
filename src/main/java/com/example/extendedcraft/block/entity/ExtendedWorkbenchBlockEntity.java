package com.example.extendedcraft.block.entity;

import com.example.extendedcraft.init.ModBlockEntities;
import com.example.extendedcraft.recipe.ExtendedWorkbenchRecipe;
import com.example.extendedcraft.screen.ExtendedWorkbenchMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.items.ItemStackHandler;

import java.util.Optional;

public class ExtendedWorkbenchBlockEntity extends BlockEntity implements MenuProvider {

    public static final int GRID_SIZE = 5;
    public static final int INPUT_SLOTS = GRID_SIZE * GRID_SIZE; // 0..24
    public static final int RESULT_SLOT = INPUT_SLOTS;           // 25
    public static final int TOTAL_SLOTS = INPUT_SLOTS + 1;

    /** Не пересчитываем рецепт, пока ингредиенты списываются по одному. */
    private boolean consuming;

    private final ItemStackHandler itemHandler = new ItemStackHandler(TOTAL_SLOTS) {
        @Override
        protected void onContentsChanged(int slot) {
            inventoryChanged(slot);
        }
    };

    public ExtendedWorkbenchBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.EXTENDED_WORKBENCH.get(), pos, state);
    }

    public ItemStackHandler getItemHandler() {
        return itemHandler;
    }

    public void inventoryChanged(int slot) {
        setChanged();
        if (slot != RESULT_SLOT && !consuming) {
            updateCraftingResult();
        }
    }

    /** Копия сетки 5x5 в виде контейнера для RecipeManager. */
    private SimpleContainer createGridContainer() {
        SimpleContainer container = new SimpleContainer(INPUT_SLOTS);
        for (int slot = 0; slot < INPUT_SLOTS; slot++) {
            container.setItem(slot, itemHandler.getStackInSlot(slot).copy());
        }
        return container;
    }

    private Optional<ExtendedWorkbenchRecipe> findRecipe(SimpleContainer grid) {
        if (level == null) {
            return Optional.empty();
        }
        return level.getRecipeManager().getRecipeFor(ExtendedWorkbenchRecipe.Type.INSTANCE, grid, level);
    }

    private ItemStack computeResult() {
        if (level == null) {
            return ItemStack.EMPTY;
        }
        SimpleContainer grid = createGridContainer();
        return findRecipe(grid)
                .map(recipe -> recipe.assemble(grid, level.registryAccess()))
                .orElse(ItemStack.EMPTY);
    }

    public void updateCraftingResult() {
        if (level == null || level.isClientSide()) {
            return;
        }
        itemHandler.setStackInSlot(RESULT_SLOT, computeResult());
    }

    /** Защита от устаревшего результата (например, после /reload). Только сервер. */
    public boolean hasValidResult() {
        ItemStack current = itemHandler.getStackInSlot(RESULT_SLOT);
        boolean valid = !current.isEmpty() && ItemStack.matches(current, computeResult());
        if (!valid) {
            updateCraftingResult();
        }
        return valid;
    }

    /** Списывает по 1 ингредиенту из занятых слотов и пересчитывает результат. */
    public void consumeIngredients(Player player) {
        if (level == null || level.isClientSide()) {
            return;
        }
        SimpleContainer grid = createGridContainer();
        Optional<ExtendedWorkbenchRecipe> recipe = findRecipe(grid);
        if (recipe.isEmpty()) {
            updateCraftingResult();
            return;
        }
        // Пустые вёдра, бутылки и т.п.
        NonNullList<ItemStack> remaining = recipe.get().getRemainingItems(grid);

        consuming = true;
        for (int slot = 0; slot < INPUT_SLOTS; slot++) {
            if (itemHandler.getStackInSlot(slot).isEmpty()) {
                continue;
            }
            itemHandler.extractItem(slot, 1, false);

            ItemStack leftover = remaining.get(slot);
            if (leftover.isEmpty()) {
                continue;
            }
            if (itemHandler.getStackInSlot(slot).isEmpty()) {
                itemHandler.setStackInSlot(slot, leftover);
            } else if (!player.getInventory().add(leftover)) {
                player.drop(leftover, false);
            }
        }
        consuming = false;
        updateCraftingResult();
    }

    /** Выбрасывает только сетку 5x5. Результат - это предпросмотр, его выбрасывать нельзя (дюп). */
    public void dropInputs() {
        if (level == null || level.isClientSide()) {
            return;
        }
        for (int slot = 0; slot < INPUT_SLOTS; slot++) {
            ItemStack stack = itemHandler.getStackInSlot(slot).copy();
            if (!stack.isEmpty()) {
                itemHandler.setStackInSlot(slot, ItemStack.EMPTY);
                Containers.dropItemStack(level,
                        worldPosition.getX(), worldPosition.getY() + 1, worldPosition.getZ(), stack);
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("Inventory", itemHandler.serializeNBT());
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        itemHandler.deserializeNBT(tag.getCompound("Inventory"));
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.extendedcraft.extended_workbench");
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        updateCraftingResult();
        return new ExtendedWorkbenchMenu(containerId, playerInventory, this);
    }
}
