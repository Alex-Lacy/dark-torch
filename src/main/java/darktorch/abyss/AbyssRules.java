package darktorch.abyss;

import darktorch.abyss.mob.AbyssSpawner;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/** What the Abyss does to whoever is in it: prints in the ash, waking seeds, burning stars, the way in and the way home. */
public final class AbyssRules {
    private AbyssRules() {}

    /** How near an ember seed wakes. */
    private static final double WAKE = 2;
    /** How long you stand in the exit ring before it takes you, in ticks. */
    private static final int LEAVE = 50;
    private static final String FROM = "darktorch_abyss_from", STOOD = "darktorch_abyss_ring";

    static void tick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.dimension() != Abyss.LEVEL) return;
        AbyssMap map = AbyssLight.map(level);
        for (ServerPlayer p : new ArrayList<>(level.players())) {
            if (p.isSpectator() || !p.isAlive()) continue;
            int slab = slab(p);
            if (level.getGameTime() % 20 == 0 && slab < FLOOR.length) reached(p, FLOOR[slab]);
            if (level.getGameTime() % 10 == 0) keepCurse(p);
            if (slab == AbyssMap.KETER) {
                ring(level, map, p);
                SecondTrail.tick(level, map, p);
                KeterGames.tick(level, map, p);
            }
            else if (slab == AbyssMap.CHOKMAH) {
                if (!p.isCreative()) seeds(level, p);
                AbyssSpawner.tick(level, map, p);
            } else if (slab == AbyssMap.BINAH) {
                if (level.getGameTime() % 8 == 0) Graves.read(level, p);
                Daat.tick(level, map, p, slab);
                AbyssSpawner.tick(level, map, p);
            } else if (slab == AbyssMap.DAAT) Daat.tick(level, map, p, slab);
            else if (slab == AbyssMap.CHESED) {
                ChesedStorms.around(level, map, p);
                AbyssSpawner.tick(level, map, p);
            }
            darktorch.abyss.kin.QuietBeasts.tick(level, map, p, slab);
            if (slab == AbyssMap.TIFERET) darktorch.abyss.kin.UpperMobs.city(level, p);
            if (slab == AbyssMap.GEVURAH) {
                Gevurah.around(level, map, p);
                darktorch.abyss.mob.GevurahBeasts.tick(level, map, p);
                AbyssSpawner.tick(level, map, p);
            } else Gevurah.left(p);
            if (slab != AbyssMap.CHESED) ChesedStorms.leftChesed(p);
            ChesedStorms.grounded(p);
        }
        ChesedStorms.tick(level);
        Gevurah.tick(level);
        long time = level.getGameTime();
        List<Entity> burning = new ArrayList<>(), hot = new ArrayList<>();
        for (Entity e : level.getAllEntities()) {
            int slab = slab(e);
            if (slab == AbyssMap.KETER && e instanceof LivingEntity && e.onGround()) prints(level, e);
            else if (slab == AbyssMap.CHOKMAH && time % 10 == 0 && (e instanceof LivingEntity || e instanceof ItemEntity)) burning.add(e);
            // Decorations (displays, frames, paintings) never burn, steam or move, and they're most of what's there.
            else if (slab == AbyssMap.GEVURAH && !(e instanceof net.minecraft.world.entity.Display) && !(e instanceof net.minecraft.world.entity.decoration.HangingEntity)) hot.add(e);
            if (slab > AbyssMap.KETER && slab < AbyssMap.FLOORS && time % 5 == 0 && e instanceof Mob m && e instanceof Enemy) AbyssSpawner.hold(level, map, m);
        }
        for (Entity e : burning) burn(level, map, e, time);
        for (Entity e : hot) {
            Gevurah.touch(level, map, e);
            if (e instanceof Mob m && time % 2 == 0) Gevurah.wreathe(level, m);
        }
    }

    /** The advancement for reaching each floor. */
    private static final String[] FLOOR = {"broken_crown", "scattered_stars", "black_sea", "unknowing", "drowned_mercy", "furnace"};

    private static void reached(ServerPlayer p, String floor) {
        var advancement = p.level().getServer().getAdvancements().get(darktorch.DarkTorchMod.id(floor));
        if (advancement != null) p.getAdvancements().award(advancement, "reached");
    }

    /** Whether something can be harmed at all: not a creative or spectating player. */
    public static boolean canHurt(Entity e) {
        return e.isAlive() && !e.isSpectator() && !(e instanceof Player p && p.isCreative());
    }

    static int slab(Entity e) {
        return Slabs.slabAt((long) Math.floor(e.getX()), (long) Math.floor(e.getZ()));
    }

    /** Thin ash is stood in, not on, so stepOn never hears of it. */
    private static void prints(ServerLevel level, Entity e) {
        BlockPos at = e.blockPosition();
        BlockState state = level.getBlockState(at);
        if (state.getBlock() instanceof PaleAshBlock) PaleAshBlock.trodden(level, at, state, e);
    }

    private static void seeds(ServerLevel level, ServerPlayer p) {
        BlockPos at = p.blockPosition();
        for (BlockPos q : BlockPos.betweenClosed(at.offset(-2, -2, -2), at.offset(2, 2, 2))) {
            BlockState s = level.getBlockState(q);
            if (s.getBlock() instanceof EmberSeedBlock && q.distToCenterSqr(p.position()) <= (WAKE + 0.5) * (WAKE + 0.5)) EmberSeedBlock.wake(level, q.immutable(), s);
        }
    }

    // ---- Stars ----

    /** Twice a second for everything near a star. Fire resistance (or being fireproof) keeps you safe, as it does in lava. */
    private static void burn(ServerLevel level, AbyssMap map, Entity e, long time) {
        double x = Slabs.virtualX((long) Math.floor(e.getX())) + e.getX() - Math.floor(e.getX()), z = Slabs.virtualZ((long) Math.floor(e.getZ())) + e.getZ() - Math.floor(e.getZ());
        double y = e.getY() + e.getBbHeight() * 0.5;
        AbyssMap.Star star = map.nearestStar(AbyssMap.CHOKMAH, x, y, z, AbyssMap.FLARE);
        if (star == null || e.fireImmune()) return;
        double d = Math.sqrt(Math.pow(star.x() - x, 2) + Math.pow(star.y() - y, 2) + Math.pow(star.z() - z, 2));
        if (d > (star.flare(time) >= 1f ? AbyssMap.FLARE : AbyssMap.BURN)) return;
        if (e instanceof ItemEntity item) {
            if (item.getItem().canBeHurtBy(level.damageSources().inFire())) {
                level.sendParticles(ParticleTypes.FLAME, e.getX(), e.getY() + 0.2, e.getZ(), 6, 0.1, 0.1, 0.1, 0.02);
                darktorch.relic.RelicRegister.vanished(item);
                e.discard();
            }
            return;
        }
        e.igniteForSeconds(4);
        if (d <= star.r() + 1.5) e.hurtServer(level, level.damageSources().lava(), 4f);
        else if (time % 20 == 0) e.hurtServer(level, level.damageSources().inFire(), 1f);
    }

    // ---- In and out ----

    /** The arrival island's ground, in slab 0. */
    static Vec3 arrival(AbyssMap map) {
        AbyssMap.Island i = map.island(AbyssMap.KETER, 0, 0, 0);
        return new Vec3(i.x(), i.y() + 1, i.z());
    }

    /**
     * Sends a player to the arrival island in Keter, remembering where they came from. They land behind the ring, looking
     * across it at the nearest crown of the Tree.
     */
    public static boolean enter(ServerPlayer player) {
        ServerLevel abyss = player.level().getServer().getLevel(Abyss.LEVEL);
        if (abyss == null) return false;
        if (player.level() != abyss) {
            CompoundTag from = new CompoundTag();
            from.putString("dimension", player.level().dimension().identifier().toString());
            from.putDouble("x", player.getX());
            from.putDouble("y", player.getY());
            from.putDouble("z", player.getZ());
            player.getPersistentData().put(FROM, from);
        }
        return enter(player, arrival(AbyssLight.map(abyss)));
    }

    /** Lands a player behind the exit ring whose middle this is. */
    static boolean enter(ServerPlayer player, Vec3 at) {
        ServerLevel abyss = player.level().getServer().getLevel(Abyss.LEVEL);
        if (abyss == null) return false;
        double[] crown = AbyssLight.map(abyss).nearestCrown(at.x, at.z);
        double dx = crown[0] - at.x, dz = crown[2] - at.z, d = Math.hypot(dx, dz);
        float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
        Vec3 dest = new Vec3(at.x - dx / d * 8.5, at.y + 2.2, at.z - dz / d * 8.5);
        player.teleport(new TeleportTransition(abyss, dest, Vec3.ZERO, yaw, 4f, TeleportTransition.PLAY_PORTAL_SOUND));
        return true;
    }

    /** Stand still in the fallen halo and it lifts you back to where you came in from. */
    private static void ring(ServerLevel level, AbyssMap map, ServerPlayer p) {
        Vec3 origin = arrival(map);
        BlockPos exit = AbyssGates.inRing(p.position(), BlockPos.containing(origin).below()) ? BlockPos.containing(origin).below() : AbyssGates.of(level).ring(p.position());
        CompoundTag data = p.getPersistentData();
        int stood = data.getIntOr(STOOD, 0);
        if (exit == null) {
            if (stood != 0) data.remove(STOOD);
            return;
        }
        Vec3 at = Vec3.atBottomCenterOf(exit.above());
        data.putInt(STOOD, ++stood);
        if (stood % 2 == 0) {
            double a = stood * 0.5;
            for (int k = 0; k < 4; k++) level.sendParticles(ParticleTypes.END_ROD, at.x + Math.cos(a + k * Math.PI / 2) * 3, at.y + stood * 0.05, at.z + Math.sin(a + k * Math.PI / 2) * 3, 1, 0, 0, 0, 0);
        }
        if (stood == 5) p.sendSystemMessage(net.minecraft.network.chat.Component.translatable("message.darktorch.abyss.going_home"), true);
        if (stood == 5) level.playSound(null, p.blockPosition(), SoundEvents.PORTAL_TRIGGER, SoundSource.BLOCKS, 0.4f, 1.6f);
        if (stood < LEAVE) return;
        data.remove(STOOD);
        if (!AbyssGates.of(level).leave(p, exit)) leave(p);
    }

    public static void leave(ServerPlayer p) {
        CompoundTag from = p.getPersistentData().getCompoundOrEmpty(FROM);
        Identifier id = Identifier.tryParse(from.getStringOr("dimension", ""));
        ServerLevel to = id == null ? null : p.level().getServer().getLevel(ResourceKey.create(Registries.DIMENSION, id));
        if (to == null || !from.contains("x")) {
            p.teleport(p.findRespawnPositionAndUseSpawnBlock(false, TeleportTransition.PLAY_PORTAL_SOUND));
            return;
        }
        Vec3 back = new Vec3(from.getDoubleOr("x", 0), from.getDoubleOr("y", 100), from.getDoubleOr("z", 0));
        out(p, to, back);
    }

    static void out(ServerPlayer p, ServerLevel to, Vec3 at) {
        p.setPortalCooldown();
        p.teleport(new TeleportTransition(to, at, Vec3.ZERO, p.getYRot(), 0, TeleportTransition.PLAY_PORTAL_SOUND));
    }

    // ---- Veils ----

    /** How long the ascent curse lasts, in ticks. Builder's guesses for Balance. */
    private static final int NAUSEA = 120, HUNGER = 200, WEAK = 200;

    /**
     * What climbing out of a floor costs (abyss-dimension-design.md, "The ascent curse" and "Every ascent also
     * costs a heart", AL 2026-12-21). Every veil crossed upward takes a heart, through armour, absorption,
     * resistance and totems, but never kills: it leaves half a heart at worst. Then the curse of the floor left,
     * worse the deeper it is, which milk can't cure (keepCurse puts it back). Da'at's curse is its own: the interface
     * stays gone for 3 minutes after coming up into Binah (AL, 24 December, "Two obols and a lingering blank").
     */
    public static void ascended(ServerPlayer p, int from) {
        if (!p.isCreative() && !p.isSpectator()) charge(p, from);
    }

    /** The price itself, whatever the game mode (game tests' players always count as creative). */
    public static void charge(ServerPlayer p, int from) {
        if (from <= AbyssMap.KETER) return;
        float health = p.getHealth();
        if (health > 1f) {
            p.setHealth(Math.max(1f, health - 2f));
            p.level().playSound(null, p, net.minecraft.sounds.SoundEvents.PLAYER_HURT, net.minecraft.sounds.SoundSource.PLAYERS, 1f, 0.8f);
        }
        if (from == AbyssMap.DAAT) {
            blank(p);
            return;
        }
        curse(p, MobEffects.NAUSEA, NAUSEA);
        curse(p, MobEffects.HUNGER, HUNGER);
        if (from >= AbyssMap.CHESED) {
            curse(p, MobEffects.WEAKNESS, WEAK);
            curse(p, MobEffects.SLOWNESS, WEAK);
        }
    }

    /** The curse's effects, kept by the time each wears off, so that drinking milk only lifts them for a moment. */
    private static final List<net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect>> CURSES = List.of(MobEffects.NAUSEA, MobEffects.HUNGER, MobEffects.WEAKNESS, MobEffects.SLOWNESS);
    private static final String CURSED = "darktorch_ascent_curse";

    private static void curse(ServerPlayer p, net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> effect, int ticks) {
        p.addEffect(new MobEffectInstance(effect, ticks));
        CompoundTag until = p.getPersistentData().getCompoundOrEmpty(CURSED);
        until.putLong(String.valueOf(CURSES.indexOf(effect)), p.level().getGameTime() + ticks);
        p.getPersistentData().put(CURSED, until);
    }

    /** How long Da'at's blank follows a player up, in ticks. */
    public static final int BLANK = 3600;
    private static final String BLANKED = "darktorch_daat_blank";

    /** Da'at's curse: no hotbar, health or names (as inside Da'at) for 3 minutes. Lost on death, like the other curses. */
    public static void blank(ServerPlayer p) {
        long until = p.level().getGameTime() + BLANK;
        p.getPersistentData().putLong(BLANKED, until);
        AbyssNet.blank(p, until);
    }

    /** The game time Da'at's blank lasts until for this player, or 0. */
    public static long blankUntil(ServerPlayer p) {
        long until = p.getPersistentData().getLongOr(BLANKED, 0L);
        return until > p.level().getGameTime() ? until : 0L;
    }

    /** Puts back any of the ascent curse that was cured (milk) before its time was up. */
    /** Is that effect one the floor above gave them for climbing? Nothing takes those off early. */
    public static boolean cursed(ServerPlayer p, net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> effect) {
        int i = CURSES.indexOf(effect);
        return i >= 0 && p.getPersistentData().getCompoundOrEmpty(CURSED).getLongOr(String.valueOf(i), 0L) > p.level().getGameTime();
    }

    public static void keepCurse(ServerPlayer p) {
        CompoundTag until = p.getPersistentData().getCompoundOrEmpty(CURSED);
        if (until.isEmpty()) return;
        long now = p.level().getGameTime();
        boolean left = false;
        for (int i = 0; i < CURSES.size(); i++) {
            long end = until.getLongOr(String.valueOf(i), 0L);
            if (end <= now) continue;
            left = true;
            if (!p.hasEffect(CURSES.get(i))) p.addEffect(new MobEffectInstance(CURSES.get(i), (int) (end - now)));
        }
        if (!left) p.getPersistentData().remove(CURSED);
    }

    static void turnedBack(Entity e) {
        if (e instanceof ServerPlayer p) p.sendSystemMessage(Component.translatable("message.darktorch.abyss.no_deeper"), true);
    }

    /** What it can be set to cost to fall out of Yesod and in again at the top: the price of a floor climbed, and a few seconds' slow falling. */
    static void roundAgain(Entity e) {
        e.resetFallDistance();
        if (e instanceof ServerPlayer p) {
            if (!p.isCreative() && !p.isSpectator()) charge(p, AbyssMap.YESOD);
            p.addEffect(new net.minecraft.world.effect.MobEffectInstance(MobEffects.SLOW_FALLING, 80, 0));
        }
        for (Entity r : e.getPassengers()) roundAgain(r);
    }

    private static final double REACH = 1.3;

    /** Which way the nearest of Da'at's bark lies from someone in the air who has hold of it, or null if they're against it already. */
    public static net.minecraft.world.phys.@org.jspecify.annotations.Nullable Vec3 toBark(LivingEntity e) {
        var box = e.getBoundingBox().inflate(REACH, 0, REACH);
        net.minecraft.world.phys.Vec3 best = null;
        double least = Double.MAX_VALUE;
        for (BlockPos p : BlockPos.betweenClosed(BlockPos.containing(box.minX, box.minY + 0.1, box.minZ), BlockPos.containing(box.maxX, box.maxY, box.maxZ))) {
            if (!climbed(e.level().getBlockState(p))) continue;
            double dx = Math.clamp(e.getX(), p.getX(), p.getX() + 1) - e.getX(), dz = Math.clamp(e.getZ(), p.getZ(), p.getZ() + 1) - e.getZ(), d = dx * dx + dz * dz;
            if (d < least) {
                least = d;
                best = new net.minecraft.world.phys.Vec3(dx, 0, dz);
            }
        }
        return best == null || best.length() < e.getBbWidth() / 2 + 0.08 ? null : best.normalize();
    }

    /** Veilbark, and the black root it becomes under the last veil. */
    private static boolean climbed(net.minecraft.world.level.block.state.BlockState s) {
        return s.is(AbyssBlocks.VEILBARK.get()) || s.is(AbyssBlocks.PITCH_ROOT.get());
    }

    /** Whether someone is against a trunk's veilbark, which is climbed like a ladder (LivingEntityMixin). */
    public static boolean onVeilbark(LivingEntity e) {
        Level level = e.level();
        if (level.dimension() != Abyss.LEVEL || !(e instanceof Player) || e.isSpectator()) return false;
        // In Da'at the trunk is the only road there is, so in the air you keep hold of it across a step in the bark.
        double reach = !e.onGround() && slab(e) == AbyssMap.DAAT ? REACH : 0.08;
        var box = e.getBoundingBox().inflate(reach, 0, reach);
        for (BlockPos p : BlockPos.betweenClosed(BlockPos.containing(box.minX, box.minY + 0.1, box.minZ), BlockPos.containing(box.maxX, box.minY + 1, box.maxZ)))
            if (climbed(level.getBlockState(p))) return true;
        return false;
    }

    /**
     * Whether the land here has been made. Level.isLoaded says yes to a chunk that is only on its way, and looking at a
     * block in one of those stops the whole game until it arrives.
     */
    public static boolean ready(ServerLevel level, BlockPos pos) {
        return level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4) != null;
    }

    private static final String[] WAYS = {"south", "southwest", "west", "northwest", "north", "northeast", "east", "southeast"};

    /** Which way that is, in words. */
    public static net.minecraft.network.chat.Component way(double dx, double dz) {
        return net.minecraft.network.chat.Component.translatable("direction.darktorch." + WAYS[Math.floorMod(Math.round(Math.atan2(-dx, dz) / (Math.PI / 4)), 8)]);
    }

    /** How far that is, near enough to say aloud. */
    public static int about(double far) {
        return far < 20 ? (int) Math.ceil(far) : (int) Math.round(far / 10) * 10;
    }
}
