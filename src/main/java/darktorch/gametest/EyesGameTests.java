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
        Eyes e = new Eyes(3, 0, 0, 0);
        RandomSource r = RandomSource.create(1);
        for (int t = 0; t < AbyssEyes.CLOSES / 100; t++) e = AbyssEyes.step(e, false, -1, false, r);
        check(helper, e.open() == 2 && e.closed() == 1, "a day outside should close one: " + e);
        Eyes back = new Eyes(0, 5, 0, 0);
        for (int t = 0; t < 12_000 * 6 / 100; t++) back = AbyssEyes.step(back, true, AbyssMap.KETER, true, r);
        check(helper, back.closed() == 5 && back.open() == 0, "closed eyes stay shut in the Abyss: " + back);
        helper.succeed();
    }

    private static void spring(GameTestHelper helper) {
        ServerPlayer p = helper.makeMockServerPlayerInLevel();
        p.setGameMode(GameType.SURVIVAL);
        AbyssEyes.set(p, new Eyes(4, 2, 0, 0));
        Paradise.wash(p);
        check(helper, AbyssEyes.of(p).all() == 0, "the spring should wash every eye away: " + AbyssEyes.of(p));
        check(helper, AbyssEyes.lidded(p), "and leave the Sewn Lid");
        AbyssEyes.set(p, new Eyes(1, 0, 0, 0));
        Paradise.wash(p);
        int lids = 0;
        for (ItemStack s : p.getInventory()) if (s.is(AbyssBlocks.SEWN_LID.get())) lids += s.getCount();
        check(helper, lids == 1, "only one Lid while one is carried, found " + lids);
        // Dropping the last open eye closing is no cure.
        AbyssEyes.set(p, new Eyes(0, 3, 0, 0));
        check(helper, AbyssEyes.of(p).closed() == 3, "closed eyes stay until washed");
        helper.succeed();
    }

    private static void manna(GameTestHelper helper) {
        ServerPlayer p = helper.makeMockServerPlayerInLevel();
        p.setGameMode(GameType.SURVIVAL);
        AbyssRules.charge(p, AbyssMap.GEVURAH);
        int was = p.getEffect(MobEffects.WEAKNESS).getDuration();
        AbyssEyes.set(p, new Eyes(20, 0, 0, 0));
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
