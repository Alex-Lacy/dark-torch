package darktorch.garden.makeshift.game;

import com.mojang.serialization.MapCodec;
import darktorch.DarkTorchMod;
import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.Mark;
import darktorch.garden.makeshift.Records;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestInstance;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/** That Heads is played as it should be and always gives the head back, and that stacks stand, sway and fall by their rules. */
public final class GameTests {
    private GameTests() {}

    private static final Block COPPER = Blocks.COPPER_BLOCK.weathering().unaffected();

    public static void onRegister(RegisterGameTestsEvent event) {
        if (!FMLEnvironment.getDist().isDedicatedServer()) return;
        add(event, "heads_starts_by_itself", 900, GameTests::starts);
        add(event, "heads_lob_lands_on_target", 200, GameTests::lob);
        add(event, "heads_bat_goes_where_you_look", 200, GameTests::bat);
        add(event, "heads_points_both_ways", 900, GameTests::points);
        add(event, "heads_rally_goes_back_and_forth", 500, GameTests::rally);
        add(event, "heads_head_always_comes_back", 400, GameTests::back);
        add(event, "heads_skids_on_ice_dies_in_sand", 200, GameTests::skids);
        add(event, "ladder_alone_goes_up", 900, GameTests::alone);
        add(event, "stack_rules", 60, GameTests::rules);
        add(event, "stack_of_six_bows", 3200, GameTests::six);
        add(event, "stack_too_heavy_topples", 300, GameTests::heavy);
        add(event, "stack_stone_under_three", 500, GameTests::stone);
        add(event, "stack_dark_lets_through_and_ice_sheds", 700, GameTests::through);
        add(event, "crew_first_is_beaten", 2400, GameTests::first);
        add(event, "crew_third_is_not", 3000, GameTests::third);
        add(event, "crew_third_falls_to_a_good_six", 3000, GameTests::goodSix);
    }

    private static void add(RegisterGameTestsEvent event, String name, int ticks, Consumer<GameTestHelper> body) {
        String id = "garden_makeshift_" + name;
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(DarkTorchMod.id(id));
        event.registerTest(DarkTorchMod.id(id), new Instance(new TestData<>(env, Level.OVERWORLD, DarkTorchMod.id("garden_makeshift_yard"), ticks, 0, true, Rotation.NONE, false, 1, 1, true, 8), id, body));
    }

    private static final class Instance extends GameTestInstance {
        static final MapCodec<Instance> CODEC = MapCodec.unit(() -> {
            throw new UnsupportedOperationException("The makeshifts' game tests are registered in code");
        });
        private final String name;
        private final Consumer<GameTestHelper> body;

        Instance(TestData<Holder<TestEnvironmentDefinition<?>>> data, String name, Consumer<GameTestHelper> body) {
            super(data);
            this.name = name;
            this.body = body;
        }

        @Override
        public void run(GameTestHelper helper) {
            body.accept(helper);
        }

        @Override
        public MapCodec<? extends GameTestInstance> codec() {
            return CODEC;
        }

        @Override
        protected MutableComponent typeDescription() {
            return Component.literal(name);
        }
    }

    private static void check(GameTestHelper h, boolean ok, String otherwise) {
        if (!ok) throw h.assertionException(Component.literal(otherwise));
    }

    private static void floor(GameTestHelper h) {
        for (int x = 0; x < 18; x++) for (int z = 0; z < 9; z++) for (int y = 0; y < 3; y++) h.setBlock(new BlockPos(x, y, z), Blocks.STONE);
    }

    private static Makeshift put(GameTestHelper h, double x, double z, Block feet, Block belly, Block head) {
        Makeshift m = Crew.put(h.getLevel(), h.absoluteVec(new Vec3(x, 3, z)), -90, feet, belly, head);
        check(h, m != null, "it should have been put down");
        m.stays = true;
        return m;
    }

    private static ServerPlayer player(GameTestHelper h, double x, double z) {
        ServerPlayer p = h.makeMockServerPlayerInLevel();
        Vec3 at = h.absoluteVec(new Vec3(x, 3, z));
        p.snapTo(at.x, at.y, at.z, 90, 0);
        return p;
    }

