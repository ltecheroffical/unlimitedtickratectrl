package net.ltecher.unlimitedtickratectrl;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.server.ServerTickManager;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.mojang.brigadier.arguments.FloatArgumentType;

public class UnlimitedTickRateCtrl implements ModInitializer {
	public static final String MOD_ID = "unlimited-tick-rate-control";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
			dispatcher.register(CommandManager.literal("ultimatetick")
				.requires(src -> src.hasPermissionLevel(2))
				.then(CommandManager.literal("rate")
					.then(CommandManager.argument("rate", FloatArgumentType.floatArg())
						.executes(ctx -> {
							ServerCommandSource source = ctx.getSource();
							float rate = FloatArgumentType.getFloat(ctx, "rate");
							ServerTickManager manager = source.getServer().getTickManager();
							manager.setTickRate(rate);
							ctx.getSource().sendFeedback(() -> Text.literal(String.format("Tick rate updated to %f", rate)), true);
							return (int) rate;
						})
					)
				)
				.then(CommandManager.literal("freeze")
					.executes(ctx -> {
						ServerCommandSource source = ctx.getSource();
						ServerTickManager manager = source.getServer().getTickManager();
							ctx.getSource().sendFeedback(() -> Text.literal("Time is frozen"), true);
						manager.setFrozen(true);
						return 1;
					})
				)
				.then(CommandManager.literal("unfreeze")
					.executes(ctx -> {
						ServerCommandSource source = ctx.getSource();
						ServerTickManager manager = source.getServer().getTickManager();
							ctx.getSource().sendFeedback(() -> Text.literal("Time is normal"), true);
						manager.setFrozen(false);
						return 1;
					})
				)
			);
		});
	}
}
