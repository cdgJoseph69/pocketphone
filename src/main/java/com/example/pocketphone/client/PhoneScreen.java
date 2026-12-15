package com.example.pocketphone.client;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * The phone. One screen, several "pages" (apps). Widgets are vanilla buttons and edit boxes;
 * the phone body, wallpaper, status bar, text and message bubbles are drawn by hand.
 */
public class PhoneScreen extends Screen {

	enum Page { HOME, CAMERA, MESSAGES, CONTACTS, CONVERSATION, NOTES, CLOCK, SETTINGS }

	// Phone body size in GUI pixels (height shrinks if the window is short).
	private static final int PHONE_W = 150;
	private static final int TILE_W = 64;
	private static final int TILE_GAP = 6;
	private static final int GRID_TOP = 62;

	private static final String[] APP_NAMES = {"Messages", "Contacts", "Camera", "Notes", "Clock", "Settings"};
	private static final String[] APP_LETTERS = {"M", "P", "C", "N", "T", "S"};
	private static final int[] APP_COLORS = {0xFF34C759, 0xFF0A84FF, 0xFF3A3A3C, 0xFFFFD60A, 0xFFFF9F0A, 0xFF8E8E93};
	private static final Page[] APP_PAGES = {
			Page.MESSAGES, Page.CONTACTS, Page.CAMERA, Page.NOTES, Page.CLOCK, Page.SETTINGS
	};

	private static final int WHITE = 0xFFFFFFFF;
	private static final int GREY = 0xFFD0D0D0;

	private Page page = Page.HOME;
	private String target = "";
	private int listPage = 0;
	private EditBox input;

	// Layout, recomputed in init().
	private int bx, by, phoneH, sx, sy, sw, sh, tileH;

	public PhoneScreen() {
		super(Component.literal("Phone"));
	}

	// ------------------------------------------------------------------ navigation

	private void go(Page next) {
		this.page = next;
		this.listPage = 0;
		this.rebuildWidgets();
	}

	private void openConversation(String name) {
		this.target = name;
		PhoneData.markRead(name);
		go(Page.CONVERSATION);
	}

	// ------------------------------------------------------------------ layout and widgets

	private void layout() {
		phoneH = Math.min(250, this.height - 8);
		bx = (this.width - PHONE_W) / 2;
		by = (this.height - phoneH) / 2;
		sx = bx + 6;
		sy = by + 6;
		sw = PHONE_W - 12;
		sh = phoneH - 12;
		int avail = (sy + sh - 26) - (sy + GRID_TOP);
		tileH = Math.max(24, Math.min(44, (avail - 2 * 5) / 3));
	}

	private Button addBtn(String label, int x, int y, int w, int h, Button.OnPress onPress) {
		return this.addRenderableWidget(Button.builder(Component.literal(label), onPress).bounds(x, y, w, h).build());
	}

	@Override
	protected void init() {
		layout();
		input = null;

		int bottomY = sy + sh - 22;
		switch (page) {
			case HOME -> addBtn("Close", sx + 4, bottomY, sw - 8, 18, b -> onClose());
			case CONVERSATION -> addBtn("< Back", sx + 4, bottomY, sw - 8, 18, b -> go(Page.MESSAGES));
			default -> addBtn("Home", sx + 4, bottomY, sw - 8, 18, b -> go(Page.HOME));
		}

		switch (page) {
			case HOME -> initHome();
			case CAMERA -> initCamera();
			case MESSAGES -> initMessages();
			case CONTACTS -> initContacts();
			case CONVERSATION -> initConversation();
			case NOTES -> initNotes();
			case CLOCK -> initClock();
			case SETTINGS -> initSettings();
		}
	}

	private int tileX(int col) {
		return sx + 2 + col * (TILE_W + TILE_GAP);
	}

	private int tileY(int row) {
		return sy + GRID_TOP + row * (tileH + 5);
	}

	private void initHome() {
		for (int i = 0; i < APP_NAMES.length; i++) {
			final Page destination = APP_PAGES[i];
			addBtn(APP_NAMES[i], tileX(i % 2), tileY(i / 2), TILE_W, tileH, b -> go(destination));
		}
	}

	private void initCamera() {
		addBtn("Start camera", sx + 4, sy + 120, sw - 8, 20, b -> {
			final Minecraft mc = this.minecraft;
			onClose();
			PhoneCamera.start(mc);
		});
	}

	private int rowsPerPage(int top, int rowHeight) {
		return Math.max(1, (sy + sh - 44 - top) / rowHeight);
	}

