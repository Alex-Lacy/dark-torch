package darktorch.garden.yard;

import darktorch.DarkTorchMod;
import darktorch.abyss.Abyss;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.Slabs;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Where a carried child will get down away from any yard, and the game she learns there: each floor of the Abyss has one of its own, and so has a campfire. */
public final class Camps {
    private Camps() {}

    /** Blocks from a campfire, and from a Vigil Lamp or a fire bowl. */
    static final int FIRE = 8, LAMP = 16;
    /** How far from a light there's anything to be seen by it. */
    private static final double SHINES = 3.7;
    /** @param light the fire or lamp @param trick what she learns by it, as it's called in her record */
    public record Camp(BlockPos light, String trick) {}

    private static final Map<Integer, String> FLOORS = Map.of(AbyssMap.CHOKMAH, "chokmah", AbyssMap.BINAH, "binah", AbyssMap.CHESED, "chesed", AbyssMap.GEVURAH, "gevurah", AbyssMap.TIFERET, "tiferet", AbyssMap.NETZACH, "netzach",
            AbyssMap.HOD, "hod", AbyssMap.YESOD, "yesod", AbyssMap.MALKUTH, "malkuth");
    /** The camp a place is at, or null. In the overworld that's a lit campfire; in the Abyss a Vigil Lamp, or in Malkuth, which has none, a fire bowl; in Keter and Da'at nothing is. */
    public static @Nullable Camp near(ServerLevel level, BlockPos at) {
        if (level.dimension() == Level.OVERWORLD) {
            BlockPos fire = light(level, at, FIRE, s -> s.is(BlockTags.CAMPFIRES) && s.hasProperty(CampfireBlock.LIT) && s.getValue(CampfireBlock.LIT));
            return fire == null ? null : new Camp(fire, "fire");
        }
        if (level.dimension() != Abyss.LEVEL) return null;
        return floor(level, at, Slabs.slabAt(at.getX(), at.getZ()));
    }

    /** The floors that have a camp, and so a child to be found at it. */
    static @Nullable String named(int slab) {
        return FLOORS.get(slab);
    }

    static boolean lamp(BlockState s, int slab) {
        return s.is(AbyssBlocks.VIGIL_LAMP.get()) || slab == AbyssMap.MALKUTH && s.is(AbyssBlocks.FIRE_BOWL.get());
    }

    static @Nullable Camp floor(ServerLevel level, BlockPos at, int slab) {
        String floor = FLOORS.get(slab);
        if (floor == null) return null;
        BlockPos lamp = light(level, at, LAMP, s -> lamp(s, slab));
        return lamp == null ? null : new Camp(lamp, floor);
    }

    /** The nearest. Only the parts of the world that have one in them at all are gone through. */
    static @Nullable BlockPos light(ServerLevel level, BlockPos at, int far, Predicate<BlockState> is) {
        BlockPos best = null;
        for (int cx = at.getX() - far >> 4; cx <= at.getX() + far >> 4; cx++) for (int cz = at.getZ() - far >> 4; cz <= at.getZ() + far >> 4; cz++) {
            if (!level.hasChunk(cx, cz)) continue;
            LevelChunk chunk = level.getChunk(cx, cz);
            for (int sy = Math.max(level.getMinSectionY(), at.getY() - far >> 4); sy <= Math.min(level.getMaxSectionY(), at.getY() + far >> 4); sy++) {
                LevelChunkSection part = chunk.getSection(level.getSectionIndexFromSectionY(sy));
                if (part.hasOnlyAir() || !part.maybeHas(is)) continue;
                for (int x = 0; x < 16; x++) for (int y = 0; y < 16; y++) for (int z = 0; z < 16; z++) {
                    if (!is.test(part.getBlockState(x, y, z))) continue;
                    BlockPos p = new BlockPos((cx << 4) + x, (sy << 4) + y, (cz << 4) + z);
                    if (p.distSqr(at) <= far * far && (best == null || p.distSqr(at) < best.distSqr(at))) best = p;
                }
            }
        }
        return best;
    }

