package darktorch.garden.makeshift.play;

import static darktorch.garden.makeshift.play.PlayTests.*;

import darktorch.ModBlocks;
import darktorch.abyss.MoonBlock;
import darktorch.block.DarkSource;
import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.MakeshiftParticles;
import darktorch.garden.makeshift.Mark;
import darktorch.garden.makeshift.Record;
import darktorch.garden.makeshift.Records;
import darktorch.garden.makeshift.client.Body;
import darktorch.garden.makeshift.client.pose.ActPoses;
import darktorch.garden.makeshift.client.pose.WalkPose;
import darktorch.garden.makeshift.client.pose.WalkPoses;
import darktorch.garden.makeshift.doing.Acts;
import darktorch.garden.makeshift.life.LifeActs;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TripWireBlock;
import net.minecraft.world.level.block.TripWireHookBlock;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.PlayLevelSoundEvent;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/** That each habit comes at its moment, that it looks about, that its moves come round often enough to be learned, and that its mark gives way to what matters more. */
final class PlayMoreTests {
    private PlayMoreTests() {}

    static void addAll(RegisterGameTestsEvent event) {
        add(event, "sneezes_in_its_heads_voice", 60, PlayMoreTests::sneezes);
        add(event, "spins_before_it_sits_and_not_when_it_stops", 700, PlayMoreTests::spins);
        add(event, "a_dawdler_sent_with_others_arrives_last", 900, PlayMoreTests::dawdles);
        add(event, "a_dawdler_greets_last", 500, PlayMoreTests::greetsLast);
        add(event, "straightens_its_friends_head", 500, PlayMoreTests::straightens);
        add(event, "its_head_follows_what_moves", 600, PlayMoreTests::glances);
        add(event, "wool_gets_higher_off_a_spring", 400, PlayMoreTests::springs);
        add(event, "stone_tumbles_down_stairs", 500, PlayMoreTests::tumbles);
        add(event, "three_pats_nobody_asked_for_teach_it", 4000, PlayMoreTests::taught);
        add(event, "a_pat_as_it_says_it_is_about_to_counts", 100, PlayMoreTests::early);
        for (Mark mark : new Mark[] {Mark.FIST, Mark.BELL, Mark.LADDER, Mark.DARK, Mark.EYE, Mark.ECHO}) {
            add(event, mark.id() + "_shows_its_moves_often", 1800, h -> often(h, mark));
            add(event, mark.id() + "_gives_way_to_sleep_hands_and_games", 900, h -> givesWay(h, mark));
        }
        add(event, "every_move_has_the_bodys_weight", 40, PlayMoreTests::weight);
        add(event, "eye_leans_before_it_goes_round", 400, PlayMoreTests::leans);
        add(event, "hay_sneezes_straw", 120, PlayMoreTests::straw);
        add(event, "slinking_keeps_its_head_level", 20, PlayMoreTests::slinks);
        add(event, "blocks_that_drink_light_are_refused", 40, PlayMoreTests::drinkers);
        add(event, "trips_no_wire", 300, PlayMoreTests::wire);
        add(event, "a_statue_sleeps_when_its_owner_does", 310, PlayMoreTests::statue);
    }

    // ---- What the tests share ----

    @SuppressWarnings("removal")
    private static ServerPlayer someone(GameTestHelper h, double x, double z) {
        ServerPlayer p = h.makeMockServerPlayerInLevel();
        Vec3 at = h.absoluteVec(new Vec3(x, 3, z));
        p.snapTo(at.x, at.y, at.z, 0, 0);
        return p;
    }

    /** Its body has to be known for its own before it has an owner, or one more would be made for them at home. */
    private static void owns(GameTestHelper h, ServerPlayer p, Makeshift m) {
        Record r = Records.of(m);
        h.runAfterDelay(2, () -> {
            m.owner = r.owner = p.getUUID();
            r.settled = true;
            r.home = GlobalPos.of(m.level().dimension(), m.blockPosition());
        });
    }

    private static void done(GameTestHelper h, ServerPlayer... all) {
        for (ServerPlayer p : all) h.getLevel().getServer().getPlayerList().remove(p);
        h.succeed();
    }

    private static Body stood() {
        Body b = new Body();
        for (float[] one : new float[][] {b.tall, b.wide, b.size}) Arrays.fill(one, 1);
        b.askew = 1;
        b.stub = Body.STUB;
        return b;
    }

