package darktorch.gametest;

import darktorch.DarkTorchMod;
import darktorch.alchemy.Alchemy;
import darktorch.alchemy.AlchemyEffects;
import darktorch.alchemy.Blood;
import darktorch.alchemy.Brew;
import darktorch.alchemy.Brew.Quality;
import darktorch.alchemy.Heat;
import darktorch.alchemy.Ingredients;
import darktorch.alchemy.PhialItem;
import darktorch.alchemy.PotBlock;
import darktorch.alchemy.PotBlockEntity;
import darktorch.alchemy.Ripening;
import darktorch.alchemy.Ripening.Stage;
import darktorch.alchemy.Scent;
import darktorch.alchemy.ShiningBlock;
import darktorch.alchemy.Virtue;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownSplashPotion;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/** The Pot: what goes in, how it ripens, what comes out and what that does. Everything goes through a player's own hand, as it does in play. */
@EventBusSubscriber(modid = DarkTorchMod.MODID)
final class AlchemyGameTests {
    private AlchemyGameTests() {}

    private static final BlockPos FIRE = new BlockPos(1, 1, 1), POT = new BlockPos(1, 2, 1);

    @SubscribeEvent
    static void onRegister(RegisterGameTestsEvent event) {
        if (!DarkTorchGameTests.wanted()) return;
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(DarkTorchMod.id("alchemy"));
        add(event, env, "feathers_make_a_draught", AlchemyGameTests::feathers);
        add(event, env, "fire_is_civil_or_martial", AlchemyGameTests::fires);
        add(event, env, "loose_things_add_up_and_come_back", AlchemyGameTests::loose);
        add(event, env, "a_pot_spits_out_what_it_has_no_use_for", AlchemyGameTests::spits);
        add(event, env, "ash_undoes_and_opposites_cancel", AlchemyGameTests::ash);
        add(event, env, "only_players_feed_it", AlchemyGameTests::thrown);
        add(event, env, "ripens_through_six_stages", AlchemyGameTests::ripens);
        add(event, env, "how_it_is_drawn_decides_how_good_it_is", AlchemyGameTests::qualities);
        add(event, env, "seven_gifts", AlchemyGameTests::gifts);
        add(event, env, "gifts_work", AlchemyGameTests::giftsWork);
        add(event, env, "seven_hurts", AlchemyGameTests::hurts);
        add(event, env, "hurts_work", AlchemyGameTests::hurtsWork);
        add(event, env, "shining_light_follows_and_goes_out", AlchemyGameTests::shining);
        add(event, env, "flasks_and_arrows", AlchemyGameTests::flasks);
        add(event, env, "blood_is_of_a_kind", AlchemyGameTests::blood);
        add(event, env, "scent_is_the_drinkers_alone", AlchemyGameTests::scent);
        add(event, env, "returns_three_times", AlchemyGameTests::returns);
        add(event, env, "a_draught_goes_back_only_into_an_empty_cauldron", AlchemyGameTests::poured);
        add(event, env, "balm_wants_its_page", AlchemyGameTests::receipt);
        add(event, env, "the_page_is_found_in_chesed", AlchemyGameTests::receiptLoot);
        add(event, env, "a_pot_is_kept_with_the_world", AlchemyGameTests::kept);
        add(event, env, "subtitles_say_what_the_pot_does", AlchemyGameTests::subtitles);
        add(event, env, "a_refused_thing_does_nothing_else", AlchemyGameTests::refused);
        add(event, env, "names_say_what_it_is_in", AlchemyGameTests::names);
        add(event, env, "a_thin_bottle_says_why", AlchemyGameTests::why);
        add(event, env, "an_arrow_says_how_long_it_lasts", AlchemyGameTests::arrows);
        add(event, env, "effects_explain_themselves", AlchemyGameTests::explained);
    }

    private static void add(RegisterGameTestsEvent event, Holder<TestEnvironmentDefinition<?>> env, String name, BiConsumer<Kit, ServerPlayer> body) {
        String id = "alchemy_" + name;
        Consumer<GameTestHelper> run = helper -> {
            BlockPos at = helper.absolutePos(new BlockPos(1, 1, 1));
            boolean[] ran = {false};
            Runnable once = () -> {
                if (ran[0]) return;
                if (!helper.getLevel().isPositionEntityTicking(at)) {
                    java.util.concurrent.locks.LockSupport.parkNanos(5_000_000);
                    return;
                }
                ran[0] = true;
                ServerPlayer p = player(helper);
                Kit kit = new Kit(helper, p);
                try {
                    body.accept(kit, p);
                } finally {
                    p.level().getServer().getPlayerList().remove(p);
                    kit.clear();
                }
                helper.succeed();
            };
            once.run();
            helper.onEachTick(once);
        };
        event.registerTest(DarkTorchMod.id(id), new DarkTorchGameTests.Instance(new TestData<>(env, Level.OVERWORLD, DarkTorchMod.id("empty3x3x3"), 100, 0, true, Rotation.NONE, false, 1, 1, false, 0), id, run));
    }

    @SuppressWarnings("removal")
    private static ServerPlayer player(GameTestHelper helper) {
        ServerPlayer p = helper.makeMockServerPlayerInLevel();
        p.connection.markClientLoaded();
        p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        p.getAbilities().instabuild = false;
        p.getAbilities().invulnerable = false;
        p.snapTo(helper.absoluteVec(new Vec3(1.5, 1, 0.3)));
        return p;
    }

    /** A cauldron, a fire and somebody to tend it. */
    private record Kit(GameTestHelper helper, ServerPlayer p, ServerLevel level, BlockPos pos) {
        Kit(GameTestHelper helper, ServerPlayer p) {
            this(helper, p, helper.getLevel(), helper.absolutePos(POT));
        }

        void check(boolean ok, String message) {
            if (!ok) throw helper.assertionException(Component.literal(message));
        }

        void same(Object want, Object got, String what) {
            check(want.equals(got), what + ": wanted " + want + ", got " + got);
        }

        void fire(Block fire) {
            level.setBlockAndUpdate(pos.below(), fire.defaultBlockState());
        }

        /** A full cauldron of plain water over this, whatever was there before. */
        void fresh(Block fire) {
            level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
            fire(fire);
            level.setBlockAndUpdate(pos, Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3));
        }

        BlockState state() {
            return level.getBlockState(pos);
        }

        int water() {
            return state().hasProperty(LayeredCauldronBlock.LEVEL) ? state().getValue(LayeredCauldronBlock.LEVEL) : 0;
        }

        PotBlockEntity pot() {
            if (level.getBlockEntity(pos) instanceof PotBlockEntity pot) return pot;
            throw helper.assertionException(Component.literal("there should be a pot, there is " + state()));
        }

