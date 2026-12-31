package darktorch.garden.fledge;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import darktorch.garden.fledge.FledgeTests.Scene;
import io.netty.channel.embedded.EmbeddedChannel;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/** A loft with several birds in it: that they keep off one another and chicks keep to the ground, what an empty or a full hand does, and what the page and the sounds are made of. */
final class FledgeHomeTests {
    private FledgeHomeTests() {}

    private static final Marks SLATE = new Marks(Down.SLATE, Crown.CAP, Wings.TWO, Tail.WHEAT, null);
    /** Higher off the ground than this, a chick isn't hopping (blocks). */
    private static final double HOP = 1.6;

    static void register(RegisterGameTestsEvent event) {
        FledgeTests.add(event, "no_two_birds_have_one_seat", FledgeHomeTests::seats);
        FledgeTests.add(event, "chicks_left_alone_keep_to_the_ground_and_apart", FledgeHomeTests::ground);
        FledgeTests.add(event, "a_full_hand_gets_a_shake_of_the_head", FledgeHomeTests::shakes);
        FledgeTests.add(event, "a_rider_ducks_at_an_arrow", FledgeHomeTests::ducks);
        FledgeTests.add(event, "crouching_at_a_taken_perch_calls_nobody", FledgeHomeTests::taken);
        FledgeTests.add(event, "with_no_room_one_called_down_goes_up_again", FledgeHomeTests::looksIn);
        FledgeTests.add(event, "an_egg_that_waits_has_a_bird_looking_at_the_sky", FledgeHomeTests::looksOut);
        FledgeTests.add(event, "an_empty_hand_on_the_nest_box_does_nothing", FledgeHomeTests::wood);
        FledgeTests.add(event, "the_newest_way_down_comes_first_and_then_each_other", FledgeHomeTests::newest);
        FledgeTests.add(event, "quiet_sounds_are_softer_and_fewer", FledgeHomeTests::quiet);
        FledgeTests.add(event, "every_sound_and_every_line_has_its_words", FledgeHomeTests::words);
    }

    private static FledgeBird body(Scene s, Bird b) {
        return Lofts.body(s.owner.getUUID(), b);
    }

    private static void seats(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.box();
        s.place(Fledge.PERCH.get(), s.home.offset(4, 0, 0));
        s.place(Fledge.PERCH.get(), s.home.offset(4, 0, 1));
        for (int i = 0; i < Numbers.MAX_BODIES; i++) s.add(i % 3 == 0 ? Stage.CHICK : Stage.FLIER, SLATE);
        Map<UUID, Loft.Seat> seats = s.loft().seats(s.level);
        s.check(seats.size() == Numbers.MAX_BODIES, "there are " + seats.size() + " seats");
        List<Vec3> at = seats.values().stream().map(Loft.Seat::at).toList();
        for (int i = 0; i < at.size(); i++) for (int j = 0; j < i; j++) s.check(at.get(i).distanceTo(at.get(j)) > 0.5, "two sit " + at.get(i).distanceTo(at.get(j)) + " apart, at " + at.get(i) + " and " + at.get(j));
        for (Bird b : s.loft().birds) if (b.stage == Stage.CHICK) s.check(seats.get(b.id).at().y - s.home.getY() < 1.1, "a chick can't get up to " + seats.get(b.id));
        s.done();
    }

