package darktorch.garden.makeshift.life;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.LiteralCommandNode;
import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.Record;
import darktorch.garden.makeshift.Records;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.blocks.BlockStateArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/** Under {@code /darktorch garden_makeshift}: the page, for anyone, and for operators a wild one as on the first morning, one of your own, sending them to sleep, sitting the nearest down, tripping them up, and the page as it looks with a great deal found. */
public final class LifeCommands {
    private LifeCommands() {}

    private static final double NEAR = 32;
    private static final String PAGE = "page";

    /** The name that all of the makeshifts' commands are under. Anyone may use it, for the page; whatever else is put under it, by any part of them, is for operators. */
    private static final class Root extends LiteralCommandNode<CommandSourceStack> {
        Root() {
            super("garden_makeshift", null, s -> true, null, null, false);
        }

        @Override
        public void addChild(CommandNode<CommandSourceStack> child) {
            if (child.getName().equals(PAGE)) {
                super.addChild(child);
                return;
            }
            var guarded = child.createBuilder().requires(child.getRequirement().and(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)));
            child.getChildren().forEach(guarded::then);
            super.addChild(guarded.build());
        }
    }

    public static void register(RegisterCommandsEvent event) {
        CommandBuildContext with = event.getBuildContext();
        var wild = Commands.literal("wild").executes(c -> wild(c, null));
        for (Country k : Country.values()) wild.then(Commands.literal(k.name().toLowerCase(Locale.ROOT)).executes(c -> wild(c, k)));
        Root root = new Root();
        for (var each : List.of(wild,
                Commands.literal("give").then(Commands.argument("feet", BlockStateArgument.block(with)).then(Commands.argument("belly", BlockStateArgument.block(with))
                        .then(Commands.argument("head", BlockStateArgument.block(with)).executes(LifeCommands::give)))),
                Commands.literal(PAGE).executes(c -> {
                    PageMessage.open(c.getSource().getPlayerOrException());
                    return 1;
                }),
                Commands.literal("sleep").executes(c -> {
                    List<Makeshift> all = near(c);
                    all.forEach(m -> {
                        Living.of(m).awakeUntil = 0;
                        Living.of(m).told = true;
                    });
                    return all.size();
                }),
                Commands.literal("wake").executes(c -> {
                    List<Makeshift> all = near(c);
                    all.forEach(m -> {
                        Living.of(m).told = false;
                        if (m.act() == LifeActs.SLEEP) Living.rouse(m);
                    });
                    return all.size();
                }),
                Commands.literal("sit").executes(LifeCommands::sit),
                Commands.literal("trip").executes(c -> {
                    List<Makeshift> all = near(c).stream().filter(m -> !Living.busy(m) && !Living.asleep(m)).toList();
                    all.forEach(m -> Living.scene(m, LifeActs.TRIP, LifeActs.TRIP_TICKS, c.getSource().getPlayer(), null));
                    return all.size();
                }),
                Commands.literal("page_filled").executes(c -> {
                    PageMessage.open(c.getSource().getPlayerOrException(), PageSample.of(c.getSource().getPlayerOrException()));
                    return 1;
                }),
                Commands.literal("pocket").executes(c -> {
                    ServerPlayer p = c.getSource().getPlayerOrException();
                    var mine = near(c).stream().filter(m -> p.getUUID().equals(m.owner)).min(Comparator.comparingDouble(m -> m.distanceTo(p)));
                    mine.ifPresent(m -> Hands.goesIn(m, p));
                    return mine.isPresent() ? 1 : 0;
                }))) root.addChild(each.build());
        event.getDispatcher().register(Commands.literal("darktorch").then(root));
    }

    /** The nearest of their own sits down facing the way they look, or gets up, as if they had held a hand on it. */
    private static int sit(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        var mine = near(c).stream().filter(m -> Sitting.may(m, p)).min(Comparator.comparingDouble(m -> m.distanceTo(p)));
        return mine.isPresent() && Sitting.toggles(mine.get(), p) ? 1 : 0;
    }

    private static List<Makeshift> near(CommandContext<CommandSourceStack> c) {
        Vec3 at = c.getSource().getPosition();
        return Bodies.all().stream().filter(m -> m.level() == c.getSource().getLevel() && m.position().distanceTo(at) <= NEAR).toList();
    }

    /** Takes the place of one from there that nobody has made theirs yet, so that it can be staged again and again. */
    private static int wild(CommandContext<CommandSourceStack> c, Country k) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        Country here = k != null ? k : Country.at(p.level(), p.blockPosition());
        for (Record was : List.copyOf(Records.book(p.level().getServer()).everybody())) {
            if (was.owner != null || was.from != here.ordinal() || !p.getUUID().equals(was.meant)) continue;
            Makeshift body = Bodies.body(was.id);
            if (body != null) body.discard();
            Records.forget(p.level().getServer(), was);
        }
        if (Arrivals.comes(p, here, here, p.blockPosition()) != null) return 1;
        c.getSource().sendFailure(Component.translatable("garden_makeshift.life.no_room"));
        return 0;
    }

    private static int give(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        Record r = new Record();
        String[] places = {"feet", "belly", "head"};
        for (int i = 0; i < 3; i++) {
            BlockState b = BlockStateArgument.getBlock(c, places[i]).getState();
            if (b.isAir()) continue;
            if (!Family.fits(b)) {
                c.getSource().sendFailure(Component.translatable("message.darktorch.garden_makeshift.refused", b.getBlock().getName()));
                return 0;
            }
            r.wear(i, b);
        }
        r.owner = p.getUUID();
        r.settled = true;
        r.dots = p.getRandom().nextInt(Makeshift.SHAPES);
        r.habit = p.getRandom().nextInt(Makeshift.HABITS);
        r.state = r.size() == 0 ? Record.BARE : Record.AWAKE;
        Vec3 way = Vec3.directionFromRotation(0, p.getYRot()).scale(2.5), at = p.position().add(way);
        if (!Bodies.open(p.level(), BlockPos.containing(at))) at = p.position();
        r.home = GlobalPos.of(p.level().dimension(), BlockPos.containing(at));
        Records.add(p.level().getServer(), r);
        return Bodies.make(p.level(), r, at, Living.towards(at, p.position())) == null ? 0 : 1;
    }
}
