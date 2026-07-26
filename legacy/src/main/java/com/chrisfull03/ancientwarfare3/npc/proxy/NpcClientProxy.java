package com.chrisfull03.ancientwarfare3.npc.proxy;

import com.google.common.collect.Sets;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.RenderPotion;
import net.minecraft.client.resources.SkinManager;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.config.ConfigElement;
import net.minecraftforge.fml.client.config.DummyConfigElement.DummyCategoryElement;
import net.minecraftforge.fml.client.config.IConfigElement;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import com.chrisfull03.ancientwarfare3.core.config.ConfigManager;
import com.chrisfull03.ancientwarfare3.core.network.NetworkHandler;
import com.chrisfull03.ancientwarfare3.core.proxy.IClientRegister;
import com.chrisfull03.ancientwarfare3.core.util.TextureImageBased;
import com.chrisfull03.ancientwarfare3.npc.AncientWarfareNPC;
import com.chrisfull03.ancientwarfare3.npc.client.NPCItemColors;
import com.chrisfull03.ancientwarfare3.npc.config.AWNPCStatics;
import com.chrisfull03.ancientwarfare3.npc.entity.NoFriendlyFirePotion;
import com.chrisfull03.ancientwarfare3.npc.entity.NpcBase;
import com.chrisfull03.ancientwarfare3.npc.entity.faction.NpcFaction;
import com.chrisfull03.ancientwarfare3.npc.gui.GuiCombatOrder;
import com.chrisfull03.ancientwarfare3.npc.gui.GuiNpcBard;
import com.chrisfull03.ancientwarfare3.npc.gui.GuiNpcCreativeControls;
import com.chrisfull03.ancientwarfare3.npc.gui.GuiNpcFactionBard;
import com.chrisfull03.ancientwarfare3.npc.gui.GuiNpcFactionSpellcasterWizardry;
import com.chrisfull03.ancientwarfare3.npc.gui.GuiNpcFactionTradeSetup;
import com.chrisfull03.ancientwarfare3.npc.gui.GuiNpcFactionTradeView;
import com.chrisfull03.ancientwarfare3.npc.gui.GuiNpcInventory;
import com.chrisfull03.ancientwarfare3.npc.gui.GuiNpcPlayerOwnedTrade;
import com.chrisfull03.ancientwarfare3.npc.gui.GuiRoutingOrder;
import com.chrisfull03.ancientwarfare3.npc.gui.GuiTownHallInventory;
import com.chrisfull03.ancientwarfare3.npc.gui.GuiTradeOrder;
import com.chrisfull03.ancientwarfare3.npc.gui.GuiUpkeepOrder;
import com.chrisfull03.ancientwarfare3.npc.gui.GuiWorkOrder;
import com.chrisfull03.ancientwarfare3.npc.item.IExtendedReachWeapon;
import com.chrisfull03.ancientwarfare3.npc.render.RenderCommandOverlay;
import com.chrisfull03.ancientwarfare3.npc.render.RenderNpcBase;
import com.chrisfull03.ancientwarfare3.npc.render.RenderNpcFaction;
import com.chrisfull03.ancientwarfare3.npc.render.RenderWorkLines;
import com.chrisfull03.ancientwarfare3.npc.skin.NpcSkinManager;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;

@SideOnly(Side.CLIENT)
public class NpcClientProxy extends NpcCommonProxy {

	private Set<IClientRegister> clientRegisters = Sets.newHashSet();

	public NpcClientProxy() {
		MinecraftForge.EVENT_BUS.register(this);
	}

	@SubscribeEvent
	public void registerModels(ModelRegistryEvent event) {
		for (IClientRegister register : clientRegisters) {
			register.registerClient();
		}
	}

	@Override
	public void addClientRegister(IClientRegister register) {
		clientRegisters.add(register);
	}