	private void initMessages() {
		addBtn("+ New message", sx + 4, sy + 28, sw - 8, 18, b -> go(Page.CONTACTS));
		List<String> names = PhoneData.threadNames();
		int top = sy + 52;
		int per = rowsPerPage(top, 22);
		int start = listPage * per;
		int y = top;
		for (int i = start; i < Math.min(names.size(), start + per); i++) {
			final String name = names.get(i);
			int unread = PhoneData.unread(name);
			String label = fit(name, sw - 44) + (unread > 0 ? " (" + unread + ")" : "");
			addBtn(label, sx + 4, y, sw - 8, 20, b -> openConversation(name));
			y += 22;
		}
		pagingButtons(names.size(), per, sy + sh - 42);
	}

	private void initContacts() {
		List<String> names = PhoneData.onlinePlayers(this.minecraft);
		int top = sy + 30;
		int per = rowsPerPage(top, 22);
		int start = listPage * per;
		int y = top;
		for (int i = start; i < Math.min(names.size(), start + per); i++) {
			final String name = names.get(i);
			addBtn(fit(name, sw - 24), sx + 4, y, sw - 8, 20, b -> openConversation(name));
			y += 22;
		}
		pagingButtons(names.size(), per, sy + sh - 42);
	}

	private void initConversation() {
		addInputRow("Message", "Send", 200, this::sendMessage);
	}

	private void initNotes() {
		List<String> notes = PhoneStorage.notes();
		int per = notesPerPage();
		int start = listPage * per;
		for (int i = start; i < Math.min(notes.size(), start + per); i++) {
			final int index = i;
			int y = sy + 30 + (i - start) * 16;
			addBtn("x", sx + sw - 20, y, 16, 14, b -> {
				PhoneStorage.removeNote(index);
				if (listPage > 0 && listPage * per >= PhoneStorage.notes().size()) {
					listPage--;
				}
				rebuildWidgets();
			});
		}
		pagingButtons(notes.size(), per, sy + 12);
		addInputRow("New note", "Add", 120, this::addNote);
	}

	private int notesPerPage() {
		return Math.max(1, (sh - 30 - 50) / 16);
	}

	private void initClock() {
		int half = (sw - 12) / 2;
		addBtn(PhoneData.stopwatchRunning() ? "Stop" : "Start", sx + 4, sy + 122, half, 18, b -> {
			PhoneData.stopwatchToggle();
			rebuildWidgets();
		});
		addBtn("Reset", sx + 8 + half, sy + 122, half, 18, b -> {
			PhoneData.stopwatchReset();
			rebuildWidgets();
		});
	}

	private void initSettings() {
		addBtn("Wallpaper: " + Wallpapers.NAMES[PhoneStorage.wallpaper()], sx + 4, sy + 30, sw - 8, 20, b -> {
			PhoneStorage.setWallpaper(PhoneStorage.wallpaper() + 1);
			rebuildWidgets();
		});
		addBtn("Clock: " + (PhoneStorage.use24h() ? "24-hour" : "12-hour"), sx + 4, sy + 54, sw - 8, 20, b -> {
			PhoneStorage.setUse24h(!PhoneStorage.use24h());
			rebuildWidgets();
		});
	}

	private void addInputRow(String hint, String buttonLabel, int maxLength, Runnable onSubmit) {
		int y = sy + sh - 44;
		int buttonW = 32;
		input = new EditBox(this.font, sx + 4, y, sw - 8 - buttonW - 4, 18, Component.literal(hint));
		input.setMaxLength(maxLength);
		input.setHint(Component.literal(hint));
		this.addRenderableWidget(input);
		addBtn(buttonLabel, sx + sw - 4 - buttonW, y, buttonW, 18, b -> onSubmit.run());
		this.setInitialFocus(input);
	}

	private void pagingButtons(int total, int per, int y) {
		if (total <= per) {
			return;
		}
		if (listPage > 0) {
			addBtn("<", sx + 4, y, 30, 16, b -> {
				listPage--;
				rebuildWidgets();
			});
		}
		if ((listPage + 1) * per < total) {
			addBtn(">", sx + sw - 34, y, 30, 16, b -> {
				listPage++;
				rebuildWidgets();
			});
		}
	}

	// ------------------------------------------------------------------ actions

	private void sendMessage() {
		if (input == null || this.minecraft.player == null || target.isEmpty()) {
			return;
		}
		String text = input.getValue().trim();
		if (text.isEmpty()) {
			return;
		}
		PhoneData.addOutgoingLocal(target, text);
		// Uses the vanilla /msg command, so it works on any server where /msg is allowed.
		this.minecraft.player.connection.sendCommand("msg " + target + " " + text);
		input.setValue("");
	}

	private void addNote() {
		if (input == null) {
			return;
		}
		String text = input.getValue().trim();
		if (text.isEmpty()) {
			return;
		}
		PhoneStorage.addNote(text);
		listPage = 0;
		rebuildWidgets();
	}

