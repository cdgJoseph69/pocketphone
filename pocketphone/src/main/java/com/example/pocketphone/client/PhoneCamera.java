package com.example.pocketphone.client;

import net.minecraft.client.Minecraft;

/**
 * "Photo mode": hides the HUD so you can take a clean screenshot with the normal screenshot key (F2).
 * The HUD comes back a moment after the shot, or after 45 seconds, or if you leave the world.
 */
public final class PhoneCamera {
	private static final int MAX_TICKS = 20 * 45;
	private static final int TICKS_AFTER_SHOT = 10;

	private static boolean active;
	private static boolean hudWasHidden;
	private static int age;
	private static int afterShot = -1;

	private PhoneCamera() {
	}

	public static void start(Minecraft mc) {
		if (active) {
			return;
		}
		active = true;
		age = 0;
		afterShot = -1;
		hudWasHidden = mc.options.hideGui;
		mc.options.hideGui = true;
	}

	public static void tick(Minecraft mc) {
		if (!active) {
			return;
		}
		age++;
		if (mc.player == null || age > MAX_TICKS) {
			stop(mc);
			return;
		}
		if (afterShot >= 0) {
			afterShot--;
			if (afterShot < 0) {
				stop(mc);
			}
			return;
		}
		if (mc.options.keyScreenshot.isDown()) {
			afterShot = TICKS_AFTER_SHOT; // let the game grab the frame first
		}
	}

	private static void stop(Minecraft mc) {
		active = false;
		afterShot = -1;
		mc.options.hideGui = hudWasHidden;
	}
}
