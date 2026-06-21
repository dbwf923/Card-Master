package com.example.network;

import com.example.CardMaster;
import com.example.component.ModComponents.CardType;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/**
 * 卡牌使用网络包载荷
 */
public record CardUsePayload(CardType cardType) implements CustomPayload {

    public static final Identifier CARD_USE_ID = Identifier.of(CardMaster.MOD_ID, "card_use");
    public static final CustomPayload.Id<CardUsePayload> ID = new CustomPayload.Id<>(CARD_USE_ID);

    // 使用 PacketCodec 来序列化/反序列化数据包
    public static final PacketCodec<PacketByteBuf, CardUsePayload> CODEC = PacketCodec.tuple(
            PacketCodecs.INTEGER, CardUsePayload::cardTypeOrdinal,
            CardUsePayload::new
    );

    // 辅助方法：将 CardType 转换为整数
    private static int cardTypeOrdinal(CardUsePayload payload) {
        return payload.cardType.ordinal();
    }

    // 辅助构造方法：从整数创建 CardUsePayload
    private CardUsePayload(int ordinal) {
        this(CardType.values()[ordinal]);
    }

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}