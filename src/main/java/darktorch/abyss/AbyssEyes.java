package darktorch.abyss;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import darktorch.DarkTorchMod;
import java.util.function.Supplier;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * The eyes (abyss-eyes-spec.md): time spent deep in the Abyss grows them, now and then, faster the deeper you are. Nothing gives you
 * one and nothing tells you: you find them later. Each Minecraft day spent outside the Abyss closes one, and a closed one stays shut,
 * a lid on the skin. Only the spring in Pardes washes them away (AL, 2 January 2027), and it leaves the Sewn Lid: while you carry it,
 * no eye opens on you.
 */
@EventBusSubscriber(modid = DarkTorchMod.MODID)
public final class AbyssEyes {
    private AbyssEyes() {}

    /** How many can fit on a body. Placing stops earlier if there's no room left. */
    public static final int MOST = 48;
    /** How often it's looked at, in ticks. */
    static final int EVERY = 100;
    /** A Minecraft day outside closes one. */
    public static final int CLOSES = 24_000;

    /** Someone's eyes: open, closed, the time counted towards the next to close, and the game time until which manna keeps the glare off. */
    public record Eyes(int open, int closed, int outside, long calm) {
        public static final Eyes NONE = new Eyes(0, 0, 0, 0);
        static final Codec<Eyes> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.INT.fieldOf("open").forGetter(Eyes::open), Codec.INT.fieldOf("closed").forGetter(Eyes::closed),
                Codec.INT.optionalFieldOf("outside", 0).forGetter(Eyes::outside), Codec.LONG.optionalFieldOf("calm", 0L).forGetter(Eyes::calm)).apply(i, Eyes::new));
        /** Others are told how many are open and closed, and until when manna keeps the glare off. */
        static final StreamCodec<RegistryFriendlyByteBuf, Eyes> STREAM = StreamCodec.composite(ByteBufCodecs.VAR_INT, Eyes::open, ByteBufCodecs.VAR_INT, Eyes::closed, ByteBufCodecs.VAR_LONG, Eyes::calm, (o, c, m) -> new Eyes(o, c, 0, m));

        public int all() {
            return open + closed;
        }
    }

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, DarkTorchMod.MODID);
    public static final Supplier<AttachmentType<Eyes>> EYES = ATTACHMENTS.register("eyes", () -> AttachmentType.builder(() -> Eyes.NONE)
            .serialize(Eyes.CODEC.fieldOf("eyes"), e -> e.all() > 0).copyOnDeath().sync(Eyes.STREAM).build());

    public static void register(IEventBus modBus) {
        ATTACHMENTS.register(modBus);
    }

    public static Eyes of(Player p) {
        return p.getExistingData(EYES).orElse(Eyes.NONE);
    }

    /** For tests and commands. */
    public static void set(Player p, Eyes e) {
        p.setData(EYES, e);
    }

    /** Average minutes for one eye to open, by floor (the spec's starting numbers, for Balance). */
    public static double minutes(int slab) {
        return switch (slab) {
            case AbyssMap.KETER, AbyssMap.CHOKMAH, AbyssMap.BINAH -> 600;
            case AbyssMap.DAAT, AbyssMap.CHESED -> 180;
            case AbyssMap.GEVURAH, AbyssMap.TIFERET -> 60;
            case AbyssMap.NETZACH, AbyssMap.HOD -> 30;
            default -> slab >= AbyssMap.YESOD ? 12 : 600;
        };
    }

    /** How much further someone sees in the Abyss dark: 1.5% more for each open eye, up to 45%. */
    public static float sight(Player p) {
        return p == null ? 1 : 1 + Math.min(0.45f, 0.015f * of(p).open());
    }

    /** Past this many open eyes, overworld mobs notice you from further in daylight (what sees, is seen). */
    public static final int SEEN = 15;

    /** How bright the daylight glare is on someone, 0 to 1: under open sky, in the overworld, by day, more with more open eyes. */
    public static float glare(Player p) {
        int open = of(p).open();
        if (open == 0 || of(p).calm() > p.level().getGameTime() || p.level().dimension() != net.minecraft.world.level.Level.OVERWORLD || !p.level().isBrightOutside()) return 0;
        if (!p.level().canSeeSky(net.minecraft.core.BlockPos.containing(p.getEyePosition()))) return 0;
        return Math.min(1, open / 30f);
    }

    /** Past SEEN open eyes, mobs see someone in the glare from 1% further for each eye over, up to 20%. */
    public static double seen(Player p) {
        int over = of(p).open() - SEEN;
        return over <= 0 || glare(p) <= 0 ? 1 : 1 + Math.min(0.2, 0.01 * over);
    }

    @SubscribeEvent
    static void noticed(net.neoforged.neoforge.event.entity.living.LivingEvent.LivingVisibilityEvent event) {
        if (event.getEntity() instanceof Player p && event.getLookingEntity() != null) {
            double k = seen(p);
            if (k != 1) event.modifyVisibility(k);
        }
    }

    /** For 20 minutes after manna, the daylight glare is gone. */
    public static final int CALM = 24_000;

    /** Manna eaten: the ascent curse eased (AbyssRules.ease), and the glare gone a while. */
    public static void ateManna(ServerPlayer p) {
        AbyssRules.ease(p);
        Eyes e = of(p);
        if (e.open() > 0) set(p, new Eyes(e.open(), e.closed(), e.outside(), p.level().getGameTime() + CALM));
    }

    @SubscribeEvent
    static void ate(net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent.Finish event) {
        if (event.getEntity() instanceof ServerPlayer p && event.getItem().is(AbyssBlocks.MANNA.get())) ateManna(p);
    }

    /** Whether someone carries the Lid, which keeps every eye shut. */
    public static boolean lidded(Player p) {
        for (ItemStack s : p.getInventory()) if (s.is(AbyssBlocks.SEWN_LID.get())) return true;
        return false;
    }

    @SubscribeEvent
    static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || !p.isAlive() || p.isSpectator() || (p.tickCount + p.getId()) % EVERY != 0) return;
        Eyes now = of(p), next = step(now, p.level().dimension() == Abyss.LEVEL, Slabs.slabAt(p.getBlockX(), p.getBlockZ()), lidded(p), p.getRandom());
        if (!next.equals(now)) set(p, next);
    }

    /** One look, EVERY ticks on: what someone's eyes become. */
    public static Eyes step(Eyes e, boolean inAbyss, int slab, boolean lidded, RandomSource r) {
        if (inAbyss) {
            if (lidded || e.all() >= MOST || r.nextDouble() >= EVERY / (minutes(slab) * 60 * 20)) return e;
            return new Eyes(e.open + 1, e.closed, e.outside, e.calm);
        }
        if (e.open == 0) return e;
        int outside = e.outside + EVERY;
        return outside < CLOSES ? new Eyes(e.open, e.closed, outside, e.calm) : new Eyes(e.open - 1, e.closed + 1, 0, e.calm);
    }

    /** The spring in Pardes: every eye, open or shut, is washed away, and the Lid is left, unless it's already carried. */
    public static boolean has(ServerPlayer p) {
        return of(p).all() > 0;
    }

    public static void wash(ServerPlayer p) {
        p.removeData(EYES);
        if (lidded(p)) return;
        ItemStack lid = new ItemStack(AbyssBlocks.SEWN_LID.get());
        if (!p.getInventory().add(lid)) p.spawnAtLocation(p.level(), lid);
    }
}
