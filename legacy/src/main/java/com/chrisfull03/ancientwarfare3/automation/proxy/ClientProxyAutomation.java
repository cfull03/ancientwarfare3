package com.chrisfull03.ancientwarfare3.automation.proxy;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.config.ConfigElement;
import net.minecraftforge.common.property.IExtendedBlockState;
import net.minecraftforge.fml.client.config.DummyConfigElement.DummyCategoryElement;
import net.minecraftforge.fml.client.config.IConfigElement;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import com.chrisfull03.ancientwarfare3.automation.AutomationInputHandler;
import com.chrisfull03.ancientwarfare3.automation.block.BlockWaterwheelGenerator;
import com.chrisfull03.ancientwarfare3.automation.block.TorqueTier;
import com.chrisfull03.ancientwarfare3.automation.config.AWAutomationStatics;
import com.chrisfull03.ancientwarfare3.automation.gui.GuiWarehouseControl;
import com.chrisfull03.ancientwarfare3.automation.gui.GuiWorksiteAnimalControl;
import com.chrisfull03.ancientwarfare3.automation.gui.GuiWorksiteAnimalFarm;
import com.chrisfull03.ancientwarfare3.automation.gui.GuiWorksiteBoundsAdjust;
import com.chrisfull03.ancientwarfare3.automation.gui.GuiWorksiteCropFarm;
import com.chrisfull03.ancientwarfare3.automation.gui.GuiWorksiteFishControl;
import com.chrisfull03.ancientwarfare3.automation.gui.GuiWorksiteFishFarm;
import com.chrisfull03.ancientwarfare3.automation.gui.GuiWorksiteFruitFarm;
import com.chrisfull03.ancientwarfare3.automation.gui.GuiWorksiteInventorySideSelection;
import com.chrisfull03.ancientwarfare3.automation.gui.GuiWorksiteQuarry;
import com.chrisfull03.ancientwarfare3.automation.gui.GuiWorksiteQuarryBounds;
import com.chrisfull03.ancientwarfare3.automation.gui.GuiWorksiteTreeFarm;
import com.chrisfull03.ancientwarfare3.automation.render.FlywheelControllerAnimationRenderer;
import com.chrisfull03.ancientwarfare3.automation.render.FlywheelControllerRenderer;
import com.chrisfull03.ancientwarfare3.automation.render.FlywheelStorageAnimationRenderer;
import com.chrisfull03.ancientwarfare3.automation.render.FlywheelStorageRenderer;
import com.chrisfull03.ancientwarfare3.automation.render.HandCrankedGeneratorRenderer;
import com.chrisfull03.ancientwarfare3.automation.render.StirlingGeneratorRenderer;
import com.chrisfull03.ancientwarfare3.automation.render.TorqueAnimationRenderer;
import com.chrisfull03.ancientwarfare3.automation.render.TorqueDistributorRenderer;
import com.chrisfull03.ancientwarfare3.automation.render.TorqueJunctionRenderer;
import com.chrisfull03.ancientwarfare3.automation.render.TorqueShaftAnimationRenderer;
import com.chrisfull03.ancientwarfare3.automation.render.TorqueShaftRenderer;
import com.chrisfull03.ancientwarfare3.automation.render.TorqueTransportAnimationRenderer;
import com.chrisfull03.ancientwarfare3.automation.render.WarehouseStockLinkerRenderer;
import com.chrisfull03.ancientwarfare3.automation.render.WarehouseStockViewerRenderer;
import com.chrisfull03.ancientwarfare3.automation.render.WaterwheelGeneratorRenderer;
import com.chrisfull03.ancientwarfare3.automation.render.WindmillBladeAnimationRenderer;
import com.chrisfull03.ancientwarfare3.automation.render.WindmillBladeRenderer;
import com.chrisfull03.ancientwarfare3.automation.render.WindmillGeneratorRenderer;
import com.chrisfull03.ancientwarfare3.automation.render.WorksiteRenderer;
import com.chrisfull03.ancientwarfare3.automation.tile.torque.TileDistributor;
import com.chrisfull03.ancientwarfare3.automation.tile.torque.TileFlywheelController;
import com.chrisfull03.ancientwarfare3.automation.tile.torque.TileHandCrankedGenerator;
import com.chrisfull03.ancientwarfare3.automation.tile.torque.TileStirlingGenerator;
import com.chrisfull03.ancientwarfare3.automation.tile.torque.TileTorqueBase;
import com.chrisfull03.ancientwarfare3.automation.tile.torque.TileTorqueShaft;
import com.chrisfull03.ancientwarfare3.automation.tile.torque.TileTorqueSidedCell;
import com.chrisfull03.ancientwarfare3.automation.tile.torque.TileWaterwheelGenerator;
import com.chrisfull03.ancientwarfare3.automation.tile.torque.TileWindmillController;
import com.chrisfull03.ancientwarfare3.automation.tile.torque.multiblock.TileFlywheelStorage;
import com.chrisfull03.ancientwarfare3.automation.tile.torque.multiblock.TileWindmillBlade;
import com.chrisfull03.ancientwarfare3.automation.tile.warehouse2.TileWarehouseBase;
import com.chrisfull03.ancientwarfare3.automation.tile.warehouse2.TileWarehouseStockLinker;
import com.chrisfull03.ancientwarfare3.automation.tile.warehouse2.TileWarehouseStockViewer;
import com.chrisfull03.ancientwarfare3.automation.tile.worksite.TileWorksiteBase;
import com.chrisfull03.ancientwarfare3.core.AncientWarfareCore;
import com.chrisfull03.ancientwarfare3.core.config.ConfigManager;
import com.chrisfull03.ancientwarfare3.core.network.NetworkHandler;
import com.chrisfull03.ancientwarfare3.core.proxy.ClientProxyBase;
import com.chrisfull03.ancientwarfare3.vehicle.gui.GuiVehicleStats;