    private static void leave(ServerPlayer p) {
        p.level().getServer().getPlayerList().remove(p);
    }

    private static void play(Makeshift m, ServerPlayer p) {
        m.notes.put(Heads.NOW, p.getUUID());
    }

    private static void lookAt(ServerPlayer p, Vec3 at) {
        p.lookAt(EntityAnchorArgument.Anchor.EYES, at);
    }

    // ---- Heads ----

    private static void starts(GameTestHelper h) {
        floor(h);
        Makeshift m = put(h, 6, 4.5, Blocks.OAK_PLANKS, Blocks.HAY_BLOCK, Blocks.PUMPKIN);
        ServerPlayer p = player(h, 10, 4.5);
        h.onEachTick(() -> lookAt(p, m.getEyePosition()));
        h.succeedWhen(() -> {
            check(h, m.headOut(), "looked at by someone near with nothing in hand, it should have started");
            leave(p);
        });
    }

    private static void lob(GameTestHelper h) {
        floor(h);
        ServerPlayer p = player(h, 10.5, 4.5);
        List<Makeshift> all = List.of(put(h, 5.5, 1.5, COPPER, COPPER, Blocks.WOOL.white()), put(h, 5, 4.5, COPPER, COPPER, Blocks.STONE), put(h, 5.5, 7.5, COPPER, COPPER, Blocks.IRON_BLOCK));
        double[] fell = {-1, -1, -1};
        int[] up = new int[3];
        for (Makeshift m : all) play(m, p);
        h.onEachTick(() -> {
            for (int i = 0; i < 3; i++) {
                ThrownHead head = Heads.of(all.get(i));
                if (head == null || fell[i] >= 0) continue;
                if (head.fell == null) up[i]++;
                else fell[i] = head.fell.distanceTo(p.position());
            }
        });
        h.succeedWhen(() -> {
            for (double d : fell) check(h, d >= 0, "every head should have come down");
            for (double d : fell) check(h, d <= 1, "a head came down " + d + " from its target");
            check(h, up[0] > up[1] && up[1] > up[2], "wool should stay up longest and metal least: " + up[0] + ", " + up[1] + ", " + up[2]);
            leave(p);
        });
    }

    private static void bat(GameTestHelper h) {
        floor(h);
        ServerPlayer p = player(h, 9.5, 4.5);
        Makeshift m = put(h, 5, 4.5, COPPER, COPPER, Blocks.OAK_PLANKS);
        var pig = h.spawn(EntityTypes.PIG, new Vec3(9.5, 3, 2.5));
        pig.setNoAi(true);
        play(m, p);
        double[] early = {0};
        ThrownHead[] hit = {null};
        h.onEachTick(() -> {
            ThrownHead head = Heads.of(m);
            if (head == null || hit[0] != null) return;
            if (early[0] == 0) early[0] = head.batted(new Vec3(1, 0, 0)).x;
            if (head.position().distanceTo(p.getEyePosition()) > 2) return;
            // Off to the side, through the pig.
            Vec3 look = new Vec3(0, 0.05, -1).normalize();
            lookAt(p, p.getEyePosition().add(look.scale(5)));
            check(h, head.batted(look).horizontalDistance() > early[0] + 0.1, "the later it's hit, the harder it should go");
            p.attack(head);
            Vec3 v = head.getDeltaMovement();
            check(h, v.normalize().dot(p.getLookAngle()) > 0.9 && Math.abs(v.x) < 0.02, "it should go where they look, and goes " + v);
            hit[0] = head;
        });
        h.succeedWhen(() -> {
            check(h, hit[0] != null && hit[0].fell != null, "it should have been batted and come down");
            check(h, h.relativeVec(hit[0].fell).z < 2.5, "it should have gone through the pig, and fell at " + h.relativeVec(hit[0].fell));
            check(h, pig.getHealth() == pig.getMaxHealth() && p.getHealth() == p.getMaxHealth(), "a head should hurt nobody");
            leave(p);
        });
    }

