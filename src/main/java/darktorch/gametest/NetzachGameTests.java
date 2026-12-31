package darktorch.gametest;

import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.Bodies;
import darktorch.abyss.Netzach;
import darktorch.abyss.mob.NetzachMobs;
import darktorch.abyss.mob.Raven;
import darktorch.abyss.mob.RisenPlayer;
import darktorch.abyss.mob.WeaverWeb;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/** What Netzach does with the dead. There's no Abyss on the test server, so each creature is put under the rule by its tag. */
@EventBusSubscriber(modid = DarkTorchMod.MODID)
final class NetzachGameTests {
    private NetzachGameTests() {}

    @SubscribeEvent
    static void onRegister(RegisterGameTestsEvent event) {
        if (!DarkTorchGameTests.wanted()) return;
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(DarkTorchMod.id("netzach"));
        add(event, env, "dead_get_up_and_give_once", NetzachGameTests::rises);
        add(event, env, "burning_arrow_opens_a_web", NetzachGameTests::web);
        add(event, env, "burning_ends_it", NetzachGameTests::burns);
        add(event, env, "ravens_end_it", NetzachGameTests::ravens);
        // On its own: a flock let loose next door scares a raven off before it has seen who carries the token.
        add(event, event.registerEnvironment(DarkTorchMod.id("netzach_help")), "netzach_help_needs_ground", NetzachGameTests::help);
        add(event, event.registerEnvironment(DarkTorchMod.id("netzach_ravens_token")), "ravens_follow_their_token", NetzachGameTests::token);
        // Nor should there be anybody dead next door for the flock to go to instead.
        add(event, event.registerEnvironment(DarkTorchMod.id("netzach_unkindness")), "unkindness_moves_on", NetzachGameTests::moves);
        add(event, env, "risen_player_keeps_every_item", NetzachGameTests::keeps);
        add(event, env, "pomegranate_holds_you_down", NetzachGameTests::bound);
        add(event, env, "queen_gives_one_pomegranate", NetzachGameTests::gives);
        add(event, env, "serpent_warns_and_then_bites", NetzachGameTests::bites);
        add(event, env, "weaver_waits_in_its_web", NetzachGameTests::waits);
        add(event, env, "grapes_become_wine", NetzachGameTests::wine);
    }

    private static void add(RegisterGameTestsEvent event, Holder<TestEnvironmentDefinition<?>> env, String name, Consumer<GameTestHelper> body) {
        String id = "netzach_" + name;
        event.registerTest(DarkTorchMod.id(id), new DarkTorchGameTests.Instance(new TestData<>(
                env, Level.OVERWORLD, DarkTorchMod.id("empty3x3x3"), 600, 0, true, Rotation.NONE, false, 1, 1, false, 8), id, body));
    }

    private static void check(GameTestHelper helper, boolean ok, String message) {
        if (!ok) throw helper.assertionException(Component.literal(message));
    }

    private static List<Mob> bodies(GameTestHelper helper) {
        return helper.getLevel().getEntitiesOfClass(Mob.class, helper.getBounds().inflate(2), m -> m.isAlive() && Bodies.of(m) != null);
    }

    private static List<ItemEntity> items(GameTestHelper helper) {
        return helper.getLevel().getEntitiesOfClass(ItemEntity.class, helper.getBounds().inflate(3));
    }

