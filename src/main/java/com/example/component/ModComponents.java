package com.example.component;

import com.example.CardMaster;
import com.mojang.serialization.Codec;
import net.minecraft.component.ComponentType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

/**
 * 注册自定义数据组件来存储卡牌状态
 */
public class ModComponents {

    /**
     * 卡牌类型枚举
     */
    public enum CardType {
        NONE(0, "none"),
        DIAMONDS(1, "diamonds"),
        HEARTS(2, "hearts"),
        PLUM_BLOSSOM(3, "plum_blossom"),
        SPADES(4, "spades");

        private final int modelData;
        private final String name;

        CardType(int modelData, String name) {
            this.modelData = modelData;
            this.name = name;
        }

        public int getModelData() {
            return modelData;
        }

        public String getName() {
            return name;
        }

        public static CardType fromModelData(int modelData) {
            for (CardType type : values()) {
                if (type.modelData == modelData) {
                    return type;
                }
            }
            return NONE;
        }
    }

    /**
     * 卡牌类型数据组件
     */
    public static final ComponentType<CardType> CARD_TYPE = Registry.register(
            Registries.DATA_COMPONENT_TYPE,
            Identifier.of(CardMaster.MOD_ID, "card_type"),
            ComponentType.<CardType>builder()
                    .codec(Codec.INT.xmap(CardType::fromModelData, CardType::getModelData))
                    .build()
    );

    /**
     * 初始化数据组件
     */
    public static void initialize() {
        CardMaster.LOGGER.info("Registering data components for {}", CardMaster.MOD_ID);
    }
}