    private static void ground(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.box();
        Bird[] chicks = new Bird[4];
        for (int i = 0; i < chicks.length; i++) {
            chicks[i] = s.add(Stage.CHICK, SLATE);
            chicks[i].learn(Manoeuvre.DROP);
        }
        s.lofts().reconcile(s.owner);
        Life.on = true;
        double[] far = new double[1];
        Vec3[] first = new Vec3[chicks.length];
        helper.onEachTick(() -> {
            if (!Life.on) return;
            for (int i = 0; i < chicks.length; i++) {
                FledgeBird b = body(s, chicks[i]);
                if (b == null) continue;
                if (first[i] == null) first[i] = b.position();
                far[0] = Math.max(far[0], b.position().distanceTo(first[i]));
                s.check(!b.act().flies() && b.getY() >= s.home.getY() - 0.05 && b.getY() < s.home.getY() + HOP, "a chick is at " + b.position() + " in " + b.act());
                for (int j = 0; j < i; j++) s.check(body(s, chicks[j]).position().distanceTo(b.position()) > 0.45, "two are " + body(s, chicks[j]).position().distanceTo(b.position()) + " apart in " + b.act() + " and " + body(s, chicks[j]).act());
            }
        });
        helper.runAfterDelay(1000, () -> {
            Life.on = false;
            s.check(far[0] > 1, "one of them should have gone somewhere, and none went further than " + far[0]);
            s.done();
        });
    }

