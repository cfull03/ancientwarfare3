package com.chrisfull03.ancientwarfare3.structure.client;

import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.color.BlockColors;
import net.minecraft.init.Blocks;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import com.chrisfull03.ancientwarfare3.core.util.WorldTools;
import com.chrisfull03.ancientwarfare3.structure.tile.TileColored;
import com.chrisfull03.ancientwarfare3.structure.tile.TileSoundBlock;

import static com.chrisfull03.ancientwarfare3.structure.init.AWStructureBlocks.*;

@SideOnly(Side.CLIENT)
public class AWStructureBlockColors {
	private AWStructureBlockColors() {}

	public static void init() {
		BlockColors blockColors = Minecraft.getMinecraft().getBlockColors();

		blockColors.registerBlockColorHandler((state, world, pos, tintIndex) -> WorldTools.getTile(world, pos, TileColored.class).map(TileColored::getColor).orElse(-1)
				, ALTAR_CANDLE, ALTAR_LONG_CLOTH, ALTAR_SHORT_CLOTH);

		blockColors.registerBlockColorHandler((state, world, pos, tintIndex) -> {
			IBlockState disguiseState = WorldTools.getTile(world, pos, TileSoundBlock.class).filter(t -> t.getDisguiseState() != null)
					.map(TileSoundBlock::getDisguiseState).orElse(Blocks.JUKEBOX.getDefaultState());
			return Minecraft.getMinecraft().getBlockColors().colorMultiplier(disguiseState, world, pos, 0);
		}, SOUND_BLOCK);
	}
}