    static String trick(Camp camp) {
        return "camp_" + camp.trick;
    }

    /** Asked now and then of every child on a visit, or waiting to be found: if she's at a camp whose game she doesn't know, she plays it, by the light, and then she does. Whoever's waiting has nothing else to do. */
    static void plays(ServerLevel level, YardChild child, Life l) {
        if (!child.free()) return;
        boolean waits = l.where == Life.Where.WAITS;
        Camp camp = near(level, l.visit.pos());
        if (camp == null || !waits && child.knows(trick(camp)) && !Callings.again(child, l)) return;
        if (waits) toy(level, child, camp);
        List<Step> game = new ArrayList<>(game(child, level, camp));
        if (!waits) game.add(Steps.then(() -> {
            learnt(level, child, camp);
            Callings.played(l);
        }));
        game.add(Steps.doing(Acts.GLAD, YardChild.GLADDENS, null));
        // Whatever she was lent for it goes if she's stopped.
        child.starts(game, () -> child.dress(l));
    }

    /** Something of the floor's lies by the light all the while she's waiting there. */
    static void toy(ServerLevel level, YardChild child, Camp camp) {
        String what = switch (camp.trick) {
            case "chokmah" -> "star_twig";
            case "binah" -> "pale_fish";
            case "chesed" -> "rain_reeds";
            case "gevurah" -> "cinders";
            case "tiferet" -> "gilt_marble";
            case "netzach" -> "dead_rose";
            case "hod" -> "shelfmark";
            case "yesod" -> "moon_salt";
            default -> "black_earth";
        };
        Vec3 light = Vec3.atBottomCenterOf(camp.light);
        if (!level.getEntitiesOfClass(Prop.class, AABB.ofSize(light, 8, 6, 8), p -> p.stays() && p.by == child).isEmpty()) return;
        about(child, level, light, 0.9, 2.3).stream().findFirst().ifPresent(v -> Prop.put(level, child, item(what), v.add(0, 0.03, 0), 0.6f, true, true).stays = true);
    }

    private static void learnt(ServerLevel level, YardChild child, Camp camp) {
        Tricks.learnt(level, child, trick(camp));
        if (child.owner() != null && level.getPlayerByUUID(child.owner()) instanceof ServerPlayer p) tells(p, camp.trick);
    }

    static void tells(ServerPlayer p, String floor) {
        if (!floor.equals("fire")) Gifts.says(p, "learnt", Component.translatable("garden_yard.darktorch.camp." + floor));
    }

    // ---- The games, about twenty seconds each ----

    static List<Step> game(YardChild c, ServerLevel level, Camp camp) {
        Vec3 light = Vec3.atBottomCenterOf(camp.light);
        return switch (camp.trick) {
            case "chokmah" -> glint(c, level, light);
            case "binah" -> skims(c, level, light);
            case "chesed" -> puddles(c, level, light);
            case "gevurah" -> king(c, level, light);
            case "tiferet" -> statues(c, level, light);
            case "netzach" -> skips(c);
            case "hod" -> birds(c, level, light);
            case "yesod" -> sleepwalks(c, level, light);
            case "malkuth" -> pies(c, level, light);
            // The two that are learnt from somebody's back, once she's off it.
            case "keter" -> prints(c, level, light);
            case "daat" -> poses(c, level, light);
            default -> fire(c, level, light);
        };
    }

    /** At home, a game she's learnt at a camp, wherever she is. Whoever sees it to the end has seen it once more. */
    static @Nullable List<Step> atHome(YardChild c, ServerLevel level) {
        if (!c.freed() || c.home() == null || !Moves.inYard(c, c.position())) return null;
        List<String> knows = HOME.stream().filter(f -> Tricks.known(level, c, "camp_" + f)).toList();
        if (knows.isEmpty()) return null;
        String floor = knows.get(c.getRandom().nextInt(knows.size()));
        List<Step> game = new ArrayList<>(game(c, level, new Camp(BlockPos.containing(c.position()), floor)));
        game.add(Steps.then(() -> Teach.seen(level, c, "camp_" + floor, c.position(), Acts.CHEER)));
        game.add(Steps.doing(Acts.GLAD, YardChild.GLADDENS, null));
        return game;
    }