    private static void shakes(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.box();
        Bird rider = s.loft().add(Stage.FLIER, Where.CARRIED);
        s.lofts().sling(s.owner);
        s.owner.setShiftKeyDown(true);
        s.owner.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.STICK));
        s.goAway();
        s.check(!s.lofts().letGo(s.owner) && rider.where == Where.CARRIED, "it needs an empty hand");
        s.lofts().sling(s.owner);
        long shook = s.owner.getData(Fledge.SLING).flierShrug();
        s.check(shook == s.level.getGameTime(), "it should shake its head now, not at " + shook);
        s.owner.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        s.check(s.lofts().letGo(s.owner) && rider.where == Where.FLYING, "and nothing keeps them from letting it go straight after");
        s.goHome();
        s.done();
    }

    private static void ducks(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.goAway();
        s.lofts().sling(s.owner);
        s.check(!s.owner.getData(Fledge.SLING).flierDuck(), "nothing is after them yet");
        Arrow arrow = new Arrow(EntityTypes.ARROW, s.level);
        arrow.setNoGravity(true);
        arrow.setPos(s.owner.getEyePosition().add(6, 0, 0));
        arrow.setDeltaMovement(-0.25, 0, 0);
        s.level.addFreshEntity(arrow);
        boolean[] ducked = new boolean[1];
        helper.onEachTick(() -> ducked[0] |= s.owner.getData(Fledge.SLING).flierDuck());
        helper.runAfterDelay(25, () -> {
            arrow.discard();
            s.check(ducked[0], "it should have put its head down");
            s.goHome();
            s.done();
        });
    }

    private static void taken(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.box();
        BlockPos perch = s.place(Fledge.PERCH.get(), s.home.offset(4, 0, 0)), other = s.place(Fledge.PERCH.get(), s.home.offset(4, 0, 4));
        s.add(Stage.FLIER, SLATE);
        Bird up = s.loft().add(Stage.FLIER, Where.WHEEL);
        s.lofts().reconcile(s.owner);
        s.owner.setShiftKeyDown(true);
        s.use(perch);
        s.check(up.where == Where.WHEEL, "there's a bird on that one");
        s.use(other);
        s.check(up.where == Where.NEST, "that one is empty, so it comes");
        s.done();
    }

    private static void looksIn(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.box();
        Bird up = s.loft().add(Stage.FLIER, Where.WHEEL);
        while (s.loft().places() < Numbers.MAX_BODIES) s.add(Stage.FLIER, SLATE);
        s.lofts().reconcile(s.owner);
        s.check(!s.lofts().callDown(s.owner, up.id), "there is no place for it");
        double[] low = {Double.MAX_VALUE};
        boolean[] came = new boolean[1];
        helper.onEachTick(() -> {
            FledgeBird b = body(s, up);
            if (b == null || b.isRemoved()) return;
            came[0] = true;
            low[0] = Math.min(low[0], b.getY() - s.home.getY());
        });
        helper.runAfterDelay(300, () -> {
            s.check(came[0] && low[0] > 1 && low[0] < 4, "it should have come down for a look, and came down to " + low[0]);
            s.check(up.where == Where.WHEEL && s.all().stream().noneMatch(b -> up.id.equals(b.bird)), "and gone up again");
            s.done();
        });
    }

    private static void looksOut(GameTestHelper helper) {
        Scene s = new Scene(helper);
        BlockPos box = s.box();
        for (int i = 0; i < Numbers.MAX_BODIES; i++) s.add(Stage.FLIER, SLATE);
        s.egg(Marks.PLAIN);
        s.use(box);
        s.second();
        Bird oldest = s.loft().birds.getFirst();
        s.check(body(s, oldest).act() == Act.LOOK_OUT && s.all().stream().filter(b -> b.act() == Act.LOOK_OUT).count() == 1, "the one that has been here longest should look at the sky, and only that one");
        s.check(s.lofts().sendUp(s.owner, oldest.id), "it's ready to go");
        s.second();
        s.check(s.all().stream().noneMatch(b -> b.act() == Act.LOOK_OUT), "with room made, nobody waits");
        s.done();
    }

    private static void wood(GameTestHelper helper) {
        Scene s = new Scene(helper);
        BlockPos box = s.box();
        var before = s.level.getBlockState(box);
        s.use(box);
        s.check(s.level.getBlockState(box) == before && s.loft().birds.isEmpty() && s.owner.getData(Fledge.SLING).egg() == null, "nothing should have come of it");
        s.done();
    }

    /** Caught each time, it goes through all it knows, the last thing it learned first. */
    private static void newest(GameTestHelper helper) {
        Scene s = new Scene(helper);
        s.box();
        // Clear of the test's own walls, where there's room for any of them.
        s.level.removeBlock(s.home, false);
        BlockPos out = s.home.offset(14, 2, 0);
        s.level.setBlock(out.below(), Blocks.STONE.defaultBlockState(), Block.UPDATE_ALL);
        s.placed.add(out.below());
        s.place(Fledge.NEST_BOX.get(), out);
        s.loft().strayIn = -1;
        s.place(Fledge.PERCH.get(), out.offset(4, 0, 0));
        s.owner.snapTo(Vec3.atBottomCenterOf(out.above(2)), -90, 0);
        s.owner.setNoGravity(true);
        Bird bird = s.add(Stage.FLIER, SLATE);
        bird.learn(Manoeuvre.SKIM);
        bird.learn(Manoeuvre.HANG);
        s.lofts().reconcile(s.owner);
        List<Manoeuvre> came = new ArrayList<>();
        long[] pressed = new long[1];
        helper.onEachTick(() -> {
            FledgeBird b = body(s, bird);
            if (b == null || came.size() == 4) return;
            if (Play.of(s.owner.getUUID()) == null && b.free()) Play.start(s.owner, b, 0);
            Course.Aim aim = b.aim();
            if (aim == null || !aim.catchable() || aim.opens() <= 0 || b.approach() == pressed[0] || b.into() != aim.opens() + 1) return;
            pressed[0] = b.approach();
            came.add(aim.how());
            Play.Pressed got = Play.lift(s.owner, b.approach(), b.into());
            s.check(got == Play.Pressed.CAUGHT, "coming by " + came + " it should have been caught, not " + got + ", " + b.into() + " into " + aim + " and " + b.distanceTo(s.owner) + " off");
            if (came.size() < 4) return;
            s.check(came.equals(List.of(Manoeuvre.HANG, Manoeuvre.SKIM, Manoeuvre.STOOP, Manoeuvre.HANG)), "it came by " + came);
            helper.runAfterDelay(1, s::done);
        });
    }

    private static JsonObject read(String file) {
        try (InputStream in = FledgeHomeTests.class.getResourceAsStream("/assets/" + Sounds.NAMESPACE + "/" + file)) {
            return JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    /** The sounds that something makes for the owner, by name, and how loud each is. */
    private static Map<String, Float> heard(Scene s, Runnable what) {
        EmbeddedChannel to = (EmbeddedChannel) s.owner.connection.getConnection().channel();
        to.runPendingTasks();
        to.outboundMessages().clear();
        what.run();
        to.runPendingTasks();
        Map<String, Float> out = new java.util.TreeMap<>();
        for (Object o : to.outboundMessages()) if (o instanceof ClientboundSoundPacket p && p.getSound().value().location().getNamespace().equals(Sounds.NAMESPACE)) out.put(p.getSound().value().location().getPath(), p.getVolume());
        return out;
    }

    /** What the switch does to each thing that's heard (spec 14). */
    private static void quiet(GameTestHelper helper) {
        Scene s = new Scene(helper);
        record Heard(Runnable what, Set<String> quiet, Set<String> full) {}
        ServerPlayer p = s.owner;
        for (Heard h : List.of(new Heard(() -> Sounds.begun(p), Set.of(), Set.of("hum")), new Heard(() -> Sounds.peep(p), Set.of("peep"), Set.of("peep")), new Heard(() -> Sounds.tap(p), Set.of("tap"), Set.of("tap")),
                new Heard(() -> Sounds.hatched(p, 0), Set.of("chirp"), Set.of("note")), new Heard(() -> Sounds.hatched(p, 1), Set.of(), Set.of("note")), new Heard(() -> Sounds.hatched(p, 2), Set.of(), Set.of("note")),
                new Heard(() -> Sounds.coo(p), Set.of("coo"), Set.of("coo")), new Heard(() -> Sounds.flare(p), Set.of("rustle"), Set.of("snap")), new Heard(() -> Sounds.caught(p), Set.of("thump"), Set.of("thump", "chirp")),
                new Heard(() -> Sounds.wings(p), Set.of("wings_soft"), Set.of("wings")), new Heard(() -> Sounds.laid(p), Set.of("lay"), Set.of("lay")), new Heard(() -> Sounds.creak(s.level, p.position()), Set.of("creak"), Set.of("creak")))) {
            s.loft().settings = new Settings(true, true, true);
            Map<String, Float> quiet = heard(s, h.what);
            s.loft().settings = new Settings(false, true, true);
            Map<String, Float> full = heard(s, h.what);
            s.check(quiet.keySet().equals(h.quiet) && full.keySet().equals(h.full), "quiet it should be " + h.quiet + " and otherwise " + h.full + ", not " + quiet + " and " + full);
            for (float loud : quiet.values()) for (float louder : full.values()) s.check(loud < louder || !h.quiet.equals(h.full), "quiet should be softer: " + quiet + ", " + full);
        }
        s.done();
    }

    private static void words(GameTestHelper helper) {
        Scene s = new Scene(helper);
        JsonObject sounds = read("sounds.json"), words = read("lang/en_us.json");
        s.check(sounds.keySet().equals(Set.copyOf(Sounds.NAMES)), "the sounds are " + Sounds.NAMES + " and the file has " + sounds.keySet());
        // Each is one of the game's own sounds, under a name of ours.
        for (String name : Sounds.NAMES) for (var one : sounds.getAsJsonObject(name).getAsJsonArray("sounds")) {
            JsonObject is = one.getAsJsonObject();
            s.check(is.get("type").getAsString().equals("event") && BuiltInRegistries.SOUND_EVENT.containsKey(Identifier.parse(is.get("name").getAsString())), name + " would be silent: there's no " + is);
        }
        for (String name : Sounds.NAMES) s.check(words.has("subtitles.darktorch_garden_fledge." + name), name + " has no subtitle");
        for (Manoeuvre m : Manoeuvre.values()) s.check(words.has("garden_fledge.darktorch.manoeuvre." + m.name().toLowerCase(java.util.Locale.ROOT)), m + " has no name");
        Object[] with = FledgePage.numbers();
        s.check(with.length == 4 && with[0].equals(Numbers.COMMIT_BLOCKS), "the page should speak the rules' own numbers");
        s.check(words.get("garden_fledge.darktorch.page.trip").getAsString().contains("%1$s"), "and not one of its own");
        s.done();
    }
}
