package darktorch.gametest;

import darktorch.DarkTorchMod;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.kin.ArchiveMobs;
import darktorch.abyss.kin.MalkuthMobs;
import darktorch.abyss.mob.AbyssSpawner;
import darktorch.abyss.mob.ChokmahMobs;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/** Fixes from the enemy spawn audit of 29 December 2026: the dark halo's visitors belong to the floor, and nobody rides in on vanilla animals. */
@EventBusSubscriber(modid = DarkTorchMod.MODID)
final class SpawnFixTests {
    private SpawnFixTests() {}

    /** Far from the other tests, with room for a Shelver. */
    private static final int X = 52000, Y = 120, Z = 40000;

    @SubscribeEvent
    static void onRegister(RegisterGameTestsEvent event) {
        if (!DarkTorchGameTests.wanted()) return;
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(DarkTorchMod.id("spawn_fixes"));
        add(event, env, "spawn_fix_the_halo_brings_the_floors_own", SpawnFixTests::halo);
        add(event, env, "spawn_fix_nobody_rides_in_on_vanilla_animals", SpawnFixTests::riders);
    }

    private static void add(RegisterGameTestsEvent event, Holder<TestEnvironmentDefinition<?>> env, String id, java.util.function.Consumer<GameTestHelper> body) {
        event.registerTest(DarkTorchMod.id(id), new DarkTorchGameTests.Instance(new TestData<>(env, Level.OVERWORLD, DarkTorchMod.id("empty3x3x3"), 200, 0, true, Rotation.NONE, false, 1, 1, false, 0), id, body));
    }

    private static AABB ground(ServerLevel level, BlockPos at) {
        DarkTorchGameTests.awake(level, at.offset(-16, 0, -16), at.offset(16, 0, 16));
        for (BlockPos q : BlockPos.betweenClosed(at.offset(-6, -1, -6), at.offset(6, 6, 6))) level.setBlockAndUpdate(q, q.getY() == at.getY() - 1 ? Blocks.STONE.defaultBlockState() : Blocks.AIR.defaultBlockState());
        AABB box = new AABB(at).inflate(10);
        for (Entity e : level.getEntities((Entity) null, box, e -> !(e instanceof net.minecraft.world.entity.player.Player))) e.discard();
        return box;
    }

    private static List<Mob> came(ServerLevel level, AABB box) {
        List<Mob> out = new ArrayList<>(level.getEntitiesOfClass(Mob.class, box));
        for (Mob m : out) m.discard();
        return out;
    }

    private static void halo(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos at = new BlockPos(X, Y, Z);
        AABB box = ground(level, at);
        var r = level.getRandom();
        List<String> wrong = new ArrayList<>();
        for (int floor : new int[] {AbyssMap.KETER, AbyssMap.DAAT}) {
            for (int k = 0; k < 20; k++) if (AbyssSpawner.one(level, floor, at, r)) wrong.add("something came in floor " + floor);
            if (!came(level, box).isEmpty()) wrong.add("floor " + floor + " isn't empty");
        }
        int hod = 0, malkuth = 0;
        for (int k = 0; k < 20; k++) {
            if (AbyssSpawner.one(level, AbyssMap.HOD, at, r)) hod++;
            for (Mob m : came(level, box)) if (!(m instanceof ArchiveMobs.PaperSkeleton || m instanceof ArchiveMobs.InkSilverfish || m instanceof ArchiveMobs.Shelver)) wrong.add("Hod sent " + m.getType().getDescriptionId());
            if (AbyssSpawner.one(level, AbyssMap.MALKUTH, at, r)) malkuth++;
            for (Mob m : came(level, box)) if (!MalkuthMobs.ours(m)) wrong.add("Malkuth sent " + m.getType().getDescriptionId());
        }
        if (hod < 15) wrong.add("only " + hod + " of 20 came in Hod");
        if (malkuth < 15) wrong.add("only " + malkuth + " of 20 came in Malkuth");
        if (!wrong.isEmpty()) throw helper.assertionException(Component.literal(String.join("; ", wrong.subList(0, Math.min(6, wrong.size())))));
        helper.succeed();
    }

    /**
     * Minecraft sits a baby zombie on a chicken about one time in ten, and a skeleton on a spider one time in a hundred. Asked for a baby that may
     * ride, ours still come as babies but alone; and three hundred spiders bring no skeleton.
     */
    private static void riders(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos at = new BlockPos(X + 64, Y, Z);
        AABB box = ground(level, at);
        List<String> wrong = new ArrayList<>();
        int babies = 0;
        for (int k = 0; k < 200; k++) {
            Zombie z = ChokmahMobs.ZOMBIE.get().create(level, EntitySpawnReason.NATURAL);
            z.snapTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0, 0);
            z.finalizeSpawn(level, level.getCurrentDifficultyAt(at), EntitySpawnReason.NATURAL, new Zombie.ZombieGroupData(true, true));
            level.addFreshEntityWithPassengers(z);
            if (z.isBaby()) babies++;
            if (z.getVehicle() != null) wrong.add("a zombie rode in on " + z.getVehicle().getType().getDescriptionId());
            for (Entity e : level.getEntities((Entity) null, box, e -> e.getType() == EntityTypes.CHICKEN)) {
                wrong.add("a chicken came with a zombie");
                e.discard();
            }
            z.discard();
        }
        if (babies == 0) wrong.add("no zombie came as a baby, so this proves nothing");
        for (int k = 0; k < 300; k++) {
            ChokmahMobs.SPIDER.get().spawn(level, at, EntitySpawnReason.NATURAL);
            for (Mob m : came(level, box)) if (m.getType() == EntityTypes.SKELETON) wrong.add("a skeleton came with a spider");
        }
        if (!wrong.isEmpty()) throw helper.assertionException(Component.literal(wrong.size() + " wrong: " + String.join("; ", wrong.subList(0, Math.min(4, wrong.size())))));
        helper.succeed();
    }
}
