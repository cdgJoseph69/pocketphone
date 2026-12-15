package com.example.pocketphone.client;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Properties;

import com.example.pocketphone.PocketPhone;
import net.fabricmc.loader.api.FabricLoader;

/** Notes and settings, saved under config/pocketphone/. */
public final class PhoneStorage {
	private static final int MAX_NOTES = 60;
	private static final List<String> NOTES = new ArrayList<>();
	private static int wallpaper = 0;
	private static boolean use24h = true;

	private PhoneStorage() {
	}

	private static Path dir() {
		return FabricLoader.getInstance().getConfigDir().resolve("pocketphone");
	}

	public static void load() {
		try {
			Files.createDirectories(dir());

			Path settings = dir().resolve("settings.properties");
			if (Files.exists(settings)) {
				Properties p = new Properties();
				try (Reader r = Files.newBufferedReader(settings, StandardCharsets.UTF_8)) {
					p.load(r);
				}
				wallpaper = clampWallpaper(Integer.parseInt(p.getProperty("wallpaper", "0").trim()));
				use24h = Boolean.parseBoolean(p.getProperty("use24h", "true").trim());
			}

			NOTES.clear();
			Path notes = dir().resolve("notes.txt");
			if (Files.exists(notes)) {
				for (String line : Files.readAllLines(notes, StandardCharsets.UTF_8)) {
					if (!line.isBlank()) {
						NOTES.add(line);
					}
				}
			}
		} catch (IOException | RuntimeException e) {
			PocketPhone.LOGGER.warn("Could not load phone data", e);
		}
	}

	private static void saveSettings() {
		try {
			Files.createDirectories(dir());
			Properties p = new Properties();
			p.setProperty("wallpaper", Integer.toString(wallpaper));
			p.setProperty("use24h", Boolean.toString(use24h));
			try (Writer w = Files.newBufferedWriter(dir().resolve("settings.properties"), StandardCharsets.UTF_8)) {
				p.store(w, "Pocket Phone settings");
			}
		} catch (IOException e) {
			PocketPhone.LOGGER.warn("Could not save phone settings", e);
		}
	}

	private static void saveNotes() {
		try {
			Files.createDirectories(dir());
			Files.write(dir().resolve("notes.txt"), NOTES, StandardCharsets.UTF_8);
		} catch (IOException e) {
			PocketPhone.LOGGER.warn("Could not save phone notes", e);
		}
	}

	private static int clampWallpaper(int value) {
		return Math.floorMod(value, Wallpapers.NAMES.length);
	}

	public static int wallpaper() {
		return wallpaper;
	}

	public static void setWallpaper(int index) {
		wallpaper = clampWallpaper(index);
		saveSettings();
	}

	public static boolean use24h() {
		return use24h;
	}

	public static void setUse24h(boolean value) {
		use24h = value;
		saveSettings();
	}

	public static List<String> notes() {
		return Collections.unmodifiableList(NOTES);
	}

	public static void addNote(String text) {
		String clean = text.replace('\n', ' ').replace('\r', ' ').trim();
		if (clean.isEmpty()) {
			return;
		}
		NOTES.add(0, clean);
		while (NOTES.size() > MAX_NOTES) {
			NOTES.remove(NOTES.size() - 1);
		}
		saveNotes();
	}

	public static void removeNote(int index) {
		if (index >= 0 && index < NOTES.size()) {
			NOTES.remove(index);
			saveNotes();
		}
	}
}
