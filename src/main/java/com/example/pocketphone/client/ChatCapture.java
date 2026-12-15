package com.example.pocketphone.client;

import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;

/**
 * Listens for vanilla whisper messages ("X whispers to you: ..." and "You whisper to X: ...")
 * so the Messages app can keep a history. If this file gives you trouble, delete it and the
 * ChatCapture.register() call in PocketPhoneClient: sending still works, only history is lost.
 */
public final class ChatCapture {
	private static final String INCOMING = "commands.message.display.incoming";
	private static final String OUTGOING = "commands.message.display.outgoing";

	private ChatCapture() {
	}

	public static void register() {
		ClientReceiveMessageEvents.GAME.register((message, overlay) -> handle(message));
	}

	private static void handle(Component message) {
		if (!(message.getContents() instanceof TranslatableContents contents)) {
			return;
		}
		Object[] args = contents.getArgs();
		if (args.length < 2) {
			return;
		}
		String key = contents.getKey();
		if (INCOMING.equals(key)) {
			PhoneData.onIncoming(text(args[0]), text(args[1]));
		} else if (OUTGOING.equals(key)) {
			PhoneData.onOutgoingEcho(text(args[0]), text(args[1]));
		}
	}

	private static String text(Object arg) {
		return arg instanceof Component component ? component.getString() : String.valueOf(arg);
	}
}
