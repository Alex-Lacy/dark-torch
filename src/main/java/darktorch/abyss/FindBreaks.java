package darktorch.abyss;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import darktorch.DarkTorchMod;
import darktorch.relic.RelicRegister;
import darktorch.relic.Relics;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import org.jspecify.annotations.Nullable;

/**
 * Small finds break (breakable-finds/spec.md, AL's word of 29 December). Hit one twice, or four times if it's large, and all of it goes at
 * once with what it's made of. Its display pieces go; its real blocks stay and are mined as themselves. If what it rests on goes, it falls
 * and gives the same. A few give a relic as well. Their drops are loot tables, loot_table/finds/name.json.
 */
@EventBusSubscriber(modid = DarkTorchMod.MODID)
public final class FindBreaks {
    private FindBreaks() {}

    /** What every piece of a find carries, with its id after it. */
    static final String TAG = "darktorch.find:";
    /** A relic to be seen in a find, with its item after it: only there while nobody has one. */
    static final String GLOW = "darktorch.find_glow:";
    /** Hits that are more than this far apart start again, in ticks, so a stray swing in a fight breaks nothing. */
    static final int FORGETS = 40;
    /** The most parts a find has, and their sizes. */
    public static final int MOST = 12;
    static final double LONGEST = 1.4, JOIN = 0.9, WIDEST = 1.5, LEAST = 0.3;

    /** One find's line in the table: a breakable one or a mark, how many hits, what it sounds like, and whether it gives a decoration or waits for AL. */
    public record Info(boolean mark, int hits, String sound, boolean keepsake, boolean waiting) {}

    private static final Map<String, Info> INFO = read();

    private static Map<String, Info> read() {
        Map<String, Info> out = new HashMap<>();
        try (InputStream in = FindBreaks.class.getResourceAsStream("/data/darktorch/find_breaks.json")) {
            if (in == null) return out;
            JsonObject all = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            for (String name : all.keySet()) {
                JsonObject o = all.getAsJsonObject(name);
                out.put(name, new Info(o.get("kind").getAsString().equals("M"), o.get("hits").getAsInt(), o.get("sound").getAsString(), o.get("keepsake").getAsBoolean(), o.get("waiting").getAsBoolean()));
            }
        } catch (java.io.IOException e) {
            throw new IllegalStateException("Can't read find_breaks.json", e);
        }
        return Map.copyOf(out);
    }

    public static @Nullable Info info(String name) {
        return INFO.get(name);
    }

    /** Every find in the table. */
    public static Set<String> all() {
        return INFO.keySet();
    }

    /** Whether a find gets parts: breakable or a mark. The decorations wait for their blocks, and two of them for AL. */
    public static boolean breaks(String name) {
        Info i = INFO.get(name);
        return i != null && !i.waiting;
    }

    static String tag(long id) {
        return TAG + Long.toHexString(id);
    }

    // ---- Relics ----

    /** A relic a find may give: one time in so many, whether only one is out at a time, and whether only a find that shows it gives it. */
    record Gift(Supplier<? extends Item> item, int oneIn, boolean once, boolean shown) {}

    /** Relics checked the pairings (relics/small-finds-relic-check-2026-12-29.md) and Balance set the chances (balance/relics/33-breakable-small-finds.md). */
    static final Map<String, Gift> GIFTS = Map.ofEntries(
            Map.entry("gevurah_heart_scale", new Gift(Relics.KEPT_HEART, 24, true, false)),
            Map.entry("gevurah_stake", new Gift(Relics.SOOT_JAR, 13, true, false)),
            Map.entry("yesod_mist_lantern", new Gift(Relics.LAMP, 13, true, true)),
            Map.entry("tiferet_stone_pillow", new Gift(Relics.JACOBS_LADDER, 1, true, false)),
            Map.entry("keter_sandal", new Gift(Relics.EMPEDOCLES_SANDAL, 6, false, false)),
            Map.entry("binah_caught_veil", new Gift(Relics.MOURNERS_VEIL, 3, false, false)),
            Map.entry("hod_city_seal", new Gift(Relics.RED_TAPE, 1, false, false)),
            Map.entry("netzach_spilled_amphora", new Gift(Relics.GOLD_LACQUER, 2, false, false)),
            Map.entry("chokmah_star_bucket", new Gift(Relics.CAUGHT_STAR, 7, true, true)),
            Map.entry("yesod_single_boot", new Gift(Relics.MOON_BOOTS, 8, true, false)),
            Map.entry("yesod_open_bed", new Gift(Relics.SLEEPWALKER, 8, true, false)));

    /** Whether this one find of its kind is the one that shows its relic: one lantern in 13 is the Lamp itself, one bucket in 7 has the Star in it. */
    public static boolean shows(String name, long id) {
        Gift g = GIFTS.get(name);
        return g != null && g.shown && AbyssMap.unit(AbyssMap.mix(id, 11, 0, 411), 0) * g.oneIn < 1;
    }

