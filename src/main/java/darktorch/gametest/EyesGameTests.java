package darktorch.gametest;

import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.AbyssEyes;
import darktorch.abyss.AbyssEyes.Eyes;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.AbyssRules;
import darktorch.abyss.Paradise;
import java.util.function.Consumer;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Rotation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/** The eyes affliction (abyss-eyes-spec.md): how they grow, close and wash away, the Sewn Lid, and manna's mercy. */
@EventBusSubscriber(modid = DarkTorchMod.MODID)
final class EyesGameTests {
    private EyesGameTests() {}

    @SubscribeEvent
    static void onRegister(RegisterGameTestsEvent event) {
        if (!DarkTorchGameTests.wanted()) return;
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(DarkTorchMod.id("eyes"));
        add(event, env, "grow_deep_and_close_outside", EyesGameTests::grow);
        add(event, env, "the_spring_washes_them_and_leaves_the_lid", EyesGameTests::spring);
        add(event, env, "manna_eases_a_curse_already_taken", EyesGameTests::manna);
        add(event, env, "placed_by_rule", EyesGameTests::placed);
        add(event, env, "creatures_are_born_with_them_by_floor", EyesGameTests::born);
    }

    private static void add(RegisterGameTestsEvent event, Holder<TestEnvironmentDefinition<?>> env, String name, Consumer<GameTestHelper> body) {
        String id = "eyes_" + name;
        event.registerTest(DarkTorchMod.id(id), new DarkTorchGameTests.Instance(new TestData<>(
                env, Level.OVERWORLD, DarkTorchMod.id("empty3x3x3"), 100, 0, true, Rotation.NONE, false, 1, 1, false, 8), id, body));
    }

    private static void check(GameTestHelper helper, boolean ok, String message) {
        if (!ok) throw helper.assertionException(Component.literal(message));
    }

    /** How many grow in so many minutes on a floor, the same luck every time. */
    private static int grown(int slab, int minutes, boolean lidded) {
        RandomSource r = RandomSource.create(7);
        Eyes e = Eyes.NONE;
        for (int t = 0; t < minutes * 60 * 20 / 100; t++) e = AbyssEyes.step(e, true, slab, lidded, r);
        return e.open();
    }

    private static void grow(GameTestHelper helper) {
        // Twelve hours on each: about one in the high floors, many more below, up to the cap in Malkuth.
        int keter = grown(AbyssMap.KETER, 720, false), chesed = grown(AbyssMap.CHESED, 720, false), malkuth = grown(AbyssMap.MALKUTH, 720, false);
        check(helper, keter <= 4, "Keter should grow hardly any in 12 hours, grew " + keter);
        check(helper, chesed > keter && chesed >= 2 && chesed <= 8, "Chesed should grow about four in 12 hours, grew " + chesed);
        check(helper, malkuth == AbyssEyes.MOST, "Malkuth should reach the cap in 12 hours, grew " + malkuth);
        check(helper, grown(AbyssMap.MALKUTH, 720, true) == 0, "none open while the Lid is carried");
        // A Minecraft day outside closes one, and nothing opens it again, even back in the Abyss.
        Eyes e = Eyes.of(3, 0);
        RandomSource r = RandomSource.create(1);
        for (int t = 0; t < AbyssEyes.CLOSES / 100; t++) e = AbyssEyes.step(e, false, -1, false, r);
        check(helper, e.open() == 2 && e.closed() == 1, "a day outside should close one: " + e);
        Eyes back = Eyes.of(0, 5);
        for (int t = 0; t < 12_000 * 6 / 100; t++) back = AbyssEyes.step(back, true, AbyssMap.KETER, true, r);
        check(helper, back.closed() == 5 && back.open() == 0, "closed eyes stay shut in the Abyss: " + back);
        // A shut eye keeps its own place: growing more leaves the same ones shut.
        Eyes some = Eyes.of(3, 0);
        for (int t = 0; t < AbyssEyes.CLOSES / 100; t++) some = AbyssEyes.step(some, false, -1, false, r);
        long shut = some.shut();
        for (int t = 0; t < 20_000 && some.count() < 10; t++) some = AbyssEyes.step(some, true, AbyssMap.MALKUTH, false, r);
        check(helper, some.shut() == shut && some.count() == 10, "new eyes shouldn't open a shut one: " + Long.toBinaryString(shut) + " -> " + Long.toBinaryString(some.shut()));
        check(helper, grown(AbyssMap.PARADISE, 720, false) == 0, "none open in Pardes");
        Eyes full = Eyes.NONE;
        for (int t = 0; t < 20_000; t++) full = AbyssEyes.step(full, true, AbyssMap.MALKUTH, false, r, 7);
        check(helper, full.count() == 7, "no more grow than the body has room for: " + full.count());
        helper.succeed();
    }

