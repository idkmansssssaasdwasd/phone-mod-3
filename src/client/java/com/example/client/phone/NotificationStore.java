package com.example.client.phone;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.network.chat.Component;

/** Holds notifications in memory only. Use from the game thread. */
public class NotificationStore {
	private static final int MAX = 50;
	private final SystemToast.SystemToastId toastId = new SystemToast.SystemToastId();
	private final List<PhoneNotification> items = new ArrayList<>();
	private boolean hideContents = true; // safe default for streaming
	private int testTicks = 0;

	public List<PhoneNotification> items() {
		return items;
	}

	public boolean hideContents() {
		return hideContents;
	}

	public void toggleHideContents() {
		hideContents = !hideContents;
	}

	public void addFakeHistory() {
		insert(new PhoneNotification("Calendar", "Dentist", "Tomorrow at 10:00"));
		insert(new PhoneNotification("Messages", "Alex", "Are we still playing tonight?"));
	}

	/** Sends a fake notification after 3 seconds, so you can close the phone first. */
	public void scheduleTest() {
		testTicks = 60;
	}

	public void tick(Minecraft client) {
		if (testTicks > 0 && --testTicks == 0) {
			receive(client, new PhoneNotification("Messages", "Sam", "This is a test message"));
		}
	}

	public void receive(Minecraft client, PhoneNotification n) {
		insert(n);
		Component title = Component.literal(hideContents ? n.app() : n.app() + ": " + n.title());
		Component body = Component.literal(hideContents ? "New notification" : n.body());
		SystemToast.addOrUpdate(client.getToastManager(), toastId, title, body);
	}

	private void insert(PhoneNotification n) {
		items.add(0, n);
		if (items.size() > MAX) {
			items.remove(items.size() - 1);
		}
	}
}
