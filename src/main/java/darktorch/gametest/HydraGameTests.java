package darktorch.gametest;

import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.mob.Hydra;
import darktorch.abyss.mob.HydraHead;
import darktorch.abyss.mob.HydraHead.Act;
import darktorch.abyss.mob.NetzachMobs;
import darktorch.abyss.mob.SeveredHead;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/** The Hydra's three jobs: cutting, burning and burying. Each has thirty blocks of mud to itself, so one at a time. */
@EventBusSubscriber(modid = DarkTorchMod.MODID)
final class HydraGameTests {
    private HydraGameTests() {}

    @SubscribeEvent
    static void onRegister(RegisterGameTestsEvent event) {
        if (!DarkTorchGameTests.wanted()) return;
        add(event, "burned_stump_is_dead", HydraGameTests::burns);
        add(event, "bite_spoils_a_burn", HydraGameTests::spoils);
        add(event, "cut_head_plants_itself", HydraGameTests::plants);
        add(event, "copper_head_will_not_burn", HydraGameTests::copper);
        add(event, "buried_head_is_gnawed_free", HydraGameTests::gnawed);
        add(event, "ends_with_a_burial", HydraGameTests::ends);
        add(event, "blows_are_fair", HydraGameTests::fair);
        add(event, "sweep_goes_under_a_jump", HydraGameTests::sweeps);
        add(event, "draws_back_when_cut", HydraGameTests::recoils);
    }

    private static void add(RegisterGameTestsEvent event, String name, Consumer<GameTestHelper> body) {
        String id = "netzach_hydra_" + name;
        event.registerTest(DarkTorchMod.id(id), new DarkTorchGameTests.Instance(new TestData<>(
                event.registerEnvironment(DarkTorchMod.id(id)), Level.OVERWORLD, DarkTorchMod.id("empty3x3x3"), 700, 0, true, Rotation.NONE, false, 1, 1, false, 8), id, body));
    }

    private static void check(GameTestHelper helper, boolean ok, String message) {
        if (!ok) throw helper.assertionException(Component.literal(message));
    }

    /** What to do each tick, counted from when it wakes. */
    private interface Each {
        void tick(int since);
    }

    private interface Begun {
        Each begin(Hydra h, ServerPlayer p);
    }

    private static void mire(GameTestHelper helper, Begun then) {
        ServerPlayer p = TiferetGameTests.hall(helper);
        ServerLevel level = helper.getLevel();
        Vec3 middle = helper.absoluteVec(new Vec3(1.5, 1, 1.5));
        TiferetGameTests.hold(helper, 2);
        Hydra h = new Hydra(NetzachMobs.HYDRA.get(), level);
        h.setPos(middle);
        level.addFreshEntity(h);
        int[] since = {-1};
        Each[] each = new Each[1];
        helper.onEachTick(() -> {
            p.setHealth(p.getMaxHealth());
            if (since[0] < 0) stand(p, middle.add(10, 0, 0));
            if (since[0] < 0 && (!h.awake() || h.heads().size() < 4 || h.heads().stream().anyMatch(x -> x.tickCount < 3))) return;
            if (++since[0] == 0) each[0] = then.begin(h, p);
            each[0].tick(since[0]);
        });
    }

    private static void stand(ServerPlayer p, Vec3 at) {
        p.snapTo(at.x, at.y, at.z);
        p.setDeltaMovement(Vec3.ZERO);
    }

    private static HydraHead one(Hydra h, boolean green) {
        return h.heads().stream().filter(x -> x.green() == green).findFirst().orElseThrow();
    }

    private static void cut(GameTestHelper helper, HydraHead h, ServerPlayer p) {
        h.act(Act.IDLE);
        h.setHealth(1);
        h.hurtServer(helper.getLevel(), helper.getLevel().damageSources().playerAttack(p), 20);
        check(helper, h.act() == Act.STUMP && !h.isRemoved(), "it should be a stump: " + h.act());
    }

    private static void use(ServerPlayer p, Entity e, ItemStack with) {
        p.setItemInHand(InteractionHand.MAIN_HAND, with);
        p.interactOn(e, InteractionHand.MAIN_HAND, Vec3.ZERO);
    }

    private static void quiet(Hydra h) {
        for (HydraHead x : h.heads()) if (x.act().headed()) x.act(Act.CHEW);
    }

