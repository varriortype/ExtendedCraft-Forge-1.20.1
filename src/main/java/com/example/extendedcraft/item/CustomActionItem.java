package com.example.extendedcraft.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Заготовка предмета с пользовательским действием.
 *
 * Сейчас все методы безопасны и ничего не меняют в мире.
 * Чтобы дать разным предметам разную логику, создай наследника
 * (например, VoidRelicItem extends CustomActionItem), переопредели нужные
 * методы и укажи новый класс при регистрации в ModItems.
 *
 * Изменения мира, здоровья, инвентаря и эффектов делай только на сервере.
 */
public class CustomActionItem extends Item {

    private static final String TOOLTIP_KEY = "tooltip.extendedcraft.not_implemented";

    public CustomActionItem(Item.Properties properties) {
        super(properties);
    }

    /** ПКМ в воздух (а также по блоку, если useOn и сам блок вернули PASS). */
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (!level.isClientSide()) {
            // TODO: серверная логика ПКМ (эффекты, телепорт, спавн сущностей и т.д.)
        }

        // TODO: когда действие будет готово, верни на обеих сторонах
        //       InteractionResultHolder.sidedSuccess(stack, level.isClientSide())
        return InteractionResultHolder.pass(stack);
    }

    /** ПКМ по блоку. */
    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();

        if (!level.isClientSide()) {
            // TODO: серверная логика ПКМ по блоку.
            // context.getClickedPos()   - позиция блока
            // context.getClickedFace()  - сторона блока
            // context.getPlayer()       - игрок (может быть null!)
            // context.getItemInHand()   - стак предмета
        }

        // TODO: после реализации верни InteractionResult.sidedSuccess(level.isClientSide())
        return InteractionResult.PASS;
    }

    /** Удар этим предметом по живой сущности. */
    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (!attacker.level().isClientSide()) {
            // TODO: логика при ударе (эффект на target, поджог, отбрасывание и т.д.)
        }

        // TODO: верни true, если действие выполнено (засчитывается статистика использования)
        return false;
    }

    /**
     * Вызывается каждый тик, пока предмет лежит в инвентаре игрока.
     * isSelected == true, если предмет выбран в основной руке.
     */
    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (!level.isClientSide()) {
            // TODO: пассивный эффект. Чтобы не выполнять его 20 раз в секунду:
            // if (entity.tickCount % 20 == 0) { ... }
        }
    }

    /** Подсказка под названием предмета. */
    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        // TODO: замени ключ на описание настоящей способности
        tooltip.add(Component.translatable(TOOLTIP_KEY).withStyle(ChatFormatting.GRAY));
        super.appendHoverText(stack, level, tooltip, flag);
    }
}
