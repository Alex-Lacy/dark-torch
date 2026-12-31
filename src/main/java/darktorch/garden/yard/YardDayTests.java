package darktorch.garden.yard;

import static darktorch.garden.yard.YardToysTests.add;
import static darktorch.garden.yard.YardToysTests.after;
import static darktorch.garden.yard.YardToysTests.check;
import static darktorch.garden.yard.YardToysTests.each;
import static darktorch.garden.yard.YardToysTests.gate;
import static darktorch.garden.yard.YardToysTests.gone;
import static darktorch.garden.yard.YardToysTests.on;
import static darktorch.garden.yard.YardToysTests.player;
import static darktorch.garden.yard.YardToysTests.set;
import static darktorch.garden.yard.YardToysTests.then;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/** What went wrong the first time anybody played through a Field Day. Registered with {@link YardToysTests}. */
final class YardDayTests {
    private YardDayTests() {}

    static void register(RegisterGameTestsEvent event) {
        add(event, "in_her_block_only_a_slide_will_do", 60, YardDayTests::wants);
        add(event, "a_hoop_gets_to_you_behind_the_slide", 1600, (h, at) -> hoop(h, at, false));
        add(event, "a_hoop_gets_to_you_where_she_cant", 1600, (h, at) -> hoop(h, at, true));
        add(event, "day_waits_for_you_at_the_hoop", 6000, YardDayTests::waits);
        add(event, "day_lesson_ends_when_its_over", 6000, YardDayTests::lesson);
        add(event, "day_others_stand_by_and_out_of_the_way", 3000, YardDayTests::stands);
        add(event, "yard_messages_fit_on_a_screen", 40, YardDayTests::fits);
    }

    private static void wants(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        set(level, at, 3, 1, 0, Blocks.STONE_BRICKS);
        YardChild in = Yard.child(level, on(at, 0, 0, 0), 0, false, null), out = Yard.child(level, on(at, 0, 0, 3), 0, true, null);
        after(helper, 3, () -> {
            check(helper, Plays.wants(in, level, null) == Scratch.Of.STEPS, "in her block she wants a slide, whatever else there is");
            check(helper, Plays.wants(out, level, null) == null, "out of it a perch will do");
            YardPlaysTests.stairs(level, at.offset(-8, 0, 0));
            Things.clear();
            check(helper, Plays.wants(in, level, null) == null, "and with one there she has nothing to ask for");
            in.discard();
            out.discard();
            helper.succeed();
        });
    }

    /** Thirteen from the gate, with the steps in between, and either ground she can't cross or all of it open. */
    private static void hoop(GameTestHelper helper, BlockPos at, boolean cut) {
        ServerLevel level = helper.getLevel();
        Gate gate = gate(level, at.offset(4, 0, 0));
        for (int x = 0; x < 3; x++) for (int z = -1; z <= 1; z++) for (int y = 1; y <= x + 1; y++) set(level, at, x - 7, y, z, Blocks.STONE_BRICKS);
        if (cut) for (int z = -20; z <= 20; z++) for (int y = 1; y <= 4; y++) set(level, at, -4, y, z, Blocks.STONE_BRICKS);
        YardChild c = YardToysTests.child(level, on(at, 6, 0, 3), Temperament.KIND);
        c.wear(Part.Place.HANDS, Part.HOOP, 1);
        ServerPlayer p = player(helper, on(at, -8.5, 0, 0));
        after(helper, 5, () -> {
            HoopGame g = HoopGame.start(level, c, gate, p);
            check(helper, g != null, "it should start");
            g.sure = true;
            then(helper, () -> g.phase() == HoopGame.Phase.YOURS || g.phase() == HoopGame.Phase.ENDS, () -> {
                check(helper, g.phase() == HoopGame.Phase.YOURS && g.hoop() != null, "it should be your go, not " + g.phase());
                double far = g.hoop().position().distanceTo(p.position());
                if (!cut) check(helper, far < 3, "and at your feet, not " + far);
                else check(helper, gate.side(g.hoop().position()) == gate.side(p.position()), "and on your side of the gate");
                g.finish();
                c.discard();
                gone(p);
                helper.succeed();
            });
        });
    }

    private static FieldDay begins(GameTestHelper helper, YardFieldTests.Yards y, School school) {
        FieldDay d = FieldDay.begins(y.p(), y.pennant(), school, false);
        check(helper, d != null, "they should come");
        return d;
    }

