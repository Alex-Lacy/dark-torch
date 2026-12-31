package darktorch.garden.goat;

import darktorch.DarkTorchMod;
import darktorch.ModBlocks;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.AbyssRules;
import darktorch.endgame.Abaddon;
import darktorch.endgame.Endgame;
import darktorch.garden.goat.GoatGamesTests.Instance;
import darktorch.garden.goat.GoatGamesTests.Scene;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.network.protocol.game.ServerboundClientTickEndPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/** Every trouble from the thing that really causes it: the block, the weather or the mob itself, and nothing told to {@link Troubles}. Registered only on a dedicated server, as {@link GoatTests} is. */
final class GoatTroubleTests {
    private GoatTroubleTests() {}

    static void register(IEventBus modBus) {
        modBus.addListener((RegisterGameTestsEvent e) -> {
            if (!System.getProperty("neoforge.enabledGameTestNamespaces", "").contains(DarkTorchMod.MODID)) return;
            real(e, "lava_burns", Mark.BURNED, 200, 20, s -> walled(s, Blocks.LAVA, false));
            real(e, "fire_burns", Mark.BURNED, 200, 7, s -> s.block(s.post, Blocks.FIRE));
            real(e, "tnt_blasts", Mark.BLASTED, 100, 20, s -> {
                var tnt = new net.minecraft.world.entity.item.PrimedTnt(s.level, s.post.getX() + 1.5, s.post.getY(), s.post.getZ() + 0.5, null);
                tnt.setFuse(2);
                s.level.addFreshEntity(tnt);
            });
            real(e, "a_creeper_blasts", Mark.BLASTED, 100, 20, s -> ((net.minecraft.world.entity.monster.Creeper) joins(s, EntityTypes.CREEPER)).ignite());
            real(e, "water_drowns", Mark.DROWNED, 200, 7, s -> {
                walled(s, Blocks.WATER, true);
                s.p.setAirSupply(0);
            });
            real(e, "powder_snow_freezes", Mark.FROZEN, 400, 7, s -> walled(s, Blocks.POWDER_SNOW, true));
            real(e, "lightning_strikes", Mark.STRUCK, 100, 20, s -> joins(s, EntityTypes.LIGHTNING_BOLT));
            real(e, "an_arrow_hits", Mark.SHOT, 100, 7, s -> {
                Mob skeleton = mob(s, EntityTypes.SKELETON);
                var arrow = EntityTypes.ARROW.create(s.level, EntitySpawnReason.COMMAND);
                arrow.setOwner(skeleton);
                arrow.setBaseDamage(4);
                arrow.snapTo(s.p.position().add(2.5, 1, 0));
                arrow.shoot(-1, 0, 0, 1.6f, 0);
                s.level.addFreshEntity(arrow);
            });
            real(e, "a_cactus_pricks", Mark.PRICKED, 100, 7, s -> {
                s.block(s.post.east().below(), Blocks.SAND);
                s.block(s.post.east(), Blocks.CACTUS);
                s.p.snapTo(Vec3.atBottomCenterOf(s.post).add(0.3, 0, 0));
            });
            real(e, "a_bee_stings", Mark.PRICKED, 40, 7, s -> bites(s, EntityTypes.BEE));
            real(e, "poison_dizzies", Mark.DIZZY, 200, 7, s -> s.p.addEffect(new MobEffectInstance(MobEffects.POISON, 200)));
            real(e, "wither_dizzies", Mark.DIZZY, 200, 7, s -> s.p.addEffect(new MobEffectInstance(MobEffects.WITHER, 200)));
            real(e, "hunger_starves", Mark.HUNGRY, 200, 20, s -> {
                s.p.getFoodData().setFoodLevel(0);
                s.p.getFoodData().setSaturation(0);
            });
            real(e, "a_spider_bites", Mark.WEBBED, 40, 7, s -> bites(s, EntityTypes.SPIDER));
            real(e, "a_zombie_mauls", Mark.MAULED, 40, 7, s -> bites(s, EntityTypes.ZOMBIE));
            real(e, "a_warden_leaves_sculk", Mark.SCULKED, 40, 20, s -> bites(s, EntityTypes.WARDEN));
            real(e, "a_ravager_throws", Mark.THROWN, 40, 20, s -> bites(s, EntityTypes.RAVAGER));
            real(e, "a_golem_throws", Mark.THROWN, 40, 7, s -> bites(s, EntityTypes.IRON_GOLEM));
            real(e, "a_hoglin_throws", Mark.THROWN, 40, 7, s -> bites(s, EntityTypes.HOGLIN));
            real(e, "a_wild_goat_throws", Mark.THROWN, 40, 7, s -> bites(s, EntityTypes.GOAT));
            real(e, "a_blow_in_the_dark", Mark.DARK, 100, 7, s -> {
                s.block(s.post.east(), ModBlocks.DARK_TORCH.get());
                s.helper.runAfterDelay(10, () -> bites(s, EntityTypes.ZOMBIE));
            });
            add(e, "a_real_fall", 100, GoatTroubleTests::falls);
            add(e, "abaddon_kills", 60, GoatTroubleTests::kills);
            add(e, "his_eyes_kill", 60, GoatTroubleTests::eyes);
            add(e, "abaddon_is_beaten_twice", 60, GoatTroubleTests::beaten);
            add(e, "a_climb_is_seen_as_it_happens", 100, GoatTroubleTests::climbs);
            add(e, "troubles_are_kept_through_a_real_death", 100, GoatTroubleTests::respawns);
        });
    }