    private static void placed(GameTestHelper helper) {
        var faces = darktorch.abyss.EyePlacer.playerFaces(false);
        for (long seed = 1; seed < 40; seed++) {
            var all = darktorch.abyss.EyePlacer.layout(faces, seed, AbyssEyes.MOST);
            check(helper, all.size() >= 5, "a player should have room for a good few: " + all.size());
            var few = darktorch.abyss.EyePlacer.layout(faces, seed, 4);
            check(helper, all.subList(0, 4).equals(few), "more eyes mustn't move the first ones");
            boolean plain = false, other = false;
            for (var e : all) {
                var f = faces.get(e.face());
                float edge = darktorch.abyss.EyePlacer.EDGE;
                check(helper, e.a() >= edge && e.b() >= edge && e.a() <= f.w() - edge && e.b() <= f.h() - edge, "an eye's middle is off its face: " + e);
                check(helper, e.r() <= 0.75f * Math.min(f.w(), f.h()) + 1.2f + 1e-3, "an eye much wider than its face: " + e);
                check(helper, Math.abs(e.angle()) <= 90 && e.variation() >= 0 && e.variation() < darktorch.abyss.EyePlacer.variations.size(), "bad angle or variation: " + e);
                plain |= e.variation() == 0;
                other |= e.variation() != 0;
            }
            for (int i = 0; i < all.size(); i++) for (int j = 0; j < i; j++) {
                var a = all.get(i);
                var b = all.get(j);
                var fa = faces.get(a.face());
                var fb = faces.get(b.face());
                var pa = new org.joml.Vector3f(fa.ro()).add(new org.joml.Vector3f(fa.ru()).mul(a.a())).add(new org.joml.Vector3f(fa.rv()).mul(a.b()));
                var pb = new org.joml.Vector3f(fb.ro()).add(new org.joml.Vector3f(fb.ru()).mul(b.a())).add(new org.joml.Vector3f(fb.rv()).mul(b.b()));
                check(helper, pa.distance(pb) >= 0.92f * (a.spread() + b.spread()) - 1e-3, "two eyes too close: " + a + " " + b);
            }
            if (all.size() > 10) check(helper, plain && other, "a mix of plain and other variations");
        }
        // A group takes one spot, one angle and one reach as a whole; the sheet has several.
        var kinds = darktorch.abyss.EyePlacer.variations;
        check(helper, kinds.size() >= 8 && kinds.stream().anyMatch(v -> v.rows().length > 1), "the variations should load, groups among them: " + kinds.size());
        boolean grouped = false;
        for (long seed = 1; seed < 40 && !grouped; seed++)
            for (var e : darktorch.abyss.EyePlacer.layout(faces, seed, AbyssEyes.MOST)) grouped |= e.kind().rows().length > 1;
        check(helper, grouped, "some bodies should carry a group");
        // No mouths (AL, 2 January 09:17).
        check(helper, kinds.stream().noneMatch(v -> v.name().toLowerCase(java.util.Locale.ROOT).contains("grin")), "the mouths should be gone");
        helper.succeed();
    }

    private static void born(GameTestHelper helper) {
        check(helper, AbyssEyes.born(AbyssMap.KETER) == 0 && AbyssEyes.born(AbyssMap.CHOKMAH) == 1, "none in Keter, one in Chokmah");
        check(helper, AbyssEyes.born(AbyssMap.MALKUTH) >= 12, "a dozen or more in Malkuth");
        for (int s = AbyssMap.CHOKMAH; s < AbyssMap.YESOD; s++) check(helper, AbyssEyes.born(s + 1) >= AbyssEyes.born(s), "more the deeper, at " + s);
        helper.succeed();
    }

    private static void spring(GameTestHelper helper) {
        ServerPlayer p = helper.makeMockServerPlayerInLevel();
        p.setGameMode(GameType.SURVIVAL);
        AbyssEyes.set(p, Eyes.of(4, 2));
        Paradise.wash(p);
        check(helper, AbyssEyes.of(p).all() == 0, "the spring should wash every eye away: " + AbyssEyes.of(p));
        check(helper, AbyssEyes.lidded(p), "and leave the Sewn Lid");
        AbyssEyes.set(p, Eyes.of(1, 0));
        Paradise.wash(p);
        int lids = 0;
        for (ItemStack s : p.getInventory()) if (s.is(AbyssBlocks.SEWN_LID.get())) lids += s.getCount();
        check(helper, lids == 1, "only one Lid while one is carried, found " + lids);
        // Dropping the last open eye closing is no cure.
        AbyssEyes.set(p, Eyes.of(0, 3));
        check(helper, AbyssEyes.of(p).closed() == 3, "closed eyes stay until washed");
        helper.succeed();
    }

    private static void manna(GameTestHelper helper) {
        ServerPlayer p = helper.makeMockServerPlayerInLevel();
        p.setGameMode(GameType.SURVIVAL);
        AbyssRules.charge(p, AbyssMap.GEVURAH);
        int was = p.getEffect(MobEffects.WEAKNESS).getDuration();
        AbyssEyes.set(p, Eyes.of(20, 0));
        AbyssEyes.ateManna(p);
        int now = p.getEffect(MobEffects.WEAKNESS).getDuration();
        check(helper, Math.abs(now - was / 2) <= 1, "manna should halve what's left: " + was + " -> " + now);
        check(helper, AbyssRules.cursed(p, MobEffects.WEAKNESS), "and the rest is still the curse, which milk won't lift");
        check(helper, AbyssEyes.of(p).calm() >= p.level().getGameTime() + AbyssEyes.CALM - 1, "and keep the glare off for 20 minutes");
        check(helper, AbyssEyes.glare(p) == 0 && AbyssEyes.seen(p) == 1, "no glare while calm");
        var food = new ItemStack(AbyssBlocks.MANNA.get()).get(net.minecraft.core.component.DataComponents.FOOD);
        check(helper, food != null && food.nutrition() == 6 && food.canAlwaysEat(), "manna feeds about a third now: " + food);
        // Eaten before any curse, it does nothing for the next one.
        ServerPlayer q = helper.makeMockServerPlayerInLevel();
        q.setGameMode(GameType.SURVIVAL);
        AbyssEyes.ateManna(q);
        AbyssRules.charge(q, AbyssMap.GEVURAH);
        check(helper, q.getEffect(MobEffects.WEAKNESS).getDuration() == was, "it doesn't pre-empt a curse");
        helper.succeed();
    }
}
