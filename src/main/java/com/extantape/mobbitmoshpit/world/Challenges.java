package com.extantape.mobbitmoshpit.world;

import com.extantape.mobbitmoshpit.model.Rules;
import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import io.papermc.paper.registry.data.dialog.body.DialogBody;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.BiPredicate;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickCallback;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;

/**
 * Challenges, with no commands: crouch and right-click another player while one of your Mobbits is out. They get a
 * native dialog and choose; nothing starts without their yes. Only players Posse lets you talk to, both ways, can be
 * challenged, and without Posse challenges stay off unless the config says otherwise. Never from chat or proximity.
 */
public final class Challenges implements Listener {
    private final Matches matches;
    /** Posse's "may A reach B?", or null when Posse isn't there. */
    private final BiPredicate<Player, Player> reach;
    private final Map<UUID, Pending> pending = new HashMap<>();
    private final Map<String, Long> rainChecks = new HashMap<>();

    record Pending(UUID challenger, UUID target, int task) {}

    /**
     * Bots can't crouch where the server sees it, so a test server started with {@code -Dmobbitmoshpit.test.sneak-tag=true}
     * also counts a player with the scoreboard tag {@code mobbitmoshpit-test-sneak} (the same approach as Mobbits' tests).
     * Without that flag the tag means nothing.
     */
    static final boolean TEST_SNEAK = Boolean.getBoolean("mobbitmoshpit.test.sneak-tag");

    static boolean crouching(Player p) {
        return p.isSneaking() || TEST_SNEAK && p.getScoreboardTags().contains("mobbitmoshpit-test-sneak");
    }

    public Challenges(Matches matches, BiPredicate<Player, Player> reach) {
        this.matches = matches;
        this.reach = reach;
    }

    @EventHandler
    public void onCrouchClick(PlayerInteractEntityEvent e) {
        if (e.getHand() != EquipmentSlot.HAND || !(e.getRightClicked() instanceof Player target) || !crouching(e.getPlayer())) return;
        Player me = e.getPlayer();
        if (target.hasMetadata("NPC")) return;
        boolean out = matches.mobbits().hasMobbitOut(me);
        boolean posseReady = reach != null || !matches.settings().requirePosse();
        boolean both = posseReady && (reach == null || reach.test(me, target) && reach.test(target, me));
        Rules.Ask ask = new Rules.Ask(me.equals(target), me.hasPermission("mobbitmoshpit.challenge"), target.hasPermission("mobbitmoshpit.challenge"), out,
                matches.mobbits().enabledIn(me.getWorld()) && me.getWorld().equals(target.getWorld()) && !matches.arena().is(me.getWorld()),
                posseReady, both, matches.busy(me) || matches.busy(target) || pendingFor(me) || pendingFor(target),
                !matches.fighters(target).isEmpty(), !matches.fighters(me).isEmpty(), coolingDown(me, target));
        if (!Rules.isAttempt(ask)) return;
        e.setCancelled(true);
        String no = Rules.refusal(ask);
        if (no != null) {
            me.sendActionBar(Component.text(no, NamedTextColor.GRAY));
            return;
        }
        ask(me, target);
    }

    private boolean pendingFor(Player p) {
        for (Pending x : pending.values()) if (x.challenger().equals(p.getUniqueId()) || x.target().equals(p.getUniqueId())) return true;
        return false;
    }

    private static String pair(Player a, Player b) {
        return a.getUniqueId() + ">" + b.getUniqueId();
    }

    private boolean coolingDown(Player a, Player b) {
        Long until = rainChecks.get(pair(a, b));
        return until != null && until > System.currentTimeMillis();
    }

