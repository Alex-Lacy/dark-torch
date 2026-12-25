package darktorch.gametest;

import darktorch.DarkTorchMod;
import darktorch.music.HymnBook;
import darktorch.music.MusicDirector;
import darktorch.music.MusicDirector.Scene;
import darktorch.music.MusicDirector.Tuning;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Rotation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/** The Abyss's music rules, run without sound against a pretend music player (sound/music-build-spec.md). */
@EventBusSubscriber(modid = DarkTorchMod.MODID)
final class MusicGameTests {
    private MusicGameTests() {}

    @SubscribeEvent
    static void onRegister(RegisterGameTestsEvent event) {
        if (!DarkTorchGameTests.wanted()) return;
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(DarkTorchMod.id("music"));
        add(event, env, "first_visit", MusicGameTests::firstVisit);
        add(event, env, "floor_change_fades", MusicGameTests::floorChange);
        add(event, env, "boss_fight", MusicGameTests::boss);
        add(event, env, "volume_off_and_no_repeats", MusicGameTests::quietAndVariety);
        add(event, env, "book_has_every_track", MusicGameTests::bookHasEveryTrack);
        add(event, env, "book_pages_fit", MusicGameTests::bookPagesFit);
        add(event, env, "book_recipe", MusicGameTests::bookRecipe);
    }

    private static void add(RegisterGameTestsEvent event, Holder<TestEnvironmentDefinition<?>> env, String name, Consumer<GameTestHelper> body) {
        String id = "music_" + name;
        event.registerTest(DarkTorchMod.id(id), new DarkTorchGameTests.Instance(new TestData<>(
                env, Level.OVERWORLD, DarkTorchMod.id("empty3x3x3"), 40, 0, true, Rotation.NONE, false, 1, 1, false, 8), id, body));
    }

    private static void check(GameTestHelper helper, boolean ok, String message) {
        if (!ok) throw helper.assertionException(Component.literal(message));
    }

    /** A pretend music player: tracks last as long as they're told to. */
    private static final class Player implements MusicDirector.Out {
        final Set<String> exist = new HashSet<>();
        final List<String> played = new ArrayList<>();
        String now;
        int left;
        float gain = 1f;
        int length = 3000;
        boolean foreign;

        Player(String... events) {
            exist.addAll(List.of(events));
        }

        @Override public void play(String event) { now = event; left = length; played.add(event); }
        @Override public void stop() { now = null; foreign = false; }
        @Override public void gain(float g) { gain = g; }
        @Override public boolean has(String event) { return exist.contains(event); }
        @Override public boolean playing() { return now != null && left > 0; }
        @Override public boolean anyPlaying() { return playing() || foreign; }
        @Override public void log(String message) {}

        void tick() {
            if (now != null && --left <= 0) now = null;
        }
    }

    private static final String CHOKMAH = MusicDirector.floorEvent("chokmah"), BINAH = MusicDirector.floorEvent("binah"), WARDEN = MusicDirector.bossEvent("grave_warden", 1);

    private static Scene on(int floor, String name) {
        return new Scene(floor, name, null, false, 0, true, true, 1f);
    }

    private static Scene fight(int floor, String name, boolean underWay, int phase) {
        return new Scene(floor, name, "grave_warden", underWay, phase, true, true, 1f);
    }

    /** Runs ticks, returning the tick (counted from 1) on which something first started, or -1. */
    private static int run(MusicDirector d, Player p, Scene s, int ticks) {
        int before = p.played.size();
        for (int i = 1; i <= ticks; i++) {
            p.tick();
            d.tick(s);
            if (p.played.size() > before) return i;
        }
        return -1;
    }

    private static void firstVisit(GameTestHelper helper) {
        Player p = new Player(CHOKMAH);
        Set<Integer> heard = new HashSet<>();
        MusicDirector d = new MusicDirector(p, new Random(1), heard::add);
        int first = run(d, p, on(1, "chokmah"), Tuning.FIRST_SETTLE + Tuning.FIRST_MAX + 5);
        check(helper, first >= Tuning.FIRST_SETTLE + Tuning.FIRST_MIN && first <= Tuning.FIRST_SETTLE + Tuning.FIRST_MAX + 1,
                "a floor never heard should get its music 1 to 2 minutes after 30 seconds there, got it at tick " + first);
        run(d, p, on(1, "chokmah"), Tuning.HEARD - 2);
        check(helper, heard.isEmpty(), "a first track shouldn't count until 20 seconds of it have played");
        run(d, p, on(1, "chokmah"), 4);
        check(helper, heard.contains(1), "20 seconds in, the floor should count as heard");
        // Once it ends: a long silence, 10 to 20 minutes.
        run(d, p, on(1, "chokmah"), p.left + 2);
        int again = run(d, p, on(1, "chokmah"), Tuning.WAIT_MAX + 5);
        check(helper, again >= Tuning.WAIT_MIN - 2 && again <= Tuning.WAIT_MAX + 2, "after a track, the next should wait 10 to 20 minutes, waited " + again);
        // A floor already heard, entered again: the usual long wait, not the quick first one.
        MusicDirector d2 = new MusicDirector(p, new Random(2), f -> {});
        d2.heard(Set.of(1));
        check(helper, run(d2, p, on(1, "chokmah"), Tuning.FIRST_SETTLE + Tuning.FIRST_MAX + 5) == -1, "a floor already heard shouldn't get the quick first track");
        helper.succeed();
    }

