package com.chrisfull03.ancientwarfare3.core.input;

import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import java.util.HashSet;
import java.util.Set;

@OnlyIn(Dist.CLIENT)
class InputCallbackDispatcher {
	private final Set<IInputCallback> inputCallbacks = new HashSet<>();
	private final KeyMapping keyBinding;

	KeyMapping getKeyBinding() {
		return keyBinding;
	}

	InputCallbackDispatcher(KeyMapping keyBinding, IInputCallback initialCallback) {
		this.keyBinding = keyBinding;
		inputCallbacks.add(initialCallback);
	}

	void addInputCallback(IInputCallback inputCallback) {
		inputCallbacks.add(inputCallback);
	}

	void onKeyPressed() {
		inputCallbacks.forEach(IInputCallback::onKeyPressed);
	}
}