    private static final List<String> HOME = List.of("keter", "chokmah", "binah", "daat", "chesed", "gevurah", "tiferet", "netzach", "hod", "yesod", "malkuth");

    /** One foot in front of the other, and a look back at where she's been. */
    private static List<Step> prints(YardChild c, ServerLevel level, Vec3 light) {
        List<Step> game = new ArrayList<>();
        for (Vec3 v : places(c, level, light, 4, 1)) {
            game.add(goes(v));
            game.add(Steps.doing(Acts.FEEL, 16, null));
        }
        game.add(Steps.doing(Acts.LOOK, YardChild.LOOKS, light));
        return game;
    }

    /** Whatever somebody near her is doing, or what they'd do if they were. */
    private static List<Step> poses(YardChild c, ServerLevel level, Vec3 light) {
        List<Step> game = new ArrayList<>();
        for (int pose : new int[] {Acts.REACH, Poses.STATUE, Acts.HOLD}) {
            game.add((x, l) -> {
                YardChild o = Plays.about(l, x.position(), 8, x).stream().findFirst().orElse(null);
                if (o != null) x.faces(o.position(), 90);
                return Step.How.DONE;
            });
            game.add(Steps.doing(pose, 50, null));
        }
        return game;
    }

    /** She warms her mittens, and then plays with whatever's there: down a slide, or up on something to stand and look at the fire. */
    private static List<Step> fire(YardChild c, ServerLevel level, Vec3 light) {
        List<Step> game = new ArrayList<>(List.of(goes(by(c, level, light, 1.5, 3)), Steps.doing(Acts.WARM, 100, light)));
        Playthings has = Playthings.round(level, light);
        for (Playthings.Slide s : has.slides()) if (s.base().distanceTo(light) < 12 && reaches(c, level, c.position(), s.base())) {
            game.addAll(Plays.slides(c, level, s, Plays.built(c), null));
            return game;
        }
        for (Playthings.Perch p : has.perches()) if (p.top().distanceTo(light) < 12 && !Moves.taken(level, p.top(), c)) for (Vec3 side : p.beside()) if (reaches(c, level, c.position(), side)) {
            game.addAll(List.of(Steps.goTo(side), Steps.hopTo(p.top()), Steps.doing(Poses.KING, 60, light), Steps.hopTo(side)));
            return game;
        }
        game.add(Steps.doing(Acts.CLAP, 40, light));
        return game;
    }

    static ItemStack item(String id) {
        return new ItemStack(BuiltInRegistries.ITEM.getValue(DarkTorchMod.id(id)));
    }

    /** There if she can, and if not she does it where she is. */
    private static Step goes(@Nullable Vec3 to) {
        return (c, level) -> {
            if (to != null && to.distanceToSqr(c.position()) > 0.01) c.goes(level, to);
            return Step.How.DONE;
        };
    }

    /** Everywhere she could stand near a place, on much the same level, and not on the fire. In no order. */
    private static List<Vec3> about(YardChild c, ServerLevel level, Vec3 at, double least, double most) {
        Hops.Tops tops = new Hops.Tops(level, Mth.floor(at.y) - 2, Mth.floor(at.y) + 3);
        List<Vec3> all = new ArrayList<>();
        int r = Mth.ceil(most);
        for (int dx = -r; dx <= r; dx++) for (int dz = -r; dz <= r; dz++) for (Vec3 v : tops.in(Mth.floor(at.x) + dx, Mth.floor(at.z) + dz)) {
            double d = v.subtract(at).horizontalDistance();
            if (d >= least && d <= most && Hops.stands(level, v) && !Moves.taken(level, v, c) && Moves.inYard(c, v)) all.add(v);
        }
        Collections.shuffle(all, new java.util.Random(c.getRandom().nextLong()));
        return all;
    }

