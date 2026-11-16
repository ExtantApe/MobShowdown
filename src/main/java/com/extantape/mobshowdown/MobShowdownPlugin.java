package com.extantape.mobshowdown;

import com.extantape.mobshowdown.world.Arena;
import com.extantape.mobshowdown.world.Challenges;
import com.extantape.mobshowdown.world.Guard;
import com.extantape.mobshowdown.world.Match;
import com.extantape.mobshowdown.world.Matches;
import com.extantape.mobshowdown.world.Origins;
import com.extantape.mobshowdown.world.Picker;
import com.extantape.mobsquad.api.MobSquadApi;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.command.brigadier.argument.ArgumentTypes;
import io.papermc.paper.command.brigadier.argument.resolvers.selector.PlayerSelectorArgumentResolver;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import java.io.File;
import java.util.function.BiPredicate;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class MobShowdownPlugin extends JavaPlugin {
    private Matches matches;
    private Challenges challenges;
    private Arena arena;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        Settings.Result read = Settings.read(getConfig());
        read.problems().forEach(p -> getLogger().warning("config.yml: " + p));
        Settings settings = read.settings();
        MobSquadApi mobsquad = Bukkit.getServicesManager().load(MobSquadApi.class);
        if (mobsquad == null || mobsquad.version() < 1) {
            getLogger().severe("MobSquad 0.7.0 or newer is needed for its API, so MobShowdown is off.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        BiPredicate<Player, Player> reach = null;
        if (getServer().getPluginManager().isPluginEnabled("Mayor")) {
            try {
                reach = com.extantape.mobshowdown.hook.MayorReach.load();
            } catch (RuntimeException | LinkageError e) {
                getLogger().warning("Couldn't reach Mayor's chat rules: " + e.getMessage());
            }
        }
        if (reach != null) getLogger().info("Challenges follow Mayor's chat rules.");
        else if (settings.requireMayor()) getLogger().warning("Mayor isn't here, so challenges are off (require-mayor: true).");
        else getLogger().info("Mayor isn't here and require-mayor is false, so anyone may challenge anyone.");

        arena = new Arena(settings.arenaWorld(), getLogger());
        arena.open();
        mobsquad.keepOff(settings.arenaWorld());
        matches = new Matches(this, mobsquad, arena, new Origins(new File(getDataFolder(), "origins"), getLogger()), settings);
        Picker picker = new Picker(matches);
        matches.picker(picker);
        challenges = new Challenges(matches, reach);
        var pm = getServer().getPluginManager();
        pm.registerEvents(picker, this);
        pm.registerEvents(new Guard(matches, picker), this);
        pm.registerEvents(challenges, this);
        getServer().getScheduler().runTaskTimer(this, matches, 10L, 10L);
        // Anyone already online with a saved origin (a reload after a crash) goes home.
        for (Player p : Bukkit.getOnlinePlayers()) if (matches.origins().has(p.getUniqueId())) matches.sendHome(p);
        getLogger().info("Arena world " + settings.arenaWorld() + " is ready, with " + arena.designs().size() + " saved design(s).");

        getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, e -> e.registrar().register(
                Commands.literal("mobshowdown")
                        .executes(this::help)
                        .then(Commands.literal("status").requires(s -> s.getSender().hasPermission("mobshowdown.admin")).executes(this::status))
                        .then(Commands.literal("reload").requires(s -> s.getSender().hasPermission("mobshowdown.admin")).executes(this::reload))
                        .then(Commands.literal("end").requires(s -> s.getSender().hasPermission("mobshowdown.admin"))
                                .then(Commands.argument("player", ArgumentTypes.player()).executes(this::end)))
                        // For automated tests on a test server: the console answers a challenge in the player's place.
                        .then(Commands.literal("answer").requires(s -> s.getSender() instanceof ConsoleCommandSender)
                                .then(Commands.argument("player", ArgumentTypes.player())
                                        .then(Commands.argument("answer", StringArgumentType.word()).executes(this::answer))))
                        .build(),
                "Friendly critter battles", java.util.List.of()));
    }

    @Override
    public void onDisable() {
        if (matches != null) matches.endAll();
    }

    private static void say(CommandContext<CommandSourceStack> c, String text, NamedTextColor color) {
        c.getSource().getSender().sendMessage(Component.text(text, color));
    }

    private int help(CommandContext<CommandSourceStack> c) {
        say(c, "MobShowdown: with a critter out, crouch and right-click another player to challenge them.", NamedTextColor.GOLD);
        say(c, "They choose in a dialog. Pick up to " + matches.settings().posseSize() + " critters in the room; first side to run out loses. Nobody gets hurt, and every critter comes back at full health.", NamedTextColor.GRAY);
        return 1;
    }

    private int status(CommandContext<CommandSourceStack> c) {
        say(c, "Matches: " + matches.all().size() + ", challenges waiting: " + challenges.waiting() + ", designs: " + String.join(", ", arena.designs()), NamedTextColor.GOLD);
        for (Match m : matches.all()) {
            Player a = Bukkit.getPlayer(m.players[0]), b = Bukkit.getPlayer(m.players[1]);
            say(c, " room " + m.slot + ": " + (a == null ? "?" : a.getName()) + " vs " + (b == null ? "?" : b.getName()) + ", " + m.phase().name().toLowerCase()
                    + (m.design == null ? ", plain ring" : ", " + m.design), NamedTextColor.GRAY);
        }
        return 1;
    }

    private int reload(CommandContext<CommandSourceStack> c) {
        reloadConfig();
        Settings.Result read = Settings.read(getConfig());
        read.problems().forEach(p -> say(c, "config.yml: " + p, NamedTextColor.YELLOW));
        Settings next = read.settings();
        if (!next.arenaWorld().equals(matches.settings().arenaWorld())) say(c, "arena-world changes after a restart.", NamedTextColor.YELLOW);
        matches.settings(new Settings(next.requireMayor(), next.posseSize(), next.evenLevel(), next.answerSeconds(), next.pickSeconds(), next.countdownSeconds(),
                next.rainCheckSeconds(), matches.settings().arenaWorld(), next.introSound(), next.battleSound(), next.winSound(), next.loseSound()));
        say(c, "MobShowdown config reloaded. require-mayor changes after a restart.", NamedTextColor.GREEN);
        return 1;
    }

    private Player onePlayer(CommandContext<CommandSourceStack> c) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        return c.getArgument("player", PlayerSelectorArgumentResolver.class).resolve(c.getSource()).getFirst();
    }

    private int end(CommandContext<CommandSourceStack> c) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        Player p = onePlayer(c);
        Match m = matches.of(p);
        if (m == null) { say(c, p.getName() + " isn't in a showdown.", NamedTextColor.GRAY); return 0; }
        matches.endNow(m);
        say(c, "Ended the showdown; both players are home.", NamedTextColor.GREEN);
        return 1;
    }

    private int answer(CommandContext<CommandSourceStack> c) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        Player p = onePlayer(c);
        String a = StringArgumentType.getString(c, "answer");
        boolean ok = challenges.answer(p.getUniqueId(), a.equalsIgnoreCase("yes"));
        say(c, ok ? "Answered " + a + " for " + p.getName() + "." : p.getName() + " has no challenge waiting.", ok ? NamedTextColor.GREEN : NamedTextColor.GRAY);
        return ok ? 1 : 0;
    }
}
