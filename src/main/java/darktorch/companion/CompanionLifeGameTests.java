package darktorch.companion;

import static darktorch.companion.CompanionGameTests.add;
import static darktorch.companion.CompanionGameTests.check;
import static darktorch.companion.CompanionGameTests.done;
import static darktorch.companion.CompanionGameTests.out;
import static darktorch.companion.CompanionGameTests.player;
import static darktorch.companion.CompanionGameTests.say;

import darktorch.abyss.AbyssBlocks;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/** The Eleventh living its own life: keeping out of faces, coming when called, going for things, and what it may dig. */
final class CompanionLifeGameTests {
    private CompanionLifeGameTests() {}

    static void onRegister(RegisterGameTestsEvent event, Holder<TestEnvironmentDefinition<?>> env) {
        add(event, env, "is_not_tied_to_your_view", 700, CompanionLifeGameTests::ownPlace);
        add(event, env, "comes_when_called_and_goes_again", 500, CompanionLifeGameTests::called);
        add(event, env, "attacks_what_it_is_told_to", 700, CompanionLifeGameTests::attacks);
        add(event, env, "minds_you_and_not_only_the_danger", 700, CompanionLifeGameTests::minds);
        add(event, env, "will_spar_with_its_owner", 400, CompanionLifeGameTests::spars);
        add(event, env, "cuts_the_boughs_of_the_abyss", 900, CompanionLifeGameTests::boughs);
        add(event, env, "digs_hills_and_not_walls", 40, CompanionLifeGameTests::hills);
        add(event, env, "puts_away_what_it_gathers_unasked", 900, CompanionLifeGameTests::puts);
    }

    /** Its owner stands and looks about wildly. It should neither swing with that nor hang in front of them. */
    private static void ownPlace(GameTestHelper h) {
        ServerPlayer p = player(h);
        Eleventh pet = out(h, p);
        pet.mind().befriend(p.getUUID(), p.getUUID(), -10);
        watch(h, p, pet, 1, pet.position(), Vec3.ZERO, 0, 0, 0);
    }

    private static void watch(GameTestHelper h, ServerPlayer p, Eleventh pet, int now, Vec3 was, Vec3 before, int turns, int close, double range) {
        h.runAfterDelay(1, () -> {
            p.setYRot(now % 20 < 10 ? 0 : 180);
            Vec3 step = pet.position().subtract(was), way = pet.getBoundingBox().getCenter().subtract(p.getEyePosition());
            int turned = turns + (step.length() > 0.12 && before.length() > 0.12 && step.dot(before) < 0 ? 1 : 0), there = close + (now > 60 && way.length() < 3.5 ? 1 : 0);
            double far = Math.max(range, way.length());
            if (now < 600) {
                watch(h, p, pet, now + 1, pet.position(), step, turned, there, far);
                return;
            }
            check(h, turned <= 4, "it should not dart back and forth: it turned about " + turned + " times");
            check(h, there < 200, "it should not hang about its owner's face: it was there for " + there + " of 540 ticks");
            check(h, far > 6, "it should go somewhere: it got " + far + " away");
            done(h, p);
        });
    }

    private static void called(GameTestHelper h) {
        ServerPlayer p = player(h);
        Eleventh pet = out(h, p);
        Vec3 far = h.absoluteVec(new Vec3(1.5, 3, 11));
        pet.snapTo(far.x, far.y, far.z);
        say(pet, p, "come here");
        CompanionGameTests.soon(h, 100, () -> pet.getBoundingBox().getCenter().distanceTo(p.getEyePosition()) < 2.6, () -> {
            Vec3 way = pet.getBoundingBox().getCenter().subtract(p.getEyePosition());
            check(h, way.length() < 2.6 && p.getLookAngle().dot(way.normalize()) > 0.7, "it should come right in front of them: " + way + ", " + pet.doingNow());
            CompanionGameTests.soon(h, 380, () -> pet.distanceTo(p) > 4.5, () -> {
                check(h, pet.distanceTo(p) > 4.5, "and then be off again: " + pet.doingNow());
                done(h, p);
            });
        });
    }

    private static void attacks(GameTestHelper h) {
        ServerPlayer p = player(h);
        Eleventh pet = out(h, p);
        var mine = h.spawnWithNoFreeWill(EntityTypes.COW, new BlockPos(4, 1, 4));
        mine.setCustomName(Component.literal("Daisy"));
        say(pet, p, "attack the cow");
        check(h, !pet.doingNow().startsWith("HUNT") && mine.getHealth() == mine.getMaxHealth(), "nothing with a name: " + pet.doingNow());
        var pig = h.spawnWithNoFreeWill(EntityTypes.PIG, new BlockPos(2, 1, 9));
        say(pet, p, "go kill that pig");
        check(h, pet.doingNow().startsWith("HUNT "), "off after the pig, not " + pet.doingNow());
        h.succeedWhen(() -> {
            check(h, !pig.isAlive(), "the pig should be done for: " + pig.getHealth() + ", " + pet.doingNow());
            int pork = p.getInventory().countItem(Items.PORKCHOP);
            for (ItemEntity e : h.getLevel().getEntitiesOfClass(ItemEntity.class, p.getBoundingBox().inflate(4))) if (e.getItem().is(Items.PORKCHOP)) pork += e.getItem().getCount();
            check(h, pork > 0, "and what it left brought home: " + pet.doingNow());
            check(h, mine.isAlive() && mine.getHealth() == mine.getMaxHealth(), "and Daisy is none the worse");
        });
    }

