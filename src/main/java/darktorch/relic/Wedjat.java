package darktorch.relic;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * The Wedjat (relics/build-entries/07-tiferet.md, abyss-relics.md 35.1): every living thing within 32 blocks shows through
 * walls as an outline to its wearer, the invisible and the sneaking included. What you see, sees you: every monster outlined
 * knows where you are and comes for you as if it could see you, and every player outlined sees your outline too, with a
 * chime the first time. The outline is drawn only on the seeing player's own screen (EntityMixin), so nobody else sees it.
 * The Elder Disputer gives it, 1 time in 12, while none is held.
 */
public final class Wedjat {
    private Wedjat() {}

    public static final double SEES = 32;
    public static final int DISPUTERS_IN = 4;
    /** On a client, the player whose screen it is; null on a server. Set by the client's setup. */
    public static Supplier<Player> viewer;
    /** Pairs of players who have already heard the chime, by their ids. Forgotten on a restart. */
    private static final Set<String> CHIMED = new HashSet<>();

    /** Whether the player at this screen sees this thing outlined. */
    public static boolean outlined(Entity e) {
        Player me = viewer == null ? null : viewer.get();
        if (me == null || e == me || !(e instanceof LivingEntity l) || !l.isAlive()) return false;
        if (e.distanceToSqr(me) > SEES * SEES) return false;
        // I wear it, so I see everything near; or they wear it and see me, so I see them.
        return Relics.isWorn(me, Relics.WEDJAT.get()) || e instanceof Player them && Relics.isWorn(them, Relics.WEDJAT.get());
    }

    /** Every second, for a wearer: the monsters near come for them, and players near hear of it once. */
    static void tick(ServerPlayer p) {
        if (!Relics.isWorn(p, Relics.WEDJAT.get()) || p.isSpectator()) return;
        ServerLevel level = p.level();
        for (Mob m : seen(p))
            if (m.getTarget() == null || m.getTarget() == p) {
                m.setTarget(p);
                m.getNavigation().moveTo(p, 1);
            }
        for (ServerPlayer other : level.players())
            if (other != p && other.distanceToSqr(p) <= SEES * SEES && CHIMED.add(p.getStringUUID() + other.getStringUUID()))
                other.connection.send(new net.minecraft.network.protocol.game.ClientboundSoundPacket(net.minecraft.core.registries.BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.AMETHYST_BLOCK_CHIME), SoundSource.PLAYERS,
                        p.getX(), p.getEyeY(), p.getZ(), 1f, 1.6f, level.getRandom().nextLong()));
    }

    /** The monsters a wearer outlines, which all know where the wearer is. */
    public static java.util.List<Mob> seen(Player p) {
        return p.level().getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(SEES), m -> m instanceof Enemy && m.isAlive() && m.distanceToSqr(p) <= SEES * SEES);
    }

    /** The Elder Disputer, beaten, gives it 1 time in 4 while none is held. */
    static void drops(net.neoforged.neoforge.event.entity.living.LivingDropsEvent event) {
        if (!(event.getEntity() instanceof darktorch.abyss.mob.Disputer d) || !d.isElder() || !(d.level() instanceof ServerLevel level)) return;
        if (level.getRandom().nextInt(DISPUTERS_IN) != 0 || !RelicRegister.of(level).claim(Relics.WEDJAT.get())) return;
        event.getDrops().add(new net.minecraft.world.entity.item.ItemEntity(level, d.getX(), d.getY() + 1, d.getZ(), RelicRegister.of(level).again(Relics.WEDJAT.get())));
    }

    /** When the server stops: nothing of this world is carried into the next one. */
    static void forgetWorld() {
        CHIMED.clear();
    }
}
