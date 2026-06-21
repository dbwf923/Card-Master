package com.example;

import com.example.component.ModComponents;
import com.example.item.ModItems;
import com.example.network.CardUsePayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;

import net.minecraft.util.Identifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CardMaster implements ModInitializer {
	public static final String MOD_ID = "card-master";

	// This logger is used to write text to the console and the log file.
	// It is considered best practice to use your mod id as the logger's name.
	// That way, it's clear which mod wrote info, warnings, and errors.
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		// This code runs as soon as Minecraft is in a mod-load-ready state.
		// However, some things (like resources) may still be uninitialized.
		// Proceed with mild caution.

		LOGGER.info("Initializing Card Master mod!");

		// 初始化数据组件
		ModComponents.initialize();

		// 初始化物品
		ModItems.initialize();

		// 注册网络包
		registerNetworking();
	}

	/**
	 * 注册网络包
	 */
	private void registerNetworking() {
		// 注册服务器到客户端的网络包
		PayloadTypeRegistry.playS2C().register(CardUsePayload.ID, CardUsePayload.CODEC);
	}

	public static Identifier id(String path) {
		return Identifier.of(MOD_ID, path);
	}
}
