package com.example.client;

import net.fabricmc.api.ClientModInitializer;

/**
 * 客户端初始化类
 */
public class CardMasterClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        // 注册卡牌覆盖层渲染器
        CardOverlayRenderer.register();

        // 注册网络包接收器
        CardUsePacketReceiver.register();
    }
}