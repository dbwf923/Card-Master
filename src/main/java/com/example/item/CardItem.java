package com.example.item;

import com.example.component.ModComponents;
import com.example.component.ModComponents.CardType;
import com.example.network.NetworkHandler;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.CustomModelDataComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

import java.util.Random;

/**
 * 自定义卡牌物品类
 */
public class CardItem extends Item {

    private static final Random RANDOM = new Random();
    private static final int EFFECT_DURATION = 200; // 10秒 = 200 ticks
    private static final int COOLDOWN_DURATION = 500; // 25秒 = 500 ticks

    public CardItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);

        // 客户端不处理逻辑
        if (world.isClient()) {
            return TypedActionResult.pass(stack);
        }

        // 检查冷却
        if (user.getItemCooldownManager().isCoolingDown(this)) {
            return TypedActionResult.pass(stack);
        }

        CardType currentType = stack.getOrDefault(ModComponents.CARD_TYPE, CardType.NONE);

        if (currentType == CardType.NONE) {
            // 随机抽取卡牌
            CardType newType = randomCardType();
            stack.set(ModComponents.CARD_TYPE, newType);
            updateModelData(stack, newType);
            return TypedActionResult.success(stack);
        }

        // 使用卡牌，给予药水效果
        applyEffect(user, currentType);
        user.getItemCooldownManager().set(this, COOLDOWN_DURATION);
        stack.set(ModComponents.CARD_TYPE, CardType.NONE);
        updateModelData(stack, CardType.NONE);

        // 发送网络包给客户端，触发动画效果
        if (user instanceof ServerPlayerEntity serverPlayer) {
            NetworkHandler.sendCardUsePacket(serverPlayer, currentType);
        }

        return TypedActionResult.success(stack);
    }

    @Override
    public void inventoryTick(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
        // 只在服务器端处理
        if (world.isClient()) {
            return;
        }

        // 只处理玩家实体
        if (!(entity instanceof PlayerEntity player)) {
            return;
        }

        // 检查冷却状态
        if (!player.getItemCooldownManager().isCoolingDown(this)) {
            CardType currentType = stack.getOrDefault(ModComponents.CARD_TYPE, CardType.NONE);

            // 如果冷却结束且没有卡牌，自动抽取
            if (currentType == CardType.NONE) {
                CardType newType = randomCardType();
                stack.set(ModComponents.CARD_TYPE, newType);
                updateModelData(stack, newType);
            }
        }
    }

    /**
     * 随机抽取卡牌类型
     */
    private CardType randomCardType() {
        CardType[] types = {CardType.DIAMONDS, CardType.HEARTS, CardType.PLUM_BLOSSOM, CardType.SPADES};
        return types[RANDOM.nextInt(types.length)];
    }

    /**
     * 给予药水效果
     */
    private void applyEffect(PlayerEntity player, CardType cardType) {
        StatusEffectInstance effect = null;

        switch (cardType) {
            case DIAMONDS:
                // 抗火
                effect = new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, EFFECT_DURATION, 0, false, true, true);
                break;
            case HEARTS:
                // 生命恢复 V
                effect = new StatusEffectInstance(StatusEffects.REGENERATION, EFFECT_DURATION, 4, false, true, true);
                break;
            case PLUM_BLOSSOM:
                // 力量 V
                effect = new StatusEffectInstance(StatusEffects.STRENGTH, EFFECT_DURATION, 4, false, true, true);
                break;
            case SPADES:
                // 抗性提升 V
                effect = new StatusEffectInstance(StatusEffects.RESISTANCE, EFFECT_DURATION, 4, false, true, true);
                break;
        }

        if (effect != null) {
            player.addStatusEffect(effect);
        }
    }

    /**
     * 更新模型数据以切换纹理
     */
    private void updateModelData(ItemStack stack, CardType cardType) {
        stack.set(DataComponentTypes.CUSTOM_MODEL_DATA, new CustomModelDataComponent(cardType.getModelData()));
    }
}