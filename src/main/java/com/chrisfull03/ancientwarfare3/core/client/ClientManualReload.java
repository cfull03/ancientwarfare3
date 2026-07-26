package com.chrisfull03.ancientwarfare3.core.client;

import com.chrisfull03.ancientwarfare3.core.manual.ManualContentRegistry;
import com.chrisfull03.ancientwarfare3.core.registry.RegistryLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public final class ClientManualReload {
	private ClientManualReload() {}

	public static void reload() {
		ManualContentRegistry.clearContents();
		RegistryLoader.reload("manual_content");
		var player = Minecraft.getInstance().player;
		if (player != null) {
			player.sendSystemMessage(Component.literal("Manual content reloaded"));
		}
	}
}