    private static void points(GameTestHelper h) {
        floor(h);
        ServerPlayer p = player(h, 9.5, 4.5);
        Makeshift m = put(h, 5, 4.5, COPPER, COPPER, Blocks.OAK_PLANKS);
        play(m, p);
        int[] hits = {0};
        h.onEachTick(() -> {
            ThrownHead head = Heads.of(m);
            Vec3 back = m.getEyePosition();
            lookAt(p, back);
            if (head == null || head.last != null || head.doing() != ThrownHead.FLYING || head.position().distanceTo(p.getEyePosition()) > 2) return;
            // First behind themselves, then well over its body.
            lookAt(p, p.getEyePosition().add(hits[0]++ == 0 ? new Vec3(3, 0, 0) : new Vec3(-3, 1.6, 0)));
            head.skipAttackInteraction(p);
        });
        h.succeedWhen(() -> {
            var r = Records.of(m);
            check(h, r.headsLost == 1 || hits[0] > 1, "the first should be its point");
            check(h, r.headsLost >= 1 && r.headsWon >= 1 && r.longestRally >= 1, "each should have a point: " + r.headsWon + " to " + r.headsLost);
            leave(p);
        });
    }

    /** Someone who always gets it, and hits it softly back at the body. */
    private static void rally(GameTestHelper h) {
        floor(h);
        ServerPlayer p = player(h, 9, 4.5);
        Makeshift m = put(h, 5, 4.5, Blocks.WOOL.white(), Blocks.HAY_BLOCK, Blocks.PUMPKIN);
        play(m, p);
        int[] best = {0};
        h.onEachTick(() -> {
            if (m.notes.get("heads.on") instanceof Heads g) best[0] = Math.max(best[0], g.rally);
            ThrownHead head = Heads.of(m);
            if (head == null || head.last != null || head.doing() != ThrownHead.FLYING || head.position().distanceTo(p.getEyePosition()) > 2.2 || head.getDeltaMovement().y > 0) return;
            head.send(ThrownHead.arc(head.position(), m.position().add(0, 0.9, 0), 16, head.falls()), 16, p);
        });
        h.succeedWhen(() -> {
            check(h, best[0] >= 5, "it should keep a rally going when it can reach, and got to " + best[0]);
            leave(p);
        });
    }

    private static void back(GameTestHelper h) {
        floor(h);
        ServerPlayer p = player(h, 10.5, 4.5);
        List<Makeshift> all = List.of(put(h, 5.5, 1, Blocks.WOOL.white(), COPPER, Blocks.STONE), put(h, 5, 2.8, COPPER, COPPER, Blocks.IRON_BLOCK), put(h, 5, 4.5, Blocks.PACKED_ICE, COPPER, Blocks.STONE),
                put(h, 5, 6.2, Blocks.STONE, COPPER, Blocks.WOOL.white()), put(h, 5.5, 8, Blocks.HAY_BLOCK, COPPER, Blocks.STONE), put(h, 6.5, 4.5, Blocks.HAY_BLOCK, COPPER, Blocks.STONE));
        int last = all.size() - 1;
        for (Makeshift m : all) play(m, p);
        int[] since = new int[all.size()], took = new int[all.size()];
        h.onEachTick(() -> {
            for (int i = 0; i <= last; i++) {
                Makeshift m = all.get(i);
                ThrownHead head = Heads.of(m);
                // The last one's head is taken from the world.
                if (i == last && head != null && head.flown > 5) head.discard();
                if (since[i] == 0 && head != null && (head.fell != null || i == last)) since[i] = m.tickCount;
                if (since[i] > 0 && took[i] == 0 && !m.headOut()) took[i] = m.tickCount - since[i];
            }
        });
        h.succeedWhen(() -> {
            for (int i = 0; i <= last; i++) {
                check(h, took[i] > 0, "number " + i + " never got its head back");
                check(h, took[i] <= 104, "number " + i + " took " + took[i] + " ticks to get its head back");
            }
            check(h, h.getEntities(darktorch.garden.makeshift.parts.GameParts.HEAD.get()).isEmpty(), "no head should be left lying about");
            leave(p);
        });
    }

