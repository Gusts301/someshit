package dev.orbitalstrike;

import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.Locale;

/** Server-authoritative command panel. The owner is trusted without granting normal OP status. */
public final class OrbitalCommands {
    private OrbitalCommands() {}

    public static boolean isOwner(ServerPlayer player) {
        return player != null && "Egl53110".equals(player.getGameProfile().name());
    }

    private static boolean isAdmin(net.minecraft.commands.CommandSourceStack source) {
        return source.getEntity() == null || (source.getEntity() instanceof ServerPlayer player
                && (isOwner(player) || player.level().getServer().getPlayerList().isOp(
                new net.minecraft.server.players.NameAndId(player.getGameProfile().id(), player.getGameProfile().name()))));
    }

    private static boolean isOwnerSource(net.minecraft.commands.CommandSourceStack source) {
        return source.getEntity() instanceof ServerPlayer player && isOwner(player);
    }

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
            dispatcher.register(Commands.literal("orbitalstrike")
                .then(Commands.literal("help").executes(ctx -> {
                    ctx.getSource().sendSuccess(() -> Component.literal("Orbital Strike 2.1: press O for the owner panel; /orbitalstrike give <player>, flight, blocks <search>, allow, set, adjust, exec <command>"), false);
                    return 1;
                }))
                .then(Commands.literal("exec").requires(OrbitalCommands::isOwnerSource)
                    .then(Commands.argument("command", StringArgumentType.greedyString()).executes(ctx -> {
                        String command = StringArgumentType.getString(ctx, "command").trim();
                        if (command.isEmpty() || command.length() > 256 || command.startsWith("/")) {
                            ctx.getSource().sendFailure(Component.literal("Enter one command without a leading slash (maximum 256 characters)."));
                            return 0;
                        }
                        // Execute with server permission level 4, while retaining the authenticated owner as source.
                        ctx.getSource().getServer().getCommands()
                                .performPrefixedCommand(ctx.getSource().withPermission(net.minecraft.server.permissions.LevelBasedPermissionSet.OWNER), command);
                        return 1;
                    })))
                .then(Commands.literal("give").requires(OrbitalCommands::isAdmin)
                    .then(Commands.argument("player", EntityArgument.player()).executes(ctx -> {
                        ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
                        ItemStack stack = new ItemStack(OrbitalStrikeMod.controller);
                        if (!target.getInventory().add(stack)) {
                            ctx.getSource().sendFailure(Component.literal("Target inventory is full; no controller was delivered."));
                            return 0;
                        }
                        ctx.getSource().sendSuccess(() -> Component.literal("Controller delivered to " + target.getGameProfile().name()), true);
                        return 1;
                    })))
                .then(Commands.literal("flight").requires(s -> s.getPlayer() != null && OrbitalStrikeMod.config.canUse(s.getPlayer()))
                    .executes(ctx -> {
                        ServerPlayer player = ctx.getSource().getPlayerOrException();
                        boolean enable = !player.getAbilities().mayfly;
                        player.getAbilities().mayfly = enable;
                        if (!enable) player.getAbilities().flying = false;
                        player.onUpdateAbilities();
                        ctx.getSource().sendSuccess(() -> Component.literal("Orbital flight " + (enable ? "enabled" : "disabled")), false);
                        return 1;
                    }))
                .then(Commands.literal("blocks").then(Commands.argument("search", StringArgumentType.greedyString()).executes(ctx -> {
                    String query = StringArgumentType.getString(ctx, "search").toLowerCase(Locale.ROOT);
                    int shown = 0;
                    for (var block : BuiltInRegistries.BLOCK) {
                        String id = BuiltInRegistries.BLOCK.getKey(block).toString();
                        if (id.toLowerCase(Locale.ROOT).contains(query)) {
                            ctx.getSource().sendSuccess(() -> Component.literal(id), false);
                            if (++shown >= 25) break;
                        }
                    }
                    final int count = shown;
                    ctx.getSource().sendSuccess(() -> Component.literal("Showing " + count + " matching block IDs (maximum 25)."), false);
                    return shown;
                })))
                .then(Commands.literal("allow").requires(OrbitalCommands::isAdmin)
                    .then(Commands.literal("list").executes(ctx -> {
                        ctx.getSource().sendSuccess(() -> Component.literal("Allowed users: " + String.join(", ", OrbitalStrikeMod.config.allowedUsers)), false);
                        return OrbitalStrikeMod.config.allowedUsers.size();
                    }))
                    .then(Commands.literal("add").then(Commands.argument("username", StringArgumentType.word()).executes(ctx -> {
                        String name = StringArgumentType.getString(ctx, "username");
                        var users = OrbitalStrikeMod.config.allowedUsers;
                        if (!users.contains(name)) users.add(name);
                        OrbitalStrikeMod.config.save();
                        ctx.getSource().sendSuccess(() -> Component.literal("Allowed " + name), true);
                        return 1;
                    })))
                    .then(Commands.literal("remove").then(Commands.argument("username", StringArgumentType.word()).executes(ctx -> {
                        String name = StringArgumentType.getString(ctx, "username");
                        boolean removed = OrbitalStrikeMod.config.allowedUsers.remove(name);
                        OrbitalStrikeMod.config.save();
                        ctx.getSource().sendSuccess(() -> Component.literal(removed ? "Removed " + name : name + " was not allowed"), true);
                        return removed ? 1 : 0;
                    }))))
                .then(Commands.literal("set").requires(OrbitalCommands::isAdmin)
                    .then(Commands.literal("range").then(Commands.argument("value", IntegerArgumentType.integer(8, 512)).executes(ctx -> setInt("range", IntegerArgumentType.getInteger(ctx,"value"), ctx.getSource()))))
                    .then(Commands.literal("beam-height").then(Commands.argument("value", IntegerArgumentType.integer(16, 384)).executes(ctx -> setInt("beam-height", IntegerArgumentType.getInteger(ctx,"value"), ctx.getSource()))))
                    .then(Commands.literal("nuke-radius").then(Commands.argument("value", IntegerArgumentType.integer(1, 48)).executes(ctx -> setInt("nuke-radius", IntegerArgumentType.getInteger(ctx,"value"), ctx.getSource()))))
                    .then(Commands.literal("stab-radius").then(Commands.argument("value", IntegerArgumentType.integer(0, 4)).executes(ctx -> setInt("stab-radius", IntegerArgumentType.getInteger(ctx,"value"), ctx.getSource()))))
                    .then(Commands.literal("blocks-per-tick").then(Commands.argument("value", IntegerArgumentType.integer(100, 20000)).executes(ctx -> setInt("blocks-per-tick", IntegerArgumentType.getInteger(ctx,"value"), ctx.getSource()))))
                    .then(Commands.literal("nuke-damage").then(Commands.argument("value", FloatArgumentType.floatArg(0, 10000)).executes(ctx -> setFloat(true, FloatArgumentType.getFloat(ctx,"value"), ctx.getSource()))))
                    .then(Commands.literal("stab-damage").then(Commands.argument("value", FloatArgumentType.floatArg(0, 10000)).executes(ctx -> setFloat(false, FloatArgumentType.getFloat(ctx,"value"), ctx.getSource())))))
                .then(Commands.literal("adjust").requires(OrbitalCommands::isAdmin)
                    .then(Commands.argument("setting", StringArgumentType.word())
                        .then(Commands.argument("amount", IntegerArgumentType.integer(-1000, 1000)).executes(ctx -> adjust(
                                StringArgumentType.getString(ctx, "setting"),
                                IntegerArgumentType.getInteger(ctx, "amount"), ctx.getSource())))))
                .then(Commands.literal("reload").requires(OrbitalCommands::isAdmin).executes(ctx -> {
                    OrbitalStrikeMod.config = OrbitalConfig.load();
                    ctx.getSource().sendSuccess(() -> Component.literal("Orbital Strike config reloaded."), true);
                    return 1;
                }))
            )
        );
    }

    private static int setInt(String key, int value, net.minecraft.commands.CommandSourceStack source) {
        var c = OrbitalStrikeMod.config;
        switch (key) {
            case "range" -> c.range = value;
            case "beam-height" -> c.beamHeight = value;
            case "nuke-radius" -> c.nukeRadius = value;
            case "stab-radius" -> c.stabRadius = value;
            case "blocks-per-tick" -> c.blocksPerTick = value;
        }
        c.save();
        source.sendSuccess(() -> Component.literal(key + " set to " + value), true);
        return 1;
    }

    private static int setFloat(boolean nuke, float value, net.minecraft.commands.CommandSourceStack source) {
        if (nuke) OrbitalStrikeMod.config.nukeDamage = value;
        else OrbitalStrikeMod.config.stabDamage = value;
        OrbitalStrikeMod.config.save();
        source.sendSuccess(() -> Component.literal((nuke ? "NUKE" : "STAB") + " damage set to " + value), true);
        return 1;
    }

    private static int adjust(String setting, int amount, net.minecraft.commands.CommandSourceStack source) {
        var c = OrbitalStrikeMod.config;
        switch (setting) {
            case "nuke-damage" -> c.nukeDamage = Math.max(0, Math.min(10000, c.nukeDamage + amount));
            case "stab-damage" -> c.stabDamage = Math.max(0, Math.min(10000, c.stabDamage + amount));
            case "nuke-radius" -> c.nukeRadius = Rules.clamp(c.nukeRadius + amount, 1, 48);
            case "stab-radius" -> c.stabRadius = Rules.clamp(c.stabRadius + amount, 0, 4);
            case "range" -> c.range = Rules.clamp(c.range + amount, 8, 512);
            default -> {
                source.sendFailure(Component.literal("Adjustable: nuke-damage, stab-damage, nuke-radius, range"));
                return 0;
            }
        }
        c.save();
        source.sendSuccess(() -> Component.literal(setting + " updated by " + amount + ". Current values are saved in config/orbitalstrike.json."), true);
        return 1;
    }
}