    private void ask(Player me, Player target) {
        int seconds = matches.settings().answerSeconds();
        int task = Bukkit.getScheduler().runTaskLater(matches.plugin(), () -> timedOut(target.getUniqueId()), seconds * 20L).getTaskId();
        pending.put(target.getUniqueId(), new Pending(me.getUniqueId(), target.getUniqueId(), task));
        ClickCallback.Options once = ClickCallback.Options.builder().uses(1).lifetime(Duration.ofSeconds(seconds)).build();
        Dialog dialog = Dialog.create(b -> b.empty()
                .base(DialogBase.builder(Component.text("Showdown!"))
                        .body(List.of(DialogBody.plainMessage(Component.text(me.getName() + " wants to throw down! Are you ready to tussle, cowboy?"))))
                        .canCloseWithEscape(true)
                        .build())
                .type(DialogType.confirmation(
                        ActionButton.builder(Component.text("Hold my bread!", NamedTextColor.GREEN))
                                .action(DialogAction.customClick((view, who) -> answer(target.getUniqueId(), true), once)).build(),
                        ActionButton.builder(Component.text("Rain check."))
                                .action(DialogAction.customClick((view, who) -> answer(target.getUniqueId(), false), once)).build())));
        target.showDialog(dialog);
        me.sendActionBar(Component.text("You challenged " + target.getName() + ". Waiting for an answer...", NamedTextColor.GRAY));
    }

    /** The target's answer, from the dialog (or, on a test server, the console). */
    public boolean answer(UUID targetId, boolean yes) {
        Pending x = pending.remove(targetId);
        if (x == null) return false;
        Bukkit.getScheduler().cancelTask(x.task());
        Player target = Bukkit.getPlayer(targetId), me = Bukkit.getPlayer(x.challenger());
        if (target == null || me == null) return true;
        String said = yes ? "Hold my bread!" : "Rain check.";
        Dialog popup = Dialog.create(b -> b.empty()
                .base(DialogBase.builder(Component.text("Showdown"))
                        .body(List.of(DialogBody.plainMessage(Component.text(target.getName() + " says... " + said))))
                        .canCloseWithEscape(true).build())
                .type(DialogType.notice()));
        me.showDialog(popup);
        if (!yes) {
            rainChecks.put(pair(me, target), System.currentTimeMillis() + matches.settings().rainCheckSeconds() * 1000L);
            Bukkit.getScheduler().runTaskLater(matches.plugin(), () -> { if (me.isOnline()) me.closeDialog(); }, 60L);
            return true;
        }
        Bukkit.getScheduler().runTaskLater(matches.plugin(), () -> {
            me.closeDialog();
            target.closeDialog();
            if (!me.isOnline() || !target.isOnline()) return;
            String problem = matches.start(me, target);
            if (problem != null) {
                me.sendActionBar(Component.text(problem, NamedTextColor.GRAY));
                target.sendActionBar(Component.text(problem, NamedTextColor.GRAY));
            }
        }, 30L);
        return true;
    }

    private void timedOut(UUID targetId) {
        Pending x = pending.remove(targetId);
        if (x == null) return;
        // No answer (ignored, or closed with Escape) counts as a no: the same cooldown as a rain check, so nobody can
        // send the same player a new challenge every half minute (2026-11-23 review).
        rainChecks.put(x.challenger() + ">" + x.target(), System.currentTimeMillis() + matches.settings().rainCheckSeconds() * 1000L);
        Player target = Bukkit.getPlayer(targetId), me = Bukkit.getPlayer(x.challenger());
        if (target != null) target.closeDialog();
        if (me != null) me.sendActionBar(Component.text((target == null ? "They" : target.getName()) + " didn't answer this time.", NamedTextColor.GRAY));
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        UUID id = e.getPlayer().getUniqueId();
        Pending mine = pending.remove(id);
        if (mine != null) Bukkit.getScheduler().cancelTask(mine.task());
        pending.values().removeIf(x -> {
            if (!x.challenger().equals(id)) return false;
            Bukkit.getScheduler().cancelTask(x.task());
            Player t = Bukkit.getPlayer(x.target());
            if (t != null) t.closeDialog();
            return true;
        });
    }

    public int waiting() {
        return pending.size();
    }
}
