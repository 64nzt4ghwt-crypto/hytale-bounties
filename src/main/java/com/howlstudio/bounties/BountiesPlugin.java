package com.howlstudio.bounties;
import com.hypixel.hytale.server.core.command.system.CommandManager;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
/** BountySystem — Place bounties on players. Kill them to collect the reward. */
public final class BountiesPlugin extends JavaPlugin {
    private BountyManager mgr;
    public BountiesPlugin(JavaPluginInit init){super(init);}
    @Override protected void setup(){
        System.out.println("[Bounties] Loading...");
        mgr=new BountyManager(getDataDirectory());
        CommandManager.get().register(mgr.getBountyCommand());
        System.out.println("[Bounties] Ready. "+mgr.getBountyCount()+" active bounties.");
    }
    @Override protected void shutdown(){if(mgr!=null)mgr.save();System.out.println("[Bounties] Stopped.");}
}
