package com.chrisfull03.ancientwarfare3.structure.command;

import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.Tuple;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;
import com.chrisfull03.ancientwarfare3.core.command.ISubCommand;
import com.chrisfull03.ancientwarfare3.core.command.RootCommand;
import com.chrisfull03.ancientwarfare3.core.command.SimpleSubCommand;
import com.chrisfull03.ancientwarfare3.core.gamedata.AWGameData;
import com.chrisfull03.ancientwarfare3.core.network.NetworkHandler;
import com.chrisfull03.ancientwarfare3.structure.AncientWarfareStructure;
import com.chrisfull03.ancientwarfare3.structure.config.AWStructureStatics;
import com.chrisfull03.ancientwarfare3.structure.gamedata.StructureEntry;
import com.chrisfull03.ancientwarfare3.structure.gamedata.StructureMap;
import com.chrisfull03.ancientwarfare3.structure.item.ItemStructureScanner;
import com.chrisfull03.ancientwarfare3.structure.item.ItemStructureSettings;
import com.chrisfull03.ancientwarfare3.structure.network.PacketShowBoundingBoxes;
import com.chrisfull03.ancientwarfare3.structure.template.StructureTemplate;
import com.chrisfull03.ancientwarfare3.structure.template.StructureTemplateManager;
import com.chrisfull03.ancientwarfare3.structure.template.WorldGenStructureManager;
import com.chrisfull03.ancientwarfare3.structure.template.build.StructureBuilder;
import com.chrisfull03.ancientwarfare3.structure.template.load.TemplateLoader;
import com.chrisfull03.ancientwarfare3.structure.tile.ScannerTracker;
import com.chrisfull03.ancientwarfare3.structure.worldgen.TerritoryManager;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class CommandStructure extends RootCommand {
	public CommandStructure() {
		registerSubCommand(new DeleteCommand());
		registerSubCommand(new BuildCommand());
		registerSubCommand(new SaveCommand());
		registerSubCommand(new SimpleSubCommand("reload",
				(server, sender, args) -> {
					WorldGenStructureManager.INSTANCE.clearCachedTemplates();
					TerritoryManager.clearTerritoryCache();
					WorldGenStructureManager.INSTANCE.loadBiomeList(); //reset biome to template cache
					TemplateLoader.INSTANCE.reloadAll();
					sender.sendMessage(new TextComponentTranslation("command.aw.structure.reloaded"));
				}));
		registerSubCommand(new ReexportCommand());
		registerSubCommand(new SimpleSubCommand("scannerTp", (server, sender, args) -> {
			if (sender instanceof EntityPlayer) {
				Tuple<Integer, BlockPos> pos = ScannerTracker.getScannerPosByName(args[0]);
				ScannerTracker.teleportAboveScannerBlock((EntityPlayer) sender, pos);
			}


		}) {
			@Override
			public int getMaxArgs() {
				return 1;
			}

			@Override
			public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args, @Nullable BlockPos targetPos) {
				return CommandBase.getListOfStringsMatchingLastWord(args, ScannerTracker.getTrackedScannerNames().toArray(new String[0]));
			}

			@Override
			public String getUsage(ICommandSender sender) {
				return getName() + " <scannerTemplateName>";
			}
		});
		registerSubCommand(new SimpleSubCommand("name", (server, sender, args) -> {
			Optional<StructureEntry> structure = AWGameData.INSTANCE.getPerWorldData(sender.getEntityWorld(), StructureMap.class)
					.getStructureAt(sender.getEntityWorld(), sender.getPosition());

			sender.sendMessage(structure.map(structureEntry -> new TextComponentTranslation("command.aw.structure.name", structureEntry.getName()))
					.orElseGet(() -> new TextComponentTranslation("command.aw.structure.no_structure")));
		}));
		registerSubCommand(new SimpleSubCommand("showBoundingBoxes", (server, sender, args) -> {
			if (sender instanceof EntityPlayerMP) {
				EntityPlayerMP player = (EntityPlayerMP) sender;
				NetworkHandler.sendToPlayer(player, new PacketShowBoundingBoxes(true));
			}
		}));
		registerSubCommand(new SimpleSubCommand("hideBoundingBoxes", (server, sender, args) -> {
			if (sender instanceof EntityPlayerMP) {
				EntityPlayerMP player = (EntityPlayerMP) sender;
				NetworkHandler.sendToPlayer(player, new PacketShowBoundingBoxes(false));
			}
		}));
		registerSubCommand(new StatsCommand());
	}

	@Override
	public String getName() {
		return "awstructure";
	}

	@Override
	public String getUsage(ICommandSender var1) {
		return "command.aw.structure.usage";
	}

	private static class SaveCommand implements ISubCommand {
		@Override
		public String getName() {
			return "save";
		}

		@Override
		public void execute(MinecraftServer server, ICommandSender sender, String[] subArgs) {
			if (sender instanceof EntityLivingBase) {
				ItemStack stack = ((EntityLivingBase) sender).getHeldItemMainhand();
				if (!stack.isEmpty()) {
					ItemStructureSettings settings = ItemStructureSettings.getSettingsFor(stack);
					if (settings.hasPos1() && settings.hasPos2() && settings.hasBuildKey() && (settings.hasName() || subArgs.length > 0)) {
						scanStructure(sender, subArgs, stack, settings);
					} else {
						sender.sendMessage(new TextComponentTranslation("command.aw.structure.incomplete_data"));
					}
				}
			}
		}

		private void scanStructure(ICommandSender sender, String[] subArgs, ItemStack stack, ItemStructureSettings settings) {
			String name = settings.hasName() ? settings.name() : subArgs[0];
			ItemStructureScanner.setStructureName(stack, name);
			if (ItemStructureScanner.scanStructure(sender.getEntityWorld(), stack)) {
				sender.sendMessage(new TextComponentTranslation("command.aw.structure.exported", subArgs[0]));
			}
		}

		@Override
		public int getMaxArgs() {
			return 1;
		}

		@Override
		public String getUsage(ICommandSender sender) {
			return getName() + " [templateName]";
		}
	}

	private static class BuildCommand implements ISubCommand {
		@Override
		public String getName() {
			return "build";
		}

		@Override
		public void execute(MinecraftServer server, ICommandSender sender, String[] subArgs) throws CommandException {
			if (subArgs.length < 4) {
				throw new WrongUsageException(getUsage(sender));
			}

			int x = CommandBase.parseInt(subArgs[1]);
			int y = CommandBase.parseInt(subArgs[2]);
			int z = CommandBase.parseInt(subArgs[3]);
			EnumFacing face = EnumFacing.SOUTH;
			if (subArgs.length > 4) {
				EnumFacing faceArg = EnumFacing.byName(subArgs[4]);
				if (faceArg != null) {
					face = faceArg;
				}
			}
			Optional<StructureTemplate> template = StructureTemplateManager.getTemplate(subArgs[0]);
			if (template.isPresent()) {
				StructureBuilder builder = new StructureBuilder(sender.getEntityWorld(), template.get(), face, new BlockPos(x, y, z));
				builder.instantConstruction();
				sender.sendMessage(new TextComponentTranslation("command.aw.structure.built", subArgs[0], x, y, z));
			} else {
				sender.sendMessage(new TextComponentTranslation("command.aw.structure.not_found", subArgs[0]));
			}
		}

		@Override
		public int getMaxArgs() {
			return 5;
		}

		@Override
		public String getUsage(ICommandSender sender) {
			return getName() + " <templateName> <x> <y> <z> [north:east:south:west]";
		}

		@Override
		public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args, @Nullable BlockPos targetPos) {
			return args.length > 4 ? CommandBase.getListOfStringsMatchingLastWord(args, "north", "east", "south", "west") : Collections.emptyList();
		}
	}

	private static class DeleteCommand implements ISubCommand {
		@Override
		public String getName() {
			return "delete";
		}

		@Override
		public void execute(MinecraftServer server, ICommandSender sender, String[] subArgs) throws CommandException {
			if (subArgs.length < 1) {
				throw new WrongUsageException(getUsage(sender));
			}
			String name = subArgs[0];
			boolean flag = StructureTemplateManager.removeTemplate(name);
			if (flag)//check if var2.len>=3, pull string of end...if string==true, try delete template file for name
			{
				TextComponentTranslation txt = new TextComponentTranslation("command.aw.structure.template_removed", name);
				sender.sendMessage(txt);
				if (subArgs.length > 1) {
					boolean shouldDelete = subArgs[1].equalsIgnoreCase("true");
					if (shouldDelete) {
						if (deleteTemplateFile(name)) {
							txt = new TextComponentTranslation("command.aw.structure.file_deleted", name);
						} else {
							txt = new TextComponentTranslation("command.aw.structure.file_not_found", name);
						}
						sender.sendMessage(txt);
					}
				}
			} else//send template not found message
			{
				sender.sendMessage(new TextComponentTranslation("command.aw.structure.not_found", name));
			}
		}

		private boolean deleteTemplateFile(String name) {
			String path = TemplateLoader.INCLUDE_DIRECTORY + name + "." + AWStructureStatics.templateExtension;
			File file = new File(path);
			if (file.exists()) {
				try {
					Files.delete(file.toPath());
				}
				catch (IOException e) {
					AncientWarfareStructure.LOG.error("Unable to delete file ", e);
				}
				return true;
			}
			return false;
		}

		@Override
		public int getMaxArgs() {
			return 2;
		}

		@Override
		public String getUsage(ICommandSender sender) {
			return getName() + " <templateName> [true to remove the aws file]";
		}
	}

	private static class ReexportCommand implements ISubCommand {
		@Override
		public String getName() {
			return "scannersReexport";
		}

		@Override
		public void execute(MinecraftServer server, ICommandSender sender, String[] args) {
			if (sender instanceof EntityPlayer) {
				boolean reloadMainSettings = false;
				if (args.length == 1) {
					reloadMainSettings = Boolean.parseBoolean(args[0]);
				}
				ScannerTracker.reexportAll((EntityPlayer) sender, reloadMainSettings);
			}
		}

		@Override
		public int getMaxArgs() {
			return 1;
		}

		@Override
		public String getUsage(ICommandSender sender) {
			return getName() + " [true to reload main settings]";
		}
	}

	@Override
	public int getRequiredPermissionLevel() {
		return 2;
	}
}
