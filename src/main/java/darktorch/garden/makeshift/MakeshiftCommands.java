package darktorch.garden.makeshift;

import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.List;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.blocks.BlockStateArgument;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import org.jspecify.annotations.Nullable;

/** {@code /darktorch garden_makeshift}, for operators: put one down, send them somewhere, stop them wandering, draw them grey. */
final class MakeshiftCommands {
    private MakeshiftCommands() {}

    private static final double NEAR = 32;

    static void register(RegisterCommandsEvent event) {
        CommandBuildContext with = event.getBuildContext();
        event.getDispatcher().register(Commands.literal("darktorch").then(Commands.literal("garden_makeshift").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                // Air leaves a place empty.
                .then(Commands.literal("spawn").then(Commands.argument("feet", BlockStateArgument.block(with)).then(Commands.argument("belly", BlockStateArgument.block(with))
                        .then(Commands.argument("head", BlockStateArgument.block(with)).executes(MakeshiftCommands::spawn)))))
                .then(Commands.literal("go").then(Commands.argument("to", Vec3Argument.vec3(false)).executes(c -> go(c, NEAR))
                        .then(Commands.argument("within", DoubleArgumentType.doubleArg(0, NEAR)).executes(c -> go(c, DoubleArgumentType.getDouble(c, "within"))))))
                .then(Commands.literal("stay").executes(c -> stay(c, true)).then(Commands.argument("on", BoolArgumentType.bool()).executes(c -> stay(c, BoolArgumentType.getBool(c, "on")))))
                .then(Commands.literal("grey").then(Commands.literal("on").executes(c -> grey(c, true))).then(Commands.literal("off").executes(c -> grey(c, false))))));
    }

    /** Puts one in the world, or gives nothing if it couldn't be made. */
    static @Nullable Makeshift put(ServerLevel level, Vec3 at, float yaw, @Nullable BlockState feet, @Nullable BlockState belly, @Nullable BlockState head) {
        Makeshift m = MakeshiftGarden.MAKESHIFT.get().create(level, EntitySpawnReason.COMMAND);
        if (m == null) return null;
        m.snapTo(at.x, at.y, at.z, yaw, 0);
        m.yBodyRot = m.yHeadRot = yaw;
        m.wear(Makeshift.FEET, feet);
        m.wear(Makeshift.BELLY, belly);
        m.wear(Makeshift.HEAD, head);
        m.born(level.getRandom().nextInt(Makeshift.SHAPES), level.getRandom().nextInt(Makeshift.HABITS));
        return level.addFreshEntity(m) ? m : null;
    }

    private static int spawn(CommandContext<CommandSourceStack> c) {
        BlockState[] body = new BlockState[3];
        String[] places = {"feet", "belly", "head"};
        for (int i = 0; i < 3; i++) {
            BlockState b = BlockStateArgument.getBlock(c, places[i]).getState();
            if (b.isAir()) continue;
            if (!Family.fits(b)) {
                c.getSource().sendFailure(Component.translatable("message.darktorch.garden_makeshift.refused", b.getBlock().getName()));
                return 0;
            }
            body[i] = b;
        }
        return put(c.getSource().getLevel(), c.getSource().getPosition(), c.getSource().getRotation().y, body[0], body[1], body[2]) == null ? 0 : 1;
    }

    private static List<Makeshift> near(CommandContext<CommandSourceStack> c, double within) {
        Vec3 at = c.getSource().getPosition();
        return c.getSource().getLevel().getEntitiesOfClass(Makeshift.class, AABB.ofSize(at, within * 2, within * 2, within * 2), m -> m.position().distanceTo(at) <= within);
    }

    private static int go(CommandContext<CommandSourceStack> c, double within) throws CommandSyntaxException {
        Vec3 to = Vec3Argument.getVec3(c, "to");
        List<Makeshift> all = near(c, within);
        all.forEach(m -> m.sent = to);
        return all.size();
    }

    private static int stay(CommandContext<CommandSourceStack> c, boolean on) {
        List<Makeshift> all = near(c, NEAR);
        all.forEach(m -> m.stays = on);
        return all.size();
    }

    private static int grey(CommandContext<CommandSourceStack> c, boolean on) {
        List<Makeshift> all = near(c, NEAR);
        all.forEach(m -> m.grey(on));
        return all.size();
    }
}
