package darktorch.garden.makeshift.play.more;

import darktorch.abyss.Abyss;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.AbyssLight;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.AbyssWeather;
import darktorch.abyss.FindPart;
import darktorch.abyss.Slabs;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.Mark;
import darktorch.garden.makeshift.doing.Doing;
import darktorch.garden.makeshift.parts.Touch;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import org.jspecify.annotations.Nullable;

/** What the marks wave, flame, crown, wheel, oar and rain want, and where each is found. */
public final class MarksOne {
    private MarksOne() {}

    /** Its acts are numbered from here to 229. */
    public static final int FIRST = 190;
    /** How many ticks each act lasts, by its number. 0 lasts until something ends it. */
    public static final Map<Integer, Integer> LENGTHS = MarksOneActs.LENGTHS;

    /** Things it does that break into its mark's want and its wandering. */
    public static final List<Supplier<Doing>> URGENT = List.of(Herds.Waits::new);
    /** Things it does when nothing presses. */
    public static final List<Supplier<Doing>> IDLE = List.of();
    /** What a hand can do to it, asked after the rest of play. */
    public static final List<Touch> TOUCHES = List.of();
    /** What each mark wants: the thing it does, made once for each makeshift. */
    public static final Map<Mark, Supplier<Doing>> WANTS = Map.of(Mark.WAVE, WaveWant::new, Mark.FLAME, FlameWant::new, Mark.CROWN, CrownWant::new,
            Mark.WHEEL, WheelWant::new, Mark.OAR, OarWant::new, Mark.RAIN, RainWant::new);

    /** No eye of a wheel is this near a wheel that a want can be had from, in blocks. */
    private static final int EYELESS = 8;
    /** How far up one has to look to hold a stamp out into the rain, in degrees. */
    private static final float UP = -45;
    /** The finds that have a want in them. */
    private static final String OAR = "binah_upright_oar", WHEEL = "chokmah_mended_wheel";

    /** Registers and events. Called once, when the mod is made. */
    public static void register(IEventBus modBus) {
        ModLoadingContext.get().getActiveContainer().registerConfig(ModConfig.Type.SYNCED, RainConfig.SPEC, RainConfig.FILE);
        modBus.addListener(MarksOneTests::onRegister);
        NeoForge.EVENT_BUS.addListener(MarksOneCommands::register);
    }

    /** Run for every makeshift, every tick, on the server. */
    public static void tick(Makeshift m) {
        Herds.tick(m);
        RainCloud.tick(m);
        MarksOneBeats.tick(m);
    }

    /** The want a blank stamp takes from this block. */
    public static @Nullable Mark in(Level level, BlockPos pos, BlockState state) {
        if (state.getBlock() instanceof CampfireBlock && state.getValue(CampfireBlock.LIT)) return Mark.FLAME;
        if (state.is(AbyssBlocks.HALO_STONE.get())) return Mark.CROWN;
        if (state.is(AbyssBlocks.WHEELWORK.get())) return blind(level, pos) ? Mark.WHEEL : null;
        if (state.is(AbyssBlocks.TIDEWOOD.get())) return Mark.OAR;
        return null;
    }

    /** Whether this is out of sight of every eye a wheel has, open or shut. */
    private static boolean blind(Level level, BlockPos pos) {
        for (BlockPos p : BlockPos.betweenClosed(pos.offset(-EYELESS, -EYELESS, -EYELESS), pos.offset(EYELESS, EYELESS, EYELESS)))
            if (level.isLoaded(p) && level.getBlockState(p).is(AbyssBlocks.WHEEL_EYE.get()) && p.distSqr(pos) <= EYELESS * EYELESS) return false;
        return true;
    }

    /** The want it takes from water or any other fluid. */
    public static @Nullable Mark inFluid(Level level, BlockPos pos, FluidState fluid) {
        return fluid.is(FluidTags.WATER) ? Mark.WAVE : null;
    }

    /** The want it takes from a creature or a thing that isn't a block. */
    public static @Nullable Mark of(Entity e) {
        if (!(e instanceof FindPart part)) return null;
        return part.find().equals(OAR) ? Mark.OAR : part.find().equals(WHEEL) ? Mark.WHEEL : null;
    }

    /** The want it takes from the air, where whoever holds it stands and looks. */
    public static @Nullable Mark inAir(Player p) {
        if (p.level().dimension() != Abyss.LEVEL) return null;
        AbyssMap map = AbyssLight.map(p.level());
        return map == null ? null : inAir(map, p.level().getGameTime(), p.position(), p.getXRot());
    }

    /** What is in the air of the Abyss: on Chesed, looking up, with rain and not oil coming down on whoever it is. */
    static @Nullable Mark inAir(AbyssMap map, double time, Vec3 at, float pitch) {
        if (pitch > UP || Slabs.slabAt((long) Math.floor(at.x), (long) Math.floor(at.z)) != AbyssMap.CHESED) return null;
        Vec3 v = Slabs.virtual(at);
        return wet(AbyssWeather.on(map, time, v.x, at.y + 1, v.z)) ? Mark.RAIN : null;
    }

    static boolean wet(AbyssWeather.Rain rain) {
        return rain == AbyssWeather.Rain.DRIZZLE || rain == AbyssWeather.Rain.DOWNPOUR;
    }
}
