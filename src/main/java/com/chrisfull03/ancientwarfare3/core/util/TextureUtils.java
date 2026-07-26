package com.chrisfull03.ancientwarfare3.core.util;

import com.chrisfull03.ancientwarfare3.core.AncientWarfareCore;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

/**
 * Loads non-atlas textures (including JPG manual illustrations) into the texture manager.
 */
@OnlyIn(Dist.CLIENT)
public final class TextureUtils {
	private static final Set<ResourceLocation> LOADED = new HashSet<>();

	private TextureUtils() {}

	public static ResourceLocation getTextureLocation(String path) {
		ResourceLocation location = ResourceLocation.fromNamespaceAndPath(AncientWarfareCore.MOD_ID, path);
		if (LOADED.contains(location)) {
			return location;
		}
		try {
			Optional<Resource> resource = Minecraft.getInstance().getResourceManager().getResource(location);
			if (resource.isPresent()) {
				try (InputStream input = resource.get().open()) {
					BufferedImage image = ImageIO.read(input);
					if (image != null) {
						NativeImage nativeImage = toNativeImage(image);
						DynamicTexture texture = new DynamicTexture(nativeImage);
						Minecraft.getInstance().getTextureManager().register(location, texture);
						LOADED.add(location);
						return location;
					}
				}
			}
		} catch (Exception e) {
			AncientWarfareCore.LOG.warn("Failed loading manual texture {}", path, e);
		}
		return MissingTextureAtlasSprite.getLocation();
	}

	private static NativeImage toNativeImage(BufferedImage image) {
		int width = image.getWidth();
		int height = image.getHeight();
		NativeImage nativeImage = new NativeImage(width, height, false);
		for (int y = 0; y < height; y++) {
			for (int x = 0; x < width; x++) {
				int argb = image.getRGB(x, y);
				int a = (argb >> 24) & 0xFF;
				int r = (argb >> 16) & 0xFF;
				int g = (argb >> 8) & 0xFF;
				int b = argb & 0xFF;
				// NativeImage.setPixelRGBA expects ABGR packed as int on little-endian
				nativeImage.setPixelRGBA(x, y, (a << 24) | (b << 16) | (g << 8) | r);
			}
		}
		return nativeImage;
	}
}