    /** Where a find that shows its relic has it. A first draft, for Astra to look at. */
    static void dress(Kit k, String name, long id) {
        if (!shows(name, id)) return;
        if (name.equals("yesod_mist_lantern")) k.glow(1, 1.85, 0, "darktorch:lamp", 0.5);
        else k.glow(0, 1.45, 0, "darktorch:caught_star", 0.35);
    }

    /** A relic shown in a find is there only while there isn't one anywhere else. */
    @SubscribeEvent
    static void joins(EntityJoinLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        for (String t : event.getEntity().entityTags()) {
            if (!t.startsWith(GLOW)) continue;
            Item item = BuiltInRegistries.ITEM.getValue(Identifier.parse(t.substring(GLOW.length())));
            if (RelicRegister.of(level).isOut(item)) event.setCanceled(true);
            return;
        }
    }

    // ---- Its parts ----

    /** Covers a find's pieces in parts, and puts those that fall in this chunk in it. Each chunk the find touches works them out the same way. */
    /** The one find in Da'at that is really there. */
    public static final String HEADSTONE = "daat_own_grave";

    static void parts(AbyssGenerator.Builder b, String name, long id, List<AABB> pieces, boolean footless) {
        if (pieces.isEmpty()) return;
        Info info = INFO.get(name);
        AABB all = pieces.getFirst();
        for (AABB p : pieces) all = all.minmax(p);
        AABB whole = all;
        String tag = tag(id);
        for (AABB box : boxes(pieces)) {
            Vec3 at = new Vec3(box.getCenter().x, box.minY, box.getCenter().z);
            b.figure("darktorch:find_part", at, t -> {
                t.putString("Find", name);
                t.putLong("Id", id);
                t.store("Size", Vec3.CODEC, new Vec3(box.getXsize(), box.getYsize(), box.getZsize()));
                t.putBoolean("Mark", info.mark);
                t.store("Bounds", com.mojang.serialization.Codec.DOUBLE.listOf(), List.of(whole.minX - at.x, whole.minY - at.y, whole.minZ - at.z, whole.maxX - at.x, whole.maxY - at.y, whole.maxZ - at.z));
                t.store("Tags", com.mojang.serialization.Codec.STRING.listOf(), List.of(tag));
                // Standing on ground that isn't there, it never falls.
                if (footless) t.putInt("Footed", 1);
            });
        }
    }

    /** The boxes over a find's pieces: nothing round the whole of it, for a player whose eye was inside one would hit it with every swing. */
    public static List<AABB> boxes(List<AABB> pieces) {
        List<AABB> out = new ArrayList<>();
        // Anything long is cut into lengths.
        for (AABB p : pieces) {
            int nx = (int) Math.ceil(p.getXsize() / LONGEST - 1e-9), ny = (int) Math.ceil(p.getYsize() / LONGEST - 1e-9), nz = (int) Math.ceil(p.getZsize() / LONGEST - 1e-9);
            nx = Math.max(1, nx);
            ny = Math.max(1, ny);
            nz = Math.max(1, nz);
            for (int i = 0; i < nx; i++) for (int j = 0; j < ny; j++) for (int k = 0; k < nz; k++)
                out.add(new AABB(p.minX + p.getXsize() * i / nx, p.minY + p.getYsize() * j / ny, p.minZ + p.getZsize() * k / nz, p.minX + p.getXsize() * (i + 1) / nx, p.minY + p.getYsize() * (j + 1) / ny,
                        p.minZ + p.getZsize() * (k + 1) / nz));
        }
        // What's near together is one, while that stays small.
        for (boolean joined = true; joined; ) {
            joined = false;
            outer:
            for (int i = 0; i < out.size(); i++) for (int j = i + 1; j < out.size(); j++) {
                AABB a = out.get(i), c = out.get(j), u = a.minmax(c);
                if (a.getCenter().distanceTo(c.getCenter()) > JOIN || u.getXsize() > WIDEST || u.getYsize() > WIDEST || u.getZsize() > WIDEST) continue;
                out.set(i, u);
                out.remove(j);
                joined = true;
                break outer;
            }
        }
        // And never more than a dozen.
        while (out.size() > MOST) {
            int bi = 0, bj = 1;
            double best = Double.MAX_VALUE;
            for (int i = 0; i < out.size(); i++) for (int j = i + 1; j < out.size(); j++) {
                double d = out.get(i).getCenter().distanceToSqr(out.get(j).getCenter());
                if (d < best) {
                    best = d;
                    bi = i;
                    bj = j;
                }
            }
            out.set(bi, out.get(bi).minmax(out.get(bj)));
            out.remove(bj);
        }
        List<AABB> sized = new ArrayList<>();
        for (AABB a : out) sized.add(a.inflate(Math.max(0, LEAST - a.getXsize()) / 2, Math.max(0, LEAST - a.getYsize()) / 2, Math.max(0, LEAST - a.getZsize()) / 2));
        return sized;
    }

