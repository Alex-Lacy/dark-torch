package darktorch.raziel;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.network.PacketDistributor;

/** Who is consulting this Book, and what its eye is doing. */
public class RazielBlockEntity extends BlockEntity {
    /** Seconds of steady light or dark before the eye changes, so it never flickers. */
    private static final int STEADY = 2 * 20;
    private static final double NEAR = 12, FOLLOWS = 6;
    /** How far past ordinary reach you may drift with the screen open. */
    private static final double DRIFT = 4;

    /** What everyone nearby can see of it. */
    public enum Mood { LIT, ASLEEP, WATCHING, LISTENING, ANSWERING, BREAKING }

    private Mood mood = Mood.LIT;
    private boolean dark;
    private int changing;
    private boolean looked;
    /** Those with its screen open, and who has been answering each since they opened it. */
    private final Map<UUID, Mode> listeners = new HashMap<>();
    /** Ticks the light of a breaking seal takes to spread and fade. */
    private static final int THROWN_FOR = 14;
    /** Ticks left of a seal breaking: a second of silence, then the crack of light. */
    private int breaking;
    private static final int BREAKS_FOR = 2 * Keeper.SILENCE;

    // Client only, eased each tick: how far the eye is open (0 to 1), how fast and how far the rings have turned, and how brightly it glows.
    public float open, openO, turn, turnO, glow, glowO, pupil = 1f, pupilO = 1f;
    private float speed;
    private int still;

    public RazielBlockEntity(BlockPos pos, BlockState state) {
        super(Raziel.TYPE.get(), pos, state);
    }

    public Mood mood() {
        return mood;
    }

    boolean dark() {
        look();
        return dark;
    }

    /** On loading or placing, take the light as it is rather than wait two seconds to find out. */
    private void look() {
        if (looked || level == null) return;
        looked = true;
        dark = isDark();
    }

    private boolean isDark() {
        return level.getMaxLocalRawBrightness(worldPosition.above()) <= RazielConfig.WAKES_AT_LIGHT.get();
    }

    // ---- Server ----

    void open(ServerPlayer p) {
        Keeper k = Keeper.current();
        if (k == null) return;
        Mode mode = k.mode(dark());
        if (mode == Mode.ALONE && !(dark() && RazielConfig.BOOK_ALONE.get() != RazielConfig.BookAlone.SILENT)) {
            p.sendOverlayMessage(Component.translatable(dark() ? "raziel.silent" : "raziel.lit"));
            return;
        }
        open(p, k, mode);
    }

    void open(ServerPlayer p, Keeper k, Mode mode) {
        listeners.put(p.getUUID(), mode);
        level.playSound(null, worldPosition, SoundEvents.BOOK_PAGE_TURN, SoundSource.BLOCKS, 1f, 0.8f);
        if (p.connection.hasChannel(Letters.Open.TYPE)) PacketDistributor.sendToPlayer(p, new Letters.Open(worldPosition, mode, mode == Mode.MACHINE ? Component.translatable("raziel.greet.machine", p.getGameProfile().name()) : Deeds.greeting(p),
                Letters.said(k.said(p, mode)), k.thinking(p.getUUID(), mode), Letters.View.of(k, p, mode)));
    }

    /** Whether this player opened this Book (so the claim it stands in let them) and is still beside it. */
    boolean hears(ServerPlayer p) {
        return listeners.containsKey(p.getUUID()) && p.isAlive() && p.level() == level && p.isWithinBlockInteractionRange(worldPosition, DRIFT);
    }

    /** Who answers this player here, or null if they haven't opened it. */
    Mode answers(ServerPlayer p) {
        return listeners.get(p.getUUID());
    }

    void leave(ServerPlayer p) {
        listeners.remove(p.getUUID());
    }

    void sealBreaks() {
        breaking = BREAKS_FOR;
    }

    static void serverTick(Level level, BlockPos pos, BlockState state, RazielBlockEntity b) {
        b.look();
        if (b.isDark() == b.dark) b.changing = 0;
        else if (++b.changing >= STEADY) {
            b.dark = !b.dark;
            b.changing = 0;
        }
        Keeper k = Keeper.current();
        boolean answering = false;
        for (var it = b.listeners.keySet().iterator(); it.hasNext(); ) {
            UUID id = it.next();
            if (!(level.getPlayerByUUID(id) instanceof ServerPlayer p) || !b.hears(p)) it.remove();
            else answering |= k != null && k.thinking(id);
        }
        if (b.breaking > 0) b.breaking--;
        Mood now = b.breaking > 0 ? Mood.BREAKING : !b.dark && b.listeners.isEmpty() ? Mood.LIT : answering ? Mood.ANSWERING : k == null || k.sleep() != Keeper.Sleep.AWAKE ? Mood.ASLEEP
                : b.listeners.isEmpty() ? Mood.WATCHING : Mood.LISTENING;
        if (now == b.mood) return;
        b.mood = now;
        level.sendBlockUpdated(pos, state, state, 2);
    }

