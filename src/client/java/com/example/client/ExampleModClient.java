package com.example.client;

import com.example.client.phone.NotificationStore;
import com.example.client.phone.PhoneScreen;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class ExampleModClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		KeyMapping.Category category = KeyMapping.Category.register(
				Identifier.fromNamespaceAndPath("modid", "phone"));
		KeyMapping openPhone = KeyBindingHelper.registerKeyBinding(new KeyMapping(
				"key.modid.open_phone", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_P, category));

		NotificationStore store = new NotificationStore();
		store.addFakeHistory();

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			store.tick(client);
			while (openPhone.consumeClick()) {
				if (client.screen == null) {
					client.setScreen(new PhoneScreen(store, openPhone));
				}
			}
		});
	}
}