    private static void floorChange(GameTestHelper helper) {
        Player p = new Player(CHOKMAH, BINAH);
        MusicDirector d = new MusicDirector(p, new Random(3), f -> {});
        d.heard(Set.of(1, 2));
        run(d, p, on(1, "chokmah"), 2);
        d.playNow();
        run(d, p, on(1, "chokmah"), 2);
        check(helper, CHOKMAH.equals(p.now), "asked to, Chokmah's music should play, playing " + p.now);
        // Falling into Binah: Chokmah's music is gone within about 4 seconds, and Binah's doesn't start meanwhile.
        for (int i = 0; i < Tuning.FADE + 1; i++) {
            p.tick();
            d.tick(on(2, "binah"));
            check(helper, p.now == null || CHOKMAH.equals(p.now), "nothing else should start while Chokmah's fades, got " + p.now);
        }
        check(helper, p.now == null && p.gain == 1f, "Chokmah's music should be gone 4 seconds after leaving, and the volume back for the next");
        // Keter has no music: silence, however long.
        MusicDirector d2 = new MusicDirector(p, new Random(4), f -> {});
        d2.playNow();
        check(helper, run(d2, p, on(0, "keter"), 4000) == -1, "Keter should have no music");
        // Minecraft's own music, carried in from outside, fades out too.
        Player q = new Player(CHOKMAH);
        q.foreign = true;
        MusicDirector d3 = new MusicDirector(q, new Random(5), f -> {});
        d3.tick(Scene.outside(true));
        for (int i = 0; i < Tuning.FADE + 1; i++) d3.tick(on(1, "chokmah"));
        check(helper, !q.foreign, "Minecraft's music should fade out on entering the Abyss");
        helper.succeed();
    }

    private static void boss(GameTestHelper helper) {
        Player p = new Player(CHOKMAH, WARDEN);
        MusicDirector d = new MusicDirector(p, new Random(6), f -> {});
        d.heard(Set.of(1));
        run(d, p, on(1, "chokmah"), 2);
        d.playNow();
        run(d, p, on(1, "chokmah"), 2);
        // The fight begins: the floor's music fades, then silence until the first attack (at most 8 seconds).
        int started = run(d, p, fight(1, "chokmah", false, 1), Tuning.BOSS_SILENCE + Tuning.FIGHT_FADE + 5);
        check(helper, WARDEN.equals(p.now) && started >= Tuning.BOSS_SILENCE - 1 && started <= Tuning.BOSS_SILENCE + 1,
                "with no attack, the boss's music should start 8 seconds in, started at " + started + " playing " + p.now);
        // It repeats while the fight lasts.
        int repeat = run(d, p, fight(1, "chokmah", true, 1), p.left + 3);
        check(helper, repeat > 0 && WARDEN.equals(p.now), "the boss's music should start again when it ends, mid-fight");
        // The fight ends: the music goes quickly, and three minutes of quiet follow.
        for (int i = 0; i < Tuning.BOSS_END_FADE + 1; i++) { p.tick(); d.tick(on(1, "chokmah")); }
        check(helper, p.now == null, "the boss's music should end quickly with the fight");
        d.heard(Set.of(1));
        check(helper, run(d, p, on(1, "chokmah"), Tuning.BOSS_QUIET - Tuning.BOSS_END_FADE - 5) == -1, "no floor music for three minutes after a fight");
        // A rematch soon after: the music comes sooner, at most 2 seconds in.
        Player q = new Player(CHOKMAH, WARDEN);
        MusicDirector e = new MusicDirector(q, new Random(7), f -> {});
        e.heard(Set.of(1));
        run(e, q, fight(1, "chokmah", false, 1), Tuning.BOSS_SILENCE + 2);
        run(e, q, on(1, "chokmah"), Tuning.BOSS_END_FADE + 2);
        int rematch = run(e, q, fight(1, "chokmah", false, 1), Tuning.BOSS_SILENCE + 5);
        check(helper, rematch > 0 && rematch <= Tuning.REMATCH_SILENCE + 1, "a rematch's music should start within 2 seconds, started at " + rematch);
        // The first attack starts it at once.
        Player r = new Player(WARDEN);
        MusicDirector f = new MusicDirector(r, new Random(8), x -> {});
        run(f, r, fight(1, "chokmah", false, 1), 10);
        int attack = run(f, r, fight(1, "chokmah", true, 1), 5);
        check(helper, attack == 1, "the first attack should start the boss's music, started at " + attack);
        // Dying ends it.
        for (int i = 0; i < Tuning.BOSS_END_FADE + 1; i++) { r.tick(); f.tick(new Scene(1, "chokmah", "grave_warden", true, 1, false, true, 1f)); }
        check(helper, r.now == null && f.fight() == null, "the player dying should end the fight's music");
        helper.succeed();
    }

