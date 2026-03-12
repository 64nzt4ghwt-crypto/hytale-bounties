package com.howlstudio.bounties;
import com.hypixel.hytale.component.Ref; import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractPlayerCommand;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import java.nio.file.*; import java.util.*;

public class BountyManager {
    private final Path dataDir;
    private final Map<String,Double> bounties = new LinkedHashMap<>();
    private final Map<String,String> placedBy = new LinkedHashMap<>();

    public BountyManager(Path d) {
        this.dataDir = d;
        try { Files.createDirectories(d); } catch (Exception e) {}
        load();
    }

    public int getBountyCount() { return bounties.size(); }
    public double getBounty(String name) { return bounties.getOrDefault(name.toLowerCase(), 0.0); }

    public void addBounty(String target, String fromPlayer, double amount) {
        bounties.merge(target.toLowerCase(), amount, Double::sum);
        placedBy.put(target.toLowerCase(), fromPlayer);
        save();
        broadcast("[Bounty] §c" + fromPlayer + "§r placed a §6" + String.format("%.0f", amount) + " coin§r bounty on §e" + target + "§r!");
    }

    public double collect(String target) {
        Double b = bounties.remove(target.toLowerCase());
        placedBy.remove(target.toLowerCase());
        if (b != null && b > 0) save();
        return b != null ? b : 0;
    }

    public void save() {
        try {
            StringBuilder sb = new StringBuilder();
            for (var e : bounties.entrySet())
                sb.append(e.getKey() + "|" + e.getValue() + "|" + placedBy.getOrDefault(e.getKey(), "?") + "\n");
            Files.writeString(dataDir.resolve("bounties.txt"), sb.toString());
        } catch (Exception e) {}
    }

    private void load() {
        try {
            Path f = dataDir.resolve("bounties.txt");
            if (!Files.exists(f)) return;
            for (String l : Files.readAllLines(f)) {
                String[] p = l.split("\\|", 3);
                if (p.length == 3) {
                    bounties.put(p[0], Double.parseDouble(p[1]));
                    placedBy.put(p[0], p[2]);
                }
            }
        } catch (Exception e) {}
    }

    private void broadcast(String msg) {
        try { for (PlayerRef p : Universe.get().getPlayers()) p.sendMessage(Message.raw(msg)); } catch (Exception e) {}
        System.out.println(msg);
    }

    public AbstractPlayerCommand getBountyCommand() {
        return new AbstractPlayerCommand("bounty", "Bounty system. /bounty list|place <player> <amount>|info <player>") {
            @Override
            protected void execute(CommandContext ctx, Store<EntityStore> store, Ref<EntityStore> ref, PlayerRef playerRef, World world) {
                String[] args = ctx.getInputString().trim().split("\\s+", 3);
                String sub = args.length > 0 ? args[0].toLowerCase() : "list";
                switch (sub) {
                    case "list" -> {
                        if (bounties.isEmpty()) { playerRef.sendMessage(Message.raw("[Bounty] No active bounties.")); break; }
                        playerRef.sendMessage(Message.raw("=== Active Bounties ==="));
                        for (var e : bounties.entrySet())
                            playerRef.sendMessage(Message.raw("  §e" + e.getKey() + "§r — §6" + String.format("%.0f", e.getValue()) + " coins§r"));
                    }
                    case "place" -> {
                        if (args.length < 3) { playerRef.sendMessage(Message.raw("Usage: /bounty place <player> <amount>")); break; }
                        try {
                            double amt = Double.parseDouble(args[2]);
                            if (amt < 10) { playerRef.sendMessage(Message.raw("[Bounty] Minimum: 10 coins.")); break; }
                            if (args[1].equalsIgnoreCase(playerRef.getUsername())) { playerRef.sendMessage(Message.raw("[Bounty] Can't bounty yourself.")); break; }
                            addBounty(args[1], playerRef.getUsername(), amt);
                        } catch (Exception e) { playerRef.sendMessage(Message.raw("Usage: /bounty place <player> <amount>")); }
                    }
                    case "info" -> {
                        if (args.length < 2) break;
                        double b = getBounty(args[1]);
                        if (b <= 0) { playerRef.sendMessage(Message.raw("[Bounty] No bounty on " + args[1])); break; }
                        playerRef.sendMessage(Message.raw("[Bounty] §e" + args[1] + "§r has §6" + String.format("%.0f", b) + " coin§r bounty."));
                    }
                    default -> playerRef.sendMessage(Message.raw("Usage: /bounty list | place <player> <amount> | info <player>"));
                }
            }
        };
    }
}