import java.util.ArrayList;
import java.util.List;

@SideOnly(Side.CLIENT)
public class ClientProxyAutomation extends ClientProxyBase {

	public ClientProxyAutomation() {
		MinecraftForge.EVENT_BUS.register(this);
	}

	@Override
	public void preInit() {
		super.preInit();

		registerClientOptions();

		NetworkHandler.registerGui(NetworkHandler.GUI_WORKSITE_INVENTORY_SIDE_ADJUST, GuiWorksiteInventorySideSelection.class);
		NetworkHandler.registerGui(NetworkHandler.GUI_WORKSITE_ANIMAL_CONTROL, GuiWorksiteAnimalControl.class);
		NetworkHandler.registerGui(NetworkHandler.GUI_WORKSITE_FISH_CONTROL, GuiWorksiteFishControl.class);
		NetworkHandler.registerGui(NetworkHandler.GUI_WAREHOUSE_CONTROL, GuiWarehouseControl.class);
		NetworkHandler.registerGui(NetworkHandler.GUI_WORKSITE_QUARRY, GuiWorksiteQuarry.class);
		NetworkHandler.registerGui(NetworkHandler.GUI_WORKSITE_QUARRY_BOUNDS, GuiWorksiteQuarryBounds.class);
		NetworkHandler.registerGui(NetworkHandler.GUI_WORKSITE_TREE_FARM, GuiWorksiteTreeFarm.class);
		NetworkHandler.registerGui(NetworkHandler.GUI_WORKSITE_CROP_FARM, GuiWorksiteCropFarm.class);
		NetworkHandler.registerGui(NetworkHandler.GUI_WORKSITE_FRUIT_FARM, GuiWorksiteFruitFarm.class);
		NetworkHandler.registerGui(NetworkHandler.GUI_VEHICLE_STATS, GuiVehicleStats.class);
		NetworkHandler.registerGui(NetworkHandler.GUI_WORKSITE_ANIMAL_FARM, GuiWorksiteAnimalFarm.class);
		NetworkHandler.registerGui(NetworkHandler.GUI_WORKSITE_FISH_FARM, GuiWorksiteFishFarm.class);
		NetworkHandler.registerGui(NetworkHandler.GUI_WORKSITE_BOUNDS, GuiWorksiteBoundsAdjust.class);

		ClientRegistry.bindTileEntitySpecialRenderer(TileWorksiteBase.class, new WorksiteRenderer());
		ClientRegistry.bindTileEntitySpecialRenderer(TileWarehouseBase.class, new WorksiteRenderer());
		ClientRegistry.bindTileEntitySpecialRenderer(TileWarehouseStockViewer.class, new WarehouseStockViewerRenderer());
		ClientRegistry.bindTileEntitySpecialRenderer(TileWarehouseStockLinker.class, new WarehouseStockLinkerRenderer());

		//********************************************CONDUIT / TRANSPORT RENDERS***************************************************************//

		ClientRegistry.bindTileEntitySpecialRenderer(TileTorqueSidedCell.class, new TorqueTransportAnimationRenderer(TorqueJunctionRenderer.INSTANCE));
		ClientRegistry.bindTileEntitySpecialRenderer(TileDistributor.class, new TorqueTransportAnimationRenderer(TorqueDistributorRenderer.INSTANCE));
		ClientRegistry.bindTileEntitySpecialRenderer(TileTorqueShaft.class, new TorqueShaftAnimationRenderer());

		//********************************************STORAGE RENDERS***************************************************************//
		ClientRegistry.bindTileEntitySpecialRenderer(TileFlywheelController.class, new FlywheelControllerAnimationRenderer());
		ClientRegistry.bindTileEntitySpecialRenderer(TileFlywheelStorage.class, new FlywheelStorageAnimationRenderer());

		//********************************************GENERATOR RENDERS***************************************************************//
		ClientRegistry.bindTileEntitySpecialRenderer(TileStirlingGenerator.class, new TorqueAnimationRenderer<>(StirlingGeneratorRenderer.INSTANCE));
		ClientRegistry.bindTileEntitySpecialRenderer(TileWaterwheelGenerator.class, new TorqueAnimationRenderer<TileWaterwheelGenerator>(WaterwheelGeneratorRenderer.INSTANCE) {
			@Override
			protected IExtendedBlockState updateAdditionalProperties(IExtendedBlockState state, TileTorqueBase te) {
				if (te instanceof TileWaterwheelGenerator) {
					return (IExtendedBlockState) state.withProperty(BlockWaterwheelGenerator.VALID_SETUP, ((TileWaterwheelGenerator) te).validSetup);
				}
				return state;
			}
		});
		ClientRegistry.bindTileEntitySpecialRenderer(TileHandCrankedGenerator.class, new TorqueAnimationRenderer<>(HandCrankedGeneratorRenderer.INSTANCE));
		ClientRegistry.bindTileEntitySpecialRenderer(TileWindmillController.class, new TorqueAnimationRenderer<>(WindmillGeneratorRenderer.INSTANCE));
		ClientRegistry.bindTileEntitySpecialRenderer(TileWindmillBlade.class, new WindmillBladeAnimationRenderer());
	}