    private static boolean reaches(YardChild c, ServerLevel level, Vec3 from, Vec3 to) {
        return Hops.route(level, from, to, Moves.home(c), List.of()) != null;
    }

    /** The nearest of those to her that she can get to. */
    private static @Nullable Vec3 by(YardChild c, ServerLevel level, Vec3 at, double least, double most) {
        return about(c, level, at, least, most).stream().sorted(Comparator.comparingDouble(v -> v.distanceToSqr(c.position()))).limit(8).filter(v -> reaches(c, level, c.position(), v)).findFirst().orElse(null);
    }

    /** So many places one after another, each a hop or two from the last. */
    private static List<Vec3> places(YardChild c, ServerLevel level, Vec3 light, int many, double apart) {
        List<Vec3> all = about(c, level, light, 1.5, SHINES), way = new ArrayList<>();
        Vec3 last = c.position();
        for (int i = 0; i < many; i++) {
            Vec3 from = last;
            Vec3 to = all.stream().filter(v -> v.distanceTo(from) >= apart && v.distanceTo(from) < apart + 3 && Math.abs(v.y - from.y) < 1.5).limit(10).filter(v -> reaches(c, level, from, v)).findFirst().orElse(null);
            if (to == null) break;
            way.add(to);
            last = to;
        }
        return way;
    }

    /** A clear way over the ground from her, as long as there is up to that: where each block of it is. */
    private static List<Vec3> line(YardChild c, ServerLevel level, Vec3 from, Vec3 light, int most) {
        List<Vec3> best = List.of();
        for (Direction d : Direction.Plane.HORIZONTAL) {
            List<Vec3> way = new ArrayList<>();
            for (int i = 1; i <= most; i++) {
                Vec3 v = from.add(d.getStepX() * i, 0, d.getStepZ() * i);
                if (!Hops.stands(level, v) || v.distanceTo(light) < 1.3 || Hops.between(level, i == 1 ? from : way.getLast(), v, null) != null || Moves.taken(level, v, c)) break;
                way.add(v);
            }
            if (way.size() > best.size()) best = way;
        }
        return best;
    }

    /** Somewhere near her with the longest clear way from it, up to four or so, which is as good as any. */
    private static Vec3 start(YardChild c, ServerLevel level, Vec3 light) {
        Vec3 best = c.position();
        int far = Math.min(4, line(c, level, best, light, 4).size());
        for (Vec3 v : about(c, level, light, 1.5, SHINES).stream().sorted(Comparator.comparingDouble(v -> v.distanceToSqr(c.position()))).limit(24).toList()) {
            if (far >= 4) break;
            int n = line(c, level, v, light, 4).size();
            if (n <= far || !reaches(c, level, c.position(), v)) continue;
            best = v;
            far = n;
        }
        return best;
    }

    private static void sound(YardChild c, SoundEvent what, float high) {
        c.playSound(what, 0.4f, high);
    }