    private static void add(RegisterGameTestsEvent event, String name, int ticks, Consumer<GameTestHelper> body) {
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(DarkTorchMod.id("garden_goat_real_" + name));
        event.registerTest(DarkTorchMod.id("garden_goat_real_" + name), new Instance(new TestData<>(env, Level.OVERWORLD, DarkTorchMod.id("empty3x3x3"), ticks, 0, true, Rotation.NONE, false, 1, 1, false, 20), name, body));
    }

    /** Has it happen to somebody with so much health, and waits for its mark. Nothing else may be waiting then. */
    private static void real(RegisterGameTestsEvent event, String name, Mark mark, int ticks, float health, Consumer<Scene> happens) {
        add(event, name, ticks + 20, helper -> {
            Scene s = new Scene(helper);
            s.stands(s.p, s.post.below());
            s.p.setHealth(health);
            // Otherwise they'd heal while they waited.
            s.p.getFoodData().setFoodLevel(10);
            happens.accept(s);
            helper.onEachTick(() -> {
                if (s.p.hasDisconnected()) return;
                s.p.doTick();
                List<Mark> now = Kept.marks(s.p);
                if (now.isEmpty()) {
                    s.check(helper.getTick() < ticks, "it should have left " + mark + " by now, with " + s.p.getHealth() + " health left");
                    return;
                }
                s.check(now.equals(List.of(mark)), "it should have left " + mark + ", not " + now);
                Kept.Trouble t = Kept.of(s.p).waiting().getFirst();
                s.check(t.died() == s.p.isDeadOrDying() && (t.died() || Math.abs(t.left() - s.p.getHealth()) < 0.01), "and how bad it was: " + t + " with " + s.p.getHealth() + " health");
                for (Entity q : s.level.getEntities(s.p, new AABB(s.post).inflate(10), q -> !(q instanceof ServerPlayer))) q.discard();
                s.done();
            });
        });
    }

    // ---- What does it ----

    /** Where they stand, and over their head as well if it's deep, with walls to keep it in. */
    private static void walled(Scene s, net.minecraft.world.level.block.Block in, boolean deep) {
        for (int y = 0; y <= (deep ? 2 : 0); y++) for (Direction d : Direction.Plane.HORIZONTAL) s.block(s.post.relative(d).above(y), Blocks.GLASS);
        for (int y = 0; y <= (deep ? 1 : 0); y++) s.block(s.post.above(y), in);
    }

    private static Mob mob(Scene s, EntityType<? extends Mob> type) {
        Mob mob = type.create(s.level, EntitySpawnReason.COMMAND);
        mob.snapTo(s.p.position().add(1, 0, 0));
        return mob;
    }

    private static Entity joins(Scene s, EntityType<?> type) {
        Entity e = type.create(s.level, EntitySpawnReason.COMMAND);
        e.snapTo(s.p.position().add(type == EntityTypes.LIGHTNING_BOLT ? 0 : 1, 0, 0));
        s.level.addFreshEntity(e);
        return e;
    }

    /** Its own blow, with all that comes with it. */
    private static void bites(Scene s, EntityType<? extends Mob> type) {
        Mob mob = mob(s, type);
        s.check(mob.doHurtTarget(s.level, s.p), type + " should have hurt them");
    }

    // ---- The rest ----

