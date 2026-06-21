package com.example.client;

import com.example.network.CardUsePayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

/**
 * 卡牌使用网络包接收器
 */
public class CardUsePacketReceiver {

    /**
     * 注册网络包接收器
     */
    public static void register() {
        // 注册客户端接收器
        ClientPlayNetworking.registerGlobalReceiver(CardUsePayload.ID, (CardUsePayload payload, ClientPlayNetworking.Context context) -> {
            // 触发卡牌显示动画
            // 网络包接收器已经在客户端主线程中执行，不需要额外的 execute()
            CardOverlayRenderer.triggerDisplay(payload.cardType());
        });
    }
}