    private static void quietAndVariety(GameTestHelper helper) {
        // No music at volume zero, and whatever played stops at once.
        Player p = new Player(CHOKMAH);
        MusicDirector d = new MusicDirector(p, new Random(9), f -> {});
        d.heard(Set.of(1));
        run(d, p, on(1, "chokmah"), 2);
        d.playNow();
        run(d, p, on(1, "chokmah"), 2);
        d.tick(new Scene(1, "chokmah", null, false, 0, true, false, 1f));
        check(helper, p.now == null, "turning the music off should stop it at once");
        d.playNow();
        check(helper, run(d, p, new Scene(1, "chokmah", null, false, 0, true, false, 1f), 100) == -1, "nothing should start with the music off");
        // With two tracks, never the same twice running.
        Player q = new Player(CHOKMAH, CHOKMAH + ".2");
        q.length = 5;
        MusicDirector e = new MusicDirector(q, new Random(10), f -> {});
        e.heard(Set.of(1));
        run(e, q, on(1, "chokmah"), 2);
        for (int i = 0; i < 6; i++) {
            e.playNow();
            run(e, q, on(1, "chokmah"), 3);
            run(e, q, on(1, "chokmah"), 8);
        }
        for (int i = 1; i < q.played.size(); i++)
            check(helper, !q.played.get(i).equals(q.played.get(i - 1)), "the same track shouldn't play twice running: " + q.played);
        check(helper, q.played.size() >= 3, "it should have played several tracks: " + q.played);
        helper.succeed();
    }

    // ---- Hymns of the Fall ----

    /** Music events with no note yet, and why. Abaddon's music is the surface's, not a floor's: the sound thread is asked. */
    private static final Set<String> NO_NOTE = Set.of("music.hold", "music.abaddon", "music.boss.abaddon");

    /** Every music event in sounds.json has a note, and every note is a real event. */
    private static void bookHasEveryTrack(GameTestHelper helper) {
        Set<String> events = new java.util.TreeSet<>();
        try (var in = MusicGameTests.class.getResourceAsStream("/assets/darktorch/sounds.json")) {
            check(helper, in != null, "sounds.json should be there");
            for (String key : com.google.gson.JsonParser.parseReader(new java.io.InputStreamReader(in, java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject().keySet())
                if (key.startsWith("music.")) events.add(key);
        } catch (java.io.IOException e) {
            throw new IllegalStateException(e);
        }
        Set<String> noted = new HashSet<>();
        for (var e : HymnBook.entries()) noted.add(e.event());
        Set<String> missing = new java.util.TreeSet<>(events);
        missing.removeAll(noted);
        missing.removeAll(NO_NOTE);
        check(helper, missing.isEmpty(), "every track should have a note in the book; missing " + missing);
        Set<String> extra = new java.util.TreeSet<>(noted);
        extra.removeAll(events);
        check(helper, extra.isEmpty(), "every note should be for a real track; not in sounds.json " + extra);
        check(helper, noted.size() == HymnBook.entries().size(), "no track should have two notes");
        helper.succeed();
    }

    /** Each note fits on its page (the GUI scale enlarges page and text alike, so this holds at every scale), and so does the list of floors. */
    private static void bookPagesFit(GameTestHelper helper) {
        List<String> over = new ArrayList<>();
        for (var e : HymnBook.entries()) if (HymnBook.lines(e) > HymnBook.LINES) over.add(e.event() + " (" + HymnBook.lines(e) + " lines)");
        check(helper, over.isEmpty(), "these notes run off their page: " + over);
        var pages = HymnBook.pages();
        check(helper, pages.size() == HymnBook.entries().size() + 1, "a contents page, then a page for each note");
        int floors = pages.get(0).getString().split("\n").length;
        check(helper, floors <= HymnBook.LINES, "the floors should fit on the first page: " + floors + " lines");
        check(helper, pages.get(0).getString().contains("Gevurah, page"), "the first page should list the floors: " + pages.get(0).getString());
        helper.succeed();
    }

    /** A book and a note block make it; using it fills it with the notes. */
    private static void bookRecipe(GameTestHelper helper) {
        var level = helper.getLevel();
        var input = net.minecraft.world.item.crafting.CraftingInput.of(2, 1, List.of(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.BOOK),
                new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.NOTE_BLOCK)));
        var found = level.getServer().getRecipeManager().recipeMap().byType(net.minecraft.world.item.crafting.RecipeType.CRAFTING).stream()
                .filter(h -> h.value().matches(input, level)).findFirst();
        check(helper, found.isPresent() && found.get().value().assemble(input).is(HymnBook.HYMNS_OF_THE_FALL.get()), "a book and a note block should make Hymns of the Fall");
        var book = HymnBook.book(new net.minecraft.world.item.ItemStack(HymnBook.HYMNS_OF_THE_FALL.get()));
        var content = book.get(net.minecraft.core.component.DataComponents.WRITTEN_BOOK_CONTENT);
        check(helper, content != null && content.pages().size() == HymnBook.entries().size() + 1, "the book should open on every note");
        helper.succeed();
    }
}
