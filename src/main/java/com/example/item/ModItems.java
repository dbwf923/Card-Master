package com.example.item;

import com.example.CardMaster;
import com.example.component.ModComponents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;

/**
 * 物品注册类
 */
public class ModItems {

    /**
     * 注册卡牌物品
     */
    public static final Item CARD = Registry.register(
            Registries.ITEM,
            Identifier.of(CardMaster.MOD_ID, "card"),
            new CardItem(new Item.Settings()
                    .maxCount(1)
                    .rarity(Rarity.UNCOMMON)
                    .component(ModComponents.CARD_TYPE, ModComponents.CardType.NONE))
    );

    /**
     * 初始化物品
     */
    public static void initialize() {
        CardMaster.LOGGER.info("Registering items for {}", CardMaster.MOD_ID);

        // 添加到创造模式标签页（武器/战斗分类）
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT)
                .register((itemGroup) -> itemGroup.add(new ItemStack(CARD)));
    }
}