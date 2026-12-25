package darktorch.fight;

import darktorch.abyss.AbyssMap;
import darktorch.abyss.Gevurah;
import darktorch.abyss.Slabs;
import darktorch.court.Executioner;
import darktorch.court.Seraph;
import darktorch.relic.ClarentItem;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * What somebody has done in Gevurah since a camp's light last closed their wounds: every point of Wrath, whether or not it has faded since.
 * Only the {@link Separator} reads it.
 */
public final class Tally {
    private Tally() {}

    private static final String TALLY = "darktorch_tally", RAISED = "darktorch_tally_raised", ARCHERS = "darktorch_tally_archers", CREEPERS = "darktorch_tally_creepers";

    /** Whom they killed most, of the two that the bridge knows. */
    public enum Most { NEITHER, ARCHER, CREEPER }

    public static int of(Player p) {
        return p.getPersistentData().getIntOr(TALLY, 0);
    }

    public static void set(Player p, int to) {
        p.getPersistentData().putInt(TALLY, Math.max(0, to));
    }

    public static boolean raised(Player p) {
        return p.getPersistentData().getBooleanOr(RAISED, false);
    }

    public static Most most(Player p) {
        CompoundTag d = p.getPersistentData();
        int a = d.getIntOr(ARCHERS, 0), c = d.getIntOr(CREEPERS, 0);
        return a == 0 && c == 0 ? Most.NEITHER : a >= c ? Most.ARCHER : Most.CREEPER;
    }

    public static void clear(Player p) {
        CompoundTag d = p.getPersistentData();
        for (String k : new String[] {TALLY, RAISED, ARCHERS, CREEPERS}) d.remove(k);
    }

    /** Someone has killed something here. This is asked before the floor counts it, so a full five means that this one will get up again. */
    public static void killed(Player p, Mob m) {
        if (Gevurah.burner(m) || m instanceof Executioner) return;
        CompoundTag d = p.getPersistentData();
        set(p, of(p) + 1);
        if (Gevurah.wrath(p) >= Gevurah.MOST && !(m instanceof Seraph) && !ClarentItem.great(m)) d.putBoolean(RAISED, true);
        String kind = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(m.getType()).getPath();
        String key = kind.equals("wither_archer") ? ARCHERS : kind.equals("war_creeper") ? CREEPERS : null;
        if (key != null) d.putInt(key, d.getIntOr(key, 0) + 1);
    }

    private static boolean here(net.minecraft.world.entity.Entity e) {
        return e.level().dimension() == darktorch.abyss.Abyss.LEVEL && Slabs.slabAt((long) Math.floor(e.getX()), (long) Math.floor(e.getZ())) == AbyssMap.GEVURAH;
    }

    static void register(IEventBus bus) {
        bus.addListener(EventPriority.HIGH, (LivingDeathEvent e) -> {
            if (e.getSource().getEntity() instanceof ServerPlayer p && e.getEntity() instanceof Mob m && m instanceof Enemy && here(m)) killed(p, m);
        });
        bus.addListener((PlayerTickEvent.Post e) -> {
            if (e.getEntity() instanceof ServerPlayer p && p.tickCount % 20 == 7 && of(p) > 0 && here(p) && !Gevurah.open(p)) clear(p);
        });
    }
}
