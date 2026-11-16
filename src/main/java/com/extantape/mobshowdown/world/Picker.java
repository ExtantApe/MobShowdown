package com.extantape.mobshowdown.world;

import com.extantape.mobshowdown.model.FighterSpec;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;

/**
 * The Bunkhouse in the room: a menu of every critter the player can bring. Click to pick (the order you pick is the
 * order they fight), click again to drop one, then Ready. If time runs out, the strongest are picked for you.
 * Nothing in it is a real item: the menu can't be taken from.
 */
public final class Picker implements Listener {
    private final Matches matches;
    private final Map<UUID, Session> open = new HashMap<>();

    record Session(Match match, List<FighterSpec> choices, List<Integer> picked, Inventory inv) {}

    static final class Holder implements InventoryHolder {
        Inventory inv;
        @Override public Inventory getInventory() { return inv; }
    }

    public Picker(Matches matches) {
        this.matches = matches;
    }

    void open(Player p, Match m) {
        List<FighterSpec> choices = matches.fighters(p);
        choices.sort((x, y) -> Integer.compare(y.level(), x.level()));
        if (choices.size() > 45) choices = new ArrayList<>(choices.subList(0, 45));
        Holder h = new Holder();
        Inventory inv = Bukkit.createInventory(h, 54, Component.text("Pick up to " + matches.settings().posseSize() + " critters"));
        h.inv = inv;
        Session s = new Session(m, choices, new ArrayList<>(), inv);
        open.put(p.getUniqueId(), s);
        draw(s);
        p.openInventory(inv);
    }

    private void draw(Session s) {
        s.inv().clear();
        for (int i = 0; i < s.choices().size(); i++) {
            FighterSpec f = s.choices().get(i);
            int order = s.picked().indexOf(i);
            ItemStack it = new ItemStack(egg(f.species()));
            var meta = it.getItemMeta();
            meta.displayName(Component.text(f.name() + " · Lv " + f.level(), order >= 0 ? NamedTextColor.GOLD : NamedTextColor.WHITE).decoration(TextDecoration.ITALIC, false));
            meta.lore(List.of(Component.text("♥ " + (int) f.maxHealth() + "   hits for " + String.format("%.1f", f.damage()), NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false),
                    Component.text(order >= 0 ? "Picked, fights #" + (order + 1) + ". Click to drop." : "Click to pick.", order >= 0 ? NamedTextColor.GREEN : NamedTextColor.DARK_GRAY).decoration(TextDecoration.ITALIC, false)));
            meta.setEnchantmentGlintOverride(order >= 0);
            it.setItemMeta(meta);
            s.inv().setItem(i, it);
        }
        ItemStack ready = new ItemStack(s.picked().isEmpty() ? Material.GRAY_DYE : Material.LIME_DYE);
        var meta = ready.getItemMeta();
        meta.displayName(Component.text(s.picked().isEmpty() ? "Pick at least one critter" : "Ready! (" + s.picked().size() + " picked)",
                s.picked().isEmpty() ? NamedTextColor.GRAY : NamedTextColor.GREEN).decoration(TextDecoration.ITALIC, false));
        ready.setItemMeta(meta);
        s.inv().setItem(49, ready);
    }

    private static Material egg(String species) {
        Material m = Material.matchMaterial(species.toUpperCase(java.util.Locale.ROOT) + "_SPAWN_EGG");
        return m != null ? m : Material.LEAD;
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        if (!(e.getView().getTopInventory().getHolder() instanceof Holder)) return;
        e.setCancelled(true);
        if (!(e.getWhoClicked() instanceof Player p)) return;
        Session s = open.get(p.getUniqueId());
        if (s == null || e.getClickedInventory() != e.getView().getTopInventory()) return;
        int slot = e.getRawSlot();
        if (slot == 49) {
            if (s.picked().isEmpty()) return;
            List<FighterSpec> posse = new ArrayList<>();
            for (int i : s.picked()) posse.add(s.choices().get(i));
            open.remove(p.getUniqueId());
            p.closeInventory();
            matches.pick(p, posse);
            return;
        }
        if (slot < 0 || slot >= s.choices().size()) return;
        Integer boxed = slot;
        if (s.picked().contains(boxed)) s.picked().remove(boxed);
        else if (s.picked().size() < matches.settings().posseSize()) s.picked().add(slot);
        draw(s);
    }

    @EventHandler
    public void onDrag(InventoryDragEvent e) {
        if (e.getView().getTopInventory().getHolder() instanceof Holder) e.setCancelled(true);
    }

    /** Closed without Ready: it opens again once, a moment later, while there's still time to pick. */
    @EventHandler
    public void onClose(InventoryCloseEvent e) {
        if (!(e.getInventory().getHolder() instanceof Holder) || !(e.getPlayer() instanceof Player p)) return;
        Session s = open.remove(p.getUniqueId());
        if (s == null || s.match().phase() != Match.Phase.PICKING || s.match().picked(s.match().sideOf(p.getUniqueId()))) return;
        Bukkit.getScheduler().runTaskLater(matches.plugin(), () -> {
            if (p.isOnline() && s.match().phase() == Match.Phase.PICKING && matches.of(p) == s.match() && !open.containsKey(p.getUniqueId())
                    && System.currentTimeMillis() < s.match().phaseUntil() - 2000) {
                open.put(p.getUniqueId(), s);
                p.openInventory(s.inv());
            }
        }, 20L);
    }

    public void forget(Player p) {
        open.remove(p.getUniqueId());
    }
}
