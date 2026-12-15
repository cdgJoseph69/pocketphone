package com.example.pocketphone.client;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;

/** In-memory phone state for this play session: message threads and the stopwatch. */
public final class PhoneData {
	public record Msg(boolean outgoing, String text) {
	}

	private static final int MAX_PER_THREAD = 200;
	private static final LinkedHashMap<String, List<Msg>> THREADS = new LinkedHashMap<>();
	private static final Map<String, Integer> UNREAD = new HashMap<>();
	private static final Set<String> PENDING_ECHO = new HashSet<>();

	private static boolean stopwatchRunning;
	private static long stopwatchStartNanos;
	private static long stopwatchBankedNanos;

	private PhoneData() {
	}

	// ---- messages ----

	private static void add(String name, Msg msg) {
		List<Msg> list = THREADS.remove(name); // re-insert so the newest thread is last
		if (list == null) {
			list = new ArrayList<>();
		}
		THREADS.put(name, list);
		list.add(msg);
		while (list.size() > MAX_PER_THREAD) {
			list.remove(0);
		}
	}

	private static String echoKey(String target, String text) {
		return target.toLowerCase(Locale.ROOT) + "\u0000" + text;
	}

	/** Called when you press Send. The server's "You whisper to..." echo is then ignored once. */
	public static void addOutgoingLocal(String target, String text) {
		PENDING_ECHO.add(echoKey(target, text));
		add(target, new Msg(true, text));
	}

	/** Called when the server echoes a whisper you sent (also covers /msg typed in chat). */
	public static void onOutgoingEcho(String target, String text) {
		if (PENDING_ECHO.remove(echoKey(target, text))) {
			return;
		}
		add(target, new Msg(true, text));
	}

	public static void onIncoming(String sender, String text) {
		add(sender, new Msg(false, text));
		UNREAD.merge(sender, 1, Integer::sum);
	}

	public static List<Msg> thread(String name) {
		return THREADS.getOrDefault(name, Collections.emptyList());
	}

	/** Newest conversation first. */
	public static List<String> threadNames() {
		List<String> names = new ArrayList<>(THREADS.keySet());
		Collections.reverse(names);
		return names;
	}

	public static int unread(String name) {
		return UNREAD.getOrDefault(name, 0);
	}

	public static void markRead(String name) {
		UNREAD.remove(name);
	}

	// ---- contacts ----

	/** Other players currently online, sorted by name. */
	public static List<String> onlinePlayers(Minecraft mc) {
		List<String> names = new ArrayList<>();
		ClientPacketListener connection = mc.getConnection();
		if (connection == null || mc.player == null) {
			return names;
		}
		String self = mc.player.getName().getString();
		for (PlayerInfo info : connection.getOnlinePlayers()) {
			String name = info.getProfile().name();
			if (!name.equals(self)) {
				names.add(name);
			}
		}
		names.sort(String.CASE_INSENSITIVE_ORDER);
		return names;
	}

	// ---- stopwatch ----

	public static boolean stopwatchRunning() {
		return stopwatchRunning;
	}

	public static void stopwatchToggle() {
		if (stopwatchRunning) {
			stopwatchBankedNanos += System.nanoTime() - stopwatchStartNanos;
			stopwatchRunning = false;
		} else {
			stopwatchStartNanos = System.nanoTime();
			stopwatchRunning = true;
		}
	}

	public static void stopwatchReset() {
		stopwatchRunning = false;
		stopwatchBankedNanos = 0;
	}

	public static long stopwatchMillis() {
		long nanos = stopwatchBankedNanos;
		if (stopwatchRunning) {
			nanos += System.nanoTime() - stopwatchStartNanos;
		}
		return nanos / 1_000_000L;
	}
}