    private static Body posed(Makeshift m, int act, float t) {
        Body b = stood();
        ActPoses.of(act).pose(b, t, m);
        return b;
    }

    private static void looksAway(ServerPlayer p, Makeshift m) {
        p.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, p.position().add(p.position().subtract(m.position())));
    }

    // ---- Habits ----

    private static void sneezes(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        Makeshift gold = put(h, 4.5, 3, 4.5, WOOL, WOOL, Blocks.GOLD_BLOCK), pumpkin = put(h, 10.5, 3, 4.5, WOOL, WOOL, Blocks.PUMPKIN);
        Map<Makeshift, List<SoundEvent>> heard = Map.of(gold, new ArrayList<>(), pumpkin, new ArrayList<>());
        Map<Makeshift, Float> pitch = new HashMap<>();
        Consumer<PlayLevelSoundEvent.AtPosition> hears = e -> heard.forEach((m, all) -> {
            if (e.getLevel() != m.level() || e.getPosition().distanceTo(m.position()) > 0.5) return;
            all.add(e.getSound().value());
            if (e.getSound().value() == SoundEvents.PANDA_SNEEZE) pitch.put(m, e.getNewPitch());
        });
        NeoForge.EVENT_BUS.addListener(PlayLevelSoundEvent.AtPosition.class, hears);
        h.runAfterDelay(5, () -> heard.keySet().forEach(m -> Habits.show(m, Habits.SNEEZES)));
        h.runAfterDelay(25, () -> {
            NeoForge.EVENT_BUS.unregister(hears);
            for (Makeshift m : heard.keySet()) check(h, heard.get(m).contains(m.block(Makeshift.HEAD).instrument().getSoundEvent().value()) && pitch.containsKey(m), "a sneeze should be in its head's voice, and it was " + heard.get(m));
            check(h, pitch.get(gold) > pitch.get(pumpkin) + 0.3, "gold should sneeze higher than pumpkin: " + pitch.values());
            h.succeed();
        });
    }

    private static void spins(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        ServerPlayer p = someone(h, 2.5, 1.5);
        Makeshift m = put(h, 4.5, 4.5, WOOL);
        m.born(0, Habits.SPINS);
        owns(h, p, m);
        looksAway(p, m);
        int spin = PlayActs.HABIT + Habits.SPINS;
        int[] was = new int[1], sat = new int[1];
        boolean[] slept = new boolean[1];
        h.onEachTick(() -> {
            if (m.act() == was[0]) return;
            if (was[0] == spin) {
                check(h, m.act() == PlayActs.SIT || m.act() == LifeActs.SLEEP, "having spun it should sit down or go to sleep, and it is doing " + m.act());
                if (m.act() == PlayActs.SIT) sat[0]++;
            }
            if (m.act() == LifeActs.SLEEP) {
                check(h, was[0] == spin || was[0] == PlayActs.SIT, "it should spin before it sleeps, and it did " + was[0]);
                slept[0] = true;
            }
            was[0] = m.act();
        });
        // Four stops, and at most the one spin that was coming anyway.
        for (int i = 0; i < 4; i++) {
            int to = i % 2 == 0 ? 8 : 5;
            h.runAfterDelay(5 + i * 70, () -> m.sent = h.absoluteVec(new Vec3(to + 0.5, 3, 4.5)));
        }
        h.runAfterDelay(290, () -> check(h, sat[0] <= 2, "it shouldn't spin every time it stops, and it did " + sat[0] + " times"));
        h.runAfterDelay(560, () -> {
            check(h, sat[0] > 0, "it should have spun and sat down by now");
            p.setPose(net.minecraft.world.entity.Pose.SLEEPING);
            p.setSleepingPos(p.blockPosition());
        });
        h.runAfterDelay(690, () -> {
            check(h, slept[0], "it should be asleep, and is doing " + m.act());
            p.clearSleepingPos();
            done(h, p);
        });
    }

    private static void dawdles(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        // The quickest feet of the three, and still last.
        Makeshift slow = put(h, 2.5, 6.5, dark()), wool = put(h, 2.5, 4.5, WOOL), copper = put(h, 2.5, 2.5, COPPER);
        slow.born(0, Habits.DAWDLES);
        List<Makeshift> all = List.of(slow, wool, copper), arrived = new ArrayList<>();
        boolean[] looked = new boolean[1];
        h.runAfterDelay(5, () -> {
            for (Makeshift m : all) m.sent = h.absoluteVec(new Vec3(13.5, 3, at(h, m).z * 0.5 + 2.25));
        });
        h.onEachTick(() -> {
            if (h.getTick() < 10) return;
            looked[0] |= slow.act() == PlayActs.HABIT + Habits.DAWDLES && at(h, slow).x > 6 && at(h, slow).x < 13;
            for (Makeshift m : all) if (m.sent == null && at(h, m).x > 12.5 && !arrived.contains(m)) arrived.add(m);
        });
        h.succeedWhen(() -> {
            check(h, arrived.size() == 3, "they should all arrive, and " + arrived.size() + " have, with the dawdler at " + at(h, slow));
            check(h, arrived.getLast() == slow && looked[0], "the dawdler should have stopped to look at something, and come last");
        });
    }

    private static void greetsLast(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        ServerPlayer p = someone(h, 13.5, 4.5);
        Makeshift slow = put(h, 3.5, 5.5, dark()), copper = put(h, 3.5, 3.5, COPPER);
        slow.born(0, Habits.DAWDLES);
        List<Makeshift> said = new ArrayList<>();
        // Nobody's until now, which is as good as their owner having been away.
        h.runAfterDelay(5, () -> List.of(slow, copper).forEach(m -> {
            owns(h, p, m);
            looksAway(p, m);
        }));
        h.onEachTick(() -> {
            for (Makeshift m : List.of(slow, copper)) if (m.act() == LifeActs.GREET && !said.contains(m)) said.add(m);
        });
        h.succeedWhen(() -> {
            check(h, said.size() == 2, "both should have come and said hello, and " + said.size() + " have");
            check(h, said.getLast() == slow && slow.distanceTo(p) < 3, "the dawdler should come right up, and last");
            h.getLevel().getServer().getPlayerList().remove(p);
        });
    }

    private static void straightens(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        Makeshift m = put(h, 4.5, 4.5, WOOL), friend = put(h, 9.5, 4.5, STONE);
        for (int i = 0; i < 5; i++) Records.shared(m, friend);
        m.born(0, Habits.STRAIGHTENS);
        m.stays = false;
        m.home = friend.position();
        Body before = posed(friend, PlayActs.STRAIGHTENED, 6), square = posed(friend, PlayActs.STRAIGHTENED, 30), after = posed(friend, PlayActs.STRAIGHTENED, 83.9f);
        check(h, before.askew == 1 && before.turned[Body.HEAD] > 10 && square.askew < 0.01 && Math.abs(square.turned[Body.HEAD]) < 0.01 && Math.abs(square.rolled[Body.HEAD]) < 0.01 && after.askew > 0.98,
                "its head should be crooked, then square, then crooked again: " + before.askew + ", " + square.askew + ", " + after.askew);
        boolean[] both = new boolean[1];
        h.onEachTick(() -> both[0] |= m.act() == PlayActs.HABIT + Habits.STRAIGHTENS && friend.act() == PlayActs.STRAIGHTENED && m.distanceTo(friend) < 1.7);
        h.succeedWhen(() -> check(h, both[0], "it should go over and see to its friend's head, and is at " + at(h, m) + " doing " + m.act()));
    }

    // ---- Looking about ----

    private static void glances(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        roof(h);
        Zombie z = h.spawnWithNoFreeWill(EntityTypes.ZOMBIE, new Vec3(8.5, 3, 3));
        z.setSilent(true);
        Makeshift m = put(h, 5.5, 4.5, WOOL);
        Vec3 stood = m.position();
        float body = m.yBodyRot;
        boolean[] left = new boolean[1], right = new boolean[1];
        h.onEachTick(() -> {
            z.setPos(h.absoluteVec(new Vec3(8.5, 3, 4.5 + 2 * Math.sin(h.getTick() * 0.05))));
            float round = Mth.wrapDegrees(m.yHeadRot - m.yBodyRot);
            left[0] |= round < -12;
            right[0] |= round > 12;
            if (m.act() == 0 && Glances.at(m) == z && Math.abs(Mth.wrapDegrees(m.yBodyRot - body)) < 0.1) {
                double want = Math.toDegrees(Math.atan2(m.getX() - z.getX(), z.getZ() - m.getZ()));
                check(h, Math.abs(Mth.wrapDegrees(m.yHeadRot - want)) < 45, "its head should be after the zombie, and is " + (m.yHeadRot - want) + " off");
            }
            check(h, m.position().distanceTo(stood) < 0.05, "it should only look");
        });
        ServerPlayer p = someone(h, 8.5, 6.5);
        // It may be busy with something of its own as the zombie goes by, so the zombie walks up and down until both ways are seen.
        long[] seen = new long[1];
        h.onEachTick(() -> {
            long now = h.getTick();
            if (seen[0] == 0 && left[0] && right[0]) {
                seen[0] = now;
                z.discard();
            }
            boolean walks = seen[0] > 0 && now > seen[0] + 50;
            // A player who walks is moved another way than a mob is.
            p.setKnownMovement(walks ? new Vec3(0.1, 0, 0) : Vec3.ZERO);
            if (seen[0] > 0 && now == seen[0] + 50) check(h, Glances.at(m) != p, "someone standing still is nothing to look at");
        });
        h.succeedWhen(() -> {
            check(h, seen[0] > 0, "its head should follow the zombie one way and the other");
            check(h, h.getTick() > seen[0] + 50 && Glances.at(m) == p, "it should look after someone walking by");
            h.getLevel().getServer().getPlayerList().remove(p);
        });
    }

    // ---- Walks ----

    /** The same wall three blocks high, from slime and from stone, with nothing between the two but a wall. */
    private static void springs(GameTestHelper h) {
        yard(h, Blocks.STONE);
        for (int x = 8; x < 17; x++) for (int z = 1; z < 8; z++) for (int y = 3; y < 6; y++) h.setBlock(new BlockPos(x, y, z), Blocks.STONE);
        for (int x = 1; x < 17; x++) for (int y = 3; y < 8; y++) h.setBlock(new BlockPos(x, y, 4), Blocks.STONE);
        for (int x = 6; x < 8; x++) for (int z = 1; z < 4; z++) h.setBlock(new BlockPos(x, 2, z), z == 1 ? WOOL : Blocks.SLIME_BLOCK);
        Makeshift sprung = put(h, 4.5, 2.5, WOOL), plain = put(h, 4.5, 6.5, WOOL);
        check(h, darktorch.garden.makeshift.walk.WoolBounce.springs(Blocks.BED.red().defaultBlockState()) && !darktorch.garden.makeshift.walk.WoolBounce.springs(Blocks.STONE.defaultBlockState()), "a bed has a spring in it, and stone hasn't");
        sprung.sent = h.absoluteVec(new Vec3(10.5, 6, 2.5));
        plain.sent = h.absoluteVec(new Vec3(10.5, 6, 6.5));
        h.runAfterDelay(300, () -> {
            check(h, at(h, sprung).y > 5.9 && at(h, sprung).x > 8, "off slime it should have got up three blocks, and is at " + at(h, sprung));
            check(h, at(h, plain).y < 3.1, "off stone it shouldn't, and is at " + at(h, plain));
            h.succeed();
        });
    }

    private static void tumbles(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        for (int z = 1; z < 8; z++) for (int x = 1; x < 8; x++) for (int y = 3; y < 6; y++) {
            int top = x < 5 ? 5 : 10 - x;
            if (y > top) continue;
            h.setBlock(new BlockPos(x, y, z), x >= 5 && y == top ? Blocks.STONE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.WEST) : Blocks.STONE.defaultBlockState());
        }
        Makeshift m = put(h, 2.5, 6, 4.5, STONE, STONE, STONE);
        h.runAfterDelay(5, () -> m.sent = h.absoluteVec(new Vec3(11.5, 3, 4.5)));
        int[] steps = new int[1];
        float[] was = {-1}, last = {99};
        boolean[] parted = new boolean[1];
        h.onEachTick(() -> {
            float t = m.act() == Acts.DOWNSTAIRS ? m.into(0) : -1;
            if (t >= 0 && (was[0] < 0 || t < was[0])) steps[0]++;
            was[0] = t;
            check(h, at(h, m).y <= last[0] + 0.01, "it shouldn't go up on its way down");
            last[0] = (float) at(h, m).y;
            if (t < 0) return;
            Body b = posed(m, Acts.DOWNSTAIRS, t);
            for (int i = 0; i < 3; i++) check(h, b.bottom[i] > -18 && b.bottom[i] < 32 && Math.abs(b.forward + b.z[i]) < 26, "at " + t + " block " + i + " should be about the step, and is " + (b.forward + b.z[i]) + " on and " + b.bottom[i] + " up");
            // Its feet are down on the next step while its head is still up on this.
            if (t > 8 && t < 11) parted[0] |= b.z[0] - b.z[2] > 12 && b.bottom[2] - b.bottom[0] > 6;
        });
        h.succeedWhen(() -> check(h, at(h, m).x > 10.7 && at(h, m).y < 3.01 && steps[0] == 3 && parted[0], "stone should have tumbled down three steps a block at a time, and is at " + at(h, m) + " after " + steps[0]));
    }

    // ---- Learning ----

    /** Somebody stands by and pats it whenever they see it at something. They tell it nothing. */
    private static void taught(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        ServerPlayer p = someone(h, 6.5, 2.5);
        Makeshift m = put(h, 6.5, 4.5, WOOL);
        m.stays = false;
        owns(h, p, m);
        looksAway(p, m);
        int[] seen = new int[1];
        long[] at = new long[2];
        boolean[] told = new boolean[1];
        h.onEachTick(() -> {
            told[0] |= m.act() == PlayActs.TELL;
            // A nap isn't idling.
            if (m.act() == LifeActs.SLEEP) at[0] = h.getTick();
            if (m.act() != Move.HOP.act) return;
            if (m.into(0) == 0) {
                check(h, told[0], "it should give some sign that it's about to");
                check(h, h.getTick() - at[0] <= 600, "it should hop at least every thirty seconds, and it was " + (h.getTick() - at[0]) + " ticks");
                told[0] = false;
                at[0] = h.getTick();
                seen[0]++;
            }
            // A second after they saw it begin.
            if (m.into(0) == 20) check(h, m.interact(p, InteractionHand.MAIN_HAND, m.position()).consumesAction() && m.act() == Move.HOP.act, "a pat in the act shouldn't stop it");
        });
        h.succeedWhen(() -> {
            check(h, Learning.knows(m, Move.HOP), "it should have learned the hop, and has been patted " + Records.of(m).pats[Move.HOP.ordinal()] + " times");
            check(h, seen[0] == 3, "three should be enough, and it took " + seen[0]);
            h.getLevel().getServer().getPlayerList().remove(p);
        });
    }

    private static void early(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        ServerPlayer p = someone(h, 6.5, 2.5);
        Makeshift m = put(h, 6.5, 4.5, WOOL);
        h.runAfterDelay(5, () -> check(h, Learning.tell(m, Move.HOP), "it should say that it's about to hop"));
        h.runAfterDelay(12, () -> {
            m.interact(p, InteractionHand.MAIN_HAND, m.position());
            check(h, m.act() == PlayActs.TELL && Records.of(m).pats[Move.HOP.ordinal()] == 1, "a pat then should count, and not stop it");
        });
        h.runAfterDelay(30, () -> {
            m.interact(p, InteractionHand.MAIN_HAND, m.position());
            check(h, m.act() == Move.HOP.act && Records.of(m).pats[Move.HOP.ordinal()] == 1, "it should be hopping, and have been patted once for it");
            done(h, p);
        });
    }

    private static void often(GameTestHelper h, Mark mark) {
        yard(h, Blocks.GRASS_BLOCK);
        ServerPlayer p = someone(h, 2.5, 1.5);
        Makeshift m = put(h, 6.5, 4.5, WOOL), other = put(h, 9.5, 4.5, COPPER);
        owns(h, p, m);
        owns(h, p, other);
        looksAway(p, m);
        // It would climb onto that and stay there.
        if (mark == Mark.LADDER) {
            other.discard();
            m.notes.put("climb.next", Long.MAX_VALUE);
        }
        // One more thing it has to find room for.
        Learning.learn(m, Move.STOMP);
        Stamps.mark(m, mark);
        List<Move> all = List.of(Move.HOP, Move.of(mark), Move.STOMP);
        long[] last = new long[3];
        int[] most = new int[3];
        List<String> did = new ArrayList<>();
        int[] was = {-1};
        h.onEachTick(() -> {
            if (mark == Mark.EYE) other.setPos(h.absoluteVec(new Vec3(10 + Math.sin(h.getTick() * 0.05), 3, 4.5)));
            if (m.act() != was[0]) did.add(h.getTick() + ":" + (was[0] = m.act()));
            for (int i = 0; i < 3; i++) if (m.act() == all.get(i).act && m.into(0) == 0) {
                most[i] = (int) Math.max(most[i], h.getTick() - last[i]);
                last[i] = h.getTick();
            }
        });
        h.runAfterDelay(1780, () -> {
            for (int i = 0; i < 3; i++) most[i] = (int) Math.max(most[i], h.getTick() - last[i]);
            org.slf4j.LoggerFactory.getLogger("makeshift").info("Marked {}, it left at most {} ticks between its {}", mark, Arrays.toString(most), all);
            check(h, most[0] <= 640 && most[1] <= 640, "its own moves should come round in half a minute, and took " + Arrays.toString(most) + ": " + did);
            check(h, most[2] < 1780, "it should find room for what it has learned too");
            done(h, p);
        });
    }

    private static void weight(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        Makeshift light = put(h, 4.5, 4.5, WOOL), heavy = put(h, 8.5, 4.5, COPPER);
        for (Move move : Move.values()) {
            float differs = 0;
            float[] up = new float[2];
            for (float t = 0; t < PlayActs.length(move.act); t++) {
                Body a = posed(light, move.act, t), b = posed(heavy, move.act, t);
                differs = Math.max(differs, Math.abs(a.up - b.up) + Math.abs(a.tip - b.tip) + Math.abs(a.turn - b.turn) / 10 + 10 * Math.abs(a.tall[0] - b.tall[0]) + Math.abs(a.bottom[1] - b.bottom[1]) + Math.abs(a.turned[0] - b.turned[0]) / 4);
                up[0] = Math.max(up[0], a.up);
                up[1] = Math.max(up[1], b.up);
            }
            check(h, differs > 1, "copper should do the " + move + " otherwise than wool");
            check(h, move == Move.STOMP || up[0] >= up[1], "copper shouldn't get higher in the " + move);
            for (Makeshift m : List.of(light, heavy)) {
                Body end = posed(m, move.act, PlayActs.length(move.act));
                check(h, Math.abs(end.turn % 360) < 0.1 && Math.abs(end.tip) < 0.6 && Math.abs(end.up) < 0.2, "the " + move + " should end as it began");
            }
        }
        h.succeed();
    }

    // ---- Marks ----

    private static void leans(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        Makeshift m = put(h, 4.5, 4.5, HAY), runs = put(h, 9.5, 4.5, WOOL);
        h.onEachTick(() -> runs.setPos(h.absoluteVec(new Vec3(9.5 + 0.3 * Math.sin(h.getTick() * 0.3), 3, 4.5))));
        Stamps.mark(m, Mark.EYE);
        boolean[] did = new boolean[2];
        Vec3 stood = m.position();
        h.onEachTick(() -> {
            if (m.act() != PlayActs.LEANS_LEFT && m.act() != PlayActs.LEANS_RIGHT) return;
            did[0] = true;
            check(h, m.position().distanceTo(stood) < 0.1, "it should lean before it goes anywhere");
            float tip = posed(m, m.act(), 12).tip;
            check(h, m.act() == PlayActs.LEANS_LEFT ? tip > 18 : tip < -18, "it should be seen to lean");
        });
        h.onEachTick(() -> {
            if (did[1] || h.getTick() < 20 || m.act() != PlayActs.STARE) return;
            did[1] = true;
            for (int z = 3; z < 7; z++) for (int y = 3; y < 6; y++) h.setBlock(new BlockPos(6, y, z), Blocks.STONE);
        });
        h.succeedWhen(() -> check(h, did[0] && m.position().distanceTo(stood) > 0.8 && m.hasLineOfSight(runs), "it should lean, and then go round, and is at " + at(h, m)));
    }

    /** Whatever its mark has it doing, its owner going to bed, crouching over it, or asking for a game comes first. */
    private static void givesWay(GameTestHelper h, Mark mark) {
        yard(h, Blocks.GRASS_BLOCK);
        ServerPlayer p = someone(h, 2.5, 1.5);
        Makeshift m = put(h, 6.5, 4.5, WOOL), other = put(h, 8.5, 4.5, WOOD);
        owns(h, p, m);
        // It climbs onto whoever stands still, and nobody asks it down for a game from there.
        if (mark == Mark.LADDER) other.discard();
        Stamps.mark(m, mark);
        looksAway(p, m);
        h.onEachTick(() -> {
            if (mark == Mark.EYE && !other.isRemoved()) other.setPos(h.absoluteVec(new Vec3(8.5 + 0.4 * Math.sin(h.getTick() * 0.2), 3, 4.5)));
        });
        h.runAfterDelay(150, () -> {
            p.setPose(net.minecraft.world.entity.Pose.SLEEPING);
            p.setSleepingPos(p.blockPosition());
        });
        h.runAfterDelay(290, () -> {
            check(h, m.act() == LifeActs.SLEEP, "it should sleep when its owner does, and is doing " + m.act());
            check(h, !DarkWant.hiding(m) && !m.notes.containsKey("singing"), "it shouldn't still be at what its mark wanted");
            p.clearSleepingPos();
            p.setPose(net.minecraft.world.entity.Pose.STANDING);
        });
        h.runAfterDelay(450, () -> {
            check(h, m.act() != LifeActs.SLEEP, "it should be up again");
            Vec3 by = m.position().add(0, 0, 1.6);
            p.snapTo(by.x, by.y, by.z, 180, 40);
            p.setYHeadRot(180);
            p.setShiftKeyDown(true);
        });
        // Whatever it was doing it may have moved a little since.
        for (int i = 451; i < 490; i++) h.runAfterDelay(i, () -> p.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, m.position().add(0, 0.6, 0)));
        h.runAfterDelay(490, () -> {
            check(h, m.act() == LifeActs.ASK, "it should have its mitts up to be lifted, and is doing " + m.act());
            p.setShiftKeyDown(false);
            looksAway(p, m);
        });
        h.runAfterDelay(560, () -> m.notes.put("heads.now", p.getUUID()));
        boolean[] played = new boolean[1];
        h.onEachTick(() -> played[0] |= m.headOut());
        h.succeedWhen(() -> {
            check(h, h.getTick() > 560 && played[0], "it should play when it's asked to, and is doing " + m.act());
            h.getLevel().getServer().getPlayerList().remove(p);
        });
    }

    private static void statue(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        ServerPlayer p = someone(h, 2.5, 1.5);
        Makeshift m = put(h, 6.5, 4.5, darktorch.abyss.AbyssBlocks.GILT_MARBLE.get());
        owns(h, p, m);
        h.setBlock(new BlockPos(5, 3, 4), ModBlocks.DARK_TORCH.get());
        h.runAfterDelay(200, () -> {
            check(h, m.act() == PlayActs.STATUE, "in drunk light it should be a statue, and is doing " + m.act());
            p.setPose(net.minecraft.world.entity.Pose.SLEEPING);
            p.setSleepingPos(p.blockPosition());
        });
        h.runAfterDelay(290, () -> {
            check(h, m.act() == LifeActs.SLEEP, "it should sleep when its owner does, and is doing " + m.act());
            p.clearSleepingPos();
            done(h, p);
        });
    }

    // ---- What is seen ----

    private static void straw(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        ServerPlayer p = someone(h, 6.5, 2.5);
        Makeshift m = put(h, 6.5, 4.5, HAY);
        var channel = (io.netty.channel.embedded.EmbeddedChannel) p.connection.getConnection().channel();
        int[] stalks = new int[1];
        h.onEachTick(() -> {
            channel.runPendingTasks();
            for (Object sent; (sent = channel.readOutbound()) != null;) count(sent, stalks);
        });
        h.runAfterDelay(5, () -> m.interact(p, InteractionHand.MAIN_HAND, m.position()));
        h.runAfterDelay(25, () -> {
            check(h, stalks[0] >= 8, "patted, hay should sneeze straw, and " + stalks[0] + " stalks flew");
            stalks[0] = 0;
            m.act(0);
            Knocked.knock(m, along(h), 4, null);
        });
        h.runAfterDelay(60, () -> {
            check(h, stalks[0] >= 8, "knocked, hay should sneeze straw, and " + stalks[0] + " stalks flew");
            done(h, p);
        });
    }

    private static void count(Object sent, int[] stalks) {
        if (sent instanceof net.minecraft.network.protocol.game.ClientboundBundlePacket b) b.subPackets().forEach(each -> count(each, stalks));
        else if (sent instanceof ClientboundLevelParticlesPacket s && s.particle() == MakeshiftParticles.STRAW) stalks[0]++;
    }

    private static void slinks(GameTestHelper h) {
        for (float p = 0; p <= 1; p += 0.05f) {
            Body b = stood();
            WalkPoses.of(Family.DARK).pose(b, p, new WalkPose.Going(1, 0, 100));
            check(h, b.pitched[Body.HEAD] == 0 && b.rolled[Body.HEAD] == 0 && b.turned[Body.HEAD] == 0 && b.lean == 0 && b.tip == 0 && b.askew == 0, "its head should be level at " + p);
            if (p > 0.25f && p < 0.35f) check(h, b.pitched[Body.FEET] > 15 && b.pitched[Body.BELLY] > 15, "the rest of it should lean into it");
        }
        h.succeed();
    }

    // ---- What must be refused ----

    private static void drinkers(GameTestHelper h) {
        yard(h, Blocks.GRASS_BLOCK);
        ServerPlayer p = someone(h, 6.5, 2.5);
        Makeshift m = put(h, 6.5, 4.5, STONE);
        owns(h, p, m);
        int drink = 0;
        for (Block b : BuiltInRegistries.BLOCK) {
            if (!(b instanceof DarkSource) && !(b instanceof MoonBlock)) continue;
            drink++;
            ItemStack s = new ItemStack(b);
            check(h, !Family.fits(b.defaultBlockState()) && !Family.fits(s), b + " drinks light, and shouldn't fit");
            if (s.isEmpty()) continue;
            p.setItemInHand(InteractionHand.MAIN_HAND, s);
            m.interact(p, InteractionHand.MAIN_HAND, m.position());
            check(h, s.getCount() == 1, b + " should have stayed in the hand");
            for (int i = 0; i < 3; i++) check(h, m.block(i).is(STONE), b + " shouldn't have become part of it");
        }
        check(h, drink > 1, "there should be blocks that drink light, and there are " + drink);
        done(h, p);
    }

    private static void wire(GameTestHelper h) {
        yard(h, Blocks.STONE);
        var facing = TripWireHookBlock.FACING;
        for (int z : new int[] {1, 7}) h.setBlock(new BlockPos(6, 3, z), Blocks.STONE);
        h.setBlock(new BlockPos(6, 3, 2), Blocks.TRIPWIRE_HOOK.defaultBlockState().setValue(facing, Direction.SOUTH).setValue(TripWireHookBlock.ATTACHED, true));
        h.setBlock(new BlockPos(6, 3, 6), Blocks.TRIPWIRE_HOOK.defaultBlockState().setValue(facing, Direction.NORTH).setValue(TripWireHookBlock.ATTACHED, true));
        for (int z = 3; z < 6; z++) h.setBlock(new BlockPos(6, 3, z), Blocks.TRIPWIRE.defaultBlockState().setValue(TripWireBlock.ATTACHED, true));
        Makeshift walks = put(h, 4.5, 4.5, HAY);
        put(h, 6.5, 3, 3.5, STONE, STONE, STONE);
        walks.sent = h.absoluteVec(new Vec3(9.5, 3, 4.5));
        boolean[] tested = new boolean[1];
        h.onEachTick(() -> {
            if (tested[0]) return;
            for (int z = 3; z < 6; z++) if (h.getBlockState(new BlockPos(6, 3, z)).is(Blocks.TRIPWIRE)) check(h, !h.getBlockState(new BlockPos(6, 3, z)).getValue(TripWireBlock.POWERED), "it shouldn't trip a wire");
            for (int z : new int[] {2, 6}) check(h, !h.getBlockState(new BlockPos(6, 3, z)).getValue(TripWireHookBlock.POWERED), "nor pull a hook");
        });
        h.runAfterDelay(200, () -> {
            check(h, at(h, walks).x > 8.5 && h.getBlockState(new BlockPos(6, 3, 4)).is(Blocks.TRIPWIRE), "it should have walked through the wire, and is at " + at(h, walks));
            // The wire is a real one: a pig trips it.
            tested[0] = true;
            h.spawnWithNoFreeWill(EntityTypes.PIG, new Vec3(6.5, 3, 4.5));
        });
        h.runAfterDelay(215, () -> {
            check(h, h.getBlockState(new BlockPos(6, 3, 4)).getValue(TripWireBlock.POWERED), "a pig should trip it");
            h.succeed();
        });
    }
}