    /** A speck of starlight that's always somewhere else by the time her mittens shut on it. The fourth time it isn't. */
    private static List<Step> glint(YardChild c, ServerLevel level, Vec3 light) {
        List<Vec3> to = places(c, level, light, 4, 1.5);
        if (to.isEmpty()) to = List.of(c.position());
        Prop[] it = {null};
        List<Step> game = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            Vec3 at = to.get(i % to.size()), next = to.get((i + 1) % to.size());
            boolean first = i == 0, last = i == 3;
            Vec3 over = at.add(0, 1.25, 0);
            if (first) game.add(Steps.then(() -> it[0] = Prop.put(level, c, item("star_speck"), over, 0.35f, false, true)));
            game.add(Steps.doing(Acts.LOOK, 24, at));
            game.add(goes(at));
            game.add(Steps.doing(Poses.SNATCH, Poses.LETS_GO, null));
            game.add(Steps.then(() -> {
                if (last) {
                    it[0].discard();
                    sound(c, SoundEvents.AMETHYST_BLOCK_CHIME, 1.6f);
                } else {
                    it[0].goes(Moves.arc(it[0].position(), next.add(0, 1.25, 0), 1, 24));
                    sound(c, SoundEvents.AMETHYST_BLOCK_CHIME, 1.1f);
                }
            }));
            game.add(Steps.doing(last ? Acts.HOLD : Acts.REACH, last ? 40 : 20, null));
        }
        game.add(Steps.doing(Acts.CLAP, 40, null));
        return game;
    }

    /** A flat stone over the flat ground, and each time it skips once more. */
    private static List<Step> skims(YardChild c, ServerLevel level, Vec3 light) {
        Vec3 from = start(c, level, light);
        List<Vec3> way = line(c, level, from, light, 8);
        if (way.isEmpty()) way = List.of(from);
        List<Step> game = new ArrayList<>(List.of(goes(from)));
        Prop[] it = {null};
        for (int i = 0; i < 4; i++) {
            int skips = Math.min(2 * (i + 1), way.size());
            List<Vec3> over = way.subList(0, skips);
            Vec3 end = over.getLast();
            game.add(Steps.doing(Acts.AIM, 24, end));
            game.add(Steps.doing(Poses.SKIM, Poses.LETS_GO, end));
            game.add(Steps.then(() -> {
                if (it[0] != null) it[0].discard();
                List<Vec3> path = new ArrayList<>();
                Vec3 at = c.position().add(0, 0.4, 0);
                for (int k = 0; k < over.size(); k += 2) {
                    Vec3 to = over.get(Math.min(k + 1, over.size() - 1));
                    path.addAll(List.of(Moves.arc(at, to, 0.45 / (1 + k / 2), 7)));
                    at = to;
                }
                it[0] = Prop.put(level, c, item("nightstone"), c.position().add(0, 0.4, 0), 0.3f, true, false);
                it[0].goes(path.toArray(Vec3[]::new));
            }));
            int beats = Math.max(1, (skips + 1) / 2);
            for (int k = 0; k < beats; k++) game.add(knocks(it, end, k));
            game.add(Steps.doing(i == 3 ? Acts.CHEER : Acts.CLAP, 30, end));
        }
        return game;
    }

    private static Step knocks(Prop[] it, Vec3 at, int nth) {
        return new Step() {
            private int t;

            @Override
            public How tick(YardChild c, ServerLevel level) {
                if (t == 0 && nth == 0) c.does(Acts.LOOK);
                c.faces(at, 20);
                if (++t < 8) return How.GOING;
                if (it[0] != null) level.playSound(null, it[0].getX(), it[0].getY(), it[0].getZ(), SoundEvents.STONE_HIT, SoundSource.NEUTRAL, 0.4f, 1.3f + 0.15f * nth);
                return How.DONE;
            }

            @Override
            public boolean waits() {
                return true;
            }
        };
    }

    /** From puddle to puddle, and every splash is bigger than the last. */
    private static List<Step> puddles(YardChild c, ServerLevel level, Vec3 light) {
        List<Vec3> to = places(c, level, light, 5, 1);
        if (to.isEmpty()) to = List.of(c.position());
        List<Step> game = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            int big = i + 1;
            game.add(goes(to.get(i % to.size())));
            game.add(Steps.doing(Acts.FEEL, 12, null));
            game.add(Steps.then(() -> {
                Vec3 at = c.position();
                level.sendParticles(ParticleTypes.SPLASH, at.x, at.y + 0.1, at.z, 10 * big, 0.12 * big, 0.05, 0.12 * big, 0.1);
                level.sendParticles(ParticleTypes.FALLING_WATER, at.x, at.y + 0.3 + 0.12 * big, at.z, 5 * big, 0.12 * big, 0.08 * big, 0.12 * big, 0);
                sound(c, SoundEvents.PLAYER_SPLASH, 1.8f - 0.15f * big);
            }));
            game.add(Steps.doing(Acts.SPLASH, 36, null));
            game.add(Steps.doing(big == 5 ? Acts.LAUGH : Acts.LOOK, 24, null));
        }
        return game;
    }

    /** Up on whatever's highest, with her fists on her hips. */
    private static List<Step> king(YardChild c, ServerLevel level, Vec3 light) {
        List<Vec3> all = about(c, level, light, 1.3, 7);
        all.sort(Comparator.<Vec3>comparingDouble(v -> -v.y).thenComparingDouble(v -> v.distanceToSqr(c.position())));
        Vec3 top = all.stream().limit(16).filter(v -> reaches(c, level, c.position(), v)).findFirst().orElse(c.position()), low = by(c, level, light, 1.5, 4);
        List<Step> game = new ArrayList<>();
        for (int i = 0; i < 2; i++) {
            game.add(goes(top));
            game.add(Steps.doing(Poses.KING, 90, light));
            game.add((x, l) -> {
                // Anybody else who's here wants to be king as well.
                YardChild o = Plays.about(level, x.position(), 8, x).stream().filter(YardChild::free).findFirst().orElse(null);
                if (o != null) {
                    o.starts(List.of(Moves.beside(y -> x.position(), 0.8, 2), Steps.doing(Acts.BUTT, YardChild.BUTTS, x.position()), Steps.doing(Acts.TUMBLE, YardChild.TUMBLES, null)), null);
                    x.met(o);
                    o.met(x);
                }
                return Step.How.DONE;
            });
            game.add(Steps.doing(Acts.CHEER, 40, light));
            if (i == 0) {
                game.add(Steps.doing(Acts.WOBBLE, 20, null));
                game.add(goes(low));
                game.add(Steps.doing(Acts.LAUGH, 24, light));
            }
        }
        return game;
    }

    /** Wherever the light has her, there she stops, and a different way every time. The last is one too many. */
    private static List<Step> statues(YardChild c, ServerLevel level, Vec3 light) {
        List<Vec3> to = places(c, level, light, 5, 1);
        if (to.isEmpty()) to = List.of(c.position());
        int[] poses = {Poses.STATUE, Poses.KING, Acts.REACH, Poses.STATUE, Acts.HOLD};
        List<Step> game = new ArrayList<>();
        for (int i = 0; i < poses.length; i++) {
            game.add(goes(to.get(i % to.size())));
            game.add(Steps.doing(poses[i], 56, light));
        }
        game.add(Steps.doing(Acts.WOBBLE, 24, null));
        game.add(Steps.doing(Acts.TUMBLE, YardChild.TUMBLES, null));
        game.add(Steps.doing(Acts.LAUGH, 24, null));
        return game;
    }

    /** Three, and it catches her foot; then six; then she loses count. */
    private static List<Step> skips(YardChild c) {
        List<Step> game = new ArrayList<>();
        int size = c.size(Part.Place.HANDS);
        Part had = c.worn(Part.Place.HANDS);
        Runnable back = () -> c.shows(Part.Place.HANDS, had, size);
        game.add(Steps.then(() -> c.shows(Part.Place.HANDS, Part.SKIPPING_VINE, 1)));
        for (int times : new int[] {3, 6, 10}) {
            game.add(Steps.doing(Acts.IDLE, 10, null));
            for (int i = 0; i < times; i++) {
                float high = 1 + 0.05f * i;
                game.add(Steps.doing(Poses.SKIP, Poses.TURN, null));
                game.add(Steps.then(() -> sound(c, SoundEvents.STONE_STEP, high)));
            }
            if (times < 10) game.add(Steps.doing(Acts.TUMBLE, YardChild.TUMBLES, null));
        }
        game.add(Steps.doing(Acts.CHEER, 30, null));
        game.add(Steps.then(back));
        return game;
    }

    /** A page folded into a bird: further every time, and she's after it as soon as it's down. */
    private static List<Step> birds(YardChild c, ServerLevel level, Vec3 light) {
        List<Vec3> all = about(c, level, light, 1.5, 9);
        List<Step> game = new ArrayList<>();
        Prop[] it = {null};
        Vec3 from = c.position();
        for (int i = 0; i < 3; i++) {
            Vec3 at = from;
            double far = 2.5 + 2 * i;
            Vec3 lands = all.stream().filter(v -> Moves.clear(level, Moves.glide(at.add(0, 0.8, 0), v.add(0, 0.05, 0))) && reaches(c, level, at, v)).min(Comparator.comparingDouble(v -> Math.abs(v.distanceTo(at) - far))).orElse(null);
            if (lands == null) break;
            Vec3[] way = Moves.glide(at.add(0, 1, 0), lands);
            game.add(Steps.doing(Acts.AIM, 20, lands));
            game.add(Steps.doing(Poses.THROW, Poses.LETS_GO, lands));
            game.add(Steps.then(() -> {
                it[0] = Prop.put(level, c, item("hallwood_bark"), at.add(0, 1, 0), 0.4f, true, false);
                it[0].goes(way);
                sound(c, SoundEvents.BOOK_PAGE_TURN, 1.4f);
            }));
            game.add(Steps.doing(Acts.CHEER, way.length, lands));
            game.add(goes(lands));
            game.add(Steps.doing(Acts.PAT, 20, null));
            game.add(Steps.then(() -> it[0].discard()));
            game.add(Steps.doing(Acts.HOLD, 16, null));
            from = lands;
        }
        if (game.isEmpty()) game.add(Steps.doing(Acts.AIM, 60, light));
        game.add(Steps.doing(Acts.CLAP, 40, null));
        return game;
    }

    /** Arms out, eyes shut, one step after another in a line, till she wakes and wonders how she got there. */
    private static List<Step> sleepwalks(YardChild c, ServerLevel level, Vec3 light) {
        Vec3 from = start(c, level, light);
        List<Vec3> way = new ArrayList<>(line(c, level, from, light, 7));
        List<Step> game = new ArrayList<>(List.of(goes(from), Steps.doing(Acts.ASLEEP, 50, null)));
        way.addFirst(from);
        if (way.size() > 1) {
            Vec3[] there = Moves.along(0.045, way), back = Moves.along(0.045, way.reversed());
            game.add(shuffles(there));
            game.add(Steps.doing(Acts.WOBBLE, 20, null));
            game.add(shuffles(back));
        } else game.add(Steps.doing(Poses.SLEEPWALK, 200, null));
        game.add(Steps.doing(Acts.WAKE, 30, null));
        game.add(Steps.doing(Acts.LOOK, 24, light));
        game.add(Steps.doing(Acts.LAUGH, 24, light));
        return game;
    }

    private static Step shuffles(Vec3[] way) {
        return Moves.flies(c -> c.position().distanceToSqr(way[0]) > 0.01 ? new Vec3[0] : way, Poses.SLEEPWALK);
    }

    /** Pat, pat, pat, and out it comes. Three in a row, and nobody's to touch them. */
    private static List<Step> pies(YardChild c, ServerLevel level, Vec3 light) {
        Vec3 stand = by(c, level, light, 1.8, 5), from = stand == null ? c.position() : stand, way = light.subtract(from).multiply(1, 0, 1).normalize(), side = new Vec3(-way.z, 0, way.x);
        List<Step> game = new ArrayList<>(List.of(goes(from)));
        for (int i = 0; i < 3; i++) {
            Vec3 at = from.add(way.scale(0.62)).add(side.scale(0.42 * (i - 1)));
            game.add(Steps.doing(Poses.KNEAD, 80, at));
            game.add(Steps.doing(Acts.PAT, 24, at));
            game.add(Steps.then(() -> {
                Prop.put(level, c, item("black_earth"), at, 0.45f, true, false);
                sound(c, SoundEvents.MUD_PLACE, 1.2f);
            }));
            game.add(Steps.doing(Acts.GLAD, YardChild.GLADDENS, at));
        }
        game.add(Steps.doing(Acts.CLAP, 40, from.add(way)));
        return game;
    }
}
