package com.chrisfull03.ancientwarfare3.core.init;

import com.chrisfull03.ancientwarfare3.core.AncientWarfareCore;
import com.chrisfull03.ancientwarfare3.core.container.ContainerBackpack;
import com.chrisfull03.ancientwarfare3.core.container.ContainerEngineeringStation;
import com.chrisfull03.ancientwarfare3.core.container.ContainerInfoTool;
import com.chrisfull03.ancientwarfare3.core.container.ContainerManual;
import com.chrisfull03.ancientwarfare3.core.container.ContainerResearchBook;
import com.chrisfull03.ancientwarfare3.core.container.ContainerResearchStation;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class AWCoreMenus {
	public static final DeferredRegister<MenuType<?>> MENUS =
			DeferredRegister.create(Registries.MENU, AncientWarfareCore.MOD_ID);

	public static final DeferredHolder<MenuType<?>, MenuType<ContainerResearchStation>> RESEARCH_STATION =
			MENUS.register("research_station", () -> IMenuTypeExtension.create(ContainerResearchStation::new));

	public static final DeferredHolder<MenuType<?>, MenuType<ContainerEngineeringStation>> ENGINEERING_STATION =
			MENUS.register("engineering_station", () -> IMenuTypeExtension.create(ContainerEngineeringStation::new));

	public static final DeferredHolder<MenuType<?>, MenuType<ContainerResearchBook>> RESEARCH_BOOK =
			MENUS.register("research_book", () -> IMenuTypeExtension.create(
					(windowId, inv, buf) -> new ContainerResearchBook(windowId, inv)));

	public static final DeferredHolder<MenuType<?>, MenuType<ContainerBackpack>> BACKPACK =
			MENUS.register("backpack", () -> IMenuTypeExtension.create(ContainerBackpack::new));

	public static final DeferredHolder<MenuType<?>, MenuType<ContainerManual>> MANUAL =
			MENUS.register("manual", () -> IMenuTypeExtension.create(
					(windowId, inv, buf) -> new ContainerManual(windowId, inv)));

	public static final DeferredHolder<MenuType<?>, MenuType<ContainerInfoTool>> INFO_TOOL =
			MENUS.register("info_tool", () -> IMenuTypeExtension.create(ContainerInfoTool::new));

	private AWCoreMenus() {}
}
