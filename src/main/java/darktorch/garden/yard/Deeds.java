package darktorch.garden.yard;

import darktorch.garden.yard.Raising.Tally;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
import org.jspecify.annotations.Nullable;

/** Which of the five kinds each thing a child does belongs to (The Yard, section 18), by its name in her record. */
final class Deeds {
    private Deeds() {}

    private static final Map<String, Tally> KINDS = new HashMap<>();

    private static void all(Tally kind, String... names) {
        for (String n : names) KINDS.put(n, kind);
    }

    static {
        all(Tally.AIR, "slide", "wet_slide", "perch", "climb", "fence_walk", "tries_fence_walk", "long_glide", "trick_glide", "trick_night_flight", "trick_soars", "trick_throws", "trick_up", "trick_keeps", "school_hill", "move_glide", "school_paper", CampGames.SWOOP);
        all(Tally.WATER, "pond", "cannonball", "tries_cannonball", "trick_tip", "trick_sail", "trick_skims", "trick_leap", "trick_slick", "school_pond", "move_skip", "school_rain", CampGames.HIGH_JUMP);
        all(Tally.GAMES, "statues", "gate", "hide", "seek", "sand", "butt", "trick_butt", "trick_catch", "trick_finds", "trick_lamp", "trick_chase", "trick_race", "trick_bowls", "trick_turns", "trick_poses", "trick_prints", "trick_shuts",
                "trick_glints", "trick_dark", "trick_mud_pie", "trick_tickle", "school_night", "school_forge", "school_old");
        all(Tally.COMPANY, "flowers", "bell", "piggyback", "tries_piggyback", "trick_ring", "trick_carries_flower", "trick_lends", "trick_mends", "trick_bloom", "learns", "teaches", "tidies", "mark", "castle", "plate", "tune", Watering.NAME, "waters_by_hand");
    }

    static {
        all(Tally.AWAY, "move_lead");
    }

    /** Null for what's of no kind, as who she's played with. */
    static @Nullable Tally of(String what) {
        // Learned by a light on a floor, it's one for the road; played again at home, it's a game.
        if (what.startsWith("trick_camp_")) return Tally.AWAY;
        if (what.startsWith("camp_") || what.startsWith("event_")) return Tally.GAMES;
        return KINDS.get(what);
    }

    // ---- What you do about the yard ----

    /** You've done something there: for each of your children who's up and about, a few more things of her own may count. Standing about does nothing. */
    static void busy(net.minecraft.world.entity.Entity who) {
        if (!(who instanceof ServerPlayer p) || p.isSpectator()) return;
        Lives lives = Lives.of(p.level().getServer());
        if (!lives.inYard(p.getUUID(), p.level(), p.blockPosition())) return;
        for (Life l : lives.ofOwner(p.getUUID())) {
            YardChild c = l.where == Life.Where.HOME ? lives.body(l) : null;
            if (c != null && c.awake()) l.raised.may = Raising.MAY;
        }
    }

    static void register() {
        var bus = NeoForge.EVENT_BUS;
        bus.addListener(EventPriority.LOWEST, (BreakBlockEvent e) -> busy(e.getPlayer()));
        bus.addListener(EventPriority.LOWEST, (BlockEvent.EntityPlaceEvent e) -> busy(e.getEntity()));
        // What's used with an empty hand on nothing in particular, or only looked at, isn't doing anything.
        bus.addListener(EventPriority.LOWEST, true, (PlayerInteractEvent.RightClickBlock e) -> {
            if (!e.getItemStack().isEmpty() || e.isCanceled() || uses(e.getLevel(), e.getPos())) busy(e.getEntity());
        });
        bus.addListener(EventPriority.LOWEST, true, (PlayerInteractEvent.RightClickItem e) -> busy(e.getEntity()));
        bus.addListener(EventPriority.LOWEST, true, (PlayerInteractEvent.EntityInteract e) -> {
            if (e.getTarget() instanceof YardChild) busy(e.getEntity());
        });
        bus.addListener(EventPriority.LOWEST, true, (AttackEntityEvent e) -> {
            if (e.getTarget() instanceof RollingHoop) busy(e.getEntity());
        });
    }

    private static boolean uses(Level level, BlockPos at) {
        BlockState s = level.getBlockState(at);
        return s.getMenuProvider(level, at) != null || s.is(BlockTags.DOORS) || s.is(BlockTags.TRAPDOORS) || s.is(BlockTags.FENCE_GATES) || s.is(BlockTags.BUTTONS) || s.is(BlockTags.BEDS) || s.is(Blocks.LEVER) || s.is(Blocks.NOTE_BLOCK) || s.is(Blocks.BELL) || s.getBlock() instanceof Plinth;
    }

    // ---- A Field Day ----

    /** It's been played to its end, won or lost: who stood in it, and what for. */
    static void stood(ServerLevel level, Map<UUID, List<String>> events) {
        Lives lives = Lives.of(level.getServer());
        events.forEach((child, all) -> {
            Life l = lives.get(child);
            if (l == null) return;
            l.raised.days++;
            for (String e : all) {
                String what = "event_" + e.toLowerCase(java.util.Locale.ROOT);
                l.did(what);
                l.raised.does(Tally.GAMES, what, true);
            }
            lives.look(l);
        });
    }

    // ---- Rain ----

    /** Whoever's been out in this rain already. */
    private static final Set<UUID> WET = new HashSet<>();

    /** Now and then: getting wet is once a rainfall. */
    static void rains(ServerLevel level, List<YardChild> all) {
        if (!level.isRaining()) {
            if (level.dimension() == Level.OVERWORLD) WET.clear();
            return;
        }
        for (YardChild c : all) if (c.life() != null && level.isRainingAt(c.blockPosition().above()) && WET.add(c.life())) c.deed(Tally.WATER, "rain", false);
    }

    static void clear() {
        WET.clear();
    }

    /** In something with a player. */
    static boolean joined(YardChild c) {
        HoopGame g = HoopGame.of(c);
        return g != null && g.played() || Statues.withPlayer(c) || FieldDay.in(c) || Guest.with(c);
    }
}
