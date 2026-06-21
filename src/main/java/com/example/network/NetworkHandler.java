package com.example.network;

import com.example.component.ModComponents.CardType;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;

/**
 * 网络包发送器
 */
public class NetworkHandler {

    /**
     * 发送卡牌使用动画包给客户端
     */
    public static void sendCardUsePacket(ServerPlayerEntity player, CardType cardType) {
        CardUsePayload payload = new CardUsePayload(cardType);
        ServerPlayNetworking.send(player, payload);
    }
}