    // ---- What clients are told ----

    @Override
    protected void saveAdditional(ValueOutput out) {
        super.saveAdditional(out);
        out.putInt("Mood", mood.ordinal());
    }

    @Override
    protected void loadAdditional(ValueInput in) {
        super.loadAdditional(in);
        mood = Mood.values()[Mth.clamp(in.getIntOr("Mood", 0), 0, Mood.values().length - 1)];
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveCustomOnly(registries);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    // ---- Client ----

    /** The player it watches: whoever's screen this is, if they are near. Each player sees it look at them. */
    static void clientTick(Level level, BlockPos pos, BlockState state, RazielBlockEntity b) {
        Player p = level.getNearestPlayer(pos.getX() + 0.5, pos.getY() + 1.6, pos.getZ() + 0.5, NEAR, false);
        boolean near = p != null;
        b.openO = b.open;
        b.turnO = b.turn;
        b.glowO = b.glow;
        b.pupilO = b.pupil;
        // The eye opens over half a second. Asleep, it hangs half shut and drifts.
        float open = switch (b.mood) {
            case LIT -> 0f;
            case ASLEEP -> near ? 0.35f + 0.1f * Mth.sin(level.getGameTime() * 0.05f) : 0.06f;
            case WATCHING -> near ? 1f : 0.06f;
            case LISTENING, ANSWERING, BREAKING -> 1f;
        };
        b.open = Mth.approach(b.open, open, 0.1f);
        b.glow = Mth.approach(b.glow, b.mood == Mood.LIT ? 0f : b.mood == Mood.ASLEEP ? 0.45f : near || b.mood != Mood.WATCHING ? 1f : 0.3f, 0.06f);
        b.pupil = Mth.approach(b.pupil, b.mood == Mood.ANSWERING ? 0.55f : 1f, 0.08f);
        // Degrees a tick: once in 12 seconds awake, 6 listening, 1.5 answering.
        float speed = switch (b.mood) {
            case LIT -> 0f;
            case ASLEEP -> 0.4f;
            case WATCHING -> near ? 1.5f : 0f;
            case LISTENING -> 3f;
            case ANSWERING -> 12f;
            case BREAKING -> 0f;
        };
        b.speed += (speed - b.speed) * 0.1f;
        b.turn += b.speed;
        if (b.turn > 360000f) {
            b.turn -= 360000f;
            b.turnO -= 360000f;
        }
        b.still = b.mood == Mood.BREAKING ? b.still + 1 : 0;
        if (b.still > 0) {
            // The rings stop dead. After a second of silence the light cracks out of them.
            b.speed = 0;
            b.glow = b.still < Keeper.SILENCE ? 0.35f : 1f;
            if (b.still == Keeper.SILENCE) crack(level, pos);
        }
        if (b.mood != Mood.ANSWERING) return;
        long t = level.getGameTime();
        if (t % 40 == 0) level.playLocalSound(pos, SoundEvents.BEACON_AMBIENT, SoundSource.BLOCKS, 0.6f, 0.6f, false);
        if (t % 17 == 0) level.playLocalSound(pos, SoundEvents.BOOK_PAGE_TURN, SoundSource.BLOCKS, 0.5f, 1.2f, false);
    }

    /** Light is thrown off the rings, which the renderer draws, with a scatter of glyphs. The bell is the Keeper's, for the whole server. */
    private static void crack(Level level, BlockPos pos) {
        double x = pos.getX() + 0.5, y = pos.getY() + 1.63, z = pos.getZ() + 0.5;
        for (int i = 0; i < 32; i++) {
            double a = i * Math.PI * 2 / 32;
            level.addParticle(ParticleTypes.ENCHANT, x, y + 0.6, z, Math.cos(a) * 1.4, -0.5, Math.sin(a) * 1.4);
        }
        level.playLocalSound(pos, SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.BLOCKS, 1.5f, 0.6f, false);
    }

    /** How far the light thrown off by a breaking seal has gone, from 0 to 1, or 0 if there is none. */
    public float thrown(float partial) {
        return still < Keeper.SILENCE ? 0f : Math.min(1f, (still - Keeper.SILENCE + partial) / THROWN_FOR);
    }

    /** Within this many blocks the eye follows you. */
    public static double follows() {
        return FOLLOWS;
    }
}
