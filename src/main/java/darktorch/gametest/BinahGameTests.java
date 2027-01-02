package darktorch.gametest;

import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.HeavyWater;
import darktorch.abyss.mob.BinahMobs;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/** What Binah's water and its dead do. */
@EventBusSubscriber(modid = DarkTorchMod.MODID)
final class BinahGameTests {
    private BinahGameTests() {}

    @SubscribeEvent
    static void onRegister(RegisterGameTestsEvent event) {
        if (!DarkTorchGameTests.wanted()) return;
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(DarkTorchMod.id("binah"));
        add(event, env, "heavy_water_sinks", BinahGameTests::sinks);
        add(event, env, "headstones_stand", BinahGameTests::stands);
        add(event, env, "lidless_waits_buried", BinahGameTests::lidless);
        add(event, env, "cloth_hides_a_chest_and_gives_it_back", PallTests::chest);
        add(event, env, "cloth_puts_out_a_camp_lamp", PallTests::lamp);
        add(event, env, "rich_graves_hold_more", PallTests::rich);
        add(event, env, "pall_thrown_covers_a_chest", PallTests::thrown);
        add(event, env, "pall_blinds_the_living", PallTests::living);
        add(event, env, "pall_thrown_up_covers_you", PallTests::yourself);
        add(event, env, "pall_mound_taken_away_leaves_its_things", PallTests::removed);
        add(event, env, "pall_plays_fair", PallTests::fair);
        add(event, env, "pall_mound_taken_away_leaves_a_shulker_box_whole", PallTests::shulker);
        add(event, env, "pall_on_an_unkept_creature_is_kept_for_its_thrower", PallTests::owed);
    }

    private static void add(RegisterGameTestsEvent event, Holder<TestEnvironmentDefinition<?>> env, String name, Consumer<GameTestHelper> body) {
        String id = "binah_" + name;
        event.registerTest(DarkTorchMod.id(id), new DarkTorchGameTests.Instance(new TestData<>(
                env, Level.OVERWORLD, DarkTorchMod.id("empty3x3x3"), 300, 0, true, Rotation.NONE, false, 1, 1, name.startsWith("pall_thrown"), 8), id, body));
    }

    private static void check(GameTestHelper helper, boolean ok, String message) {
        if (!ok) throw helper.assertionException(Component.literal(message));
    }

    /** A pig swims up in water. In this it goes to the bottom and stays there. */
    private static void sinks(GameTestHelper helper) {
        for (int y = 0; y <= 6; y++)
            for (int x = 0; x <= 2; x++)
                for (int z = 0; z <= 2; z++) helper.setBlock(new BlockPos(x, y, z), y > 0 && x == 1 && z == 1 ? HeavyWater.BLOCK.get() : Blocks.GLASS);
        var pig = helper.spawn(EntityTypes.PIG, new BlockPos(1, 5, 1));
        double top = pig.getY();
        helper.runAfterDelay(60, () -> {
            check(helper, top - pig.getY() > 3.5, "Heavy water held something up");
            check(helper, pig.getAirSupply() < pig.getMaxAirSupply(), "Heavy water could be breathed");
            helper.succeed();
        });
    }

    /** Chokmah's Lidless lies buried and can't be hurt, then climbs out when a player strikes it (or comes within 3 blocks). */
    @SuppressWarnings("removal")
    private static void lidless(GameTestHelper helper) {
        var level = helper.getLevel();
        var l = helper.spawn(darktorch.abyss.mob.ChokmahMobs.LIDLESS.get(), new BlockPos(1, 1, 1));
        check(helper, l.buried(), "it came up already risen");
        l.hurtServer(level, level.damageSources().generic(), 10);
        check(helper, l.getHealth() == l.getMaxHealth() && l.buried(), "something hurt it in the ground");
        // A mock player can't be put in survival here, and a creative one is passed by; a blow wakes it the same way.
        var p = helper.makeMockServerPlayerInLevel();
        p.snapTo(l.getX() + 2, l.getY(), l.getZ(), 0, 0);
        l.hurtServer(level, level.damageSources().playerAttack(p), 1);
        check(helper, !l.buried() && l.getHealth() == l.getMaxHealth(), "a blow from a player didn't wake it, or hurt it in the ground");
        helper.runAfterDelay(40, () -> {
            check(helper, l.out(0) == 1 && !l.isNoAi(), "it never finished climbing out");
            p.discard();
            helper.succeed();
        });
    }

    /** The stones' blocks and the dead load whole: a drop for each, and the right side for Smite. */
    private static void stands(GameTestHelper helper) {
        check(helper, new net.minecraft.world.item.ItemStack(AbyssBlocks.HEADSTONE.get()).getItem() != net.minecraft.world.item.Items.AIR, "The headstone has no item");
        for (var type : java.util.List.of(BinahMobs.ZOMBIE.get(), BinahMobs.DROWNED.get(), BinahMobs.SKELETON.get(), BinahMobs.SHROUD.get())) {
            var mob = helper.spawn(type, new BlockPos(1, 1, 1));
            check(helper, mob.is(EntityTypeTags.UNDEAD), type + " isn't undead");
            var loot = mob.getLootTable();
            check(helper, loot.isPresent() && helper.getLevel().getServer().reloadableRegistries().getLootTable(loot.get()) != net.minecraft.world.level.storage.loot.LootTable.EMPTY, type + " drops nothing");
            mob.discard();
        }
        for (String id : new String[] {"chests/binah_mausoleum", "chests/binah_barrow", "chests/binah_camp", "chests/binah_camp_barrel", "blocks/buried_bones"})
            check(helper, helper.getLevel().getServer().reloadableRegistries().getLootTable(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.LOOT_TABLE, DarkTorchMod.id(id)))
                    != net.minecraft.world.level.storage.loot.LootTable.EMPTY, id + " is empty");
        helper.succeed();
    }
}
