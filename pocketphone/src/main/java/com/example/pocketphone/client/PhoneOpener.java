package com.example.pocketphone.client;

import net.minecraft.client.Minecraft;

/** The only class the common code touches, so a dedicated server never loads the screen. */
public final class PhoneOpener {
	private PhoneOpener() {
	}

	public static void open() {
		// Since 26.2 screens are opened through Gui. (Minecraft#setScreenAndShow also exists but forces an extra frame.)
		Minecraft.getInstance().gui.setScreen(new PhoneScreen());
	}
}
