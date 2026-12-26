package darktorch.gametest;

import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.AbyssRules;
import darktorch.endgame.Endgame;
import darktorch.endgame.WingGauge;
import java.util.function.Consumer;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/** Rules every floor shares: the Divine Wings' flight gauge, the price of climbing up, and the floor on a headstone. */
@EventBusSubscriber(modid = DarkTorchMod.MODID)
final class AbyssRuleGameTests {
    private AbyssRuleGameTests() {}

    @SubscribeEvent
    static void onRegister(RegisterGameTestsEvent event) {
        if (!DarkTorchGameTests.wanted()) return;
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(DarkTorchMod.id("abyss_rules"));
        add(event, env, "wings_fly_on_a_gauge", AbyssRuleGameTests::gauge);
        add(event, env, "climbing_up_costs", AbyssRuleGameTests::climb);
        add(event, env, "every_song_has_its_disc", AbyssRuleGameTests::discs);
    }

    private static void add(RegisterGameTestsEvent event, Holder<TestEnvironmentDefinition<?>> env, String name, Consumer<GameTestHelper> body) {
        String id = "abyss_rules_" + name;
        event.registerTest(DarkTorchMod.id(id), new DarkTorchGameTests.Instance(new TestData<>(
                env, Level.OVERWORLD, DarkTorchMod.id("empty3x3x3"), 100, 0, true, Rotation.NONE, false, 1, 1, false, 8), id, body));
    }

    private static void check(GameTestHelper helper, boolean ok, String message) {
        if (!ok) throw helper.assertionException(Component.literal(message));
    }

    @SuppressWarnings("removal")
    private static ServerPlayer player(GameTestHelper helper) {
        ServerPlayer p = helper.makeMockServerPlayerInLevel();
        p.connection.markClientLoaded();
        p.setGameMode(GameType.SURVIVAL);
        p.gameMode.changeGameModeForPlayer(GameType.SURVIVAL);
        p.getAbilities().instabuild = false;
        p.getAbilities().invulnerable = false;
        p.snapTo(helper.absoluteVec(new Vec3(1.5, 2, 1.5)));
        return p;
    }