	// ------------------------------------------------------------------ drawing

	/** Phone body and page content. Drawn here (not in extractRenderState) so it sits above the dimmed world but below the buttons. */
	@Override
	public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
		super.extractBackground(g, mouseX, mouseY, partialTick);
		drawPhoneBody(g);

		switch (page) {
			case HOME -> drawHome(g);
			case CAMERA -> drawCamera(g);
			case MESSAGES -> drawMessages(g);
			case CONTACTS -> drawContacts(g);
			case CONVERSATION -> drawConversation(g);
			case NOTES -> drawNotes(g);
			case CLOCK -> drawClock(g);
			case SETTINGS -> {
				title(g, "Settings");
			}
		}
	}

	/** App icons are drawn on top of the home-screen buttons. */
	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
		super.extractRenderState(g, mouseX, mouseY, partialTick);
		if (page == Page.HOME && tileH >= 40) {
			for (int i = 0; i < APP_NAMES.length; i++) {
				int x = tileX(i % 2) + (TILE_W - 14) / 2;
				int y = tileY(i / 2) + 3;
				g.fill(x, y, x + 14, y + 14, APP_COLORS[i]);
				g.text(font, APP_LETTERS[i], x + (14 - font.width(APP_LETTERS[i])) / 2, y + 3, WHITE, false);
			}
		}
	}

	private void drawPhoneBody(GuiGraphicsExtractor g) {
		g.fill(bx - 1, by - 1, bx + PHONE_W + 1, by + phoneH + 1, 0xFF000000);
		g.fill(bx, by, bx + PHONE_W, by + phoneH, 0xFF1C1D22);

		int[] colors = Wallpapers.COLORS[PhoneStorage.wallpaper()];
		g.fillGradient(sx, sy, sx + sw, sy + sh, colors[0], colors[1]);

		// camera pill
		g.fill(bx + PHONE_W / 2 - 12, by + 2, bx + PHONE_W / 2 + 12, by + 5, 0xFF000000);

		// status bar: time on the left, signal and battery on the right
		g.text(font, timeString(false), sx + 4, sy + 3, WHITE, false);
		int barsX = sx + sw - 38;
		for (int i = 0; i < 4; i++) {
			int h = 2 + i * 2;
			g.fill(barsX + i * 3, sy + 10 - h, barsX + i * 3 + 2, sy + 10, WHITE);
		}
		int batX = sx + sw - 20;
		g.fill(batX, sy + 3, batX + 14, sy + 10, WHITE);
		g.fill(batX + 1, sy + 4, batX + 13, sy + 9, 0xFF2E9E4F);
		g.fill(batX + 14, sy + 5, batX + 16, sy + 8, WHITE);
	}

	private void drawHome(GuiGraphicsExtractor g) {
		bigText(g, timeString(false), sx + sw / 2, sy + 16, 3.0f);
		centerText(g, dateString(), sy + 44, GREY);
	}

	private void drawCamera(GuiGraphicsExtractor g) {
		title(g, "Camera");
		centerText(g, "Photo mode hides the HUD", sy + 36, WHITE);
		centerText(g, "so shots come out clean.", sy + 48, WHITE);
		centerText(g, "Press F2 to take the photo.", sy + 68, GREY);
		centerText(g, "It ends a moment after the shot", sy + 84, GREY);
		centerText(g, "(or after 45 seconds).", sy + 96, GREY);
		centerText(g, "Photos go to your screenshots", sy + 146, GREY);
		centerText(g, "folder, like normal.", sy + 158, GREY);
	}

	private void drawMessages(GuiGraphicsExtractor g) {
		title(g, "Messages");
		if (PhoneData.threadNames().isEmpty()) {
			centerText(g, "No conversations yet.", sy + 64, GREY);
			centerText(g, "Tap + New message.", sy + 78, GREY);
		}
	}

	private void drawContacts(GuiGraphicsExtractor g) {
		title(g, "Contacts");
		if (PhoneData.onlinePlayers(this.minecraft).isEmpty()) {
			centerText(g, "Nobody else is online.", sy + 64, GREY);
			centerText(g, "Messages need other players.", sy + 78, GREY);
		}
	}

	private void drawConversation(GuiGraphicsExtractor g) {
		PhoneData.markRead(target);
		centerText(g, fit(target, sw - 10), sy + 16, WHITE);

		int top = sy + 28;
		int bottom = sy + sh - 48;
		List<PhoneData.Msg> msgs = PhoneData.thread(target);
		if (msgs.isEmpty()) {
			centerText(g, "Say hi!", sy + 60, GREY);
			return;
		}

		int maxTextW = sw - 40;
		int y = bottom;
		for (int i = msgs.size() - 1; i >= 0; i--) {
			PhoneData.Msg m = msgs.get(i);
			List<String> lines = wrap(m.text(), maxTextW);
			int h = lines.size() * 10 + 6;
			if (y - h < top) {
				break;
			}
			int widest = 0;
			for (String line : lines) {
				widest = Math.max(widest, font.width(line));
			}
			int bw = widest + 8;
			int x = m.outgoing() ? sx + sw - 4 - bw : sx + 4;
			g.fill(x, y - h, x + bw, y, m.outgoing() ? 0xFF2E9E4F : 0xFF3A3A40);
			for (int j = 0; j < lines.size(); j++) {
				g.text(font, lines.get(j), x + 4, y - h + 3 + j * 10, WHITE, false);
			}
			y -= h + 3;
		}
	}

	private void drawNotes(GuiGraphicsExtractor g) {
		title(g, "Notes");
		List<String> notes = PhoneStorage.notes();
		if (notes.isEmpty()) {
			centerText(g, "No notes yet.", sy + 64, GREY);
			return;
		}
		int per = notesPerPage();
		int start = listPage * per;
		for (int i = start; i < Math.min(notes.size(), start + per); i++) {
			int y = sy + 30 + (i - start) * 16;
			g.fill(sx + 4, y, sx + sw - 24, y + 14, 0x66000000);
			g.text(font, fit(notes.get(i), sw - 36), sx + 7, y + 3, WHITE, false);
		}
	}

	private void drawClock(GuiGraphicsExtractor g) {
		bigText(g, timeString(true), sx + sw / 2, sy + 22, 2.0f);
		centerText(g, dateString(), sy + 46, GREY);

		centerText(g, "Stopwatch", sy + 76, GREY);
		long ms = PhoneData.stopwatchMillis();
		long minutes = ms / 60_000L;
		long seconds = (ms / 1000L) % 60L;
		long tenths = (ms / 100L) % 10L;
		bigText(g, String.format(Locale.ROOT, "%02d:%02d.%d", minutes, seconds, tenths), sx + sw / 2, sy + 92, 2.0f);
	}

	// ------------------------------------------------------------------ drawing helpers

	private void title(GuiGraphicsExtractor g, String text) {
		centerText(g, text, sy + 16, WHITE);
	}

	private void centerText(GuiGraphicsExtractor g, String text, int y, int color) {
		g.text(font, text, sx + (sw - font.width(text)) / 2, y, color, true);
	}

	/** Text scaled up around its horizontal centre. */
	private void bigText(GuiGraphicsExtractor g, String text, int centerX, int y, float scale) {
		g.pose().pushMatrix();
		g.pose().translate((float) centerX, (float) y);
		g.pose().scale(scale, scale);
		g.text(font, text, -font.width(text) / 2, 0, WHITE, true);
		g.pose().popMatrix();
	}

	private String fit(String text, int maxWidth) {
		if (font.width(text) <= maxWidth) {
			return text;
		}
		String cut = text;
		while (!cut.isEmpty() && font.width(cut + "...") > maxWidth) {
			cut = cut.substring(0, cut.length() - 1);
		}
		return cut + "...";
	}

	private List<String> wrap(String text, int maxWidth) {
		List<String> out = new ArrayList<>();
		StringBuilder line = new StringBuilder();
		for (String rawWord : text.split(" ")) {
			String word = rawWord;
			while (font.width(word) > maxWidth) { // break a word that is too long for one line
				int cut = word.length();
				while (cut > 1 && font.width(word.substring(0, cut)) > maxWidth) {
					cut--;
				}
				if (line.length() > 0) {
					out.add(line.toString());
					line.setLength(0);
				}
				out.add(word.substring(0, cut));
				word = word.substring(cut);
			}
			String candidate = line.length() == 0 ? word : line + " " + word;
			if (font.width(candidate) <= maxWidth) {
				line.setLength(0);
				line.append(candidate);
			} else {
				out.add(line.toString());
				line.setLength(0);
				line.append(word);
			}
		}
		if (line.length() > 0) {
			out.add(line.toString());
		}
		if (out.isEmpty()) {
			out.add("");
		}
		return out;
	}

	private static String timeString(boolean seconds) {
		String pattern;
		if (PhoneStorage.use24h()) {
			pattern = seconds ? "HH:mm:ss" : "HH:mm";
		} else {
			pattern = seconds ? "h:mm:ss a" : "h:mm a";
		}
		return LocalTime.now().format(DateTimeFormatter.ofPattern(pattern, Locale.ENGLISH));
	}

	private static String dateString() {
		return LocalDate.now().format(DateTimeFormatter.ofPattern("EEE, MMM d", Locale.ENGLISH));
	}
}