	@Override
	public void init() {
		super.init();

		AutomationInputHandler.initKeyBindings();
	}

	private void registerClientOptions() {
		ConfigManager.registerConfigCategory(new AutomationCategory("awconfig.automation_config"));
	}

	public static final class AutomationCategory extends DummyCategoryElement {
		public static final ConfigElement renderWorkBounds = new ConfigElement(AWAutomationStatics.renderWorkBounds);

		private AutomationCategory(String name) {
			super(name, name, getElementList());
		}

		private static List<IConfigElement> getElementList() {
			ArrayList<IConfigElement> list = new ArrayList<>();
			list.add(renderWorkBounds);
			return list;
		}
	}

	@SubscribeEvent
	public void onPreTextureStitch(TextureStitchEvent.Pre evt) {

		StirlingGeneratorRenderer.INSTANCE.setSprite(registerSprite(evt, "stirling_generator"));

		HandCrankedGeneratorRenderer.INSTANCE.setSprite(registerSprite(evt, "hand_cranked_generator"));

		WaterwheelGeneratorRenderer.INSTANCE.setSprite(registerSprite(evt, "waterwheel_generator"));

		WindmillGeneratorRenderer.INSTANCE.setSprite(registerSprite(evt, "windmill_generator"));
		WindmillBladeRenderer.INSTANCE.setSprite(registerSprite(evt, "windmill_blade"));
		WindmillBladeRenderer.INSTANCE.setCubeSprite(registerSprite(evt, "windmill_blade_cube"));

		TorqueShaftRenderer.INSTANCE.setSprite(TorqueTier.HEAVY, registerSprite(evt, "torque_shaft_heavy"));
		TorqueShaftRenderer.INSTANCE.setSprite(TorqueTier.MEDIUM, registerSprite(evt, "torque_shaft_medium"));
		TorqueShaftRenderer.INSTANCE.setSprite(TorqueTier.LIGHT, registerSprite(evt, "torque_shaft_light"));

		TorqueJunctionRenderer.INSTANCE.setSprite(TorqueTier.HEAVY, registerSprite(evt, "torque_junction_heavy"));
		TorqueJunctionRenderer.INSTANCE.setSprite(TorqueTier.MEDIUM, registerSprite(evt, "torque_junction_medium"));
		TorqueJunctionRenderer.INSTANCE.setSprite(TorqueTier.LIGHT, registerSprite(evt, "torque_junction_light"));

		TorqueDistributorRenderer.INSTANCE.setSprite(TorqueTier.HEAVY, registerSprite(evt, "torque_distributor_heavy"));
		TorqueDistributorRenderer.INSTANCE.setSprite(TorqueTier.MEDIUM, registerSprite(evt, "torque_distributor_medium"));
		TorqueDistributorRenderer.INSTANCE.setSprite(TorqueTier.LIGHT, registerSprite(evt, "torque_distributor_light"));

		FlywheelControllerRenderer.INSTANCE.setSprite(TorqueTier.HEAVY, registerSprite(evt, "flywheel_controller_heavy"));
		FlywheelControllerRenderer.INSTANCE.setSprite(TorqueTier.MEDIUM, registerSprite(evt, "flywheel_controller_medium"));
		FlywheelControllerRenderer.INSTANCE.setSprite(TorqueTier.LIGHT, registerSprite(evt, "flywheel_controller_light"));

		FlywheelStorageRenderer.INSTANCE.setSprite(false, TorqueTier.HEAVY, registerSprite(evt, "flywheel_small_heavy"));
		FlywheelStorageRenderer.INSTANCE.setSprite(false, TorqueTier.MEDIUM, registerSprite(evt, "flywheel_small_medium"));
		FlywheelStorageRenderer.INSTANCE.setSprite(false, TorqueTier.LIGHT, registerSprite(evt, "flywheel_small_light"));
		FlywheelStorageRenderer.INSTANCE.setSprite(true, TorqueTier.HEAVY, registerSprite(evt, "flywheel_large_heavy"));
		FlywheelStorageRenderer.INSTANCE.setSprite(true, TorqueTier.MEDIUM, registerSprite(evt, "flywheel_large_medium"));
		FlywheelStorageRenderer.INSTANCE.setSprite(true, TorqueTier.LIGHT, registerSprite(evt, "flywheel_large_light"));
	}

	private TextureAtlasSprite registerSprite(TextureStitchEvent.Pre evt, String spriteName) {
		return evt.getMap().registerSprite(new ResourceLocation(AncientWarfareCore.MOD_ID + ":model/automation/" + spriteName));
	}
}
