package com.example.client.phone;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

public class PhoneScreen extends Screen {
	private static final int WIDTH = 160;
	private static final int CARD = 36;
	private final NotificationStore store;
	private final KeyMapping openKey;
	private int left;
	private int top;
	private int phoneHeight;

	public PhoneScreen(NotificationStore store, KeyMapping openKey) {
		super(Component.literal("Phone"));
		this.store = store;
		this.openKey = openKey;
	}

	@Override
	protected void init() {
		phoneHeight = Math.min(260, height - 16);
		left = (width - WIDTH) / 2;
		top = (height - phoneHeight) / 2;
		int buttonY = top + phoneHeight - 28;

		addRenderableWidget(Button.builder(Component.literal("Test (3s)"), b -> store.scheduleTest())
				.bounds(left + 6, buttonY, 72, 20).build());
		addRenderableWidget(Button.builder(privacyLabel(), b -> {
			store.toggleHideContents();
			b.setMessage(privacyLabel());
		}).bounds(left + 82, buttonY, 72, 20).build());
	}

	private Component privacyLabel() {
		return Component.literal(store.hideContents() ? "Text: hidden" : "Text: shown");
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
		// Body and screen of the phone (colors are 0xAARRGGBB).
		g.fill(left - 4, top - 4, left + WIDTH + 4, top + phoneHeight + 4, 0xFF111111);
		g.fill(left, top, left + WIDTH, top + phoneHeight, 0xFF23262E);
		g.fill(left + WIDTH / 2 - 20, top, left + WIDTH / 2 + 20, top + 6, 0xFF111111);
		g.drawString(font, "Notifications", left + 8, top + 12, 0xFFFFFFFF, false);

		int y = top + 26;
		int textWidth = WIDTH - 20;
		for (PhoneNotification n : store.items()) {
			if (y + CARD > top + phoneHeight - 32) {
				break;
			}
			boolean hide = store.hideContents();
			g.fill(left + 6, y, left + WIDTH - 6, y + CARD - 3, 0xFF353A46);
			line(g, n.app(), y + 3, textWidth, 0xFF8AB4F8);
			line(g, hide ? "Hidden" : n.title(), y + 13, textWidth, 0xFFFFFFFF);
			line(g, hide ? "••••••" : n.body(), y + 23, textWidth, 0xFFBBBBBB);
			y += CARD;
		}
		super.render(g, mouseX, mouseY, delta); // draws the buttons on top
	}

	private void line(GuiGraphics g, String text, int y, int maxWidth, int color) {
		g.drawString(font, font.plainSubstrByWidth(text, maxWidth), left + 10, y, color, false);
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (openKey.matches(event)) {
			onClose();
			return true;
		}
		return super.keyPressed(event);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