    /** Off something high, as their own game tells it. A pearl's landing is no fall. */
    private static void falls(GameTestHelper helper) {
        Scene s = new Scene(helper);
        GoatPlayTests.Mover.arrives(s.p);
        for (int y = 6; y < 16; y++) s.level.setBlockAndUpdate(s.post.above(y), Blocks.AIR.defaultBlockState());
        s.p.snapTo(Vec3.atBottomCenterOf(s.post.above(15)));
        s.p.setOnGround(false);
        int[] left = {15};
        helper.onEachTick(() -> {
            if (s.p.hasDisconnected()) return;
            s.p.connection.tick();
            if (left[0] > 0) {
                left[0]--;
                s.p.connection.handleMovePlayer(new ServerboundMovePlayerPacket.Pos(Vec3.atBottomCenterOf(s.post.above(left[0])), left[0] == 0, false));
                s.p.connection.handleClientTickEnd(ServerboundClientTickEndPacket.INSTANCE);
                return;
            }
            s.check(Kept.marks(s.p).equals(List.of(Mark.FELL)), "fifteen blocks is a fall, but there's " + Kept.marks(s.p) + " at " + s.p.position().subtract(Vec3.atBottomCenterOf(s.post)) + " after falling " + s.p.fallDistance + " and " + s.p.getHealth() + " health");
            s.done();
        });
    }

    private static void killed(GameTestHelper helper, BiConsumer<Scene, Float> hits) {
        Scene s = new Scene(helper);
        hits.accept(s, 15f);
        s.check(s.p.getHealth() < 20 && Kept.marks(s.p).isEmpty(), "a blow of his is nothing yet: " + s.p.getHealth() + " " + Kept.marks(s.p));
        hits.accept(s, 100f);
        s.check(s.p.isDeadOrDying() && Kept.marks(s.p).equals(List.of(Mark.WHEEL)) && Kept.of(s.p).waiting().getFirst().died(), "being killed by him leaves the wheel, but there's " + Kept.marks(s.p));
        s.done();
    }

    /** As most of what he does is done: magic, from him. */
    private static void kills(GameTestHelper helper) {
        killed(helper, (s, much) -> {
            Mob boss = mob(s, Endgame.ABADDON.get());
            s.p.hurtServer(s.level, s.level.damageSources().indirectMagic(boss, boss), much);
        });
    }

    private static void eyes(GameTestHelper helper) {
        killed(helper, (s, much) -> {
            Mob eye = mob(s, Endgame.WATCHING_EYE.get());
            s.p.hurtServer(s.level, s.level.damageSources().indirectMagic(eye, eye), much);
        });
    }

    private static void beaten(GameTestHelper helper) {
        Scene s = new Scene(helper);
        ServerPlayer other = s.player();
        for (int k = 0; k < 2; k++) {
            Abaddon boss = (Abaddon) mob(s, Endgame.ABADDON.get());
            boss.noteDamager(s.p.getUUID());
            boss.die(s.level.damageSources().playerAttack(s.p));
            s.check(Kept.marks(s.p).equals(List.of(Mark.WHEEL)) && !Kept.of(s.p).waiting().getFirst().died(), "beating him leaves the wheel, time " + (k + 1) + ", but there's " + Kept.marks(s.p));
            s.check(Kept.marks(other).isEmpty(), "but only on whoever hurt him");
            Kept.taken(s.p, Mark.WHEEL);
        }
        s.done();
    }

    /** From one floor to another as they tick, with what the Abyss itself charges for it. */
    private static void climbs(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.stands(s.p, s.post.below());
        Consumer<Integer> on = floor -> Floors.standIn = new Floors.StandIn(s.level, new AABB(s.post).inflate(50), floor);
        on.accept(AbyssMap.TIFERET);
        helper.onEachTick(() -> {
            if (s.p.hasDisconnected()) return;
            if (helper.getTick() == 10) {
                on.accept(AbyssMap.GEVURAH);
                AbyssRules.charge(s.p, AbyssMap.TIFERET);
            }
            s.p.doTick();
            if (helper.getTick() == 9) s.check(Kept.marks(s.p).isEmpty(), "being on a floor is no trouble");
            if (helper.getTick() != 14) return;
            s.check(Kept.marks(s.p).equals(List.of(Mark.TIFERET)), "climbing out of it is, but there's " + Kept.marks(s.p));
            s.check(s.p.getHealth() == 18, "its price isn't touched, and they've " + s.p.getHealth());
            s.done();
        });
    }

    private static void respawns(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.p.hurtServer(s.level, s.level.damageSources().fall(), 100);
        s.check(s.p.isDeadOrDying() && Kept.waits(s.p, Mark.FELL), "a fall that kills should be waiting");
        ServerPlayer back = s.server.getPlayerList().respawn(s.p, false, Entity.RemovalReason.KILLED);
        s.players.add(back);
        s.check(back != s.p && Kept.marks(back).equals(List.of(Mark.FELL)) && Kept.of(back).waiting().getFirst().died(), "it should still be waiting afterwards, but there's " + Kept.marks(back));
        s.done();
    }
}