    // ---- Being hit ----

    private record Hits(int count, long last) {}

    private static final Map<Long, Hits> HITS = new HashMap<>();
    /** Finds that have been broken since the server started, so nobody is paid twice. */
    private static final Set<Long> BROKEN = new HashSet<>();

    @SubscribeEvent
    static void struck(AttackEntityEvent event) {
        Entity target = event.getTarget();
        FindPart part = target instanceof FindPart f ? f : null;
        if (part == null) {
            String tag = null;
            for (String t : target.entityTags()) if (t.startsWith(TAG)) tag = t;
            if (tag == null || !(target.level() instanceof ServerLevel level)) return;
            // A stand that's part of a find: only its part takes a blow.
            String of = tag;
            part = level.getEntitiesOfClass(FindPart.class, target.getBoundingBox().inflate(4), f -> f.entityTags().contains(of)).stream().findFirst().orElse(null);
            event.setCanceled(true);
            if (part == null) return;
        }
        event.setCanceled(true);
        if (event.getEntity() instanceof ServerPlayer p && p.level() instanceof ServerLevel level) hit(level, part, p);
    }

    /** May this player break what's here? Asked plainly, of everything that keeps a place. */
    public static boolean mayBreak(ServerLevel level, ServerPlayer p, FindPart part) {
        GameType mode = p.gameMode.getGameModeForPlayer();
        if (mode == GameType.ADVENTURE || mode == GameType.SPECTATOR) return false;
        AABB b = part.bounds();
        List<BlockPos> at = new ArrayList<>(List.of(part.blockPosition()));
        for (int c = 0; c < 8; c++) at.add(BlockPos.containing((c & 1) == 0 ? b.minX : b.maxX - 1e-3, (c >> 1 & 1) == 0 ? b.minY : b.maxY - 1e-3, (c >> 2 & 1) == 0 ? b.minZ : b.maxZ - 1e-3));
        for (BlockPos q : at) {
            if (!level.mayInteract(p, q) || !darktorch.compat.Claims.mayTake(level, q, p.getUUID()) || Paradise.kept(level, q) || darktorch.fight.Arena.holds(level, q)) return false;
        }
        return true;
    }

    /** One blow. Enough of them close together and it breaks. */
    public static void hit(ServerLevel level, FindPart part, ServerPlayer p) {
        Info info = INFO.get(part.find());
        if (info == null || part.mark() || IcePilgrim.thawing(part) || !mayBreak(level, p, part)) return;
        BlockState sound = sound(info);
        if (p.gameMode.getGameModeForPlayer() == GameType.CREATIVE) {
            breaks(level, part, p, false);
            return;
        }
        // The server's own count, which runs even where the world's time is held still.
        long now = level.getServer().getTickCount();
        Hits was = HITS.get(part.id());
        int count = was == null || now - was.last > FORGETS ? 1 : was.count + 1;
        if (count < info.hits) {
            HITS.put(part.id(), new Hits(count, now));
            level.playSound(null, part.getX(), part.getY(), part.getZ(), sound.getSoundType().getHitSound(), SoundSource.BLOCKS, 0.7f, 0.9f);
            crumbs(level, part, sound, 6);
            return;
        }
        HITS.remove(part.id());
        breaks(level, part, p, true);
    }

    /** What it rests on has gone: it falls, and nobody is asked. */
    static void fell(ServerLevel level, FindPart part) {
        if (IcePilgrim.thawing(part)) {
            // The one that keeps the time knows whether it has given anything.
            String tag = tag(part.id());
            for (FindPart f : level.getEntitiesOfClass(FindPart.class, part.bounds().inflate(0.5), f -> f.thaw > 0 && f.entityTags().contains(tag))) {
                IcePilgrim.ends(level, f);
                return;
            }
        }
        breaks(level, part, null, true);
    }

    /** Its pieces and parts go, once and all together. False if they have already, or some of its land isn't there. */
    static boolean goes(ServerLevel level, FindPart part) {
        AABB b = part.bounds().inflate(0.5);
        for (int cx = (int) Math.floor(b.minX) >> 4; cx <= (int) Math.floor(b.maxX) >> 4; cx++)
            for (int cz = (int) Math.floor(b.minZ) >> 4; cz <= (int) Math.floor(b.maxZ) >> 4; cz++) if (!level.areEntitiesLoaded(ChunkPos.pack(cx, cz))) return false;
        if (!BROKEN.add(part.id())) return false;
        String tag = tag(part.id());
        for (Entity e : level.getEntities((Entity) null, b, e -> e.entityTags().contains(tag))) e.discard();
        return true;
    }

