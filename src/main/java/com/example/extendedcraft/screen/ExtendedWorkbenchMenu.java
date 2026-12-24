package com.example.extendedcraft.screen;

import com.example.extendedcraft.block.entity.ExtendedWorkbenchBlockEntity;
import com.example.extendedcraft.init.ModBlocks;
import com.example.extendedcraft.init.ModMenuTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.items.SlotItemHandler;

public class ExtendedWorkbenchMenu extends AbstractContainerMenu {

    // Индексы слотов меню
    private static final int GRID_END = ExtendedWorkbenchBlockEntity.INPUT_SLOTS; // 25
    public static final int RESULT_INDEX = ExtendedWorkbenchBlockEntity.RESULT_SLOT; // 25
    private static final int INV_START = RESULT_INDEX + 1;   // 26
    private static final int HOTBAR_START = INV_START + 27;  // 53
    private static final int HOTBAR_END = HOTBAR_START + 9;  // 62

    private final ExtendedWorkbenchBlockEntity blockEntity;
    private final ContainerLevelAccess access;

    /** Клиентский конструктор (вызывается через IForgeMenuType). */
    public ExtendedWorkbenchMenu(int containerId, Inventory playerInventory, FriendlyByteBuf data) {
        this(containerId, playerInventory, readBlockEntity(playerInventory, data));
    }

    /** Серверный конструктор. */
    public ExtendedWorkbenchMenu(int containerId, Inventory playerInventory,
                                 ExtendedWorkbenchBlockEntity blockEntity) {
        super(ModMenuTypes.EXTENDED_WORKBENCH_MENU.get(), containerId);
        this.blockEntity = blockEntity;
        this.access = ContainerLevelAccess.create(playerInventory.player.level(), blockEntity.getBlockPos());

        // Сетка 5x5: слоты 0..24
        for (int row = 0; row < ExtendedWorkbenchBlockEntity.GRID_SIZE; row++) {
            for (int col = 0; col < ExtendedWorkbenchBlockEntity.GRID_SIZE; col++) {
                int slot = col + row * ExtendedWorkbenchBlockEntity.GRID_SIZE;
                addSlot(new SlotItemHandler(blockEntity.getItemHandler(), slot, 26 + col * 18, 18 + row * 18) {
                    @Override
                    public void setChanged() {
                        super.setChanged();
                        blockEntity.inventoryChanged(slot);
                    }
                });
            }
        }

        // Результат: слот 25, только забрать
        addSlot(new SlotItemHandler(blockEntity.getItemHandler(), RESULT_INDEX, 146, 54) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }

            @Override
            public boolean mayPickup(Player player) {
                return hasItem() && (player.level().isClientSide() || blockEntity.hasValidResult());
            }

            /** Результат забирается только целиком (правый клик и Q не делят стак). */
            @Override
            public ItemStack remove(int amount) {
                return super.remove(getItem().getCount());
            }

            @Override
            public void onTake(Player player, ItemStack stack) {
                stack.onCraftedBy(player.level(), player, stack.getCount());
                blockEntity.consumeIngredients(player);
                super.onTake(player, stack);
            }
        });

        // Основной инвентарь игрока (27 слотов)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 124 + row * 18));
            }
        }

        // Хотбар (9 слотов)
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInventory, col, 8 + col * 18, 182));
        }
    }

    private static ExtendedWorkbenchBlockEntity readBlockEntity(Inventory inventory, FriendlyByteBuf data) {
        BlockEntity be = inventory.player.level().getBlockEntity(data.readBlockPos());
        if (be instanceof ExtendedWorkbenchBlockEntity workbench) {
            return workbench;
        }
        throw new IllegalStateException("Extended Workbench BlockEntity not found");
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, ModBlocks.EXTENDED_WORKBENCH.get());
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }

        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();

        if (index == RESULT_INDEX) {
            // Крафтим, только если результат помещается целиком
            if (!slot.mayPickup(player) || !fitsInPlayerInventory(original)) {
                return ItemStack.EMPTY;
            }
            if (!moveItemStackTo(original.copy(), INV_START, HOTBAR_END, true)) {
                return ItemStack.EMPTY;
            }
            slot.set(ItemStack.EMPTY);
            slot.onTake(player, original.copy());
            // Ванильный код повторит вызов, пока в слоте появляется тот же предмет
            return original;
        }

        if (index < GRID_END) {
            if (!moveItemStackTo(stack, INV_START, HOTBAR_END, false)) {
                return ItemStack.EMPTY;
            }
        } else if (!moveItemStackTo(stack, 0, GRID_END, false)) {
            boolean moved = index < HOTBAR_START
                    ? moveItemStackTo(stack, HOTBAR_START, HOTBAR_END, false)
                    : moveItemStackTo(stack, INV_START, HOTBAR_START, false);
            if (!moved) {
                return ItemStack.EMPTY;
            }
        }

        if (stack.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }

        if (stack.getCount() == original.getCount()) {
            return ItemStack.EMPTY;
        }
        slot.onTake(player, stack);
        return original;
    }

    private boolean fitsInPlayerInventory(ItemStack stack) {
        int space = 0;
        for (int i = INV_START; i < HOTBAR_END; i++) {
            Slot target = slots.get(i);
            ItemStack existing = target.getItem();
            if (existing.isEmpty()) {
                space += target.getMaxStackSize(stack);
            } else if (ItemStack.isSameItemSameTags(existing, stack)) {
                space += Math.max(0, target.getMaxStackSize(stack) - existing.getCount());
            }
        }
        return space >= stack.getCount();
    }

    /** Двойной клик не должен забирать предметы из слота результата. */
    @Override
    public boolean canTakeItemForPickAll(ItemStack stack, Slot slot) {
        return slot.index != RESULT_INDEX && super.canTakeItemForPickAll(stack, slot);
    }

    /** При закрытии GUI содержимое сетки выпадает в мир. */
    @Override
    public void removed(Player player) {
        super.removed(player);
        if (player.level().isClientSide()) {
            return;
        }
        boolean usedByOthers = player.level().players().stream().anyMatch(other ->
                other != player
                        && other.containerMenu instanceof ExtendedWorkbenchMenu menu
                        && menu.blockEntity == this.blockEntity);
        if (!usedByOthers) {
            blockEntity.dropInputs();
        }
    }
}
