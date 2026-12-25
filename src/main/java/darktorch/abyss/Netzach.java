package darktorch.abyss;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import darktorch.DarkTorchMod;
import darktorch.abyss.mob.GardenQueen;
import darktorch.abyss.mob.LocustSwarm;
import darktorch.abyss.mob.NetzachMobs;
import darktorch.abyss.mob.Raven;
import darktorch.abyss.mob.RisenPlayer;
import darktorch.relic.RelicItem;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.level.block.CropGrowEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jspecify.annotations.Nullable;

/** Netzach, the Dead Garden. Nothing there stays dead: see {@link Bodies}. This is the birds, the Swarm, the Queen and the serpents' bite. */
public final class Netzach {
    private Netzach() {}

    static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, DarkTorchMod.MODID);
    /** The pomegranate's price: for as long as it lasts, nothing takes you upward but your own feet. */
    public static final DeferredHolder<MobEffect, MobEffect> BOUND = EFFECTS.register("bound_below", () -> new Plain(MobEffectCategory.NEUTRAL, 0x8A1C22)
            .addAttributeModifier(Attributes.JUMP_STRENGTH, DarkTorchMod.id("bound_below"), -1, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    /** Held in a web. */
    public static final DeferredHolder<MobEffect, MobEffect> WEBBED = EFFECTS.register("webbed", () -> new Plain(MobEffectCategory.HARMFUL, 0xC9CFC0));
    /** Caught in the Doorkeeper's flash. {@link Tiferet#LIT} */
    /** Spat on by the Hydra. A fire won't take from their hands. */
    public static final DeferredHolder<MobEffect, MobEffect> SAPPED = EFFECTS.register("sapped", () -> new Plain(MobEffectCategory.HARMFUL, 0xA8B878));
    /** The King's spear has been through their wings. */
    /** Drunk. It's only how things look: see the client's Drunk. */
    public static final DeferredHolder<MobEffect, MobEffect> DRUNK = EFFECTS.register("drunk", () -> new Plain(MobEffectCategory.NEUTRAL, 0x6E2347));
    static final DeferredHolder<MobEffect, MobEffect> WINDED = EFFECTS.register("winded", () -> new Plain(MobEffectCategory.HARMFUL, 0xD9B45A));
    static final DeferredHolder<MobEffect, MobEffect> LIT = EFFECTS.register("lit", () -> new Plain(MobEffectCategory.HARMFUL, 0xFFCF6A));
    /** A fiery serpent's bite. */
    public static final DeferredHolder<MobEffect, MobEffect> BITTEN = EFFECTS.register("fiery_bite", Bite::new);
    /** How long a bite burns, how long a web holds, how long you have to look at the bronze serpent and from how far, in ticks and blocks. */
    public static final int BITE = 640, CAUGHT = 60, LOOKS = 40;
    private static final double SIGHT = 24;

    static final class Plain extends MobEffect {
        Plain(MobEffectCategory category, int colour) {
            super(category, colour);
        }
    }

    /** It burns from the inside, so water does nothing for it. */
    private static final class Bite extends MobEffect {
        Bite() {
            super(MobEffectCategory.HARMFUL, 0xD8551E);
        }

        @Override
        public boolean shouldApplyEffectTickThisTick(int left, int amplifier) {
            return left % 40 == 0;
        }

        @Override
        public boolean applyEffectTick(ServerLevel level, LivingEntity e, int amplifier) {
            e.hurtServer(level, level.damageSources().onFire(), 1);
            level.sendParticles(ParticleTypes.SMALL_FLAME, e.getX(), e.getY() + e.getBbHeight() * 0.6, e.getZ(), 6, 0.2, 0.3, 0.2, 0.01);
            return true;
        }
    }

    // ---- What outlasts a restart ----

    /** A dead player walking about, and whether it has something there's only one of. */
    public record Risen(UUID body, String name, BlockPos at, boolean only) {
        private static final Codec<Risen> CODEC = RecordCodecBuilder.create(i -> i.group(UUIDUtil.CODEC.fieldOf("body").forGetter(Risen::body), Codec.STRING.fieldOf("name").forGetter(Risen::name),
                BlockPos.CODEC.fieldOf("at").forGetter(Risen::at), Codec.BOOL.fieldOf("only").forGetter(Risen::only)).apply(i, Risen::new));
    }

    /** Who has had their pomegranate and when (in real time), how many each tower has stripped, and where the risen are. */
    static final class Ledger extends SavedData {
        private static final Codec<Ledger> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.unboundedMap(Codec.STRING, Codec.LONG).fieldOf("counts").forGetter(l -> Map.copyOf(l.counts)),
                Risen.CODEC.listOf().fieldOf("risen").forGetter(l -> List.copyOf(l.risen.values()))).apply(i, Ledger::new));
        private static final SavedDataType<Ledger> TYPE = new SavedDataType<>(DarkTorchMod.id("netzach"), () -> new Ledger(Map.of(), List.of()), CODEC);
        private final Map<String, Long> counts;
        private final Map<UUID, Risen> risen = new HashMap<>();

        private Ledger(Map<String, Long> counts, List<Risen> risen) {
            this.counts = new HashMap<>(counts);
            for (Risen r : risen) this.risen.put(r.body, r);
        }

        static Ledger of(ServerLevel level) {
            return level.getDataStorage().computeIfAbsent(TYPE);
        }
    }

    /** Notes where a risen player is. */
    public static void rose(ServerLevel level, RisenPlayer r) {
        if (level.dimension() != Abyss.LEVEL) return;
        Ledger l = Ledger.of(level);
        l.risen.put(r.getUUID(), new Risen(r.getUUID(), r.called(), r.blockPosition(), r.all().stream().anyMatch(s -> s.getItem() instanceof RelicItem i && i.unique)));
        l.setDirty();
    }

    /** One of them is gone. */
    public static void fell(ServerLevel level, UUID body) {
        Ledger l = Ledger.of(level);
        if (l.risen.remove(body) != null) l.setDirty();
    }

    // ---- Every tick ----

    private static final Map<UUID, Integer> LOOKING = new HashMap<>();
    private static final Map<UUID, Long> SWARM = new HashMap<>();
    private static final Map<UUID, Deque<Component>> LINES = new HashMap<>();
    /** Who is in a bower now, by where its middle is. */
    private static final Map<UUID, Vec3> GUESTS = new HashMap<>();
    private static final int LINE = 75;

    static void clear() {
        LOOKING.clear();
        SWARM.clear();
        LINES.clear();
        GUESTS.clear();
        Bodies.clear();
    }

    static void tick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        Bodies.tick(level);
        Mire.tick(level);
        if (level.dimension() != Abyss.LEVEL) return;
        long now = level.getGameTime();
        for (ServerPlayer p : level.players()) {
            if (p.isSpectator() || !p.isAlive() || AbyssRules.slab(p) != AbyssMap.NETZACH) continue;
            darktorch.abyss.mob.AbyssSpawner.tick(level, AbyssLight.map(level), p);
            if (now % LINE == 0) say(p);
            if ((now + p.getId()) % 20 == 0) {
                var advancement = level.getServer().getAdvancements().get(DarkTorchMod.id("dead_garden"));
                if (advancement != null) p.getAdvancements().award(advancement, "reached");
                guest(level, p);
                ravens(level, p);
                swarm(level, p, now);
            }
            if ((now + p.getId()) % 200 == 0) unkindness(level, p);
        }
    }

    /** Both sides: what holds you down has to be felt where the moving is done. */
    static void held(PlayerTickEvent.Post event) {
        Player p = event.getEntity();
        if (p.isCreative() || p.isSpectator()) return;
        if (p.hasEffect(BOUND) && !p.onGround() && p.getDeltaMovement().y > 0) {
            p.setDeltaMovement(p.getDeltaMovement().multiply(1, 0, 1));
            if (p.isFallFlying() || p.onClimbable()) p.setDeltaMovement(p.getDeltaMovement().add(0, -0.08, 0));
        }
        if (p.hasEffect(BOUND) && p.getAbilities().flying) p.setDeltaMovement(p.getDeltaMovement().x, Math.min(0, p.getDeltaMovement().y), p.getDeltaMovement().z);
        if (p.hasEffect(WEBBED)) {
            p.setDeltaMovement(Vec3.ZERO);
            p.fallDistance = 0;
        }
        if (!(p instanceof ServerPlayer s)) return;
        if (p.hasEffect(WEBBED)) ground(s);
        if (p.hasEffect(BITTEN)) look(s);
        else LOOKING.remove(p.getUUID());
    }

    /** Shuts whatever is holding someone up. */
    public static void ground(ServerPlayer p) {
        ChesedStorms.drop(p);
    }

    /** Moses made a serpent of bronze and put it on a pole, and whoever was bitten and looked at it lived. */
    private static void look(ServerPlayer p) {
        ServerLevel level = p.level();
        boolean sees = p.pick(SIGHT, 1, false) instanceof net.minecraft.world.phys.BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK && level.getBlockState(hit.getBlockPos()).is(AbyssBlocks.BRONZE_SERPENT.get());
        int n = sees ? LOOKING.merge(p.getUUID(), 1, Integer::sum) : 0;
        if (!sees) {
            LOOKING.remove(p.getUUID());
            return;
        }
        if (n % 10 == 1) p.playSound(SoundEvents.COPPER_BULB_TURN_ON, 0.6f, 0.8f + n * 0.02f);
        if (n < LOOKS) return;
        LOOKING.remove(p.getUUID());
        p.removeEffect(BITTEN);
        level.playSound(null, p.blockPosition(), SoundEvents.BELL_RESONATE, SoundSource.PLAYERS, 0.8f, 1.5f);
        level.sendParticles(ParticleTypes.WAX_ON, p.getX(), p.getY() + 1, p.getZ(), 16, 0.4, 0.6, 0.4, 0.05);
    }

    // ---- Places ----

    static AbyssMap.@Nullable Island on(ServerLevel level, Vec3 at, AbyssMap.Kind kind, double within) {
        if (level.dimension() != Abyss.LEVEL || Slabs.slabAt((long) Math.floor(at.x), (long) Math.floor(at.z)) != AbyssMap.NETZACH) return null;
        Vec3 v = Slabs.virtual(at);
        for (AbyssMap.Island i : AbyssLight.map(level).islands(AbyssMap.NETZACH, v.x - within, v.z - within, v.x + within, v.z + within, v.y - 30, v.y + 30))
            if (i.kind() == kind && Math.hypot(i.x() - v.x, i.z() - v.z) <= within) return i;
        return null;
    }

    private static Vec3 real(Vec3 near, AbyssMap.Island i) {
        Vec3 v = Slabs.virtual(near);
        return new Vec3(i.x() + near.x - v.x, i.y(), i.z() + near.z - v.z);
    }

    /** The middle of the Bower a point is in, or null. */
    public static @Nullable Vec3 bower(ServerLevel level, Vec3 at) {
        AbyssMap.Island i = on(level, at, AbyssMap.Kind.CAMP, NetzachSites.HEDGE + 1);
        return i == null || NetzachSites.camp(i) != NetzachSites.Camp.BOWER || Math.abs(at.y - i.y()) > 14 ? null : real(at, i);
    }

    /** Whether the dead lie still here: near a Bower with somebody in it. */
    static boolean quiet(ServerLevel level, Vec3 at) {
        for (Vec3 g : GUESTS.values()) if (g.distanceToSqr(at) < 28 * 28) return true;
        return bower(level, at) != null;
    }

    // ---- The Queen ----

    /** Notes who has come into a Bower and who has gone. She speaks first. */
    private static void guest(ServerLevel level, ServerPlayer p) {
        Vec3 in = bower(level, p.position());
        boolean was = GUESTS.containsKey(p.getUUID());
        if (in == null) {
            if (was && !Bodies.owed(level, p).isEmpty()) LINES.computeIfAbsent(p.getUUID(), k -> new ArrayDeque<>()).add(line("leaving"));
            GUESTS.remove(p.getUUID());
            return;
        }
        GUESTS.put(p.getUUID(), in);
        if (!was) {
            greet(level, p);
            say(p);
        }
    }

    private static Component line(String key, Object... with) {
        return Component.translatable("message.darktorch.queen." + key, with);
    }

    private static final String[] NUMBERS = {"none", "one", "two", "three", "four", "five", "six", "seven", "eight", "nine", "ten", "eleven", "twelve"};

    private static void greet(ServerLevel level, ServerPlayer p) {
        Deque<Component> out = new ArrayDeque<>();
        int n = Bodies.owed(level, p).size();
        out.add(line("sit"));
        out.add(n == 0 ? line("nobody") : n == 1 ? line("one") : line("came", n < NUMBERS.length ? Component.translatable("message.darktorch.queen.number." + NUMBERS[n]) : Component.literal(String.valueOf(n))));
        Risen r = nearest(level, p);
        if (r != null) {
            out.add(line("walking", r.name, Component.translatable("message.darktorch.queen.way." + compass(r.at.getX() - p.getX(), r.at.getZ() - p.getZ()))));
            if (r.only) out.add(line("only"));
        }
        out.add(line(new String[] {"dies", "half", "planted", "never_burn"}[level.getRandom().nextInt(4)]));
        LINES.put(p.getUUID(), out);
    }

    private static @Nullable Risen nearest(ServerLevel level, ServerPlayer p) {
        return Ledger.of(level).risen.values().stream().filter(r -> Slabs.slabAt(r.at.getX(), r.at.getZ()) == AbyssMap.NETZACH).min(Comparator.comparingDouble(r -> r.at.distSqr(p.blockPosition()))).orElse(null);
    }

    /** One of eight. North is towards smaller z. */
    static String compass(double x, double z) {
        return new String[] {"north", "north_east", "east", "south_east", "south", "south_west", "west", "north_west"}[(int) Math.floorMod(Math.round(Math.toDegrees(Math.atan2(x, -z)) / 45), 8)];
    }

    private static void say(ServerPlayer p) {
        Deque<Component> lines = LINES.get(p.getUUID());
        if (lines == null || lines.isEmpty()) return;
        p.sendOverlayMessage(lines.poll());
        queen(p.level(), p.position(), GardenQueen.Act.SPEAK);
        p.level().playSound(null, p.blockPosition(), SoundEvents.AZALEA_LEAVES_STEP, SoundSource.NEUTRAL, 0.7f, 0.7f);
    }

    /** Has the Queen near there do something, if there is one. */
    static void queen(ServerLevel level, Vec3 near, GardenQueen.Act what) {
        for (GardenQueen q : level.getEntitiesOfClass(GardenQueen.class, new AABB(near, near).inflate(28))) q.does(what);
    }

    private static boolean had(Ledger l, ServerPlayer p) {
        return System.currentTimeMillis() - l.counts.getOrDefault("pomegranate " + p.getStringUUID(), 0L) < 86_400_000L;
    }

    /** One pomegranate each, every real day. */
    public static void asked(ServerPlayer p, GardenQueen q) {
        // Holding use asks five times a second. She answers once.
        if (q.act != null && q.tickCount - q.began < q.act.lasts) return;
        if (had(Ledger.of(p.level()), p)) {
            p.sendOverlayMessage(line("again"));
            q.does(GardenQueen.Act.SPEAK);
        } else q.give(p);
    }

    /** It has left her hand. */
    public static void handed(ServerPlayer p, GardenQueen q) {
        ServerLevel level = p.level();
        Ledger l = Ledger.of(level);
        long now = System.currentTimeMillis();
        String key = "pomegranate " + p.getStringUUID();
        if (had(l, p)) return;
        l.counts.put(key, now);
        l.setDirty();
        p.sendOverlayMessage(line("eat"));
        ItemStack fruit = new ItemStack(AbyssBlocks.POMEGRANATE.get());
        if (!p.getInventory().add(fruit)) p.drop(fruit, false, net.minecraft.util.Prediction.SERVER_ONLY);
        level.playSound(null, q.blockPosition(), SoundEvents.CAVE_VINES_PICK_BERRIES, SoundSource.NEUTRAL, 1, 0.8f);
    }

    /** What's planted here comes up grey, but for in her beds. */
    static void grows(CropGrowEvent.Pre event) {
        if (event.getLevel() instanceof ServerLevel level && level.dimension() == Abyss.LEVEL && Slabs.slabAt(event.getPos().getX(), event.getPos().getZ()) == AbyssMap.NETZACH && bower(level, Vec3.atCenterOf(event.getPos())) == null) event.setResult(CropGrowEvent.Pre.Result.DO_NOT_GROW);
    }

    // ---- Towers of silence ----

    private static final int[] PAYS = {12, 36, 80};
    private static final String STRIPPED = "darktorch_stripped";

    /** What dies on a tower's platform is the birds' at once, loot and all. After enough of them, the tower gives something back. */
    static boolean tower(ServerLevel level, Mob m) {
        AbyssMap.Island i = on(level, m.position(), AbyssMap.Kind.TOWER, 9.6);
        if (i == null || m.getY() < i.y() + NetzachSites.TOWER - 1 || m.getY() > i.y() + NetzachSites.TOWER + 7) return false;
        m.getPersistentData().putBoolean(STRIPPED, true);
        level.sendParticles(ParticleTypes.SQUID_INK, m.getX(), m.getY() + 0.8, m.getZ(), 40, 0.6, 0.8, 0.6, 0.12);
        for (int k = 0; k < 3; k++) level.playSound(null, m.blockPosition(), SoundEvents.PARROT_IMITATE_PHANTOM, SoundSource.NEUTRAL, 1.4f, 0.5f + k * 0.1f);
        Ledger l = Ledger.of(level);
        long n = l.counts.merge("tower " + i.hash(), 1L, Long::sum);
        l.setDirty();
        Vec3 mid = real(m.position(), i);
        for (int pay : PAYS) if (n == pay) {
            level.playSound(null, BlockPos.containing(mid), SoundEvents.BELL_BLOCK, SoundSource.BLOCKS, 2, 0.5f);
            for (ItemStack s : roll(level, "netzach_tower", mid)) level.addFreshEntity(new ItemEntity(level, mid.x + 4, i.y() + NetzachSites.TOWER + 6, mid.z, s, 0, 0, 0));
        }
        return true;
    }

    static boolean stripped(LivingEntity e) {
        return e.getPersistentData().getBooleanOr(STRIPPED, false);
    }

    public static List<ItemStack> roll(ServerLevel level, String table, Vec3 at) {
        var loot = level.getServer().reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, DarkTorchMod.id("chests/" + table)));
        return loot.getRandomItems(new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, at).create(LootContextParamSets.CHEST));
    }

    // ---- Ravens ----

    private static final double REACH = 16, CALLED = 48;
    private static final int STAYS = 1200, FLOCK = 5, EATERS = 3;

    private static void ravens(ServerLevel level, ServerPlayer p) {
        List<Raven> near = level.getEntitiesOfClass(Raven.class, Bodies.round(p.position(), 72), r -> !r.unkind());
        // Every roost and tower somebody's near has its birds.
        for (AbyssMap.Kind kind : new AbyssMap.Kind[] {AbyssMap.Kind.ROOST, AbyssMap.Kind.TOWER}) {
            AbyssMap.Island i = on(level, p.position(), kind, 56);
            if (i == null) continue;
            Vec3 home = real(p.position(), i).add(0, kind == AbyssMap.Kind.TOWER ? NetzachSites.TOWER : 6, 0);
            long have = near.stream().filter(r -> r.distanceToSqr(home) < 40 * 40).count();
            if (have < FLOCK && level.getGameRules().get(GameRules.SPAWN_MOBS) && AbyssRules.ready(level, BlockPos.containing(home))) bird(level, home, home.add(0, 14, 0), -1);
        }
        // Rotten flesh on the ground brings them, roost or no roost. They take nothing from whoever carries their token.
        for (ItemEntity meat : level.getEntitiesOfClass(ItemEntity.class, Bodies.round(p.position(), CALLED), e -> e.getItem().is(Items.ROTTEN_FLESH) && e.onGround() && e.getOwner() instanceof Player o && !o.getInventory().contains(Raven.FOLLOW))) {
            meat.getItem().shrink(1);
            if (meat.getItem().isEmpty()) meat.discard();
            List<Raven> come = near.stream().filter(r -> !r.busy() && r.distanceToSqr(meat) < CALLED * CALLED).limit(4).toList();
            for (int k = come.size(); k < 4; k++) {
                double a = level.getRandom().nextDouble() * Math.PI * 2;
                bird(level, meat.position(), meat.position().add(Math.cos(a) * 30, 22, Math.sin(a) * 30), STAYS);
            }
            level.playSound(null, meat.blockPosition(), SoundEvents.PARROT_IMITATE_PHANTOM, SoundSource.NEUTRAL, 2, 0.5f);
            for (Raven r : come) r.at(meat.position(), STAYS);
            break;
        }
        for (Mob m : level.getEntitiesOfClass(Mob.class, Bodies.round(p.position(), 64), Bodies::lies)) {
            List<Raven> free = near.stream().filter(r -> !r.busy() && r.distanceToSqr(m) < REACH * REACH * 2.2).sorted(Comparator.comparingDouble(r -> r.distanceToSqr(m))).limit(EATERS).toList();
            for (Raven r : free) r.feed(m);
        }
    }

    private static void bird(ServerLevel level, Vec3 home, Vec3 from, int ticks) {
        Raven r = NetzachMobs.RAVEN.get().create(level, EntitySpawnReason.NATURAL);
        if (r == null) return;
        r.snapTo(from.x, from.y, from.z, 0, 0);
        level.addFreshEntity(r.at(home, ticks));
    }

    // ---- The Unkindness ----

    private static final int MANY = 6, LONG = 20 * 150;
    private static final double HOST = 24;

    /** Leave enough bodies lying about for long enough, and something comes to wear them. */
    private static void unkindness(ServerLevel level, ServerPlayer p) {
        if (level.getDifficulty() == net.minecraft.world.Difficulty.PEACEFUL) return;
        List<Mob> owed = Bodies.owed(level, p);
        if (owed.size() < MANY || owed.stream().filter(m -> m.tickCount > LONG).count() < MANY / 2 || owed.stream().anyMatch(m -> Bodies.of(m).ridden()) || !level.getEntitiesOfClass(Raven.class, Bodies.round(p.position(), 96), Raven::unkind).isEmpty()) return;
        Mob into = owed.getFirst();
        flock(level, into.position().add(12, 20, 12), null, into);
        p.sendOverlayMessage(Component.translatable("message.darktorch.netzach.unkindness"));
    }

    static void flock(ServerLevel level, Vec3 from, @Nullable UUID left, @Nullable Mob to) {
        for (int k = 0; k < 7; k++) {
            Raven r = NetzachMobs.RAVEN.get().create(level, EntitySpawnReason.EVENT);
            if (r == null) return;
            r.snapTo(from.x + level.getRandom().nextGaussian(), from.y + 0.6 + level.getRandom().nextDouble(), from.z + level.getRandom().nextGaussian(), 0, 0);
            level.addFreshEntity(r.unkind(k == 0, left, to == null ? null : to.getUUID()));
        }
    }

    /** Killed, it bursts out of what it was wearing. */
    static void burst(ServerLevel level, Mob was) {
        level.playSound(null, was.blockPosition(), SoundEvents.PARROT_IMITATE_PHANTOM, SoundSource.HOSTILE, 2, 0.4f);
        level.sendParticles(ParticleTypes.SQUID_INK, was.getX(), was.getY() + 0.6, was.getZ(), 50, 0.4, 0.6, 0.4, 0.2);
        flock(level, was.position(), was.getUUID(), null);
    }

    /** The nearest body a flock could go into. */
    public static @Nullable Mob host(ServerLevel level, Vec3 from, @Nullable UUID left) {
        return level.getEntitiesOfClass(Mob.class, Bodies.round(from, HOST), m -> Bodies.fair(m) && !m.getUUID().equals(left) && !Bodies.of(m).ridden()).stream().min(Comparator.comparingDouble(m -> m.distanceToSqr(from))).orElse(null);
    }

    public static void ride(ServerLevel level, Mob m) {
        Bodies.ride(level, m);
    }

    // ---- The Swarm ----

    private static void swarm(ServerLevel level, ServerPlayer p, long now) {
        long when = SWARM.computeIfAbsent(p.getUUID(), k -> now + between(level));
        if (now < when) return;
        SWARM.put(p.getUUID(), now + between(level));
        if (!level.getEntitiesOfClass(LocustSwarm.class, Bodies.round(p.position(), 300)).isEmpty()) return;
        LocustSwarm.send(level, p);
        p.sendOverlayMessage(Component.translatable("message.darktorch.netzach.swarm"));
    }

    /** Ten to twenty minutes. */
    private static long between(ServerLevel level) {
        return 12000 + level.getRandom().nextInt(12000);
    }

    /** What the Swarm goes over, it finishes. */
    public static void swept(ServerLevel level, LocustSwarm s) {
        for (Mob m : level.getEntitiesOfClass(Mob.class, Bodies.round(s.position(), LocustSwarm.WIDE), Bodies::fair)) if (s.in(m.position(), s.position()) > 0) Bodies.crumble(level, m);
    }

    // ---- The risen ----

    /** Takes the pile that fell from a dead player. Last of all, so that whatever else wanted some of it has had it. */
    static void taken(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || event.isCanceled() || p.level().dimension() != Abyss.LEVEL || AbyssRules.slab(p) != AbyssMap.NETZACH) return;
        Vec3 at = ground(p.level(), p.position());
        if (at != null) RisenPlayer.lay(p.level(), p, at, event.getDrops());
    }

    /** Where somebody comes to rest: where they are, or below that, or if there's nothing below then on the nearest land. */
    static @org.jspecify.annotations.Nullable Vec3 ground(ServerLevel level, Vec3 from) {
        int lowest = (int) Slabs.downAt(AbyssMap.NETZACH) + 40;
        for (int ring = 0; ring <= 12; ring++) for (int k = 0, n = Math.max(1, ring * 6); k < n; k++) {
            double a = Math.PI * 2 * k / n;
            BlockPos.MutableBlockPos at = BlockPos.containing(from.x + Math.cos(a) * ring * 8, from.y + 0.01, from.z + Math.sin(a) * ring * 8).mutable();
            if (!AbyssRules.ready(level, at)) continue;
            // Off to one side, what's a little higher will do as well.
            if (ring > 0) at.move(0, 24, 0);
            boolean open = ring == 0;
            for (; at.getY() > lowest; at.move(0, -1, 0)) {
                boolean empty = level.getBlockState(at).getCollisionShape(level, at).isEmpty();
                if (!empty && open) {
                    if (ring > 0) return new Vec3(at.getX() + 0.5, at.getY() + 1, at.getZ() + 0.5);
                    return from.y - at.getY() <= 24 ? from : new Vec3(from.x, at.getY() + 1, from.z);
                }
                open = empty || ring == 0;
            }
        }
        return null;
    }
}
