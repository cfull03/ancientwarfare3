package com.chrisfull03.ancientwarfare3.automation.block;

import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import com.chrisfull03.ancientwarfare3.automation.tile.worksite.TileWorksiteBase;
import com.chrisfull03.ancientwarfare3.core.block.BlockRotationHandler.IRotatableBlock;
import com.chrisfull03.ancientwarfare3.core.block.BlockRotationHandler.IRotatableTile;
import com.chrisfull03.ancientwarfare3.core.block.BlockRotationHandler.RotationType;
import com.chrisfull03.ancientwarfare3.core.interfaces.IInteractableTile;
import com.chrisfull03.ancientwarfare3.core.interfaces.IWorkSite;
import com.chrisfull03.ancientwarfare3.core.owner.IOwnable;
import com.chrisfull03.ancientwarfare3.core.util.WorldTools;

import java.util.Optional;
import java.util.function.Supplier;

import static com.chrisfull03.ancientwarfare3.core.render.property.CoreProperties.FACING;

public class BlockWorksiteBase extends BlockBaseAutomation implements IRotatableBlock {
	private static final PropertyBool ACTIVE = PropertyBool.create("active");

	private Supplier<TileEntity> tileFactory;

	public BlockWorksiteBase(String regName) {
		super(Material.WOOD, regName);
		setHardness(2.f);
	}

	@Override
	protected BlockStateContainer createBlockState() {
		return new BlockStateContainer(this, FACING, ACTIVE);
	}

	@Override
	public int getMetaFromState(IBlockState state) {
		return 0;
	}

	@Override
	public IBlockState getActualState(IBlockState state, IBlockAccess world, BlockPos pos) {
		return WorldTools.getTile(world, pos, IRotatableTile.class).map(t -> state.withProperty(FACING, t.getPrimaryFacing())
				.withProperty(ACTIVE, t instanceof TileWorksiteBase && ((TileWorksiteBase) t).isActive())).orElse(state);
	}

	public BlockWorksiteBase setTileFactory(Supplier<TileEntity> renderFactory) {
		this.tileFactory = renderFactory;
		return this;
	}

	/*
	 * made into a generic method so that farm blocks are easier to setup
	 * returned tiles must implement IWorksite (for team reference) and IInteractableTile (for interaction callback) if they wish to receive onBlockActivated calls<br>
	 * returned tiles must implement IBoundedTile if they want workbounds set from ItemBlockWorksite<br>
	 * returned tiles must implement IOwnable if they want owner-name set from ItemBlockWorksite<br>
	 */
	@Override
	public TileEntity createTileEntity(World world, IBlockState state) {
		return tileFactory.get();
	}

	@Override
	public boolean hasTileEntity(IBlockState state) {
		return tileFactory != null;
	}

	@Override
	public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand, EnumFacing facing, float hitX, float hitY,
			float hitZ) {
		TileEntity te = world.getTileEntity(pos);
		if (te instanceof IInteractableTile) {
			boolean canClick = false;
			if (te instanceof IOwnable && ((IOwnable) te).isOwner(player))
				canClick = true;
			else if (te instanceof IWorkSite && ((IWorkSite) te).getOwner().isOwnerOrSameTeamOrFriend(player)) {
				canClick = true;
			}
			if (canClick) {
				return ((IInteractableTile) te).onBlockClicked(player, hand);
			}
		}
		return false;
	}

	@Override
	public final RotationType getRotationType() {
		return RotationType.FOUR_WAY;
	}

	@Override
	public boolean invertFacing() {
		return true;
	}

	@Override
	public final boolean rotateBlock(World world, BlockPos pos, EnumFacing facing) {
		if (facing == EnumFacing.DOWN || facing == EnumFacing.UP) {
			Optional<IRotatableTile> te = WorldTools.getTile(world, pos, IRotatableTile.class);
			if (te.isPresent()) {
				if (!world.isRemote) {
					rotateTile(facing, te.get());
				}
				return true;
			}
		}
		return false;
	}

	private void rotateTile(EnumFacing facing, IRotatableTile te) {
		EnumFacing o = te.getPrimaryFacing().rotateAround(facing.getAxis());
		te.setPrimaryFacing(o);//twb will send update packets / etc
	}

	@Override
	public final EnumFacing[] getValidRotations(World world, BlockPos pos) {
		return new EnumFacing[] {EnumFacing.DOWN, EnumFacing.UP};
	}

	@Override
	public int getFireSpreadSpeed(IBlockAccess world, BlockPos pos, EnumFacing face) {
		return 5;
	}

	@Override
	public int getFlammability(IBlockAccess world, BlockPos pos, EnumFacing face) {
		return 20;
	}
}