    private static void gauge(GameTestHelper helper) {
        ServerPlayer p = player(helper);
        try {
            p.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Endgame.DIVINE_WINGS.get()));
            WingGauge.set(p, 1f);
            WingGauge.wings(p, true, false);
            check(helper, p.getAbilities().mayfly, "full wings should let you fly");
            // Twenty seconds of powered flight: a second of it takes a twentieth.
            p.setOnGround(false);
            p.getAbilities().flying = true;
            for (int i = 0; i < 20; i++) WingGauge.wings(p, true, false);
            check(helper, Math.abs(WingGauge.left(p) - (1f - 20f / WingGauge.FLIGHT_TICKS)) < 1e-3f, "a second's flight should take a twentieth of the gauge, left " + WingGauge.left(p));
            // Empty in the air: no more powered flight.
            WingGauge.set(p, 1f / WingGauge.FLIGHT_TICKS);
            WingGauge.wings(p, true, false);
            check(helper, WingGauge.left(p) == 0f && !p.getAbilities().mayfly && !p.getAbilities().flying, "empty wings shouldn't fly, left " + WingGauge.left(p) + " mayfly " + p.getAbilities().mayfly);
            // Not refilled in the air.
            for (int i = 0; i < 20; i++) WingGauge.wings(p, true, false);
            check(helper, WingGauge.left(p) == 0f, "the gauge shouldn't refill in the air, left " + WingGauge.left(p));
            // Refilled on the ground, empty to full in 15 seconds, and flight comes back with the first of it.
            p.setOnGround(true);
            WingGauge.wings(p, true, false);
            check(helper, WingGauge.left(p) > 0f && p.getAbilities().mayfly, "on the ground the gauge should refill and the wings fly again");
            for (int i = 0; i < WingGauge.REFILL_TICKS; i++) WingGauge.wings(p, true, false);
            check(helper, WingGauge.left(p) == 1f, "15 seconds on the ground should fill the gauge, left " + WingGauge.left(p));
            // Taken off, the flight goes with them.
            p.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
            WingGauge.wings(p, false, false);
            check(helper, !p.getAbilities().mayfly, "without the wings there should be no flight");
            helper.succeed();
        } finally {
            p.level().getServer().getPlayerList().remove(p);
        }
    }

    private static void climb(GameTestHelper helper) {
        ServerPlayer p = player(helper);
        try {
            // A heart for every floor, through absorption, with the curse of the floor left.
            p.setHealth(20f);
            p.setAbsorptionAmount(8f);
            AbyssRules.charge(p, AbyssMap.GEVURAH);
            check(helper, p.getHealth() == 18f, "climbing out of Gevurah should cost a heart through absorption, health " + p.getHealth());
            check(helper, p.hasEffect(MobEffects.NAUSEA) && p.hasEffect(MobEffects.WEAKNESS) && p.hasEffect(MobEffects.SLOWNESS), "leaving Gevurah should bring nausea, weakness and slowness");
            p.removeAllEffects();
            AbyssRules.keepCurse(p);
            check(helper, p.hasEffect(MobEffects.WEAKNESS) && p.hasEffect(MobEffects.NAUSEA), "milk shouldn't cure the ascent curse for long");
            p.removeAllEffects();
            p.getPersistentData().remove("darktorch_ascent_curse");
            AbyssRules.charge(p, AbyssMap.BINAH);
            check(helper, p.getHealth() == 16f && p.hasEffect(MobEffects.NAUSEA) && !p.hasEffect(MobEffects.WEAKNESS), "leaving Binah should cost a heart and a lighter curse");
            p.removeAllEffects();
            p.getPersistentData().remove("darktorch_ascent_curse");
            AbyssRules.charge(p, AbyssMap.DAAT);
            check(helper, p.getHealth() == 14f && !p.hasEffect(MobEffects.NAUSEA), "leaving Da'at should cost a heart and no effects");
            check(helper, AbyssRules.blankUntil(p) >= p.level().getGameTime() + AbyssRules.BLANK - 1, "leaving Da'at should leave the interface blank for 3 minutes");
            // It never kills.
            p.setHealth(1.5f);
            AbyssRules.charge(p, AbyssMap.CHESED);
            check(helper, p.getHealth() == 1f && p.isAlive(), "the heart should leave half a heart at worst, health " + p.getHealth());
            AbyssRules.charge(p, AbyssMap.CHESED);
            check(helper, p.getHealth() == 1f && p.isAlive(), "at half a heart the climb should take nothing more");
            // The headstone of someone who died deep says where.
            check(helper, AbyssMap.floorKey(AbyssMap.GEVURAH).equals("gevurah") && AbyssMap.floorKey(AbyssMap.DAAT).equals("daat"), "floor names should match their floors");
            helper.succeed();
        } finally {
            p.level().getServer().getPlayerList().remove(p);
        }
    }

    /** Each disc plays a song that's there, and each can be found: in its own floor's table, which that floor's chests ask for. */
    private static void discs(GameTestHelper helper) {
        var level = helper.getLevel();
        var tables = level.getServer().reloadableRegistries();
        var found = new java.util.HashSet<net.minecraft.world.item.Item>();
        var nothing = new net.minecraft.world.level.storage.loot.LootParams.Builder(level).withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, Vec3.ZERO)
                .create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.CHEST);
        for (String floor : new String[] {"chokmah", "binah", "daat", "chesed", "gevurah", "tiferet", "netzach", "hod", "yesod", "malkuth", "paradise"}) {
            var table = tables.getLootTable(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.LOOT_TABLE, DarkTorchMod.id("discs/" + floor)));
            for (long seed = 1; seed < 80; seed++) table.getRandomItems(nothing, seed * 0x9E3779B97F4A7C15L).forEach(i -> found.add(i.getItem()));
        }
        for (var disc : darktorch.music.MusicDiscs.ALL) {
            var song = net.minecraft.world.item.JukeboxSong.fromStack(new ItemStack(disc.get()));
            check(helper, song.isPresent() && song.get().isBound() && song.get().value().lengthInSeconds() > 30, disc.getId() + " has no song");
            check(helper, found.contains(disc.get()), disc.getId() + " is in no table");
        }
        // Rare in any one chest, but there.
        var camp = tables.getLootTable(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.LOOT_TABLE, DarkTorchMod.id("chests/chokmah_camp")));
        int had = 0;
        for (long seed = 1; seed <= 1000; seed++) if (camp.getRandomItems(nothing, seed * 0x9E3779B97F4A7C15L).stream().anyMatch(i -> i.has(net.minecraft.core.component.DataComponents.JUKEBOX_PLAYABLE))) had++;
        check(helper, had > 30 && had < 140, "discs in " + had + " of 1000 camp chests");
        helper.succeed();
    }
}