    private static void burns(GameTestHelper helper) {
        mire(helper, (h, p) -> {
            HydraHead x = one(h, false);
            cut(helper, x, p);
            return t -> {
                quiet(h);
                if (t % 4 == 0 && t < 72) use(p, x, new ItemStack(Items.TORCH));
                if (t == 40) check(helper, x.act() == Act.STUMP && x.charred() > 0.3, "it isn't burning: " + x.act() + " " + x.charred());
                if (t == 72) check(helper, x.act() == Act.BURNED, "three seconds of flame should have sealed it: " + x.act() + " " + x.charred());
                if (t < 220) return;
                check(helper, x.act() == Act.BURNED, "it grew back: " + x.act());
                p.discard();
                h.discard();
                helper.succeed();
            };
        });
    }

    /** A sweep catches whoever stands there, and goes under somebody in the air. */
    private static void sweeps(GameTestHelper helper) {
        mire(helper, (h, p) -> {
            HydraHead x = one(h, false);
            Vec3 out = x.position().subtract(h.position()).multiply(1, 0, 1).normalize(), at = x.position().add(out.scale(3)).multiply(1, 0, 1).add(0, h.getY(), 0);
            return t -> {
                for (HydraHead y : h.heads()) if (y != x) y.act(Act.CHEW);
                if (t < 80) x.act(Act.CHEW);
                int since = t - 80;
                // The second time they're a jump's height up.
                Vec3 to = since > 70 ? at.add(0, 0.8, 0) : at;
                stand(p, to);
                if (since == 0 || since == 70) {
                    p.hurtTime = 0;
                    x.act(Act.IDLE);
                    x.sweeps(p);
                }
                if (since == HydraHead.SWEPT + 2) check(helper, p.hurtTime > 0, "it should have caught them standing: " + x.act());
                if (since == 72 + HydraHead.SWEPT) {
                    check(helper, p.hurtTime == 0, "it should have gone under them");
                    p.discard();
                    h.discard();
                    helper.succeed();
                }
            };
        });
    }

    /** All of it feels a head come off, and for a moment nothing strikes. */
    private static void recoils(GameTestHelper helper) {
        mire(helper, (h, p) -> {
            HydraHead x = one(h, false);
            for (HydraHead y : h.heads()) y.act(Act.IDLE);
            cut(helper, x, p);
            return t -> {
                if (t < HydraHead.SHRINKS - 4) for (HydraHead y : h.heads()) check(helper, y == x || y.act() == Act.RECOILS, "it should have drawn back: " + y.act());
                if (t < HydraHead.SHRINKS + 6) return;
                check(helper, h.heads().stream().noneMatch(y -> y.act() == Act.RECOILS), "it should be over it");
                p.discard();
                h.discard();
                helper.succeed();
            };
        });
    }

