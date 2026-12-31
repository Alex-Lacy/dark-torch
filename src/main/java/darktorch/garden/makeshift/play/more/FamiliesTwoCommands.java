package darktorch.garden.makeshift.play.more;

import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import darktorch.abyss.AbyssBlocks;
import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.MakeshiftGarden;
import darktorch.garden.makeshift.play.Knocked;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/**
 * More of {@code /darktorch garden_makeshift}, for operators, to see the families of the deeper floors by: {@code walks <family>} puts one down
 * where the command is run and sends it eight blocks on, {@code meets <family> [strength]} has a wooden one knock into one of them with another
 * wooden one behind it, and {@code crowds <family>} stands four strangers close round one.
 */
public final class FamiliesTwoCommands {
    private FamiliesTwoCommands() {}

    /** A block of each. */
    public static final Map<Family, Supplier<? extends Block>> BLOCKS = blocks();
    private static final double FAR = 8, BESIDE = 0.8, BEHIND = 3, CROWDS = 1.2;
    private static final float STRENGTH = 7;
    private static final String NOTE = "families.two.knocks";

    /** To be done to it at that time, once it has been seen standing. */
    private record Later(long at, Runnable what) {}

    private static final int SEEN = 30;

    private static Map<Family, Supplier<? extends Block>> blocks() {
        Map<Family, Supplier<? extends Block>> all = new LinkedHashMap<>();
        all.put(Family.MERCY, AbyssBlocks.MERCYSTONE);
        all.put(Family.WRATH, AbyssBlocks.WRATHSTONE);
        all.put(Family.LAUREL, AbyssBlocks.LAURELWOOD_PLANKS);
        all.put(Family.PAPER, AbyssBlocks.WHITEWASH);
        all.put(Family.DREAM, AbyssBlocks.VIOLET_ROCK);
        all.put(Family.KINGDOM, AbyssBlocks.KINGDOMSTONE);
        return all;
    }

    static void register(RegisterCommandsEvent event) {
        LiteralArgumentBuilder<CommandSourceStack> walks = Commands.literal("walks"), meets = Commands.literal("meets"), crowds = Commands.literal("crowds");
        BLOCKS.forEach((family, block) -> {
            String name = family.name().toLowerCase(Locale.ROOT);
            walks.then(Commands.literal(name).executes(c -> walks(c.getSource(), block.get())));
            meets.then(Commands.literal(name).executes(c -> meets(c.getSource(), block.get(), STRENGTH))
                    .then(Commands.argument("strength", FloatArgumentType.floatArg(1, 20)).executes(c -> meets(c.getSource(), block.get(), FloatArgumentType.getFloat(c, "strength")))));
            crowds.then(Commands.literal(name).executes(c -> crowds(c.getSource(), block.get())));
        });
        event.getDispatcher().register(Commands.literal("darktorch").then(Commands.literal("garden_makeshift").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(walks).then(meets).then(crowds)));
    }

    static Makeshift put(ServerLevel level, Vec3 at, float yaw, Block of) {
        Makeshift m = MakeshiftGarden.MAKESHIFT.get().create(level, EntitySpawnReason.COMMAND);
        m.snapTo(at.x, at.y, at.z, yaw, 0);
        m.yBodyRot = m.yHeadRot = yaw;
        for (int i = 0; i < 3; i++) m.wear(i, of.defaultBlockState());
        m.born(level.getRandom().nextInt(Makeshift.SHAPES), level.getRandom().nextInt(Makeshift.HABITS));
        m.stays = true;
        level.addFreshEntity(m);
        return m;
    }

    private static Vec3 way(CommandSourceStack s) {
        return Vec3.directionFromRotation(0, s.getRotation().y);
    }

    private static int walks(CommandSourceStack s, Block of) {
        Makeshift m = put(s.getLevel(), s.getPosition(), s.getRotation().y, of);
        m.sent = s.getPosition().add(way(s).scale(FAR));
        return 1;
    }

    private static int meets(CommandSourceStack s, Block of, float strength) {
        Vec3 at = s.getPosition(), way = way(s);
        float yaw = s.getRotation().y;
        Makeshift by = put(s.getLevel(), at, yaw, Blocks.OAK_PLANKS), m = put(s.getLevel(), at.add(way.scale(BESIDE)), yaw + 180, of);
        put(s.getLevel(), at.add(way.scale(BESIDE + BEHIND)), yaw + 180, Blocks.OAK_PLANKS);
        later(m, () -> Knocked.knock(m, way, strength, by));
        return 1;
    }

    private static int crowds(CommandSourceStack s, Block of) {
        put(s.getLevel(), s.getPosition(), s.getRotation().y, of);
        List<Block> others = List.of(Blocks.OAK_PLANKS, Blocks.WOOL.white(), Blocks.HAY_BLOCK, Blocks.STONE);
        for (int i = 0; i < others.size(); i++) put(s.getLevel(), s.getPosition().add(way(s).yRot((float) (Math.PI / 4 + i * Math.PI / 2)).scale(CROWDS)), s.getRotation().y, others.get(i));
        return others.size();
    }

    private static void later(Makeshift m, Runnable what) {
        m.notes.put(NOTE, new Later(m.level().getGameTime() + SEEN, what));
    }

    static void tick(Makeshift m) {
        if (!(m.notes.get(NOTE) instanceof Later l) || m.level().getGameTime() < l.at) return;
        m.notes.remove(NOTE);
        l.what.run();
    }
}