        /** Clicks the cauldron with this in hand, and returns what the hand holds after. */
        ItemStack click(ItemStack stack) {
            p.setItemInHand(InteractionHand.MAIN_HAND, stack);
            p.gameMode.useItemOn(p, level, p.getMainHandItem(), InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(pos), Direction.NORTH, pos, false));
            return p.getMainHandItem();
        }

        /** How many of so many stay in the hand. */
        int left(Item item, int n) {
            return click(new ItemStack(item, n)).getCount();
        }

        void measures(Virtue v, int n) {
            for (int i = 0; i < n; i++) {
                Item item = MEASURE.get(v);
                int count = Ingredients.of(new ItemStack(item)).count();
                check(left(item, count) == 0, "a measure of " + v + " should go in");
            }
        }

        void cook(Stage stage) {
            Ripening.Times t = pot().times();
            pot().cook(switch (stage) {
                case STEEPING -> 0;
                case THIN -> t.steeped() + 1;
                case RIPE -> t.thin() + 1;
                case BRIGHT -> t.ripe() + 1;
                case TURNING -> t.bright() + 1;
                case DROSS -> t.turned() + 1;
            });
            check(pot().stage() == stage, "should be " + stage + ", is " + pot().stage());
        }

        ItemStack bottle() {
            return click(new ItemStack(Items.GLASS_BOTTLE));
        }

        /** The pot's own ticks, one after another. */
        void tick(int n) {
            for (int i = 0; i < n; i++) state().getTicker(level, Alchemy.POT_ENTITY.get()).tick(level, pos, state(), pot());
        }

        /** So many measures of one virtue, ripe and bottled. */
        ItemStack brewed(Virtue v, int n, boolean flask) {
            fresh(Blocks.CAMPFIRE);
            measures(v, n);
            if (flask) check(left(Items.GUNPOWDER, 1) == 0, "gunpowder should go in");
            cook(Stage.RIPE);
            return bottle();
        }

        List<ItemEntity> around() {
            return level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(2.5));
        }

        int around(Item item) {
            return around().stream().filter(e -> e.getItem().is(item)).mapToInt(e -> e.getItem().getCount()).sum();
        }

        void drink(ItemStack draught) {
            EventHooks.onItemUseFinish(p, draught.copy(), 0, draught.finishUsingItem(level, p));
        }

        /** Breaks a flask on somebody, the way the game does. */
        void splash(ItemStack flask, LivingEntity who) {
            ThrownSplashPotion t = new ThrownSplashPotion(level, who.getX(), who.getY() + who.getBbHeight() + 0.6, who.getZ(), flask);
            t.setDeltaMovement(0, -0.5, 0);
            level.addFreshEntity(t);
            for (int i = 0; i < 20 && !t.isRemoved(); i++) t.tick();
            check(t.isRemoved(), "the flask should break");
        }

        void clear() {
            level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
            level.setBlockAndUpdate(pos.below(), Blocks.AIR.defaultBlockState());
            around().forEach(ItemEntity::discard);
        }
    }

    private static final Map<Virtue, Item> MEASURE = Map.of(Virtue.LIGHTNESS, Items.FEATHER, Virtue.LIGHT, Items.GLOWSTONE_DUST, Virtue.DARK, Items.INK_SAC, Virtue.FIRE, Items.BLAZE_POWDER,
            Virtue.MERCY, Items.BREAD, Virtue.HARDNESS, Items.BONE, Virtue.SIGHT, Items.SPIDER_EYE);

    private static List<MobEffectInstance> effects(ItemStack s) {
        return s.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).customEffects();
    }

    /** "id:strength:ticks" for each, so that a whole bottle can be compared at once. */
    private static String told(ItemStack s) {
        return effects(s).stream().map(e -> e.getEffect().unwrapKey().orElseThrow().identifier().getPath() + ":" + (e.getAmplifier() + 1) + ":" + e.getDuration()).collect(Collectors.joining(" "));
    }

    private static MobEffectInstance only(ItemStack s, Holder<MobEffect> effect) {
        return effects(s).stream().filter(e -> e.is(effect)).findFirst().orElse(null);
    }

    // ---- The pot ----

    /** The whole of the simplest brew: eight feathers, a campfire, a bottle. */
    private static void feathers(Kit k, ServerPlayer p) {
        k.fresh(Blocks.CAMPFIRE);
        k.same(2, k.left(Items.FEATHER, 10), "feathers left of ten");
        k.check(k.state().is(Alchemy.POT.get()) && k.water() == 3, "the cauldron should be a full pot, is " + k.state());
        k.same(List.of(Virtue.LIGHTNESS), k.pot().virtues(), "what's in it");
        k.check(k.bottle().is(Items.GLASS_BOTTLE) && k.water() == 3, "nothing should come out while it steeps");
        k.cook(Stage.RIPE);
        ItemStack d = k.bottle();
        k.check(d.is(Items.POTION), "a ripe brew should fill the bottle, hand has " + d);
        k.same("slow_falling:1:3600", told(d), "what it does");
        k.same("Draught of Lightness I", d.getHoverName().getString(), "its name");
        k.same("Brewed by " + p.getGameProfile().name(), d.get(DataComponents.LORE).lines().getFirst().getString(), "whose it is");
        k.same(2, k.water(), "the level after one dose");
        k.same(8, k.left(Items.FEATHER, 8), "feathers refused once a dose has been drawn");
        k.bottle();
        k.check(k.bottle().is(Items.POTION) && k.state().is(Blocks.CAULDRON), "the third dose should leave an empty cauldron, left " + k.state());
        // Cold, it's only a cauldron.
        k.fresh(Blocks.STONE);
        k.check(k.left(Items.FEATHER, 8) == 8 && k.state().is(Blocks.WATER_CAULDRON), "with no fire feathers should do nothing");
    }

    private static void fires(Kit k, ServerPlayer p) {
        k.fresh(Blocks.CAMPFIRE);
        k.same(Heat.CIVIL, Heat.under(k.level, k.pos), "a campfire");
        k.fire(Blocks.SOUL_CAMPFIRE);
        k.same(Heat.CIVIL, Heat.under(k.level, k.pos), "a soul campfire");
        k.fire(Blocks.MAGMA_BLOCK);
        k.same(Heat.CIVIL, Heat.under(k.level, k.pos), "magma");
        k.level.setBlockAndUpdate(k.pos.below(), Blocks.CAMPFIRE.defaultBlockState().setValue(BlockStateProperties.LIT, false));
        k.same(Heat.NONE, Heat.under(k.level, k.pos), "a campfire that's out");
        k.fire(Blocks.STONE);
        k.same(Heat.NONE, Heat.under(k.level, k.pos), "stone");
        k.fire(Blocks.LAVA);
        k.same(Heat.MARTIAL, Heat.under(k.level, k.pos), "lava");
        // A martial fire goes twice as fast, and a cold pot stands still.
        k.measures(Virtue.LIGHTNESS, 1);
        k.tick(199);
        k.same(Stage.THIN, k.pot().stage(), "199 ticks over lava");
        k.tick(1);
        k.same(Stage.RIPE, k.pot().stage(), "200 ticks over lava");
        k.fire(Blocks.STONE);
        k.tick(2000);
        k.same(Stage.RIPE, k.pot().stage(), "after standing cold");
        k.same(Quality.COLD, k.bottle().get(Alchemy.BREW).quality(), "a ripe brew drawn cold");
    }

    private static void loose(Kit k, ServerPlayer p) {
        k.fresh(Blocks.CAMPFIRE);
        k.same(0, k.left(Items.FEATHER, 3), "three feathers go in");
        k.check(k.pot().virtues().isEmpty() && k.pot().looseOf(Items.FEATHER) == 3, "three feathers should lie loose");
        k.same(List.of(Items.FEATHER), k.pot().waiting(), "what bobs on the water");
        PotBlockEntity seen = new PotBlockEntity(k.pos, k.state());
        seen.loadWithComponents(net.minecraft.world.level.storage.TagValueInput.create(net.minecraft.util.ProblemReporter.DISCARDING, k.level.registryAccess(), k.pot().getUpdateTag(k.level.registryAccess())));
        k.same(List.of(Items.FEATHER), seen.waiting(), "what a client is told is waiting");
        k.same(0, k.left(Items.FEATHER, 6), "six more go in");
        k.check(k.pot().virtues().equals(List.of(Virtue.LIGHTNESS)) && k.pot().looseOf(Items.FEATHER) == 1, "nine should be a measure and one over, is " + k.pot().virtues() + " and " + k.pot().looseOf(Items.FEATHER));
        k.same(0, k.left(Items.BREAD, 2), "two loaves go in");
        k.cook(Stage.RIPE);
        k.same("slow_falling:1:3600", told(k.bottle()), "loose things do nothing to the brew");
        k.same(1, k.around(Items.FEATHER), "the loose feather comes back");
        k.same(2, k.around(Items.BREAD), "the loose bread comes back");
        k.bottle();
        k.same(1, k.around(Items.FEATHER), "and only once");
    }

    private static void spits(Kit k, ServerPlayer p) {
        k.fresh(Blocks.CAMPFIRE);
        k.check(k.left(Items.STICK, 5) == 5 && k.state().is(Blocks.WATER_CAULDRON), "a stick should be spat out and leave plain water");
        k.measures(Virtue.LIGHTNESS, 1);
        k.measures(Virtue.MERCY, 2);
        k.same(8, k.left(Items.BONE, 8), "a fourth measure");
        k.check(k.left(Items.BONE, 2) == 2 && k.pot().looseOf(Items.BONE) == 0, "nothing loose goes in once it's full");
        k.check(k.click(new ItemStack(Items.WATER_BUCKET)).is(Items.WATER_BUCKET) && k.state().is(Alchemy.POT.get()), "a bucket should do nothing to a brew");
        k.check(k.click(new ItemStack(Items.BUCKET)).is(Items.BUCKET) && k.water() == 3, "an empty bucket should not scoop up a brew");
        k.same(3, k.pot().virtues().size(), "measures in it after all that");
    }

    private static void ash(Kit k, ServerPlayer p) {
        Item ash = net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(DarkTorchMod.id("ash"));
        k.fresh(Blocks.CAMPFIRE);
        k.same(8, k.left(ash, 8), "ash into plain water");
        k.measures(Virtue.LIGHTNESS, 1);
        k.measures(Virtue.MERCY, 1);
        k.cook(Stage.RIPE);
        k.same(0, k.left(ash, 8), "ash goes in");
        k.same(List.of(Virtue.LIGHTNESS), k.pot().virtues(), "ash takes the last measure");
        k.same(Stage.STEEPING, k.pot().stage(), "and the ripening begins again");
        k.left(ash, 8);
        k.check(k.state().is(Blocks.WATER_CAULDRON) && k.water() == 3, "ash on the only measure should leave plain water, left " + k.state());
        k.measures(Virtue.LIGHT, 2);
        k.measures(Virtue.DARK, 1);
        k.same(List.of(Virtue.LIGHT), k.pot().virtues(), "dark takes one light with it");
        k.measures(Virtue.DARK, 1);
        k.check(k.state().is(Blocks.WATER_CAULDRON), "and the other, and leaves plain water");
    }

    /** What a player throws in goes in. What falls in from anything else, a dropper's or a dead creature's, doesn't, and a hopper finds nothing to fill. */
    private static void thrown(Kit k, ServerPlayer p) {
        k.fresh(Blocks.CAMPFIRE);
        Vec3 in = Vec3.atBottomCenterOf(k.pos).add(0, 0.5, 0);
        ItemEntity fell = new ItemEntity(k.level, in.x, in.y, in.z, new ItemStack(Items.FEATHER, 8), 0, 0, 0);
        k.level.addFreshEntity(fell);
        for (int i = 0; i < 4; i++) net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.tick.EntityTickEvent.Post(tickTo(fell, i)));
        k.check(k.state().is(Blocks.WATER_CAULDRON) && !fell.isRemoved() && fell.getItem().getCount() == 8, "what nobody threw should lie in the water");
        fell.discard();
        ItemEntity thrown = p.drop(new ItemStack(Items.FEATHER, 12), true, net.minecraft.util.Prediction.SERVER_ONLY);
        thrown.setPos(in);
        for (int i = 0; i < 2; i++) net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.tick.EntityTickEvent.Post(tickTo(thrown, i)));
        k.same(List.of(Virtue.LIGHTNESS), k.pot().virtues(), "thrown feathers");
        k.check(thrown.getItem().getCount() == 4 && thrown.getY() > k.pos.getY() + 1, "the four left over should come back out");
        k.check(HopperBlockEntity.getContainerAt(k.level, k.pos) == null && k.level.getCapability(net.neoforged.neoforge.capabilities.Capabilities.Item.BLOCK, k.pos, Direction.UP) == null, "a hopper should find nothing to fill");
    }

    private static ItemEntity tickTo(ItemEntity e, int n) {
        e.tickCount = n;
        return e;
    }

    // ---- Ripening ----

    /** Tick by tick over a campfire, the times in the spec. */
    private static void ripens(Kit k, ServerPlayer p) {
        k.fresh(Blocks.CAMPFIRE);
        k.measures(Virtue.LIGHTNESS, 1);
        int[] ends = {100, 400, 600, 680, 980};
        Stage[] stages = Stage.values();
        int at = 0;
        for (int i = 0; i < ends.length; i++) {
            k.tick(ends[i] - 1 - at);
            k.same(stages[i], k.pot().stage(), (ends[i] - 1) + " ticks");
            k.same(stages[i] == Stage.BRIGHT, k.state().getValue(PotBlock.BRIGHT), "giving light at " + stages[i]);
            k.tick(1);
            at = ends[i];
            k.same(stages[i + 1], k.pot().stage(), ends[i] + " ticks");
        }
        k.check(!k.state().getValue(PotBlock.BRIGHT) && Alchemy.POT.get().defaultBlockState().setValue(PotBlock.BRIGHT, true).getLightEmission() > 0, "only a bright pot gives light");
        // Each further measure takes five seconds more, and starts it again.
        k.fresh(Blocks.CAMPFIRE);
        k.measures(Virtue.LIGHTNESS, 1);
        k.tick(300);
        k.measures(Virtue.LIGHTNESS, 2);
        k.same(Stage.STEEPING, k.pot().stage(), "a new measure starts it again");
        k.tick(599);
        k.same(Stage.THIN, k.pot().stage(), "three measures at 599");
        k.tick(1);
        k.same(Stage.RIPE, k.pot().stage(), "three measures at 600");
        // Over lava: 40 ticks to catch it bright, and no fewer however often it's returned.
        for (int returns = 0; returns <= 3; returns++) {
            Ripening.Times t = Ripening.times(1, returns);
            double cook = t.ripe();
            int n = 0;
            while (t.at(cook) == Stage.BRIGHT) {
                cook += t.speed(Heat.MARTIAL, cook);
                n++;
            }
            k.check(n == 40 || n == 41, "bright over lava, returned " + returns + " times, lasts " + n);
            k.check(t.bright() - t.ripe() >= 40, "bright over a campfire, returned " + returns + " times");
        }
        // The note climbs, tops out bright, then falls.
        Ripening.Times t = Ripening.times(1, 0);
        k.check(Ripening.note(t, 110) < Ripening.note(t, 390) && Ripening.note(t, 390) < Ripening.note(t, 500) && Ripening.note(t, 500) < Ripening.note(t, 640) && Ripening.note(t, 900) < Ripening.note(t, 700), "the note should climb and then fall");
        // And the colour tells the stages apart.
        k.fresh(Blocks.CAMPFIRE);
        k.measures(Virtue.FIRE, 1);
        java.util.Set<Integer> colours = new java.util.HashSet<>();
        for (Stage s : stages) {
            k.cook(s);
            colours.add(k.pot().colour(0x3F76E4));
        }
        k.same(6, colours.size(), "colours for six stages");
        // So does the steam, for whoever can't see into it, for every virtue.
        for (Virtue v : Virtue.values()) {
            k.fresh(Blocks.CAMPFIRE);
            k.measures(v, 1);
            k.same(6L, java.util.Arrays.stream(stages).map(s -> java.util.Optional.ofNullable(k.pot().steam(s))).distinct().count(), "columns of steam for six stages of " + v);
        }
    }

    private static void qualities(Kit k, ServerPlayer p) {
        record Want(Block fire, Stage stage, Quality quality, String does, String name) {}
        for (Want w : List.of(new Want(Blocks.CAMPFIRE, Stage.THIN, Quality.THIN, "slow_falling:1:1800", "Thin Draught of Lightness I"),
                new Want(Blocks.CAMPFIRE, Stage.BRIGHT, Quality.BRIGHT, "slow_falling:1:5400", "Bright Draught of Lightness I"),
                new Want(Blocks.LAVA, Stage.BRIGHT, Quality.FIERCE, "slow_falling:1:7200", "Bright Draught of Lightness I"),
                new Want(Blocks.LAVA, Stage.RIPE, Quality.RIPE, "slow_falling:1:3600", "Draught of Lightness I"),
                new Want(Blocks.CAMPFIRE, Stage.TURNING, Quality.SCORCHED, "slow_falling:1:1800", "Thin Draught of Lightness I"),
                new Want(Blocks.CAMPFIRE, Stage.DROSS, Quality.DROSS, "nausea:1:100", "Dross"))) {
            k.fresh(w.fire);
            k.measures(Virtue.LIGHTNESS, 1);
            k.cook(w.stage);
            ItemStack d = k.bottle();
            k.check(d.has(Alchemy.BREW), "a bottle at " + w.stage + " should be filled");
            k.same(w.quality, d.get(Alchemy.BREW).quality(), "drawn " + w.stage);
            k.same(w.does, told(d), "what it does, drawn " + w.stage);
            k.same(w.name, d.getHoverName().getString(), "its name, drawn " + w.stage);
        }
    }

    // ---- What they do ----

    private static void gifts(Kit k, ServerPlayer p) {
        Map<Virtue, List<String>> want = Map.of(
                Virtue.LIGHTNESS, List.of("slow_falling:1:3600", "slow_falling:1:3600 jump_boost:1:3600", "slow_falling:1:3600 jump_boost:2:3600"),
                Virtue.LIGHT, List.of("shining:1:3600", "shining:2:3600", "shining:3:3600"),
                Virtue.DARK, List.of("unnoticed:1:3600", "unnoticed:2:3600", "unnoticed:3:3600"),
                Virtue.FIRE, List.of("fire_resistance:1:3600", "fire_resistance:1:3600 live_coals:1:3600", "fire_resistance:1:3600 live_coals:2:3600"),
                Virtue.MERCY, List.of("regeneration:1:400", "regeneration:2:400", "regeneration:2:800"),
                Virtue.HARDNESS, List.of("resistance:1:3600", "resistance:1:3600 steadfast:1:3600", "resistance:2:3600 steadfast:1:3600"),
                Virtue.SIGHT, List.of("night_vision:1:3600", "night_vision:1:3600 keen_sight:1:3600", "night_vision:1:3600 keen_sight:2:3600"));
        for (Virtue v : Virtue.values()) for (int n = 1; n <= 3; n++) k.same(want.get(v).get(n - 1), told(k.brewed(v, n, false)), v + " " + n + " drunk");
        // Two virtues in one bottle, the same whichever went in first.
        k.fresh(Blocks.CAMPFIRE);
        k.measures(Virtue.MERCY, 1);
        k.measures(Virtue.HARDNESS, 2);
        k.cook(Stage.RIPE);
        ItemStack d = k.bottle();
        k.same("resistance:1:3600 steadfast:1:3600 regeneration:1:400", told(d), "hardness and mercy");
        k.same("Draught: Hardness II, Mercy I", d.getHoverName().getString(), "its name");
    }

    private static void giftsWork(Kit k, ServerPlayer p) {
        Mob zombie = k.helper.spawnWithNoFreeWill(EntityTypes.ZOMBIE, new BlockPos(2, 1, 2));
        double plain = p.getVisibilityPercent(k.level, zombie);
        k.drink(k.brewed(Virtue.DARK, 3, false));
        k.check(Math.abs(p.getVisibilityPercent(k.level, zombie) - plain * 0.2) < 1e-6, "Unnoticed III should be seen from a fifth as far");
        p.removeAllEffects();
        k.drink(k.brewed(Virtue.FIRE, 2, false));
        p.setInvulnerableTime(0);
        p.hurtServer(k.level, p.damageSources().mobAttack(zombie), 1);
        k.check(zombie.getRemainingFireTicks() > 0, "Live Coals should light what strikes you");
        p.removeAllEffects();
        k.drink(k.brewed(Virtue.HARDNESS, 2, false));
        k.same(0.5, p.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE), "Steadfast");
        p.removeAllEffects();
        k.drink(k.brewed(Virtue.SIGHT, 2, false));
        k.check(!Scent.knows(p, zombie), "Keen Sight has nothing to add about what's plain to see");
        zombie.setInvisible(true);
        k.check(Scent.knows(p, zombie), "Keen Sight should see the unseen");
        p.removeAllEffects();
        k.check(!Scent.knows(p, zombie), "and only while it lasts");
        zombie.discard();
    }

    private static void hurts(Kit k, ServerPlayer p) {
        Map<Virtue, String> id = Map.of(Virtue.LIGHTNESS, "lifted", Virtue.LIGHT, "daylit", Virtue.DARK, "blinded", Virtue.FIRE, "alight", Virtue.MERCY, "mercy", Virtue.HARDNESS, "stiff", Virtue.SIGHT, "seen");
        Map<Virtue, int[]> secs = Map.of(Virtue.LIGHTNESS, new int[] {2, 3, 4}, Virtue.LIGHT, new int[] {10, 20, 30}, Virtue.DARK, new int[] {10, 15, 20}, Virtue.FIRE, new int[] {6, 10, 15},
                Virtue.HARDNESS, new int[] {10, 15, 20}, Virtue.SIGHT, new int[] {30, 60, 120});
        for (Virtue v : Virtue.values()) for (int n = 1; n <= 3; n++) {
            ItemStack f = k.brewed(v, n, true);
            k.check(f.is(Items.SPLASH_POTION), "gunpowder should make a flask");
            k.same(id.get(v) + ":" + n + ":" + (v == Virtue.MERCY ? 1 : secs.get(v)[n - 1] * 20), told(f), v + " " + n + " thrown");
        }
    }

    private static void hurtsWork(Kit k, ServerPlayer p) {
        Consumer<LivingEntity> gone = LivingEntity::discard;
        java.util.function.Function<EntityType<? extends Mob>, Mob> spawn = type -> k.helper.spawnWithNoFreeWill(type, new BlockPos(2, 1, 2));
        // The player stands well out of a splash's reach.
        Vec3 stood = p.position();
        ItemStack lifts = k.brewed(Virtue.LIGHTNESS, 1, true), light = k.brewed(Virtue.LIGHT, 1, true), dark = k.brewed(Virtue.DARK, 1, true), fire = k.brewed(Virtue.FIRE, 2, true), mercy = k.brewed(Virtue.MERCY, 1, true),
                hard = k.brewed(Virtue.HARDNESS, 2, true), sight = k.brewed(Virtue.SIGHT, 1, true);
        k.clear();
        p.snapTo(stood.add(0, 0, -12));
        Mob a = spawn.apply(EntityTypes.ZOMBIE);
        k.splash(lifts, a);
        k.check(a.hasEffect(AlchemyEffects.LIFTED) && a.hasEffect(MobEffects.LEVITATION), "Lifted should lift, has " + a.getActiveEffects());
        gone.accept(a);
        Mob b = spawn.apply(EntityTypes.COW);
        k.splash(light, b);
        k.check(b.hasEffect(MobEffects.GLOWING) && b.hasEffect(AlchemyEffects.DAYLIT), "Daylit should show them");
        AlchemyEffects.DAYLIT.get().applyEffectTick(k.level, b, 0);
        k.check(b.getRemainingFireTicks() <= 0, "Daylit should not burn the living");
        gone.accept(b);
        Mob c = spawn.apply(EntityTypes.ZOMBIE);
        AlchemyEffects.DAYLIT.get().applyEffectTick(k.level, c, 0);
        k.check(c.getRemainingFireTicks() > 0, "Daylit should burn the undead");
        c.clearFire();
        c.setTarget(p);
        double saw = p.getVisibilityPercent(k.level, c);
        k.splash(dark, c);
        k.check(c.getTarget() == null, "Blinded should lose its target");
        k.check(Math.abs(p.getVisibilityPercent(k.level, c) - saw * 0.4) < 1e-6, "Blinded should see less than half as far");
        gone.accept(c);
        Mob d = spawn.apply(EntityTypes.COW);
        k.splash(fire, d);
        k.check(d.getRemainingFireTicks() > 100, "Alight II should burn for about ten seconds, burns " + d.getRemainingFireTicks());
        gone.accept(d);
        Mob e = spawn.apply(EntityTypes.COW);
        double speed = e.getAttributeValue(Attributes.MOVEMENT_SPEED);
        k.splash(hard, e);
        k.check(Math.abs(e.getAttributeValue(Attributes.MOVEMENT_SPEED) - speed * 0.7) < 1e-6, "Stiff II should slow by 30%");
        e.setHealth(1);
        k.splash(mercy, e);
        k.check(e.getHealth() > 2.5f, "Mercy should heal the living, has " + e.getHealth());
        gone.accept(e);
        Mob f = spawn.apply(EntityTypes.ZOMBIE);
        k.splash(mercy.copy(), f);
        k.check(f.getHealth() < f.getMaxHealth() - 1.5f, "Mercy should hurt the undead, has " + f.getHealth());
        gone.accept(f);
        Mob g = spawn.apply(EntityTypes.COW);
        k.splash(sight, g);
        k.check(g.hasEffect(MobEffects.GLOWING) && g.isCurrentlyGlowing(), "Seen should show them to everybody");
        gone.accept(g);
        // A boss feels fire one strength lower, and stiffness not at all.
        Mob boss = spawn.apply(EntityTypes.ELDER_GUARDIAN);
        k.splash(hard, boss);
        k.check(!boss.hasEffect(AlchemyEffects.STIFF), "a boss should not stiffen");
        boss.addEffect(new MobEffectInstance(AlchemyEffects.ALIGHT, 200, 1));
        k.check(boss.hasEffect(AlchemyEffects.ALIGHT) && boss.getEffect(AlchemyEffects.ALIGHT).getAmplifier() == 0 && boss.getEffect(AlchemyEffects.ALIGHT).getDuration() == 120, "a boss should be Alight one strength lower, is " + boss.getEffect(AlchemyEffects.ALIGHT));
        boss.removeAllEffects();
        boss.addEffect(new MobEffectInstance(AlchemyEffects.ALIGHT, 120, 0));
        k.check(!boss.hasEffect(AlchemyEffects.ALIGHT), "and not at all at I");
        gone.accept(boss);
        // A player is blind for half as long.
        k.splash(dark, p);
        MobEffectInstance blind = p.getEffect(MobEffects.BLINDNESS);
        k.check(blind != null && blind.getDuration() <= 100 && blind.getDuration() > 20, "a player should be blind for 5 seconds at most, " + blind);
        p.snapTo(stood);
    }

    private static void shining(Kit k, ServerPlayer p) {
        java.util.function.Function<BlockPos, Integer> lit = at -> k.level.getBlockState(at).is(Alchemy.SHINING_LIGHT.get()) ? k.level.getBlockState(at).getValue(ShiningBlock.LIGHT) : 0;
        Runnable tick = () -> net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(p));
        ItemStack d = k.brewed(Virtue.LIGHT, 2, false);
        k.clear();
        k.drink(d);
        tick.run();
        BlockPos one = BlockPos.containing(p.getEyePosition());
        k.same(12, lit.apply(one), "light round somebody Shining II");
        p.snapTo(p.position().add(1, 0, 0));
        tick.run();
        BlockPos two = BlockPos.containing(p.getEyePosition());
        k.check(lit.apply(two) == 12 && k.level.getBlockState(one).isAir() && lit.apply(one) == 0, "the light should go along");
        p.removeAllEffects();
        tick.run();
        k.same(0, lit.apply(two), "light left behind");
    }

    private static void flasks(Kit k, ServerPlayer p) {
        ItemStack f = k.brewed(Virtue.DARK, 1, true);
        k.same("Flask of Dark I", f.getHoverName().getString(), "a flask's name");
        k.fresh(Blocks.CAMPFIRE);
        k.same(1, k.left(Items.GUNPOWDER, 2), "one gunpowder goes in");
        k.same(1, k.left(Items.GUNPOWDER, 1), "and never a second");
        // Arrows, eight to a dose, before or without gunpowder.
        k.fresh(Blocks.CAMPFIRE);
        k.measures(Virtue.DARK, 1);
        k.same(20, k.left(Items.ARROW, 20), "arrows while it steeps");
        k.cook(Stage.RIPE);
        p.getInventory().clearContent();
        k.same(12, k.left(Items.ARROW, 20), "arrows left of twenty");
        ItemStack tipped = ItemStack.EMPTY;
        for (ItemStack s : p.getInventory()) if (s.is(Items.TIPPED_ARROW)) tipped = s;
        k.same(8, tipped.getCount(), "tipped arrows");
        k.same(2, k.water(), "the level after");
        k.same("Arrow of Dark I", tipped.getHoverName().getString(), "an arrow's name");
        k.same("Brewed by " + p.getGameProfile().name(), tipped.get(DataComponents.LORE).lines().getFirst().getString(), "whose it is");
        k.same("blinded:1:50", told(tipped), "what it does, for a quarter of a flask's time");
        k.same(1f, tipped.get(DataComponents.POTION_DURATION_SCALE), "how much of that time reaches its target");
        // One loosed at something does it, for a quarter as long.
        Mob cow = k.helper.spawnWithNoFreeWill(EntityTypes.COW, new BlockPos(2, 1, 2));
        tipped.get(DataComponents.POTION_CONTENTS).forEachEffect(e -> cow.addEffect(e), tipped.get(DataComponents.POTION_DURATION_SCALE));
        k.same(50, cow.getEffect(AlchemyEffects.BLINDED).getDuration(), "ticks blinded by an arrow");
        // Mercy has no length to carry: an arrow of it heals once, by a quarter of a flask's.
        k.fresh(Blocks.CAMPFIRE);
        k.measures(Virtue.MERCY, 3);
        k.cook(Stage.RIPE);
        p.getInventory().clearContent();
        ItemStack kind = k.click(new ItemStack(Items.ARROW, 1));
        if (kind.isEmpty()) for (ItemStack s : p.getInventory()) if (s.is(Items.TIPPED_ARROW)) kind = s;
        cow.setHealth(1);
        kind.get(DataComponents.POTION_CONTENTS).forEachEffect(e -> cow.addEffect(e), kind.get(DataComponents.POTION_DURATION_SCALE));
        for (int i = 0; i < 5; i++) cow.tick();
        k.same(4f, cow.getHealth(), "health after an arrow of Mercy III");
        cow.discard();
    }

    // ---- Blood ----

    private static ItemStack prick(Kit k, LivingEntity from) {
        k.p.getPersistentData().remove("darktorch_pricked_at");
        k.p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.GLASS_BOTTLE));
        k.p.interactOn(from, InteractionHand.MAIN_HAND, from.position());
        return k.p.getMainHandItem();
    }

    private static void blood(Kit k, ServerPlayer p) {
        List<LivingEntity> made = new ArrayList<>();
        java.util.function.Function<EntityType<? extends Mob>, Mob> spawn = type -> {
            Mob m = k.helper.spawnWithNoFreeWill(type, new BlockPos(2, 1, 2));
            made.add(m);
            return m;
        };
        Mob zombie = spawn.apply(EntityTypes.ZOMBIE);
        float had = zombie.getHealth();
        ItemStack z = prick(k, zombie);
        k.check(z.is(Alchemy.PHIAL.get()), "a bottle should draw blood, holds " + z);
        k.check(zombie.getHealth() < had && zombie.getHealth() >= had - 1, "it should cost the creature half a heart, cost " + (had - zombie.getHealth()));
        k.same("Phial of Blood: the Shambling Dead", z.getHoverName().getString(), "its name");
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.GLASS_BOTTLE));
        p.interactOn(zombie, InteractionHand.MAIN_HAND, zombie.position());
        k.check(p.getMainHandItem().is(Items.GLASS_BOTTLE), "a second draw straight away should fail");
        k.check(ItemStack.isSameItemSameComponents(z, prick(k, spawn.apply(EntityTypes.HUSK))), "a husk's blood should stack with a zombie's");
        k.same("Phial of Marrow: the Walking Bones", prick(k, spawn.apply(EntityTypes.SKELETON)).getHoverName().getString(), "a skeleton's");
        k.same("Phial of Blood: Cow", prick(k, spawn.apply(EntityTypes.COW)).getHoverName().getString(), "a cow's");
        ServerPlayer other = player(k.helper);
        try {
            k.check(prick(k, other).is(Items.GLASS_BOTTLE), "a player can't be pricked yet");
            Blood boss = prick(k, spawn.apply(EntityTypes.ELDER_GUARDIAN)).get(Alchemy.BLOOD);
            k.check(boss != null && boss.worksFor(p) && !boss.worksFor(other), "a boss's blood should work only for whoever drew it");
        } finally {
            k.level.getServer().getPlayerList().remove(other);
        }
        made.forEach(LivingEntity::discard);
        // In the pot: it goes with Sight and nothing else, and not with gunpowder.
        k.fresh(Blocks.CAMPFIRE);
        k.measures(Virtue.MERCY, 1);
        k.same(1, k.click(z.copyWithCount(1)).getCount(), "blood with nothing to see by");
        k.fresh(Blocks.CAMPFIRE);
        k.same(0, k.click(z.copyWithCount(1)).getCount(), "blood goes in first");
        k.same(1, k.click(z.copyWithCount(1)).getCount(), "never twice");
        k.same(1, k.left(Items.GUNPOWDER, 1), "gunpowder after blood");
        k.same(8, k.left(Items.BREAD, 8), "bread before there's Sight");
        k.measures(Virtue.SIGHT, 2);
        k.cook(Stage.RIPE);
        k.same(8, k.left(Items.ARROW, 8), "arrows in a brew with blood");
        ItemStack d = k.bottle();
        k.same("scent:2:3600", told(d), "Sight with blood in it");
        k.same("Scent of the Shambling Dead II", d.getHoverName().getString(), "its name");
    }

    private static void scent(Kit k, ServerPlayer p) {
        ItemStack phial = PhialItem.of(new Blood(DarkTorchMod.id("kin/dead"), java.util.Optional.empty()));
        k.fresh(Blocks.CAMPFIRE);
        k.click(phial);
        k.measures(Virtue.SIGHT, 1);
        k.cook(Stage.RIPE);
        ItemStack d = k.bottle();
        Mob zombie = k.helper.spawnWithNoFreeWill(EntityTypes.ZOMBIE, new BlockPos(2, 1, 2)), cow = k.helper.spawnWithNoFreeWill(EntityTypes.COW, new BlockPos(2, 1, 0));
        ServerPlayer other = player(k.helper);
        try {
            k.check(!Scent.knows(p, zombie), "nobody smells anything yet");
            k.drink(d);
            k.check(Scent.knows(p, zombie), "the drinker should know the dead");
            k.check(!Scent.knows(p, cow), "and nothing else");
            k.check(!Scent.knows(other, zombie) && Scent.of(other).isEmpty(), "and nobody else should");
            k.check(!zombie.isCurrentlyGlowing(), "the server should not light it up for everybody");
            zombie.snapTo(p.position().add(33, 0, 0));
            k.check(!Scent.knows(p, zombie), "past 32 blocks it should be lost");
            p.removeEffect(AlchemyEffects.SCENT);
            k.check(Scent.of(p).isEmpty(), "whose it was goes when it ends");
        } finally {
            k.level.getServer().getPlayerList().remove(other);
            zombie.discard();
            cow.discard();
        }
    }

    // ---- Returning ----

    private static void returns(Kit k, ServerPlayer p) {
        ItemStack d = k.brewed(Virtue.LIGHTNESS, 1, false);
        int[] lasts = {3600, 9600, 24000, 72000};
        String[] said = {"", "Once returned.", "Twice returned.", "Thrice returned."};
        for (int n = 1; n <= 3; n++) {
            k.level.setBlockAndUpdate(k.pos, Blocks.CAULDRON.defaultBlockState());
            k.check(k.click(d.copy()).is(Items.GLASS_BOTTLE) && k.water() == 1 && k.pot().isReturned(), "a draught should pour back into an empty cauldron");
            // Thought better of, it comes back as it was.
            k.check(ItemStack.matches(d, k.bottle()) && k.state().is(Blocks.CAULDRON), "until anything goes in with it, a bottle should take it back");
            k.click(d.copy());
            k.same(8, k.left(Items.BREAD, 8), "another virtue into a returned brew");
            k.measures(Virtue.LIGHTNESS, 1);
            k.same(8, k.left(Items.FEATHER, 8), "more than its own charge");
            k.check(k.pot().times().thin() < Ripening.times(1, n - 1).thin(), "each return should ripen sooner");
            k.cook(Stage.RIPE);
            d = k.bottle();
            k.same("slow_falling:1:" + lasts[n], told(d), "returned " + n + " times");
            k.same("Draught of Lightness I", d.getHoverName().getString(), "its name");
            k.same(said[n], d.get(DataComponents.LORE).lines().getFirst().getString(), "told under it");
        }
        k.level.setBlockAndUpdate(k.pos, Blocks.CAULDRON.defaultBlockState());
        k.check(k.click(d.copy()).is(Items.POTION) && k.state().is(Blocks.CAULDRON), "a fourth return should be refused");
        // Three of the same go back together; a different one doesn't.
        ItemStack same = k.brewed(Virtue.LIGHTNESS, 1, false), not = k.brewed(Virtue.MERCY, 1, false);
        k.level.setBlockAndUpdate(k.pos, Blocks.CAULDRON.defaultBlockState());
        k.click(same.copy());
        k.check(k.click(not.copy()).is(Items.POTION) && k.water() == 1, "a different draught should be refused");
        k.click(same.copy());
        k.click(same.copy());
        k.same(3, k.water(), "three draughts poured back");
        k.check(k.click(same.copy()).is(Items.POTION), "and no more");
        // Left too long at any return, the whole of it is lost.
        k.measures(Virtue.LIGHTNESS, 1);
        k.cook(Stage.DROSS);
        k.same(Quality.DROSS, k.bottle().get(Alchemy.BREW).quality(), "a returned brew left too long");
    }

    /** As many doses out as draughts poured in, whatever the cauldron held before: water, or anything lying in it, would be draughts for nothing. */
    private static void poured(Kit k, ServerPlayer p) {
        ItemStack d = k.brewed(Virtue.LIGHTNESS, 1, false);
        k.fresh(Blocks.CAMPFIRE);
        k.check(ItemStack.matches(d, k.click(d.copy())) && k.state().is(Blocks.WATER_CAULDRON) && k.water() == 3, "a draught into plain water should stay in the hand");
        k.left(Items.FEATHER, 1);
        k.check(ItemStack.matches(d, k.click(d.copy())) && !k.pot().isReturned() && k.water() == 3, "into a full pot with one feather loose");
        k.fresh(Blocks.CAMPFIRE);
        k.left(Items.GUNPOWDER, 1);
        k.check(ItemStack.matches(d, k.click(d.copy())) && !k.pot().isReturned(), "into a pot with gunpowder in it");
        k.fresh(Blocks.CAMPFIRE);
        k.measures(Virtue.LIGHTNESS, 1);
        k.check(ItemStack.matches(d, k.click(d.copy())) && !k.pot().isReturned(), "into a brew");
        k.fresh(Blocks.STONE);
        k.level.setBlockAndUpdate(k.pos, Blocks.CAULDRON.defaultBlockState());
        k.check(ItemStack.matches(d, k.click(d.copy())) && k.state().is(Blocks.CAULDRON), "into a cold cauldron");
        for (int n = 1; n <= 3; n++) {
            k.fire(Blocks.CAMPFIRE);
            k.level.setBlockAndUpdate(k.pos, Blocks.CAULDRON.defaultBlockState());
            for (int i = 1; i <= n; i++) {
                k.check(k.click(d.copy()).is(Items.GLASS_BOTTLE), "draught " + i + " should go in");
                k.same(i, k.water(), "the level after so many");
            }
            k.measures(Virtue.LIGHTNESS, 1);
            k.cook(Stage.RIPE);
            int out = 0;
            while (k.state().is(Alchemy.POT.get()) && out < 9) {
                k.check(k.bottle().is(Items.POTION), "a dose should come out");
                out++;
            }
            k.same(n, out, "doses out for so many draughts in");
        }
        // Mercy's gift is short on purpose, and a return adds less to it.
        ItemStack mercy = k.brewed(Virtue.MERCY, 1, false);
        int[] lasts = {400, 600, 800, 1200};
        for (int n = 1; n <= 3; n++) {
            k.level.setBlockAndUpdate(k.pos, Blocks.CAULDRON.defaultBlockState());
            k.click(mercy.copy());
            k.measures(Virtue.MERCY, 1);
            k.cook(Stage.RIPE);
            mercy = k.bottle();
            k.same("regeneration:1:" + lasts[n], told(mercy), "Mercy returned " + n + " times");
        }
    }

    // ---- A receipt ----

    private static void receipt(Kit k, ServerPlayer p) {
        Item blossom = net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(DarkTorchMod.id("mercy_blossom")), balm = net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(Alchemy.BALM);
        p.getInventory().clearContent();
        k.fresh(Blocks.CAMPFIRE);
        k.measures(Virtue.MERCY, 2);
        k.same(1, k.left(blossom, 1), "a blossom from somebody with no page");
        p.getInventory().setItem(20, new ItemStack(Alchemy.RECEIPT.get()));
        k.fresh(Blocks.CAMPFIRE);
        k.measures(Virtue.MERCY, 1);
        k.same(1, k.left(blossom, 1), "a blossom a step too soon");
        k.measures(Virtue.MERCY, 1);
        k.fire(Blocks.LAVA);
        k.same(1, k.left(blossom, 1), "a blossom over the wrong fire");
        k.fire(Blocks.CAMPFIRE);
        k.same(0, k.left(blossom, 1), "a blossom in its place");
        k.same(java.util.Optional.of(Alchemy.BALM), k.pot().work(), "what it's now making");
        k.same(8, k.left(Items.BREAD, 8), "anything after the last step");
        k.cook(Stage.THIN);
        k.check(k.bottle().is(Items.GLASS_BOTTLE), "a great work is never drawn thin");
        k.cook(Stage.RIPE);
        ItemStack got = k.bottle();
        k.check(got.is(balm) && got.getCount() == 1 && k.water() == 2, "ripe, it should give a Balm of Gilead, gave " + got);
        k.cook(Stage.BRIGHT);
        k.same(2, k.bottle().getCount(), "drawn bright, it gives one over");
        k.cook(Stage.BRIGHT);
        k.same(1, k.bottle().getCount(), "but only once");
        k.check(p.getInventory().getItem(20).is(Alchemy.RECEIPT.get()), "the page isn't used up");
        k.fresh(Blocks.CAMPFIRE);
        k.measures(Virtue.MERCY, 2);
        k.left(blossom, 1);
        k.cook(Stage.DROSS);
        ItemStack spoiled = k.bottle();
        k.same("Dross", spoiled.getHoverName().getString(), "a great work left too long");
        k.same("Brewed by " + p.getGameProfile().name(), spoiled.get(DataComponents.LORE).lines().getFirst().getString(), "whose it is");
    }

    private static void receiptLoot(Kit k, ServerPlayer p) {
        for (String t : List.of("chests/chesed_camp_barrel", "chests/chesed_hospice")) {
            var table = k.level.getServer().reloadableRegistries().getLootTable(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.LOOT_TABLE, DarkTorchMod.id(t)));
            var params = new net.minecraft.world.level.storage.loot.LootParams.Builder(k.level).withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, Vec3.atCenterOf(k.pos))
                    .create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.CHEST);
            int found = 0;
            for (int i = 0; i < 1000; i++) for (ItemStack s : table.getRandomItems(params)) if (s.is(Alchemy.RECEIPT.get())) {
                k.same(Alchemy.BALM, s.get(Alchemy.RECEIPT_OF), "what the page is for");
                found++;
            }
            k.check(found > 50 && found < 200, t + " gave " + found + " pages in 1000");
        }
    }

    // ---- Kept ----

    private static void kept(Kit k, ServerPlayer p) {
        k.fresh(Blocks.CAMPFIRE);
        k.measures(Virtue.SIGHT, 2);
        k.left(Items.FEATHER, 3);
        k.click(PhialItem.of(new Blood(DarkTorchMod.id("kin/dead"), java.util.Optional.empty())));
        k.cook(Stage.RIPE);
        PotBlockEntity was = k.pot();
        PotBlockEntity is = (PotBlockEntity) BlockEntity.loadStatic(k.pos, k.state(), was.saveWithFullMetadata(k.level.registryAccess()), k.level.registryAccess());
        k.same(was.virtues(), is.virtues(), "measures kept");
        k.same(was.blood(), is.blood(), "blood kept");
        k.same(3, is.looseOf(Items.FEATHER), "loose things kept");
        k.same(Stage.RIPE, is.stage(), "how far along it is, kept");
        k.same(p.getGameProfile().name(), is.tendedBy(), "who tended it, kept");
        // Broken, it's a cauldron.
        k.check(Block.getDrops(k.state(), k.level, k.pos, k.pot(), p, new ItemStack(Items.IRON_PICKAXE)).stream().anyMatch(s -> s.is(Items.CAULDRON)), "a broken pot should drop a cauldron");
    }

    // ---- What the cold play found (2 January 2027) ----

    private static final com.google.gson.JsonObject SOUNDS = json("sounds.json");

    private static com.google.gson.JsonObject json(String file) {
        try (var in = new java.io.InputStreamReader(AlchemyGameTests.class.getResourceAsStream("/assets/darktorch_alchemy/" + file), java.nio.charset.StandardCharsets.UTF_8)) {
            return com.google.gson.JsonParser.parseReader(in).getAsJsonObject();
        } catch (java.io.IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }

    /** The subtitles of everything heard at the pot while this runs: the pot's own in words, and the game's by their ids. Those with none are left out. */
    private static List<String> heard(Kit k, Runnable run) {
        List<String> out = new ArrayList<>();
        Consumer<net.neoforged.neoforge.event.PlayLevelSoundEvent.AtPosition> ear = e -> {
            if (e.getLevel() != k.level || !BlockPos.containing(e.getPosition()).equals(k.pos)) return;
            var id = e.getSound().value().location();
            if (!id.getNamespace().equals("darktorch_alchemy")) out.add(id.toString());
            else if (SOUNDS.getAsJsonObject(id.getPath()).has("subtitle")) out.add(Component.translatable(SOUNDS.getAsJsonObject(id.getPath()).get("subtitle").getAsString()).getString());
        };
        var bus = net.neoforged.neoforge.common.NeoForge.EVENT_BUS;
        bus.addListener(EventPriority.LOWEST, false, net.neoforged.neoforge.event.PlayLevelSoundEvent.AtPosition.class, ear);
        try {
            run.run();
        } finally {
            bus.unregister(ear);
        }
        return out;
    }

    private static Item mod(String id) {
        return net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(DarkTorchMod.id(id));
    }

    private static void subtitles(Kit k, ServerPlayer p) {
        BiConsumer<String, Runnable> says = (want, run) -> k.same(List.of(want), heard(k, run), "what's heard");
        k.fresh(Blocks.CAMPFIRE);
        says.accept("Pot hisses: not yet a measure", () -> k.left(Items.FEATHER, 3));
        says.accept("Pot gulps", () -> k.left(Items.FEATHER, 5));
        says.accept("Powder fizzes in the pot", () -> k.left(Items.GUNPOWDER, 1));
        says.accept("Pot spits it out", () -> k.left(Items.STICK, 1));
        says.accept("Nothing to draw yet", k::bottle);
        says.accept("Ash settles the pot", () -> k.left(mod("ash"), 8));
        k.fresh(Blocks.CAMPFIRE);
        k.measures(Virtue.LIGHT, 2);
        says.accept("Virtues cancel", () -> k.measures(Virtue.DARK, 1));
        k.measures(Virtue.LIGHT, 2);
        says.accept("Pot is full", () -> k.same(8, k.left(Items.FEATHER, 8), "a fourth measure"));
        says.accept("Pot is full", () -> k.same(2, k.left(Items.FEATHER, 2), "two feathers more"));
        says.accept("Pot spits it out", () -> k.left(Items.STICK, 1));
        k.cook(Stage.BRIGHT);
        says.accept("Pot rings bright", () -> k.tick(1));
        says.accept("minecraft:item.bottle.fill", k::bottle);
        says.accept("Pot is past adding to", () -> k.same(8, k.left(Items.FEATHER, 8), "feathers after a dose is drawn"));
        says.accept("Pot is past adding to", () -> k.same(1, k.left(Items.GUNPOWDER, 1), "gunpowder after a dose is drawn"));
        says.accept("Arrows dipped", () -> k.left(Items.ARROW, 8));
        // A receipt's own thing, and after it nothing more.
        p.getInventory().clearContent();
        p.getInventory().setItem(20, new ItemStack(Alchemy.RECEIPT.get()));
        k.fresh(Blocks.CAMPFIRE);
        k.measures(Virtue.MERCY, 2);
        says.accept("Page turns", () -> k.left(mod("mercy_blossom"), 1));
        says.accept("Pot is past adding to", () -> k.left(Items.BREAD, 8));
        p.getInventory().clearContent();
        // Thrown in, it's told the same way.
        k.fresh(Blocks.CAMPFIRE);
        k.measures(Virtue.LIGHTNESS, 3);
        ItemEntity thrown = p.drop(new ItemStack(Items.FEATHER, 8), true, net.minecraft.util.Prediction.SERVER_ONLY);
        thrown.setPos(Vec3.atBottomCenterOf(k.pos).add(0, 0.5, 0));
        says.accept("Pot is full", () -> net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.tick.EntityTickEvent.Post(tickTo(thrown, 0))));
        // Cooking, from first to last, with blood and without, it never makes a sound that says it's something else.
        for (boolean blood : new boolean[] {false, true}) {
            k.fresh(Blocks.CAMPFIRE);
            k.measures(Virtue.SIGHT, 1);
            if (blood) says.accept("Blood goes into the pot", () -> k.click(PhialItem.of(new Blood(DarkTorchMod.id("kin/dead"), java.util.Optional.empty()))));
            k.same(blood ? java.util.Set.of("Pot beats like a heart", "Pot rings bright", "Brew turns to dross", "Dross plops") : java.util.Set.of("Pot hums", "Pot rings bright", "Pot hums sourly", "Brew turns to dross", "Dross plops"),
                    new java.util.HashSet<>(heard(k, () -> k.tick(1100))), "all that's heard of a brew");
        }
        // Every sound has words for its subtitle.
        for (var e : SOUNDS.entrySet()) if (e.getValue().getAsJsonObject().has("subtitle")) {
            String key = e.getValue().getAsJsonObject().get("subtitle").getAsString();
            k.check(!Component.translatable(key).getString().equals(key), "no words for " + key);
        }
        k.same(SOUNDS.keySet(), net.minecraft.core.registries.BuiltInRegistries.SOUND_EVENT.keySet().stream().filter(i -> i.getNamespace().equals("darktorch_alchemy")).map(i -> i.getPath()).collect(Collectors.toSet()), "sounds registered");
    }

    /** Clicks the top of it, where a block would go, and says whether the click ends there. */
    private static boolean ends(Kit k, ItemStack stack) {
        k.p.setItemInHand(InteractionHand.MAIN_HAND, stack);
        return k.p.gameMode.useItemOn(k.p, k.level, stack, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(k.pos).add(0, 0.5, 0), Direction.UP, k.pos, false)).consumesAction();
    }

    private static void refused(Kit k, ServerPlayer p) {
        p.getFoodData().setFoodLevel(5);
        // The test's own lid is in the way of anything put on top.
        BlockState lid = k.level.getBlockState(k.pos.above());
        k.level.setBlockAndUpdate(k.pos.above(), Blocks.AIR.defaultBlockState());
        for (boolean brew : new boolean[] {false, true}) {
            k.fresh(Blocks.CAMPFIRE);
            if (brew) k.measures(Virtue.LIGHTNESS, 1);
            for (ItemStack s : List.of(new ItemStack(Items.STRING, 8), new ItemStack(Items.ROTTEN_FLESH, 8), new ItemStack(Items.POTATO, 8), new ItemStack(Items.APPLE, 2), new ItemStack(Items.STICK), new ItemStack(Items.DIRT, 3),
                    new ItemStack(Items.FLINT_AND_STEEL), new ItemStack(Items.IRON_SWORD), new ItemStack(Items.ARROW, 4), new ItemStack(Items.SHULKER_BOX), new ItemStack(Items.LEATHER_HELMET),
                    PotionContents.createItemStack(Items.POTION, net.minecraft.world.item.alchemy.Potions.HEALING), PotionContents.createItemStack(Items.POTION, net.minecraft.world.item.alchemy.Potions.WATER))) {
                ItemStack was = s.copy();
                BlockState stood = k.state();
                boolean[] ended = {false};
                List<String> heard = heard(k, () -> ended[0] = ends(k, s));
                // An arrow in a brew is only too soon.
                k.same(List.of(brew && s.is(Items.ARROW) ? "Nothing to draw yet" : "Pot spits it out"), heard, "what's heard of " + was);
                k.check(ended[0], "a click with " + was + " should end at the pot");
                k.check(ItemStack.matches(was, p.getMainHandItem()), was + " should stay in the hand, which holds " + p.getMainHandItem());
                k.check(k.level.getBlockState(k.pos.above()).isAir() && k.state().equals(stood), was + " should change nothing there");
                k.check(!p.isUsingItem(), was + " should not be eaten or drunk");
            }
        }
        // Sneaking, somebody can still build against it.
        for (boolean brew : new boolean[] {false, true}) {
            k.fresh(Blocks.CAMPFIRE);
            if (brew) k.measures(Virtue.LIGHTNESS, 1);
            p.setShiftKeyDown(true);
            ends(k, new ItemStack(Items.DIRT, 3));
            p.setShiftKeyDown(false);
            k.check(k.level.getBlockState(k.pos.above()).is(Blocks.DIRT) && p.getMainHandItem().getCount() == 2, "a sneaking player should put dirt on top of it");
            k.level.setBlockAndUpdate(k.pos.above(), Blocks.AIR.defaultBlockState());
        }
        // And what the game does with plain water in a cauldron, it still does over a fire.
        k.fresh(Blocks.CAMPFIRE);
        k.check(ends(k, new ItemStack(Items.GLASS_BOTTLE)) && p.getMainHandItem().is(Items.POTION) && k.water() == 2, "a bottle should fill with plain water");
        k.check(ends(k, PotionContents.createItemStack(Items.POTION, net.minecraft.world.item.alchemy.Potions.WATER)) && p.getMainHandItem().is(Items.GLASS_BOTTLE) && k.water() == 3, "and a bottle of water go back");
        k.check(ends(k, new ItemStack(Items.BUCKET)) && p.getMainHandItem().is(Items.WATER_BUCKET) && k.state().is(Blocks.CAULDRON), "a bucket should take it all");
        k.level.setBlockAndUpdate(k.pos.above(), lid);
    }

    /** One dose of a brew already in the pot, on one arrow. */
    private static ItemStack dipped(Kit k) {
        k.p.getInventory().clearContent();
        ItemStack held = k.click(new ItemStack(Items.ARROW));
        if (held.is(Items.TIPPED_ARROW)) return held;
        for (ItemStack s : k.p.getInventory()) if (s.is(Items.TIPPED_ARROW)) return s;
        throw k.helper.assertionException(Component.literal("an arrow should be dipped"));
    }

    private static void names(Kit k, ServerPlayer p) {
        k.fresh(Blocks.CAMPFIRE);
        k.measures(Virtue.LIGHTNESS, 2);
        k.measures(Virtue.HARDNESS, 1);
        k.cook(Stage.BRIGHT);
        k.same("Bright Draught: Lightness II, Hardness I", k.bottle().getHoverName().getString(), "a bright one of two virtues");
        k.fresh(Blocks.CAMPFIRE);
        k.measures(Virtue.FIRE, 2);
        k.measures(Virtue.DARK, 1);
        k.cook(Stage.THIN);
        k.same("Thin Arrow: Fire II, Dark I", dipped(k).getHoverName().getString(), "a thin arrow of two");
        k.same("Thin Draught: Fire II, Dark I", k.bottle().getHoverName().getString(), "a thin draught of two");
        k.fresh(Blocks.CAMPFIRE);
        k.measures(Virtue.FIRE, 2);
        k.measures(Virtue.DARK, 1);
        k.left(Items.GUNPOWDER, 1);
        k.cook(Stage.THIN);
        k.same("Thin Flask: Fire II, Dark I", k.bottle().getHoverName().getString(), "a thin flask of two");
        k.fresh(Blocks.CAMPFIRE);
        k.measures(Virtue.LIGHTNESS, 3);
        k.cook(Stage.BRIGHT);
        k.same("Bright Draught of Lightness III", k.bottle().getHoverName().getString(), "one virtue");
    }

    private static List<String> lore(ItemStack s) {
        return s.get(DataComponents.LORE).lines().stream().map(Component::getString).toList();
    }

    private static void why(Kit k, ServerPlayer p) {
        String by = "Brewed by " + p.getGameProfile().name();
        Map<Stage, List<String>> want = Map.of(Stage.THIN, List.of("Raw: drawn too soon.", by), Stage.RIPE, List.of(by), Stage.BRIGHT, List.of(by), Stage.TURNING, List.of("Scorched: left on the fire too long.", by));
        for (var w : want.entrySet()) {
            k.fresh(Blocks.CAMPFIRE);
            k.measures(Virtue.FIRE, 1);
            k.cook(w.getKey());
            k.same(w.getValue(), lore(k.bottle()), "told under a draught drawn " + w.getKey());
            k.same(w.getValue(), lore(dipped(k)), "told under an arrow dipped " + w.getKey());
        }
        // Off the fire it wasn't too soon.
        k.fresh(Blocks.CAMPFIRE);
        k.measures(Virtue.FIRE, 1);
        k.cook(Stage.RIPE);
        k.fire(Blocks.STONE);
        ItemStack cold = k.bottle();
        k.same("Thin Draught of Fire I", cold.getHoverName().getString(), "one drawn cold");
        k.same(List.of("Cold: drawn off the fire.", by), lore(cold), "told under it");
        // With blood in, dross comes out thin, and it was still left too long.
        k.fresh(Blocks.CAMPFIRE);
        k.measures(Virtue.SIGHT, 1);
        k.click(PhialItem.of(new Blood(DarkTorchMod.id("kin/dead"), java.util.Optional.empty())));
        k.cook(Stage.DROSS);
        ItemStack blood = k.bottle();
        k.same("scent:1:1800", told(blood), "dross with blood in it");
        k.same(List.of("Scorched: left on the fire too long.", by), lore(blood), "told under that");
    }

    private static List<String> tooltip(Kit k, ItemStack s) {
        return s.getTooltipLines(Item.TooltipContext.of(k.level), k.p, net.minecraft.world.item.TooltipFlag.NORMAL).stream().map(Component::getString).toList();
    }

    /** Shoots a real arrow at a fresh cow, and compares how long its effect lasts there with what the arrow says. */
    private static void arrows(Kit k, ServerPlayer p) {
        record Want(Virtue virtue, int strength, Stage stage, Holder<MobEffect> effect, int ticks, String says) {}
        for (Want w : List.of(new Want(Virtue.LIGHTNESS, 1, Stage.RIPE, AlchemyEffects.LIFTED, 10, "Lifted"), new Want(Virtue.LIGHTNESS, 1, Stage.THIN, AlchemyEffects.LIFTED, 5, "Lifted"),
                new Want(Virtue.LIGHTNESS, 3, Stage.RIPE, AlchemyEffects.LIFTED, 20, "Lifted III (00:01)"), new Want(Virtue.FIRE, 2, Stage.RIPE, AlchemyEffects.ALIGHT, 50, "Alight II (00:02)"),
                new Want(Virtue.FIRE, 2, Stage.THIN, AlchemyEffects.ALIGHT, 25, "Alight II (00:01)"), new Want(Virtue.FIRE, 3, Stage.BRIGHT, AlchemyEffects.ALIGHT, 113, "Alight III (00:05)"),
                new Want(Virtue.DARK, 3, Stage.RIPE, AlchemyEffects.BLINDED, 100, "Blinded III (00:05)"), new Want(Virtue.LIGHT, 1, Stage.RIPE, AlchemyEffects.DAYLIT, 50, "Daylit (00:02)"),
                new Want(Virtue.HARDNESS, 2, Stage.RIPE, AlchemyEffects.STIFF, 75, "Stiff II (00:03)"), new Want(Virtue.SIGHT, 3, Stage.RIPE, AlchemyEffects.SEEN, 600, "Seen III (00:30)"),
                new Want(Virtue.MERCY, 2, Stage.RIPE, AlchemyEffects.MERCY, 1, "Mercy II"), new Want(Virtue.LIGHTNESS, 1, Stage.DROSS, MobEffects.SLOWNESS, 25, "Slowness (00:01)"))) {
            k.fresh(Blocks.CAMPFIRE);
            k.measures(w.virtue, w.strength);
            k.cook(w.stage);
            ItemStack arrow = dipped(k);
            String what = w.virtue + " " + w.strength + ", " + w.stage;
            k.same(w.says, tooltip(k, arrow).get(1), "what an arrow says: " + what);
            k.clear();
            Mob cow = k.helper.spawnWithNoFreeWill(EntityTypes.COW, new BlockPos(1, 1, 2));
            var shot = new net.minecraft.world.entity.projectile.arrow.Arrow(k.level, p, arrow.copyWithCount(1), null);
            shot.setPos(cow.getX(), cow.getY() + 0.7, cow.getZ() - 1.5);
            shot.setDeltaMovement(0, 0, 0.6);
            k.level.addFreshEntity(shot);
            for (int i = 0; i < 10 && !shot.isRemoved(); i++) shot.tick();
            k.check(shot.isRemoved() && cow.getHealth() < cow.getMaxHealth(), "the arrow should strike: " + what);
            MobEffectInstance has = cow.getEffect(w.effect);
            k.check(has != null, "a struck cow should have it: " + what + ", has " + cow.getActiveEffects());
            k.same(w.ticks, has.getDuration(), "ticks on what it struck: " + what);
            if (w.virtue == Virtue.FIRE) k.same(w.ticks, cow.getRemainingFireTicks(), "ticks it burns: " + what);
            if (w.effect == AlchemyEffects.LIFTED) k.same(w.ticks, cow.getEffect(MobEffects.LEVITATION).getDuration(), "ticks it rises: " + what);
            cow.discard();
            shot.discard();
        }
    }

    private static void explained(Kit k, ServerPlayer p) {
        List<ItemStack> all = new ArrayList<>();
        for (Virtue v : Virtue.values()) for (int n = 1; n <= 3; n++) {
            all.add(k.brewed(v, n, false));
            all.add(dipped(k));
            all.add(k.brewed(v, n, true));
        }
        k.fresh(Blocks.CAMPFIRE);
        k.measures(Virtue.SIGHT, 1);
        k.click(PhialItem.of(new Blood(DarkTorchMod.id("kin/dead"), java.util.Optional.empty())));
        k.cook(Stage.RIPE);
        all.add(k.bottle());
        java.util.Set<String> told = new java.util.HashSet<>();
        for (ItemStack s : all) {
            List<String> lines = tooltip(k, s);
            int at = 1;
            for (MobEffectInstance e : effects(s)) {
                String name = e.getEffect().value().getDisplayName().getString();
                k.check(lines.get(at).startsWith(name), "line " + at + " should be " + name + ": " + lines);
                at++;
                if (!e.getEffect().unwrapKey().orElseThrow().identifier().getNamespace().equals(DarkTorchMod.MODID)) continue;
                k.check(lines.get(at).startsWith(name + ": ") && lines.get(at).length() <= 40, "line " + at + " should say what " + name + " does: " + lines);
                told.add(name);
                at++;
            }
            k.check(lines.stream().noneMatch(l -> l.contains(".does")), "no words for something in " + lines);
        }
        k.same(13, told.size(), "effects explained, of thirteen");
        // The game's own get nothing.
        k.same("Slow Falling (03:00)", tooltip(k, all.getFirst()).get(1), "a vanilla effect");
        k.same("Brewed by " + p.getGameProfile().name(), tooltip(k, all.getFirst()).get(2), "and nothing under it");
        k.check(tooltip(k, k.brewed(Virtue.FIRE, 2, false)).contains("Live Coals: what strikes you burns"), "Live Coals should explain itself");
    }
}
