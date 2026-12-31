package darktorch.garden.yard.client;

import darktorch.DarkTorchMod;
import darktorch.garden.yard.Castle;
import darktorch.garden.yard.GateRing;
import darktorch.garden.yard.Guest;
import darktorch.garden.yard.Mark;
import darktorch.garden.yard.Pennant;
import darktorch.garden.yard.Prop;
import darktorch.garden.yard.RollingHoop;
import darktorch.garden.yard.Scratch;
import darktorch.garden.yard.Slate;
import darktorch.garden.yard.Toy;
import darktorch.garden.yard.YardChild;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.event.sound.PlaySoundEvent;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.NeoForge;

/** The slate's two switches that are only for whoever's game it is: how loud the yard is, and whether anything in it flashes. Both are gentle until they're changed. */
@Mod(value = DarkTorchMod.MODID, dist = Dist.CLIENT)
public final class YardSettings {
    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();
    static final ModConfigSpec.BooleanValue QUIET = B.comment("Stone children's sounds are soft").define("quiet_sounds", true);
    static final ModConfigSpec.BooleanValue NO_FLASHES = B.comment("Nothing of the stone children's flashes").define("no_flashes", true);
    private static final ModConfigSpec SPEC = B.build();
    private static final float SOFT = 0.12f;
    /** Blocks: how near one of them has to be to a chime for it to be theirs. */
    private static final double GAMES = 17;

    public YardSettings(IEventBus bus, ModContainer mod) {
        mod.registerConfig(ModConfig.Type.CLIENT, SPEC, "darktorch-garden-yard-client.toml");
        NeoForge.EVENT_BUS.addListener(YardSettings::sound);
        Slate.opens = () -> Minecraft.getInstance().gui.setScreen(new SlateScreen());
        Slate.totals = t -> SlateScreen.yours = t.yours();
        Slate.pages = SlateScreen::has;
    }

    /** For whoever draws something bright and sudden. */
    public static boolean flashes() {
        return SPEC.isLoaded() && !NO_FLASHES.get();
    }

    static boolean quiet() {
        return SPEC.isLoaded() && QUIET.get();
    }

    private static boolean theirs(Entity e) {
        return e instanceof YardChild || e instanceof RollingHoop || e instanceof GateRing || e instanceof Scratch || e instanceof Toy || e instanceof Prop || e instanceof Pennant || e instanceof Castle || e instanceof Mark || e instanceof Guest;
    }

    /** Every sound a child makes comes from where she is. */
    private static void sound(PlaySoundEvent e) {
        SoundInstance s = e.getSound();
        var level = Minecraft.getInstance().level;
        if (s == null || level == null || s.isRelative() || s.isLooping() || !SPEC.isLoaded() || !QUIET.get()) return;
        Vec3 at = new Vec3(s.getX(), s.getY(), s.getZ());
        // Theirs is whatever's just by one of them, or by something they play with, and a splash or a bell a little further off.
        String path = s.getIdentifier().getPath();
        // The chimes of their games come from the middle of one, which may be you; a note block's own are music, and nobody else's business.
        boolean game = s.getSource() == net.minecraft.sounds.SoundSource.NEUTRAL && path.startsWith("block.note_block.");
        double far = game ? 2 * GAMES : path.contains("bell") ? 6 : path.contains("splash") || path.contains("water") ? 4 : 1;
        if (level.getEntitiesOfClass(Entity.class, AABB.ofSize(at, far, far, far), YardSettings::theirs).isEmpty()) return;
        e.setSound(new SimpleSoundInstance(s.getIdentifier(), s.getSource(), SOFT, 1.1f, RandomSource.create(), false, 0, s.getAttenuation(), at.x, at.y, at.z, false));
    }
}