    /** Something that can't be hurt keeps after its owner. It mustn't have eyes for nothing else ever again. */
    private static void minds(GameTestHelper h) {
        ServerPlayer p = player(h);
        Eleventh pet = out(h, p);
        CompanionGameTests.oak(h, 5, 8);
        var zombie = h.spawnWithNoFreeWill(EntityTypes.ZOMBIE, new BlockPos(0, 1, 10));
        zombie.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.RESISTANCE, -1, 9));
        zombie.setTarget(p);
        CompanionGameTests.soon(h, 60, () -> pet.doingNow().startsWith("FIGHT"), () -> {
            check(h, pet.doingNow().startsWith("FIGHT"), "it goes for it without being asked: " + pet.doingNow());
            say(pet, p, "get some oak wood");
            h.succeedWhen(() -> {
                check(h, pet.mind().jobs[Skill.CHOP.ordinal()] > 0, "asked for wood all the same, it should bring some: " + pet.doingNow());
                zombie.discard();
            });
        });
    }

    private static void spars(GameTestHelper h) {
        ServerPlayer p = player(h);
        Eleventh pet = out(h, p);
        say(pet, p, "attack me");
        check(h, pet.doingNow().startsWith("SPAR"), "it's only a game: " + pet.doingNow());
        CompanionGameTests.soon(h, 380, () -> pet.doingNow().startsWith("ABOUT"), () -> {
            check(h, pet.doingNow().startsWith("ABOUT"), "and it's soon over: " + pet.doingNow());
            check(h, p.getHealth() >= p.getMaxHealth() - 3 && !pet.mind().sulking, "with little harm done: " + p.getHealth());
            done(h, p);
        });
    }

    /** A bough of crownwood hung in the air is a tree. A hut of it with a door in is not. */
    private static void boughs(GameTestHelper h) {
        ServerPlayer p = player(h);
        Eleventh pet = out(h, p);
        Block log = AbyssBlocks.CROWNWOOD_LOG.get();
        for (int x = -4; x <= 6; x++) for (int y = 3; y <= 5; y++) for (int z = 9; z <= 11; z++) h.setBlock(new BlockPos(x, y, z), log);
        BlockPos side = h.absolutePos(new BlockPos(1, 4, 9));
        check(h, Work.leaveAlone(h.getLevel(), side, b -> false, List.of()) == null, "the side of a bough may be cut: " + Work.leaveAlone(h.getLevel(), side, b -> false, List.of()));
        h.setBlock(new BlockPos(1, 4, 8), Blocks.OAK_PLANKS);
        check(h, Work.leaveAlone(h.getLevel(), side, b -> false, List.of()) != null, "but not once somebody has built on to it");
        h.setBlock(new BlockPos(1, 4, 8), Blocks.AIR);
        for (int y = 1; y <= 3; y++) h.setBlock(new BlockPos(-3, y, 4), log);
        check(h, Work.leaveAlone(h.getLevel(), h.absolutePos(new BlockPos(-3, 2, 4)), b -> false, List.of()) != null, "nor a post");
        say(pet, p, "chop some of that keter wood");
        h.succeedWhen(() -> check(h, pet.mind().jobs[Skill.CHOP.ordinal()] > 0 && p.getInventory().countItem(log.asItem()) + h.getLevel().getEntitiesOfClass(ItemEntity.class, p.getBoundingBox().inflate(4)).size() > 0, "it should cut some: " + pet.doingNow()));
    }

    private static void hills(GameTestHelper h) {
        ServerPlayer p = player(h);
        for (Block of : new Block[] {Blocks.STONE, AbyssBlocks.CROWNSTONE.get()}) {
            for (int x = -4; x <= 2; x++) for (int y = 0; y <= 6; y++) for (int z = 6; z <= 12; z++) h.setBlock(new BlockPos(x, y, z), of);
            for (int x = 3; x <= 8; x++) for (int y = 0; y <= 6; y++) for (int z = 5; z <= 12; z++) h.setBlock(new BlockPos(x, y, z), Blocks.AIR);
            for (int y = 0; y <= 6; y++) for (int z = 6; z <= 12; z++) h.setBlock(new BlockPos(6, y, z), of);
            String hill = Work.leaveAlone(h.getLevel(), h.absolutePos(new BlockPos(-1, 3, 6)), b -> false, List.of());
            check(h, hill == null, "the side of a hill of " + of + ": " + hill);
            check(h, Work.leaveAlone(h.getLevel(), h.absolutePos(new BlockPos(-1, 3, 9)), b -> false, List.of()) != null, "not from inside it");
            check(h, Work.leaveAlone(h.getLevel(), h.absolutePos(new BlockPos(6, 3, 9)), b -> false, List.of()) != null, "and not a wall of " + of);
        }
        done(h, p);
    }

    private static void puts(GameTestHelper h) {
        ServerPlayer p = player(h);
        Eleventh pet = out(h, p);
        CompanionGameTests.oak(h, 5, 8);
        BlockPos at = new BlockPos(-3, 1, 3);
        h.setBlock(at, Blocks.CHEST);
        ChestBlockEntity chest = h.getBlockEntity(at, ChestBlockEntity.class);
        chest.setItem(0, new ItemStack(Items.OAK_LOG, 3));
        pet.sets(Hearing.hear(List.of("oak", "log")).want(), 0, false);
        h.succeedWhen(() -> check(h, chest.countItem(Items.OAK_LOG) > 3, "nobody asked for it, so it goes in with the rest: " + chest.countItem(Items.OAK_LOG) + ", " + pet.doingNow()));
    }
}