    /** All of it at once: the pieces and parts go, and what it gives drops where it was hit. False if some of its land isn't there to take part in it. */
    public static boolean breaks(ServerLevel level, FindPart part, @Nullable Player by, boolean pays) {
        Vec3 at = part.getBoundingBox().getCenter();
        if (!goes(level, part)) return false;
        // A keepsake's own real blocks go with it, if they're still there.
        if (Keepsakes.ofFind(part.find()) != null) {
            AABB whole = part.bounds();
            for (BlockPos q : BlockPos.betweenClosed(BlockPos.containing(whole.minX, whole.minY, whole.minZ), BlockPos.containing(whole.maxX - 1e-4, whole.maxY - 1e-4, whole.maxZ - 1e-4)))
                if (whole.deflate(0.01).contains(Vec3.atCenterOf(q)) && Keepsakes.takes(part.find(), level.getBlockState(q))) level.setBlock(q, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), net.minecraft.world.level.block.Block.UPDATE_ALL);
        }
        Info info = INFO.get(part.find());
        BlockState sound = info == null ? net.minecraft.world.level.block.Blocks.STONE.defaultBlockState() : sound(info);
        level.playSound(null, at.x, at.y, at.z, sound.getSoundType().getBreakSound(), SoundSource.BLOCKS, 1, 0.9f);
        crumbs(level, part, sound, 24);
        if (!pays || info == null || info.mark) return true;
        List<ItemStack> got = new ArrayList<>(loot(level, part.find(), at, by));
        ItemStack relic = relic(level, part, at);
        if (!relic.isEmpty()) got.add(relic);
        // The great ball can't be stood beside, so what it gives goes straight to whoever broke it.
        boolean hand = part.find().equals("chokmah_great_ball") || !relic.isEmpty() && GIFTS.get(part.find()).shown;
        for (ItemStack s : got) {
            if (by != null && (hand || s == relic) && by.getInventory().add(s)) continue;
            ItemEntity item = new ItemEntity(level, at.x, at.y, at.z, s);
            item.setDefaultPickUpDelay();
            level.addFreshEntity(item);
        }
        return true;
    }

    public static List<ItemStack> loot(ServerLevel level, String name, Vec3 at, @Nullable Player by) {
        LootTable table = level.getServer().reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, DarkTorchMod.id("finds/" + name)));
        LootParams.Builder with = new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, at);
        if (by != null) with.withParameter(LootContextParams.THIS_ENTITY, by);
        return table.getRandomItems(with.create(LootContextParamSets.CHEST));
    }

    /** The relic it gives as well, if any: only on its own floor, never in Da'at, and one that's one of a kind only while none is out. */
    static ItemStack relic(ServerLevel level, FindPart part, Vec3 at) {
        return relic(level, part.find(), part.id(), level.dimension() == Abyss.LEVEL && ownFloor(Slabs.slabAt((long) Math.floor(at.x), (long) Math.floor(at.z)), part.find()));
    }

    public static ItemStack relic(ServerLevel level, String name, long id, boolean ownFloor) {
        Gift g = GIFTS.get(name);
        if (g == null || !ownFloor) return ItemStack.EMPTY;
        boolean comes = g.shown ? shows(name, id) : level.getRandom().nextInt(g.oneIn) == 0;
        if (!comes) return ItemStack.EMPTY;
        Item item = g.item.get();
        if (g.once && !RelicRegister.of(level).claim(item)) return ItemStack.EMPTY;
        return g.once ? RelicRegister.of(level).again(item) : new ItemStack(item);
    }

    /** Whether a floor is the find's own, and that floor isn't Da'at. */
    public static boolean ownFloor(int slab, String name) {
        return slab != AbyssMap.DAAT && slab >= 0 && AbyssMap.floorKey(slab).equals(name.substring(0, name.indexOf('_')));
    }

    private static BlockState sound(Info info) {
        return BuiltInRegistries.BLOCK.getOptional(Identifier.parse(info.sound)).orElse(net.minecraft.world.level.block.Blocks.STONE).defaultBlockState();
    }

    private static void crumbs(ServerLevel level, FindPart part, BlockState of, int n) {
        Vec3 c = part.getBoundingBox().getCenter();
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, of), c.x, c.y, c.z, n, part.size().x / 3, part.size().y / 3, part.size().z / 3, 0.05);
    }

    @SubscribeEvent
    static void stopped(ServerStoppedEvent event) {
        HITS.clear();
        BROKEN.clear();
    }

    /** For the tests: forget what's been hit and broken. */
    public static void forget() {
        HITS.clear();
        BROKEN.clear();
    }

    /** For the tests: a find's tag. */
    public static String tagOf(long id) {
        return tag(id);
    }
}
