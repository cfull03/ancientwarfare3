package com.chrisfull03.ancientwarfare3.core.command;

import com.chrisfull03.ancientwarfare3.core.registry.ResearchRegistry;
import com.chrisfull03.ancientwarfare3.core.research.ResearchGoal;
import com.chrisfull03.ancientwarfare3.core.research.ResearchTracker;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class CommandResearch {
	private static final SuggestionProvider<CommandSourceStack> RESEARCH_SUGGESTIONS = (ctx, builder) ->
			SharedSuggestionProvider.suggest(
					ResearchRegistry.getAllResearchGoals().stream().map(ResearchGoal::getName),
					builder);

	private CommandResearch() {}

	public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("awresearch")
				.requires(source -> source.hasPermission(2))
				.then(Commands.literal("add")
						.then(Commands.argument("player", EntityArgument.player())
								.then(Commands.argument("goal", StringArgumentType.string())
										.suggests(RESEARCH_SUGGESTIONS)
										.executes(ctx -> {
											ServerPlayer player = EntityArgument.getPlayer(ctx, "player");
											String goal = StringArgumentType.getString(ctx, "goal");
											if (!ResearchRegistry.researchExists(goal)) {
												ctx.getSource().sendFailure(Component.translatable("command.aw.research.usage"));
												return 0;
											}
											ResearchTracker.INSTANCE.addResearchFromNotes(player.level(), player.getGameProfile().getName(), goal);
											ctx.getSource().sendSuccess(() -> Component.literal("Added research " + goal + " to " + player.getGameProfile().getName()), true);
											return 1;
										}))))
				.then(Commands.literal("remove")
						.then(Commands.argument("player", EntityArgument.player())
								.then(Commands.argument("goal", StringArgumentType.string())
										.suggests(RESEARCH_SUGGESTIONS)
										.executes(ctx -> {
											ServerPlayer player = EntityArgument.getPlayer(ctx, "player");
											String goal = StringArgumentType.getString(ctx, "goal");
											if (!ResearchRegistry.researchExists(goal)) {
												ctx.getSource().sendFailure(Component.translatable("command.aw.research.usage"));
												return 0;
											}
											ResearchTracker.INSTANCE.removeResearch(player.level(), player.getGameProfile().getName(), goal);
											ctx.getSource().sendSuccess(() -> Component.literal("Removed research " + goal + " from " + player.getGameProfile().getName()), true);
											return 1;
										}))))
				.then(Commands.literal("fill")
						.then(Commands.argument("player", EntityArgument.player())
								.executes(ctx -> {
									ServerPlayer player = EntityArgument.getPlayer(ctx, "player");
									ResearchTracker.INSTANCE.fillResearch(player.level(), player.getGameProfile().getName());
									ctx.getSource().sendSuccess(() -> Component.literal("Filled research for " + player.getGameProfile().getName()), true);
									return 1;
								})))
				.then(Commands.literal("clear")
						.then(Commands.argument("player", EntityArgument.player())
								.executes(ctx -> {
									ServerPlayer player = EntityArgument.getPlayer(ctx, "player");
									ResearchTracker.INSTANCE.clearResearch(player.level(), player.getGameProfile().getName());
									ctx.getSource().sendSuccess(() -> Component.literal("Cleared research for " + player.getGameProfile().getName()), true);
									return 1;
								}))));
	}
}
