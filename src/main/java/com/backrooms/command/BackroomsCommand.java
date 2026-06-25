package com.backrooms.command;

import com.backrooms.world.BackroomsLevel;
import com.backrooms.world.BackroomsTravel;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

/**
 * {@code /backrooms tp <level>}, {@code /backrooms exit} and {@code /backrooms list}.
 * Handy for testing and for anyone who would rather not noclip the hard way.
 */
public final class BackroomsCommand {
    private BackroomsCommand() {}

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
            dispatcher.register(CommandManager.literal("backrooms")
                .requires(source -> source.hasPermissionLevel(2))
                .then(CommandManager.literal("list")
                    .executes(ctx -> {
                        ctx.getSource().sendFeedback(() -> Text.literal("§eBackrooms levels:"), false);
                        for (BackroomsLevel level : BackroomsLevel.values()) {
                            ctx.getSource().sendFeedback(
                                () -> Text.literal("§7 - §f" + level.path() + " §8(" + level.displayName() + ")"), false);
                        }
                        return BackroomsLevel.values().length;
                    }))
                .then(CommandManager.literal("exit")
                    .executes(ctx -> {
                        ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                        BackroomsTravel.exitToOverworld(player);
                        return 1;
                    }))
                .then(CommandManager.literal("tp")
                    .then(CommandManager.argument("level", StringArgumentType.word())
                        .suggests((ctx, builder) -> {
                            for (BackroomsLevel level : BackroomsLevel.values()) {
                                builder.suggest(level.path());
                            }
                            return builder.buildFuture();
                        })
                        .executes(ctx -> {
                            ServerPlayerEntity player = ctx.getSource().getPlayerOrThrow();
                            String name = StringArgumentType.getString(ctx, "level");
                            BackroomsLevel level = BackroomsLevel.byPath(name);
                            if (level == null) {
                                ctx.getSource().sendError(Text.literal("Unknown level: " + name));
                                return 0;
                            }
                            BackroomsTravel.enterLevel(player, level);
                            return 1;
                        })))));
    }
}
