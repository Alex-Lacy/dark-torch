package darktorch.garden.fledge;

import com.mojang.serialization.JsonOps;
import darktorch.garden.fledge.FledgeTests.Scene;
import java.util.List;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/** What a player has asked for, what they have seen, and the birds overhead. */
final class FledgePageTests {
    private FledgePageTests() {}

    private static final Marks SOOT = new Marks(Down.SOOT, Crown.HALO, Wings.THREE, Tail.BOB, null);

    static void register(RegisterGameTestsEvent event) {
        FledgeTests.add(event, "the_stray_waits_for_the_card_and_the_switches_are_kept", FledgePageTests::card);
        FledgeTests.add(event, "marks_that_were_seen_are_counted_once", FledgePageTests::seen);
        FledgeTests.add(event, "birds_go_up_and_come_down_as_they_were", FledgePageTests::upAndDown);
        FledgeTests.add(event, "a_full_loft_calls_nobody_down", FledgePageTests::full);
        FledgeTests.add(event, "no_more_than_so_many_are_drawn_overhead", FledgePageTests::cap);
    }

    /** As it would be after the world is shut and opened. */
    private static Loft again(Loft loft) {
        var json = Loft.CODEC.encodeStart(JsonOps.INSTANCE, loft).getOrThrow();
        return Loft.CODEC.parse(JsonOps.INSTANCE, json).getOrThrow();
    }

    private static void card(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.box();
        s.loft().strayCalled = false;
        s.loft().answered = false;
        s.check(again(s.loft()).settings.equals(Settings.FIRST), "they are gentle until somebody says otherwise");
        helper.runAfterDelay(Numbers.STRAY_ARRIVES + 40, () -> {
            s.check(s.loft().birds.stream().noneMatch(b -> b.stray), "the stray came before the card was closed");
            Settings asked = new Settings(false, true, false);
            s.lofts().set(s.owner, asked);
            s.check(s.loft().strayCalled, "the stray should come now");
            Loft kept = again(s.loft());
            s.check(kept.answered && kept.settings.equals(asked), "the switches were lost");
            s.check(Lofts.settings(s.owner).equals(asked), "they aren't used");
            s.done();
        });
    }

    private static void seen(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.loft().seen.clear();
        s.loft().saw(SOOT);
        s.loft().saw(SOOT);
        s.loft().saw(new Marks(Down.SOOT, Crown.BARE, Wings.ONE, Tail.BOB, null));
        s.check(again(s.loft()).seen().equals(List.of(1, 1, 2, 1)), "it should be one down, one crown, two kinds of wings and one tail, not " + s.loft().seen());
        s.done();
    }

    private static void upAndDown(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.box();
        Bird b = s.add(Stage.FLIER, SOOT);
        s.lofts().reconcile(s.owner);
        int places = s.loft().places();
        s.check(s.lofts().sendUp(s.owner, b.id), "it should go up");
        s.check(b.where == Where.WHEEL && s.loft().places() == places - 1, "it's overhead and leaves a place");
        s.check(FledgeFlock.looks(s.loft()).equals(List.of(SOOT.packed())), "it should be drawn up there as itself");
        helper.runAfterDelay(20, () -> {
            s.check(Lofts.longestUp(s.loft()) == b, "it's the one that has been up the longest");
            s.check(s.lofts().callDown(s.owner, b.id), "it should come down");
            s.check(b.where == Where.NEST && b.marks.equals(SOOT) && FledgeFlock.looks(s.loft()).isEmpty(), "it should be home with the marks it had");
            s.done();
        });
    }

    private static void full(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.box();
        Bird up = s.loft().add(Stage.FLIER, Where.WHEEL);
        while (s.loft().places() < Numbers.MAX_BODIES) s.loft().add(Stage.FLIER, Where.NEST);
        s.check(!s.lofts().callDown(s.owner, up.id) && up.where == Where.WHEEL, "there is no place for it");
        s.done();
    }

    private static void cap(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.box();
        for (int i = 0; i < Numbers.FLOCK_DRAWN + 20; i++) s.loft().add(Stage.FLIER, Where.WHEEL);
        s.check(FledgeFlock.looks(s.loft()).size() == Numbers.FLOCK_DRAWN, "it draws " + FledgeFlock.looks(s.loft()).size());
        s.check(s.loft().birds.stream().filter(b -> b.where == Where.WHEEL).count() == Numbers.FLOCK_DRAWN + 20, "none is ever lost");
        s.lofts().reconcile(s.owner);
        s.check(s.level.getEntities(Fledge.FLOCK.get(), f -> s.owner.getUUID().equals(f.owner)).size() == 1, "there should be one flock");
        s.lofts().set(s.owner, new Settings(true, true, false));
        s.check(s.level.getEntities(Fledge.FLOCK.get(), f -> s.owner.getUUID().equals(f.owner) && !f.isRemoved()).isEmpty(), "their owner has hidden them");
        s.done();
    }
}