	@Override
	public void preInit() {
		super.preInit();

		NetworkHandler.registerGui(NetworkHandler.GUI_NPC_INVENTORY, GuiNpcInventory.class);
		NetworkHandler.registerGui(NetworkHandler.GUI_NPC_FACTION_TRADE_SETUP, GuiNpcFactionTradeSetup.class);
		NetworkHandler.registerGui(NetworkHandler.GUI_NPC_FACTION_TRADE_VIEW, GuiNpcFactionTradeView.class);
		NetworkHandler.registerGui(NetworkHandler.GUI_NPC_WORK_ORDER, GuiWorkOrder.class);
		NetworkHandler.registerGui(NetworkHandler.GUI_NPC_UPKEEP_ORDER, GuiUpkeepOrder.class);
		NetworkHandler.registerGui(NetworkHandler.GUI_NPC_COMBAT_ORDER, GuiCombatOrder.class);
		NetworkHandler.registerGui(NetworkHandler.GUI_NPC_ROUTING_ORDER, GuiRoutingOrder.class);
		NetworkHandler.registerGui(NetworkHandler.GUI_NPC_TOWN_HALL, GuiTownHallInventory.class);
		NetworkHandler.registerGui(NetworkHandler.GUI_NPC_BARD, GuiNpcBard.class);
		NetworkHandler.registerGui(NetworkHandler.GUI_NPC_CREATIVE, GuiNpcCreativeControls.class);
		NetworkHandler.registerGui(NetworkHandler.GUI_NPC_TRADE_ORDER, GuiTradeOrder.class);
		NetworkHandler.registerGui(NetworkHandler.GUI_NPC_PLAYER_OWNED_TRADE, GuiNpcPlayerOwnedTrade.class);
		NetworkHandler.registerGui(NetworkHandler.GUI_NPC_FACTION_BARD, GuiNpcFactionBard.class);
        NetworkHandler.registerGui(NetworkHandler.GUI_TRADE_DEAL_ORDER, GuiTradeDealOrder.class);

		/* optional dependency for EBWizardry spell casters
		 * References to the EBWizardry specific class can only be here, to avoid class loading if the mod is no present.
		 * Any reference outside of the lambdas will crash the game if EBWizardry is not present */
		Supplier<Runnable> registerGuiNpcFactionSpellcasterWizardry = () -> () -> {
			NetworkHandler.registerGui(NetworkHandler.GUI_NPC_FACTION_SPELLCASTER_WIZARDRY, GuiNpcFactionSpellcasterWizardry.class);
		};

		if (Loader.isModLoaded("ebwizardry")) {
			registerGuiNpcFactionSpellcasterWizardry.get().run();
		}

		RenderingRegistry.registerEntityRenderingHandler(NpcBase.class, RenderNpcBase::new);
		RenderingRegistry.registerEntityRenderingHandler(NpcFaction.class, RenderNpcFaction::new);
		RenderingRegistry.registerEntityRenderingHandler(NoFriendlyFirePotion.class, renderManager -> new RenderPotion(renderManager, Minecraft.getMinecraft().getRenderItem()));

		MinecraftForge.EVENT_BUS.register(RenderWorkLines.INSTANCE);
		MinecraftForge.EVENT_BUS.register(RenderCommandOverlay.INSTANCE);
		MinecraftForge.EVENT_BUS.register(new IExtendedReachWeapon.MouseClickHandler());

		registerClientOptions();
	}

	@Override
	public void init() {
		super.init();

		NPCItemColors.init();
	}

	private void registerClientOptions() {
		ConfigManager.registerConfigCategory(new NpcCategory("awconfig.npc_config"));
	}

	@Override
	public void loadSkins() {
		NpcSkinManager.loadSkins();
	}

	@Override
	public Optional<ResourceLocation> loadSkinPackImage(String imageName, InputStream is) {
		try {
			BufferedImage image = ImageIO.read(is);
			ResourceLocation loc = new ResourceLocation("ancientwarfare:skinpack/" + imageName);
			TextureImageBased tex = new TextureImageBased(loc, image);
			Minecraft.getMinecraft().renderEngine.loadTexture(loc, tex);
			return Optional.of(loc);
		}
		catch (IOException e) {
			AncientWarfareNPC.LOG.error("Error reading image {}", imageName);
		}
		return Optional.empty();
	}

	@Override
	public Optional<ResourceLocation> getPlayerSkin(String name) {
		Optional<GameProfile> gp = getProfile(name);
		if (gp.isPresent()) {
			SkinManager manager = Minecraft.getMinecraft().getSkinManager();
			Map<MinecraftProfileTexture.Type, MinecraftProfileTexture> map = manager.loadSkinFromCache(gp.get());
			if (map.containsKey(MinecraftProfileTexture.Type.SKIN)) {
				return Optional.of(manager.loadSkin(map.get(MinecraftProfileTexture.Type.SKIN), MinecraftProfileTexture.Type.SKIN));
			}
		}
		return Optional.empty();
	}

	private static final class NpcCategory extends DummyCategoryElement {

		private NpcCategory(String arg0) {
			super(arg0, arg0, getElementList());
		}

		private static List<IConfigElement> getElementList() {
			ArrayList<IConfigElement> list = new ArrayList<>();
			list.add(new ConfigElement(AWNPCStatics.renderAI));
			list.add(new ConfigElement(AWNPCStatics.renderFriendlyNames));
			list.add(new ConfigElement(AWNPCStatics.renderFriendlyHealth));
			list.add(new ConfigElement(AWNPCStatics.renderHostileNames));
			list.add(new ConfigElement(AWNPCStatics.renderHostileHealth));
			list.add(new ConfigElement(AWNPCStatics.renderTeamColors));
			list.add(new ConfigElement(AWNPCStatics.renderWorkPoints));
			return list;
		}
	}

}