    private static void waits(GameTestHelper helper, BlockPos at) {
        YardFieldTests.Yards y = YardFieldTests.yard(helper, at, 0);
        after(helper, 5, () -> {
            FieldDay d = begins(helper, y, School.HILL);
            then(helper, () -> d.phase() == FieldDay.Phase.CHOOSES, d::picks);
            then(helper, () -> d.atTheHoop(), () -> {
                Vec3 m = d.gate().middle();
                y.p().snapTo(m.x, m.y, m.z - 16, 0, 0);
                after(helper, 1000, () -> {
                    check(helper, d.phase() == FieldDay.Phase.PLAYS && d.results.size() == 3, "it isn't lost for being a long way off");
                    y.p().snapTo(m.x, m.y, m.z - 4, 0, 0);
                    then(helper, () -> HoopGame.of(d.visitors.getFirst()) != null && HoopGame.of(d.visitors.getFirst()).phase() == HoopGame.Phase.YOURS, () -> y.ends(helper));
                });
            });
        });
    }

    private static void lesson(GameTestHelper helper, BlockPos at) {
        YardFieldTests.Yards y = YardFieldTests.yard(helper, at, 0);
        after(helper, 5, () -> {
            FieldDay d = begins(helper, y, School.OLD);
            then(helper, () -> d.phase() == FieldDay.Phase.CHOOSES, d::picks);
            int[] t = {0};
            List<Integer> took = new ArrayList<>();
            each(helper, () -> {
                if (d.shows()) t[0]++;
                else if (t[0] > 0) {
                    took.add(t[0]);
                    t[0] = 0;
                }
            });
            then(helper, () -> took.size() == 3, () -> {
                check(helper, took.stream().allMatch(n -> n > 60 && n < 260), "each lesson is over when she knows it: " + took);
                y.ends(helper);
            });
        });
    }

    private static void stands(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        YardFieldTests.Yards y = YardFieldTests.yard(helper, at, 0);
        after(helper, 5, () -> {
            FieldDay d = begins(helper, y, School.HILL);
            then(helper, () -> d.phase() == FieldDay.Phase.CHOOSES, () -> after(helper, 500, () -> {
                check(helper, d.phase() == FieldDay.Phase.CHOOSES, "they should be waiting");
                Vec3 drawing = d.events.getFirst().by().getFirst();
                for (Life l : y.all()) check(helper, Lives.of(level.getServer()).body(l).distanceTo(y.pennant()) < 6.5, "yours stand by the pennant, not " + Lives.of(level.getServer()).body(l).distanceTo(y.pennant()) + " off");
                for (YardChild c : d.visitors) check(helper, c.position().distanceTo(drawing) > 1.5, "nobody stands where she's to be set down");
                // A visitor's clicked by mistake: she gets down beside her all the same.
                Life l = y.all().getFirst();
                YardChild by = d.visitors.getFirst();
                by.stops();
                by.placeHome(level);
                by.put(drawing.add(1.2, 0, 0));
                check(helper, Carry.lift(Lives.of(level.getServer()), y.p(), l, false), "she should come up");
                after(helper, 3, () -> {
                    y.p().setShiftKeyDown(true);
                    PlayerInteractEvent.EntityInteract e = new PlayerInteractEvent.EntityInteract(y.p(), InteractionHand.MAIN_HAND, by, by.position());
                    FieldDay.setsDown(e);
                    check(helper, e.isCanceled() && l.where() == Life.Where.HOME, "she should be down");
                    then(helper, () -> l.id.equals(d.team.get(d.events.getFirst())), () -> y.ends(helper));
                });
            }));
        });
    }

    /** Seventy letters, with the longest thing that could be in each. */
    private static void fits(GameTestHelper helper, BlockPos at) {
        JsonObject all = JsonParser.parseReader(new InputStreamReader(YardDayTests.class.getResourceAsStream("/assets/darktorch_garden_yard_toys/lang/en_us.json"), StandardCharsets.UTF_8)).getAsJsonObject();
        int event = 0;
        for (String k : all.keySet()) if (k.startsWith("garden_yard.darktorch.event.")) event = Math.max(event, all.get(k).getAsString().length());
        for (String k : all.keySet()) if (k.startsWith("message.")) {
            // How many rings is only a number.
            String s = all.get(k).getAsString().replace("%s", "x".repeat(k.endsWith("day_hoop") ? 2 : event));
            check(helper, s.length() <= 70, k + " is " + s.length() + " letters");
        }
        helper.succeed();
    }
}
