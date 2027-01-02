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

    /**
     * Someone's eyes: how many have grown, which of them are shut (one bit each, in the order they grew, so a shut eye keeps its own
     * spot), the time counted towards the next to close, and the game time until which manna keeps the glare off.
     */
    public record Eyes(int count, long shut, int outside, long calm) {
        public static final Eyes NONE = new Eyes(0, 0, 0, 0);
        static final Codec<Eyes> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.INT.fieldOf("count").forGetter(Eyes::count), Codec.LONG.optionalFieldOf("shut", 0L).forGetter(Eyes::shut),
                Codec.INT.optionalFieldOf("outside", 0).forGetter(Eyes::outside), Codec.LONG.optionalFieldOf("calm", 0L).forGetter(Eyes::calm)).apply(i, Eyes::new));
        /** Others are told how many there are, which are shut, and until when manna keeps the glare off. */
        static final StreamCodec<RegistryFriendlyByteBuf, Eyes> STREAM = StreamCodec.composite(ByteBufCodecs.VAR_INT, Eyes::count, ByteBufCodecs.VAR_LONG, Eyes::shut, ByteBufCodecs.VAR_LONG, Eyes::calm, (c, s, m) -> new Eyes(c, s, 0, m));

        public int closed() {
            return Long.bitCount(shut);
        }

        public int open() {
            return count - closed();
        }

        public int all() {
            return count;
        }

        public boolean isShut(int i) {
            return i < 64 && (shut >>> i & 1) != 0;
        }

        /** For tests: so many open, then so many shut after them. */
        public static Eyes of(int open, int closed) {
            return new Eyes(open + closed, closed == 0 ? 0 : (-1L >>> (64 - closed)) << open, 0, 0);
        }
    }

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, DarkTorchMod.MODID);
    public static final Supplier<AttachmentType<Eyes>> EYES = ATTACHMENTS.register("eyes", () -> AttachmentType.builder(() -> Eyes.NONE)
            .serialize(Eyes.CODEC.fieldOf("eyes"), e -> e.all() > 0).copyOnDeath().sync(Eyes.STREAM).build());
    /** How many eyes a creature of the Abyss was born with, by its floor (spec section 2): none in Keter, one in Chokmah, a dozen or more in Malkuth. */
    public static final Supplier<AttachmentType<Integer>> MOB_EYES = ATTACHMENTS.register("mob_eyes", () -> AttachmentType.builder(() -> 0)
            .serialize(Codec.INT.fieldOf("eyes"), n -> n > 0).sync(ByteBufCodecs.VAR_INT.cast()).build());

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

    /** Average minutes for one eye to open, by floor (the spec's starting numbers, for Balance), or 0 where none open. */
    public static double minutes(int slab) {
        return switch (slab) {
            case AbyssMap.KETER, AbyssMap.CHOKMAH, AbyssMap.BINAH -> 600;
            case AbyssMap.DAAT, AbyssMap.CHESED -> 180;
            case AbyssMap.GEVURAH, AbyssMap.TIFERET -> 60;
            case AbyssMap.NETZACH, AbyssMap.HOD -> 30;
            // None open in Pardes.
            case AbyssMap.PARADISE -> 0;
            default -> slab >= AbyssMap.YESOD && slab < AbyssMap.PARADISE ? 12 : 600;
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
        if (e.open() > 0) set(p, new Eyes(e.count(), e.shut(), e.outside(), p.level().getGameTime() + CALM));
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
        Eyes now = of(p), next = step(now, p.level().dimension() == Abyss.LEVEL, Slabs.slabAt(p.getBlockX(), p.getBlockZ()), lidded(p), p.getRandom(), fits(p));
        if (!next.equals(now)) set(p, next);
    }

    /** One look, EVERY ticks on: what someone's eyes become. Fits is how many their body has room for. */
    public static Eyes step(Eyes e, boolean inAbyss, int slab, boolean lidded, RandomSource r, int fits) {
        if (inAbyss) {
            double minutes = minutes(slab);
            if (lidded || minutes <= 0 || e.count >= Math.min(MOST, fits) || r.nextDouble() >= EVERY / (minutes * 60 * 20)) return e;
            return new Eyes(e.count + 1, e.shut, e.outside, e.calm);
        }
        if (e.open() == 0) return e;
        int outside = e.outside + EVERY;
        if (outside < CLOSES) return new Eyes(e.count, e.shut, outside, e.calm);
        // One of the open ones, any of them, shuts for good.
        int pick = r.nextInt(e.open());
        for (int i = 0; i < e.count; i++) if (!e.isShut(i) && pick-- == 0) return new Eyes(e.count, e.shut | 1L << i, 0, e.calm);
        return e;
    }

    /** For tests: as above, on a body with room for all of them. */
    public static Eyes step(Eyes e, boolean inAbyss, int slab, boolean lidded, RandomSource r) {
        return step(e, inAbyss, slab, lidded, r, MOST);
    }

    /** The seed someone's eyes are placed by. */
    public static long seed(net.minecraft.world.entity.Entity e) {
        return e.getUUID().getMostSignificantBits() ^ e.getUUID().getLeastSignificantBits();
    }

    private static final java.util.Map<Long, Integer> FITS = new java.util.concurrent.ConcurrentHashMap<>();

    static int fits(Player p) {
        return FITS.computeIfAbsent(seed(p), EyePlacer::fits);
    }

    /** How many eyes a creature is born with on a floor. */
    public static int born(int slab) {
        return switch (slab) {
            case AbyssMap.KETER -> 0;
            case AbyssMap.CHOKMAH -> 1;
            case AbyssMap.BINAH -> 2;
            case AbyssMap.DAAT -> 3;
            case AbyssMap.CHESED -> 4;
            case AbyssMap.GEVURAH -> 5;
            case AbyssMap.TIFERET -> 6;
            case AbyssMap.NETZACH -> 8;
            case AbyssMap.HOD -> 9;
            case AbyssMap.YESOD -> 11;
            case AbyssMap.FALL, 11, AbyssMap.MALKUTH -> 13;
            default -> 0;
        };
    }

    /** Wheels have their own round eyes, and eyes don't grow on what has no skin. */
    static boolean flesh(net.minecraft.world.entity.Mob m) {
        String name = m.getClass().getSimpleName();
        return !name.contains("Ophan") && !name.contains("WatchingEye") && !name.contains("Abaddon") && !(m instanceof net.minecraft.world.entity.animal.golem.AbstractGolem);
    }

    @SubscribeEvent
    static void born(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || event.loadedFromDisk() || event.getLevel().dimension() != Abyss.LEVEL) return;
        if (!(event.getEntity() instanceof net.minecraft.world.entity.Mob m) || m.hasData(MOB_EYES) || !flesh(m)) return;
        int n = born(Slabs.slabAt(m.getBlockX(), m.getBlockZ()));
        if (n > 0) m.setData(MOB_EYES, n);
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