    @SuppressWarnings("removal")
    private static ServerPlayer player(GameTestHelper helper) {
        ServerPlayer p = helper.makeMockServerPlayerInLevel();
        p.setGameMode(GameType.SURVIVAL);
        BlockPos at = helper.absolutePos(new BlockPos(0, 1, 0));
        p.snapTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5);
        return p;
    }

    /** Killed, it lies for its time, gets up, and gives nothing the second time. */
    private static void rises(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer p = player(helper);
        Mob m = helper.spawnWithNoFreeWill(EntityTypes.SKELETON, new BlockPos(1, 1, 1));
        m.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
        m.setDropChance(EquipmentSlot.MAINHAND, 2);
        m.addTag(Bodies.ANYWHERE);
        m.hurtServer(level, level.damageSources().playerAttack(p), 1000);
        helper.runAfterDelay(30, () -> {
            check(helper, bodies(helper).size() == 1, "there should be one body and there are " + bodies(helper).size());
            check(helper, Bodies.of(bodies(helper).getFirst()).does() == Bodies.Does.LIES, "it should be lying down");
            check(helper, items(helper).stream().filter(i -> i.getItem().is(Items.IRON_SWORD)).count() == 1, "it should have dropped its sword once");
            bodies(helper).getFirst().hurtServer(level, level.damageSources().playerAttack(p), 1000);
            check(helper, bodies(helper).size() == 1, "a body lying down was killed");
        });
        helper.runAfterDelay(30 + Bodies.LIES + Bodies.RISES + 10, () -> {
            Mob up = bodies(helper).getFirst();
            check(helper, Bodies.of(up).does() == Bodies.Does.WALKS && !up.isNoAi(), "it should be up and about: " + Bodies.of(up));
            for (ItemEntity i : items(helper)) i.discard();
            up.hurtServer(level, level.damageSources().playerAttack(p), 1000);
        });
        helper.runAfterDelay(70 + Bodies.LIES + Bodies.RISES, () -> {
            check(helper, bodies(helper).size() == 1 && Bodies.of(bodies(helper).getFirst()).does() == Bodies.Does.LIES, "it should be lying down again");
            check(helper, items(helper).isEmpty(), "it dropped something the second time: " + items(helper));
            Bodies.Body again = Bodies.of(bodies(helper).getFirst());
            check(helper, again.risen() == 1 && again.until() - level.getGameTime() > 2 * Bodies.LIES - 60, "it should lie twice as long the second time: " + (again.until() - level.getGameTime()) + ", " + again);
            p.discard();
            helper.succeed();
        });
    }

    private static Mob body(GameTestHelper helper, BlockPos at) {
        Mob m = helper.spawn(EntityTypes.PIG, at);
        Bodies.fell(helper.getLevel(), m, UUID.randomUUID());
        return m;
    }

    /** Three seconds of a flame held to it. Two aren't enough. */
    private static void burns(GameTestHelper helper) {
        ServerPlayer p = player(helper);
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.FLINT_AND_STEEL));
        Mob m = body(helper, new BlockPos(1, 1, 1));
        for (int t = 4; t <= 8 + Bodies.BURNS; t += 4) {
            int now = t;
            helper.runAfterDelay(t, () -> {
                check(helper, now > Bodies.BURNS || m.isAlive() && !m.isRemoved(), "it burned too soon");
                if (!m.isRemoved()) p.interactOn(m, InteractionHand.MAIN_HAND, net.minecraft.world.phys.Vec3.ZERO);
            });
        }
        helper.runAfterDelay(Bodies.BURNS + 14, () -> {
            check(helper, m.isRemoved(), "it should have burned");
            check(helper, p.getMainHandItem().getDamageValue() == 1, "the flint and steel should be a little worn");
            p.discard();
            helper.succeed();
        });
    }

    private static void ravens(GameTestHelper helper) {
        Mob m = body(helper, new BlockPos(1, 1, 1));
        Raven r = helper.spawn(NetzachMobs.RAVEN.get(), new BlockPos(1, 3, 1));
        r.feed(m);
        helper.succeedWhen(() -> check(helper, m.isRemoved(), "the raven left it"));
    }

    /** The nearest it can be to who carries the token, it sits. The relic comes from another branch: without it there's nothing to test. */
    private static void help(GameTestHelper helper) {
        BlockPos on = new BlockPos(1, 1, 1);
        helper.setBlock(on, net.minecraft.world.level.block.Blocks.STONE);
        for (int up = 1; up <= 5; up += 4) check(helper, net.minecraft.world.entity.SpawnPlacements.checkSpawnRules(darktorch.abyss.mob.NetzachMobs.HUSK.get(), helper.getLevel(), net.minecraft.world.entity.EntitySpawnReason.REINFORCEMENT, helper.absolutePos(on.above(up)), helper.getLevel().getRandom()) == (up == 1), "help should come only where there's ground: " + up);
        helper.succeed();
    }

    private static void token(GameTestHelper helper) {
        var token = net.minecraft.core.registries.BuiltInRegistries.ITEM.getTagOrEmpty(Raven.FOLLOW).iterator();
        if (!token.hasNext()) {
            helper.succeed();
            return;
        }
        // It may well sit down in the next chunk.
        TiferetGameTests.hold(helper, 1);
        ServerPlayer p = player(helper);
        // Whatever the test next door has loose shouldn't kill them.
        p.getAbilities().invulnerable = true;
        p.snapTo(helper.absoluteVec(new net.minecraft.world.phys.Vec3(1.5, 1, 1.5)));
        p.getInventory().add(new ItemStack(token.next()));
        Raven r = helper.spawn(NetzachMobs.RAVEN.get(), new BlockPos(1, 26, 1));
        r.at(r.position().add(0, 30, 0), -1);
        helper.succeedWhen(() -> check(helper, r.distanceTo(p) < 14 && !r.flying(), "it should have come down and sat: it's at " + helper.relativeVec(r.position()) + (r.flying() ? " flying, " : " sitting, ")
                + (r.isAlive() ? "alive" : "dead") + ", they're at " + helper.relativeVec(p.position()) + (p.isAlive() ? "" : " dead")));
    }

    /** What every flock near it is doing, for when it isn't what it should be. */
    private static String flocks(GameTestHelper helper, Mob near) {
        return helper.getLevel().getEntitiesOfClass(darktorch.fight.Unkindness.class, near.getBoundingBox().inflate(64)).stream()
                .map(u -> u.act() + " for " + u.since() + ", " + u.alive() + " of them, at " + u.position() + ", into " + (u.host() == null ? null : helper.getLevel().getEntity(u.host()))).toList().toString();
    }

    /** With somewhere to go, the flock goes there. */
    private static void moves(GameTestHelper helper) {
        // They burst out over the next chunk if it's that near, and would hang there for good if nothing kept it going.
        TiferetGameTests.hold(helper, 1);
        // Tests share their ground, and one of the dead from an earlier one, up and wandering, may be nearer than the one meant for it.
        ServerLevel level = helper.getLevel();
        for (Mob m : level.getEntitiesOfClass(Mob.class, helper.getBounds().inflate(64), m -> Bodies.of(m) != null || m instanceof darktorch.fight.Unkindness)) m.discard();
        Mob from = body(helper, new BlockPos(0, 1, 0)), to = body(helper, new BlockPos(2, 1, 2));
        darktorch.fight.Unkindness.burst(helper.getLevel(), UUID.randomUUID(), from, null);
        helper.succeedWhen(() -> {
            check(helper, Bodies.of(to).ridden(), "it should be in the other one: " + to.isRemoved() + " " + flocks(helper, to));
            check(helper, to.getMaxHealth() == 17.5, "it should be stronger for it: " + to.getMaxHealth());
            helper.getLevel().getEntitiesOfClass(darktorch.fight.Unkindness.class, to.getBoundingBox().inflate(6)).forEach(net.minecraft.world.entity.Entity::discard);
        });
    }

    /** Everything that fell is on the body and nowhere else, and all of it falls again. */
    private static void keeps(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer p = player(helper);
        // Stronger than most, for good, and in a chestplate that isn't theirs in the same way.
        var health = net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH;
        p.getAttribute(health).addPermanentModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(darktorch.DarkTorchMod.id("test_stronger"), 14, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE));
        p.getAttribute(health).addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(darktorch.DarkTorchMod.id("test_worn"), 6, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE));
        List<ItemEntity> pile = new ArrayList<>();
        for (ItemStack s : List.of(new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.IRON_SWORD), new ItemStack(Items.IRON_CHESTPLATE), new ItemStack(Items.DIAMOND_CHESTPLATE), new ItemStack(Items.SHIELD), new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.ELYTRA)))
            pile.add(new ItemEntity(level, p.getX(), p.getY(), p.getZ(), s));
        check(helper, RisenPlayer.lay(level, p, pile) && pile.isEmpty(), "the pile should have been taken");
        RisenPlayer r = level.getEntitiesOfClass(RisenPlayer.class, helper.getBounds().inflate(3)).getFirst();
        check(helper, r.getMaxHealth() == 34 && r.getHealth() == 34, "it should have their own health and no more: " + r.getMaxHealth());
        check(helper, r.all().size() == 7 && r.getMainHandItem().is(Items.DIAMOND_SWORD) && r.getItemBySlot(EquipmentSlot.CHEST).is(Items.DIAMOND_CHESTPLATE), "it should have all seven and wear the best: " + r.all());
        p.discard();
        helper.runAfterDelay(Bodies.LIES + Bodies.RISES + 10, () -> {
            check(helper, r.getHealth() == 34, "it should get up whole");
            check(helper, Bodies.of(r) == null && !r.isNoAi(), "it should be up, and its own");
            r.hurtServer(level, level.damageSources().generic(), 1000);
        });
        helper.runAfterDelay(Bodies.LIES + Bodies.RISES + 40, () -> {
            List<ItemStack> out = items(helper).stream().map(ItemEntity::getItem).toList();
            check(helper, r.isRemoved() && out.size() == 7 && out.stream().mapToInt(ItemStack::getCount).sum() == 70, "all of it should have fallen, once: " + out);
            helper.succeed();
        });
    }

    private static void bound(GameTestHelper helper) {
        Player p = player(helper);
        double was = p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.JUMP_STRENGTH);
        p.addEffect(new MobEffectInstance(Netzach.BOUND, 200));
        check(helper, was > 0 && p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.JUMP_STRENGTH) == 0, "it should be impossible to jump");
        p.discard();
        helper.succeed();
    }

    /** It's yours when it leaves her hand and not before, and there's only the one. */
    private static void gives(GameTestHelper helper) {
        ServerPlayer p = player(helper);
        Mob queen = helper.spawn(NetzachMobs.QUEEN.get(), new BlockPos(1, 1, 1));
        var fruit = darktorch.abyss.AbyssBlocks.POMEGRANATE.get();
        helper.runAfterDelay(5, () -> p.interactOn(queen, InteractionHand.MAIN_HAND, net.minecraft.world.phys.Vec3.ZERO));
        helper.runAfterDelay(15, () -> {
            check(helper, p.getInventory().countItem(fruit) == 0, "she should still be holding it");
            p.interactOn(queen, InteractionHand.MAIN_HAND, net.minecraft.world.phys.Vec3.ZERO);
        });
        helper.runAfterDelay(40, () -> {
            check(helper, p.getInventory().countItem(fruit) == 1, "she should have given it");
            p.interactOn(queen, InteractionHand.MAIN_HAND, net.minecraft.world.phys.Vec3.ZERO);
        });
        helper.runAfterDelay(80, () -> {
            check(helper, p.getInventory().countItem(fruit) == 1, "she gives one, not " + p.getInventory().countItem(fruit));
            p.discard();
            helper.succeed();
        });
    }

    /** Its head goes back for a third of a second before it bites. */
    private static void bites(GameTestHelper helper) {
        Mob pig = helper.spawnWithNoFreeWill(EntityTypes.PIG, new BlockPos(0, 1, 1));
        NetzachMobs.Serpent snake = helper.spawn(NetzachMobs.SERPENT.get(), new BlockPos(2, 1, 1));
        snake.setTarget(pig);
        int[] at = {-1};
        helper.onEachTick(() -> {
            if (at[0] < 0 && snake.goalSelector.getAvailableGoals().stream().anyMatch(g -> g.isRunning() && g.getGoal().getClass().getSimpleName().equals("Strike"))) at[0] = snake.tickCount;
            if (!pig.hasEffect(Netzach.BITTEN)) return;
            check(helper, at[0] >= 0 && snake.tickCount - at[0] >= 5, "it bit without a warning");
            helper.succeed();
        });
    }

    /** A burning arrow takes a piece out of a web and not the whole of it, and cutting one is quick only with your feet on something. */
    private static void web(GameTestHelper helper) {
        for (int x = 0; x <= 13; x++) helper.setBlock(new BlockPos(x, 4, 0), AbyssBlocks.STRUNG_WEB.get());
        ServerPlayer p = player(helper);
        BlockPos at = helper.absolutePos(new BlockPos(0, 4, 0));
        var s = helper.getLevel().getBlockState(at);
        p.setOnGround(true);
        float standing = s.getDestroyProgress(p, helper.getLevel(), at);
        p.setOnGround(false);
        float hanging = s.getDestroyProgress(p, helper.getLevel(), at);
        check(helper, standing >= 0.1f && Math.abs(1 / hanging - 200) < 1, "standing " + standing + ", hanging " + hanging);
        var arrow = helper.spawn(net.minecraft.world.entity.EntityTypes.ARROW, new BlockPos(0, 7, 0));
        arrow.igniteForSeconds(10);
        arrow.setDeltaMovement(0, -3, 0);
        helper.runAfterDelay(9, () -> helper.assertBlockPresent(net.minecraft.world.level.block.Blocks.AIR, new BlockPos(2, 4, 0)));
        helper.runAfterDelay(60, () -> {
            helper.assertBlockPresent(net.minecraft.world.level.block.Blocks.AIR, new BlockPos(7, 4, 0));
            helper.assertBlockPresent(AbyssBlocks.STRUNG_WEB.get(), new BlockPos(12, 4, 0));
            helper.succeed();
        });
    }

    /** It stays up there for as long as the web does. */
    private static void waits(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        for (int y = 1; y <= 14; y++) for (int x : new int[] {-3, 3}) helper.setBlock(new BlockPos(x, y, 1), net.minecraft.world.level.block.Blocks.STONE);
        NetzachMobs.Weaver w = helper.spawn(NetzachMobs.WEAVER.get(), new BlockPos(0, 1, 1));
        check(helper, WeaverWeb.string(level, w, helper.absolutePos(new BlockPos(0, 8, 1)), net.minecraft.core.Direction.Axis.X), "there should be room for a web");
        // The lowest it gets: once it's down it hunts, and climbs whatever it walks into.
        double[] y = {w.getY()}, low = {w.getY()};
        helper.onEachTick(() -> low[0] = Math.min(low[0], w.getY()));
        check(helper, w.does() == NetzachMobs.Weaver.Does.WAITS && y[0] > helper.absolutePos(new BlockPos(0, 6, 1)).getY(), "it should be up in the web");
        helper.runAfterDelay(60, () -> {
            check(helper, Math.abs(w.getY() - y[0]) < 0.01, "it should have stayed where it was");
            level.getEntitiesOfClass(WeaverWeb.class, w.getBoundingBox()).forEach(Entity::discard);
        });
        helper.runAfterDelay(140, () -> {
            check(helper, w.does() == NetzachMobs.Weaver.Does.HUNTS && w.isAlive() && w.getHealth() == w.getMaxHealth() && low[0] < y[0] - 3, "it should have dropped, unhurt: " + w.does() + ", alive " + w.isAlive() + ", health " + w.getHealth() + "/" + w.getMaxHealth() + ", fell " + (y[0] - low[0]));
            for (int k = 1; k <= 14; k++) for (int x : new int[] {-3, 3}) helper.setBlock(new BlockPos(x, k, 1), net.minecraft.world.level.block.Blocks.AIR);
            w.discard();
            helper.succeed();
        });
    }

    private static ServerPlayer hand(GameTestHelper helper, ServerPlayer p, BlockPos at, ItemStack with) {
        BlockPos pos = helper.absolutePos(at);
        p.getInventory().clearContent();
        p.setItemInHand(InteractionHand.MAIN_HAND, with);
        p.gameMode.useItemOn(p, helper.getLevel(), p.getMainHandItem(), InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
        return p;
    }

    /** Three bunches, trodden, bottled, left in a vat and drunk. Nothing but being drunk comes of it. */
    private static void wine(GameTestHelper helper) {
        BlockPos press = new BlockPos(0, 1, 1), vat = new BlockPos(2, 1, 1);
        helper.setBlock(press, AbyssBlocks.WINE_PRESS.get());
        helper.setBlock(vat, AbyssBlocks.WINE_VAT.get());
        ServerPlayer p = helper.makeMockServerPlayerInLevel();
        p.setGameMode(GameType.SURVIVAL);
        p.snapTo(helper.absoluteVec(new Vec3(1.5, 1, 0.5)));
        check(helper, hand(helper, p, press, new ItemStack(AbyssBlocks.GRAPES.get(), 5)).getMainHandItem().getCount() == 4, "a bunch isn't used");
        hand(helper, p, press, new ItemStack(Items.GLASS_BOTTLE));
        check(helper, !p.getInventory().contains(s -> s.is(AbyssBlocks.MUST.get())), "one bunch filled a bottle");
        for (int n = 0; n < 2; n++) hand(helper, p, press, new ItemStack(AbyssBlocks.GRAPES.get()));
        for (int n = 0; n < 3; n++) hand(helper, p, press, ItemStack.EMPTY);
        hand(helper, p, press, new ItemStack(Items.GLASS_BOTTLE));
        check(helper, p.getInventory().contains(s -> s.is(AbyssBlocks.MUST.get())), "no must from the press");
        hand(helper, p, vat, new ItemStack(AbyssBlocks.MUST.get()));
        hand(helper, p, vat, new ItemStack(Items.GLASS_BOTTLE));
        check(helper, !p.getInventory().contains(s -> s.is(AbyssBlocks.WINE.get())), "wine before it had stood");
        helper.getBlockState(vat).tick(helper.getLevel(), helper.absolutePos(vat), helper.getLevel().getRandom());
        hand(helper, p, vat, new ItemStack(Items.GLASS_BOTTLE));
        check(helper, p.getInventory().contains(s -> s.is(AbyssBlocks.WINE.get())), "no wine after it");
        float health = p.getHealth();
        ItemStack left = new ItemStack(AbyssBlocks.WINE.get()).finishUsingItem(helper.getLevel(), p);
        check(helper, p.hasEffect(Netzach.DRUNK) && p.getActiveEffects().size() == 1 && p.getHealth() == health, "it did something else: " + p.getActiveEffects());
        check(helper, left.is(Items.GLASS_BOTTLE), "no bottle back, but " + left);
        helper.succeed();
    }
}