    private static void skids(GameTestHelper h) {
        floor(h);
        for (int x = 0; x < 18; x++) for (int z = 0; z < 9; z++) h.setBlock(new BlockPos(x, 2, z), z < 3 ? Blocks.PACKED_ICE : z < 6 ? Blocks.STONE : Blocks.SAND);
        List<ThrownHead> all = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            Makeshift m = put(h, 1.5, 1.5 + 3 * i, COPPER, COPPER, Blocks.STONE);
            ThrownHead head = new ThrownHead(darktorch.garden.makeshift.parts.GameParts.HEAD.get(), h.getLevel());
            head.of(m);
            head.setPos(m.position().add(1, 1, 0));
            Vec3 to = m.position().add(5, 0, 0);
            head.lob(to, 14);
            h.getLevel().addFreshEntity(head);
            all.add(head);
        }
        h.runAfterDelay(120, () -> {
            double[] on = new double[3];
            for (int i = 0; i < 3; i++) {
                ThrownHead head = all.get(i);
                check(h, head.fell != null, "each head should have come down");
                on[i] = head.position().subtract(head.fell).horizontalDistance();
                head.discard();
            }
            check(h, on[2] < 0.05 && on[1] > 0.1 && on[0] > on[1] * 2, "after it landed a head went " + on[0] + " on ice, " + on[1] + " on stone and " + on[2] + " on sand");
            h.succeed();
        });
    }

    /** A block two high and nothing else about: wool can get up it. */
    private static void alone(GameTestHelper h) {
        floor(h);
        for (int x = 10; x < 13; x++) for (int z = 3; z < 6; z++) for (int y = 3; y < 5; y++) h.setBlock(new BlockPos(x, y, z), Blocks.STONE);
        Makeshift m = put(h, 6.5, 4.5, Blocks.WOOL.white(), Blocks.HAY_BLOCK, Blocks.PUMPKIN);
        m.stays = false;
        m.home = m.position();
        m.mark(Mark.LADDER);
        m.notes.put(Climb.NOW, true);
        h.succeedWhen(() -> check(h, h.relativeVec(m.position()).y > 4.9 && m.act() == GameActs.PERCH, "alone, it should have gone up, and is at " + h.relativeVec(m.position())));
    }

    // ---- The Stack ----

    /** Every clean stack from tonight's families, by the lightest there is of each height. */
    private static void rules(GameTestHelper h) {
        Family[] all = {Family.HAY, Family.WOOL, Family.METAL, Family.STONE, Family.WOOD, Family.ICE, Family.DARK};
        List<StackRules.Built> bodies = new ArrayList<>();
        for (Family f : all) for (Family b : all) for (Family t : all) bodies.add(new StackRules.Built(f, b, t));
        List<StackRules.Built> stack = new ArrayList<>();
        int tallest = 0;
        for (int high = 1; high <= 12; high++) {
            StackRules.Built best = null;
            for (StackRules.Built b : bodies) {
                List<StackRules.Built> with = new ArrayList<>(stack);
                with.addFirst(b);
                if (StackRules.clean(with) && (best == null || b.weight() < best.weight())) best = b;
            }
            if (best == null) break;
            stack.addFirst(best);
            tallest = high;
        }
        check(h, tallest >= 6 && tallest <= 7, "tonight's families should make a clean six and little more, and make " + tallest + ": " + stack);
        check(h, new StackRules.Built(Family.METAL, Family.METAL, Family.WOOL).bears() == 36 && new StackRules.Built(Family.WOOL, Family.WOOL, Family.WOOL).bears() == 6, "bearing should be three times feet and belly");
        for (int i = 1; i <= Crew.CREWS; i++) check(h, StackRules.sway(Crew.built(i)) == 0, "crew " + i + " should stand without a sway, and sways " + StackRules.sway(Crew.built(i)));
        int[] crews = {0, StackRules.weight(Crew.built(1)), StackRules.weight(Crew.built(2)), StackRules.weight(Crew.built(3))};
        // The third can't be shoved over by anything that stands clean itself: bearing 36, with 18 of its own.
        check(h, Crew.shoved(54, crews[3]) <= StackRules.TOPPLES && Crew.shoved(45, crews[1]) > StackRules.TOPPLES, "shoving should beat the first crew and not the third");
        check(h, Crew.built(1).size() == 3 && Crew.built(2).size() == 4 && Crew.built(3).size() == 6, "crews should be three, four and six");
        org.slf4j.LoggerFactory.getLogger("makeshift").info("Lightest clean stack, bottom first: {}. Crews weigh {}, {}, {}", stack, crews[1], crews[2], crews[3]);
        h.succeed();
    }

    /** They're marked one at a time, so that they go up in order. */
    private static void inOrder(GameTestHelper h, List<Makeshift> all) {
        h.onEachTick(() -> {
            Stack s = Stack.of(all.getFirst());
            int on = s == null ? 1 : s.size();
            if (on < all.size() && all.get(on).mark() != Mark.LADDER && (s == null || s.climber == null)) all.get(on).mark(Mark.LADDER);
        });
    }

    private static void six(GameTestHelper h) {
        floor(h);
        Block w = Blocks.WOOL.white();
        List<Makeshift> all = List.of(put(h, 8.5, 4.5, COPPER, COPPER, w), put(h, 7, 4.5, Blocks.STONE, COPPER, w), put(h, 6.5, 6.5, w, COPPER, w),
                put(h, 10.5, 2.5, Blocks.HAY_BLOCK, COPPER, w), put(h, 10.5, 6.5, w, COPPER, w), put(h, 8.5, 1.5, w, w, w));
        inOrder(h, all);
        double from = all.getFirst().getX();
        h.succeedWhen(() -> {
            for (Makeshift m : all) check(h, m.star(), "six should have stood and bowed, and " + (Stack.of(all.getFirst()) == null ? "nobody" : "" + Stack.of(all.getFirst()).size()) + " stand");
            for (Makeshift m : all) check(h, Records.of(m).star && Records.of(m).tallestStack == 6, "each should have it on record");
            check(h, all.getFirst().getX() > from + 1, "they should have taken three steps");
        });
    }

    private static void heavy(GameTestHelper h) {
        floor(h);
        Block w = Blocks.WOOL.white();
        List<Makeshift> all = List.of(put(h, 8.5, 4.5, w, w, w), put(h, 7.5, 4.5, COPPER, COPPER, w), put(h, 9.5, 4.5, COPPER, COPPER, COPPER));
        Stack s = new Stack(all.get(0));
        s.add(all.get(1), 1);
        s.add(all.get(2), 2);
        boolean[] high = {false};
        h.onEachTick(() -> high[0] |= h.relativeVec(all.get(2).position()).y > 5);
        h.succeedWhen(() -> {
            check(h, high[0] && s.over(), "it should have stood, and gone over");
            for (Makeshift m : all) {
                check(h, !Stack.fallen(m) && Stack.of(m) == null && m.onGround() && h.relativeVec(m.position()).y < 3.1 && m.act() < GameActs.TUMBLE, "everyone should be up again");
                check(h, m.isAlive() && m.getHealth() == m.getMaxHealth(), "nobody should be hurt");
            }
        });
    }

    private static void stone(GameTestHelper h) {
        floor(h);
        Block w = Blocks.WOOL.white();
        Makeshift bottom = put(h, 8.5, 4.5, COPPER, Blocks.STONE, COPPER);
        Stack s = new Stack(bottom);
        s.add(put(h, 7.5, 3.5, w, COPPER, w), 1);
        s.add(put(h, 9.5, 3.5, w, COPPER, w), 2);
        Makeshift third = put(h, 6.5, 4.5, w, w, w);
        h.runAfterDelay(60, () -> {
            check(h, !s.over() && s.size() == 3, "stone should hold two");
            third.mark(Mark.LADDER);
            third.notes.put(Climb.NOW, true);
        });
        h.runAfterDelay(70, () -> h.succeedWhen(() -> check(h, s.over() && !Stack.fallen(third) && !Stack.fallen(bottom), "stone should fall apart under three")));
    }

    private static void through(GameTestHelper h) {
        floor(h);
        Block w = Blocks.WOOL.white(), dark = darktorch.ModBlocks.DARK_WOOL.get();
        Makeshift under = put(h, 13.5, 4.5, COPPER, COPPER, w), puff = put(h, 13.5, 3.5, dark, dark, dark), climber = put(h, 11.5, 4.5, w, COPPER, w);
        Stack s = new Stack(under);
        s.add(puff, 1);
        Makeshift ice = put(h, 2.5, 4.5, COPPER, Blocks.PACKED_ICE, w), slips = put(h, 3.5, 2.5, Blocks.OAK_PLANKS, COPPER, w), grips = put(h, 3.5, 6.5, w, COPPER, w);
        Stack cold = new Stack(ice);
        boolean[] slid = {false};
        climber.mark(Mark.LADDER);
        slips.mark(Mark.LADDER);
        // Nobody climbs unless told, where two are within sight of each other.
        climber.notes.put(Climb.NOW, true);
        slips.notes.put(Climb.NOW, true);
        h.onEachTick(() -> {
            if (Stack.fallen(slips) && !slid[0]) {
                slid[0] = true;
                slips.mark(Mark.NONE);
                grips.mark(Mark.LADDER);
                grips.notes.put(Climb.NOW, true);
            }
        });
        h.succeedWhen(() -> {
            check(h, s.size() == 3 && s.members.indexOf(climber) == 1 && s.members.indexOf(puff) == 2, "dark should have let it through to the one below");
            check(h, slid[0] && cold.size() == 2 && cold.members.get(1) == grips, "ice should shed wooden feet and hold wool ones");
        });
    }

    // ---- Crews ----

    /** Four of stone and copper, near them. */
    private static void against(GameTestHelper h, Crew c, Runnable then) {
        List<Makeshift> ours = List.of(put(h, 11, 4.5, COPPER, COPPER, Blocks.STONE), put(h, 10, 7.5, Blocks.STONE, COPPER, Blocks.WOOL.white()), put(h, 11.5, 7.5, Blocks.STONE, COPPER, Blocks.WOOL.white()), put(h, 13, 7.5, Blocks.STONE, COPPER, Blocks.WOOL.white()));
        boolean[] begun = {false};
        h.onEachTick(() -> {
            if (begun[0] || !c.stands()) return;
            begun[0] = true;
            Stack s = new Stack(ours.getFirst());
            for (int i = 1; i < ours.size(); i++) s.add(ours.get(i), i);
        });
        then.run();
    }

    private static void first(GameTestHelper h) {
        floor(h);
        ServerPlayer p = player(h, 9, 1);
        Crew c = Crew.call(h.getLevel(), 1, h.absoluteVec(new Vec3(6, 3, 4.5)), -90);
        against(h, c, () -> h.succeedWhen(() -> {
            check(h, c.beaten, "four good ones should beat the first crew");
            check(h, (Records.finds(h.getLevel(), p.getUUID()).crews & 1) != 0, "whoever was there should have it written down");
            leave(p);
        }));
    }

    private static void third(GameTestHelper h) {
        floor(h);
        Crew c = Crew.call(h.getLevel(), 3, h.absoluteVec(new Vec3(6, 3, 4.5)), -90);
        boolean[] shoved = {false};
        against(h, c, () -> h.onEachTick(() -> {
            if (c.shoving()) shoved[0] = true;
            else if (shoved[0]) {
                check(h, !c.beaten && c.stack != null && !c.stack.over(), "four shouldn't beat the third crew");
                h.succeed();
            }
        }));
    }

    /** As heavy as a clean six can be. */
    private static void goodSix(GameTestHelper h) {
        floor(h);
        Block w = Blocks.WOOL.white();
        Crew c = Crew.call(h.getLevel(), 3, h.absoluteVec(new Vec3(6, 3, 4.5)), -90);
        List<Makeshift> ours = List.of(put(h, 11, 4.5, COPPER, COPPER, COPPER), put(h, 10, 7.5, Blocks.OAK_PLANKS, COPPER, w), put(h, 11, 7.5, w, COPPER, w),
                put(h, 12, 7.5, w, COPPER, w), put(h, 13, 7.5, w, Blocks.STONE, w), put(h, 14, 7.5, w, w, w));
        check(h, StackRules.clean(ours.stream().map(StackRules.Built::of).toList()), "ours should be a clean six");
        boolean[] begun = {false};
        h.onEachTick(() -> {
            if (begun[0] || !c.stands()) return;
            begun[0] = true;
            Stack s = new Stack(ours.getFirst());
            for (int i = 1; i < ours.size(); i++) s.add(ours.get(i), i);
        });
        h.succeedWhen(() -> check(h, c.beaten, "a good six should beat the third crew"));
    }
}
