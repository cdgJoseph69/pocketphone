package com.example.pocketphone.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public class PocketPhoneClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		PhoneStorage.load();
		ChatCapture.register();
		ClientTickEvents.END_CLIENT_TICK.register(PhoneCamera::tick);
	}
}