    /** Nobody who's well dies of one blow, whatever they have on, and a raised shield stops it. The next one is another matter. */
    private static void fair(GameTestHelper helper) {
        mire(helper, (h, p) -> {
            HydraHead x = one(h, false);
            return since -> {
                quiet(h);
                if (since == 80) {
                    p.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
                    p.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, x.position());
                    p.startUsingItem(net.minecraft.world.InteractionHand.OFF_HAND);
                }
                // The game doesn't tick these players' hands by itself.
                if (since > 80 && since < 100) p.doTick();
                if (since == 100) {
                    check(helper, p.isBlocking(), "the shield should be up");
                    darktorch.abyss.mob.Blows.hit(helper.getLevel(), x, p, 3);
                    check(helper, p.getHealth() == p.getMaxHealth(), "the shield should stop it: " + p.getHealth());
                    p.stopUsingItem();
                }
                if (since == 130) {
                    darktorch.abyss.mob.Blows.hit(helper.getLevel(), x, p, 40);
                    check(helper, p.isAlive() && p.getHealth() < 2, "one blow should leave a little: " + p.getHealth());
                }
                if (since == 160) {
                    p.setHealth(p.getMaxHealth() * 0.7f);
                    darktorch.abyss.mob.Blows.hit(helper.getLevel(), x, p, 40);
                    check(helper, !p.isAlive(), "and it should have killed somebody hurt");
                    p.discard();
                    h.discard();
                    helper.succeed();
                }
            };
        });
    }

    private static void spoils(GameTestHelper helper) {
        mire(helper, (h, p) -> {
            HydraHead x = one(h, false);
            float[] had = new float[1];
            return since -> {
                quiet(h);
                // Nobody can be hurt for three seconds after they arrive.
                int t = since - 80;
                if (t < 0) return;
                if (t == 0) cut(helper, x, p);
                if (t == 48) {
                    had[0] = x.charred();
                    check(helper, darktorch.abyss.mob.Blows.hit(helper.getLevel(), x, p, 3), "the blow should land");
                }
                if (t % 4 == 0 && t < 60) use(p, x, new ItemStack(Items.TORCH));
                if (t == 58) check(helper, x.charred() <= had[0] + 0.12, "a blow should stop the burn: " + had[0] + " to " + x.charred());
                if (t == 80) check(helper, x.act() == Act.STUMP && x.charred() > had[0] - 0.05, "it should keep what it's had for two seconds: " + x.charred());
                if (t == 135) {
                    check(helper, x.charred() < had[0], "and then lose it: " + x.charred());
                    p.discard();
                    h.discard();
                    helper.succeed();
                }
            };
        });
    }

    private static void plants(GameTestHelper helper) {
        mire(helper, (h, p) -> {
            HydraHead x = one(h, false);
            cut(helper, x, p);
            return t -> {
                quiet(h);
                if (h.heads().stream().filter(y -> y.act().headed()).count() < 5) {
                    check(helper, t < 600, "there should be five by now: " + h.heads().stream().map(HydraHead::act).toList() + h.cut().stream().map(SeveredHead::act).toList());
                    return;
                }
                check(helper, x.act().headed(), "the stump should have grown its own back");
                p.discard();
                h.discard();
                helper.succeed();
            };
        });
    }

    private static void copper(GameTestHelper helper) {
        mire(helper, (h, p) -> {
            HydraHead x = one(h, true);
            cut(helper, x, p);
            return t -> {
                quiet(h);
                SeveredHead c = h.cut().isEmpty() ? null : h.cut().getFirst();
                if (c != null && t % 4 == 0) {
                    use(p, x, new ItemStack(Items.TORCH));
                    use(p, c, new ItemStack(Items.TORCH));
                }
                if (t == 100) check(helper, x.act() == Act.STUMP && x.charred() == 0 && x.bud() == 0 && c != null && c.green() && c.charred() == 0, "it shouldn't take a flame, or grow: " + x.act() + " " + x.charred());
                if (t < 100 || x.act() == Act.STUMP) {
                    check(helper, t < 600, "it never got home");
                    return;
                }
                check(helper, x.act().headed() && h.heads().size() == 4, "it should be back where it was, and nowhere else");
                p.discard();
                h.discard();
                helper.succeed();
            };
        });
    }

    private static void gnawed(GameTestHelper helper) {
        mire(helper, (h, p) -> {
            HydraHead x = one(h, false);
            cut(helper, x, p);
            BlockPos[] at = new BlockPos[1];
            return t -> {
                SeveredHead c = h.cut().isEmpty() ? null : h.cut().getFirst();
                if (at[0] == null) {
                    quiet(h);
                    if (c == null || c.act() != SeveredHead.Act.LIE) return;
                    // Beside a head that's still on.
                    HydraHead by = one(h, true);
                    Vec3 near = by.position().add(by.position().subtract(h.position()).normalize().scale(2));
                    c.setPos(near.x, h.getY(), near.z);
                    at[0] = c.blockPosition();
                    use(p, c, new ItemStack(Blocks.COBBLESTONE));
                    check(helper, helper.getLevel().getBlockState(at[0]).is(Blocks.COBBLESTONE), "the block didn't go down on it");
                    h.heads().forEach(y -> y.act(y.act().headed() ? Act.IDLE : y.act()));
                    return;
                }
                if (!helper.getLevel().getBlockState(at[0]).isAir()) {
                    check(helper, t < 500, "nothing came for the block: " + h.heads().stream().map(HydraHead::act).toList());
                    return;
                }
                if (c == null || c.act() == SeveredHead.Act.PINNED) return;
                p.discard();
                h.discard();
                helper.succeed();
            };
        });
    }

    private static void ends(GameTestHelper helper) {
        mire(helper, (h, p) -> {
            HydraHead x = one(h, true);
            cut(helper, x, p);
            BlockPos[] at = new BlockPos[1];
            return t -> {
                if (h.isRemoved()) {
                    check(helper, helper.getLevel().getBlockState(at[0].below()).is(AbyssBlocks.HYDRAS_HEAD.get()), "what they buried should still be there");
                    p.discard();
                    helper.succeed();
                    return;
                }
                for (HydraHead y : h.heads()) if (!y.green()) y.act(Act.BURNED);
                SeveredHead c = h.cut().isEmpty() ? null : h.cut().getFirst();
                if (at[0] != null || c == null || c.act() != SeveredHead.Act.LIE) {
                    check(helper, t < 600, "it never ended: " + (c == null ? null : c.act()));
                    return;
                }
                use(p, c, new ItemStack(Blocks.COBBLESTONE));
                if (helper.getLevel().getBlockState(c.blockPosition()).is(Blocks.COBBLESTONE)) at[0] = c.blockPosition();
            };
        });
    }
}
