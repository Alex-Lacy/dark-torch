package darktorch.abyss.kin;

import darktorch.DarkTorchMod;
import darktorch.abyss.Abyss;
import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.AbyssRules;
import darktorch.abyss.mob.GevurahBeasts;
import darktorch.relic.RelicItem;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Silverfish;
import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.VanillaGameEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jspecify.annotations.Nullable;

/** Hod's creatures. They keep the archive, and they go by what they hear. */
public final class ArchiveMobs {
    private ArchiveMobs() {}

    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, DarkTorchMod.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<Filer>> FILER = type("filer", Filer::new, MobCategory.CREATURE, 0.5f, 0.85f, 0.7f);
    public static final DeferredHolder<EntityType<?>, EntityType<Shelver>> SHELVER = type("shelver", Shelver::new, MobCategory.MONSTER, 1.7f, 3.3f, 2.9f);
    public static final DeferredHolder<EntityType<?>, EntityType<WritingHand>> WRITING_HAND = type("writing_hand", WritingHand::new, MobCategory.MISC, 0.7f, 1, 0.5f);
    public static final DeferredHolder<EntityType<?>, EntityType<Bookworm>> BOOKWORM = type("bookworm", Bookworm::new, MobCategory.CREATURE, 0.7f, 0.45f, 0.2f);
    public static final DeferredHolder<EntityType<?>, EntityType<WallEar>> WALL_EAR = type("wall_ear", WallEar::new, MobCategory.MISC, 0.6f, 1, 0.5f);
    public static final DeferredHolder<EntityType<?>, EntityType<PaperSkeleton>> PAPER_SKELETON = type("paper_skeleton", PaperSkeleton::new, MobCategory.MONSTER, 0.6f, 1.99f, 1.74f);
    public static final DeferredHolder<EntityType<?>, EntityType<InkSilverfish>> INK_SILVERFISH = type("ink_silverfish", InkSilverfish::new, MobCategory.MONSTER, 0.4f, 0.3f, 0.13f);

    static {
        for (var type : List.of(FILER, SHELVER, BOOKWORM, WALL_EAR, PAPER_SKELETON, INK_SILVERFISH)) AbyssBlocks.addToTab(AbyssBlocks.ITEMS.registerItem(type.getId().getPath() + "_spawn_egg", SpawnEggItem::new, p -> p.spawnEgg(type.get())));
    }

    private static <T extends Mob> DeferredHolder<EntityType<?>, EntityType<T>> type(String id, EntityType.EntityFactory<T> make, MobCategory kind, float w, float h, float eye) {
        return TYPES.register(id, key -> {
            var of = EntityType.Builder.of(make, kind).sized(w, h).eyeHeight(eye).clientTrackingRange(8);
            return (kind == MobCategory.MONSTER ? of.notInPeaceful() : of).build(ResourceKey.create(Registries.ENTITY_TYPE, key));
        });
    }

    public static void register(IEventBus modBus) {
        TYPES.register(modBus);
        modBus.addListener(ArchiveMobs::attributes);
        NeoForge.EVENT_BUS.addListener(ArchiveMobs::sounded);
    }

    /**
     * Balance's numbers (balance/floor-changes.md, Part G, 25 December): an ordinary hit is about a heart, set for one landing,
     * because in Hod a blow lands again where you stood. The Paper Skeleton's 14 and its letter-knife's 3 make 17; the
     * Shelver's swat keeps its share of the slam.
     */
    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(FILER.get(), Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 8).add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.STEP_HEIGHT, 1).build());
        event.put(SHELVER.get(), Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 120).add(Attributes.ATTACK_DAMAGE, 27).add(Attributes.ARMOR, 10).add(Attributes.MOVEMENT_SPEED, 0.24).add(Attributes.STEP_HEIGHT, 1.2).add(Attributes.KNOCKBACK_RESISTANCE, 1).add(Attributes.FOLLOW_RANGE, 40).build());
        event.put(WRITING_HAND.get(), Animal.createAnimalAttributes().build());
        event.put(BOOKWORM.get(), Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 8).add(Attributes.MOVEMENT_SPEED, 0.1).add(Attributes.STEP_HEIGHT, 1).build());
        event.put(WALL_EAR.get(), Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 1).add(Attributes.KNOCKBACK_RESISTANCE, 1).build());
        event.put(PAPER_SKELETON.get(), AbstractSkeleton.createAttributes().add(Attributes.MAX_HEALTH, 45).add(Attributes.ATTACK_DAMAGE, 14).add(Attributes.MOVEMENT_SPEED, 0.27).build());
        event.put(INK_SILVERFISH.get(), Silverfish.createAttributes().add(Attributes.MAX_HEALTH, 10).add(Attributes.ATTACK_DAMAGE, 6).build());
    }

    // ---- What's heard ----

    /** Something loud: where, who made it, and when. */
    private record Noise(ServerLevel level, Vec3 at, UUID by, long when) {}

    private static final List<Noise> NOISES = new ArrayList<>();
    /** How long it can still be heard, in ticks. */
    private static final int LASTS = 20;
    private static final Set<Holder<GameEvent>> LOUD = Set.of(GameEvent.BLOCK_DESTROY, GameEvent.EXPLODE, GameEvent.ENTITY_DAMAGE, GameEvent.HIT_GROUND, GameEvent.PROJECTILE_LAND, GameEvent.INSTRUMENT_PLAY, GameEvent.BLOCK_PLACE);

    private static void sounded(VanillaGameEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        Entity by = event.getContext().sourceEntity();
        if (by instanceof Projectile shot && shot.getOwner() != null) by = shot.getOwner();
        if (!(by instanceof ServerPlayer p) || p.isCreative() || p.isSpectator()) return;
        // On tiptoe nothing but breaking and hitting is loud, and only running feet are.
        Holder<GameEvent> what = event.getVanillaEvent();
        boolean loud = LOUD.contains(what) && !(p.isCrouching() && (what == GameEvent.BLOCK_PLACE || what == GameEvent.HIT_GROUND)) || what == GameEvent.STEP && p.isSprinting();
        if (loud) noise(level, event.getEventPosition(), p.getUUID());
    }

    static void noise(ServerLevel level, Vec3 at, UUID by) {
        long now = level.getGameTime();
        NOISES.removeIf(n -> n.level != level || n.when < now - LASTS || n.when > now);
        if (NOISES.size() < 60) NOISES.add(new Noise(level, at, by, now));
    }

    /** The latest thing it can hear from no further off than that, made after a moment, or nothing. */
    private static @Nullable Noise heard(Mob me, double far, long since) {
        Noise last = null;
        long now = me.level().getGameTime();
        for (Noise n : NOISES) if (n.level == me.level() && n.when > since && n.when <= now && n.when >= now - LASTS && n.at.distanceToSqr(me.position()) < far * far && Math.abs(n.at.y - me.getY()) < 7 && (last == null || n.when > last.when)) last = n;
        return last;
    }

    private static @Nullable ServerPlayer who(ServerLevel level, @Nullable UUID id) {
        return id != null && level.getPlayerByUUID(id) instanceof ServerPlayer p && p.isAlive() && AbyssRules.canHurt(p) ? p : null;
    }

    // ---- Where they come ----

    private static final int EVERY = 60;
    private static final double COUNTED = 56, NEAR = 9, FAR = 34;

    static void tick(ServerLevel level, ServerPlayer p) {
        long now = level.getGameTime() + p.getId() * 7L;
        if (now % 20 == 0) for (Display.TextDisplay t : level.getEntitiesOfClass(Display.TextDisplay.class, p.getBoundingBox().inflate(COUNTED), t -> t.entityTags().contains(WRITTEN) && t.tickCount > 400)) t.discard();
        if (now % EVERY != 0 || !level.getGameRules().get(GameRules.SPAWN_MOBS)) return;
        RandomSource r = level.getRandom();
        boolean harm = level.getDifficulty() != Difficulty.PEACEFUL && level.getGameRules().get(GameRules.SPAWN_MONSTERS);
        // One in the great halls only, which is for it to say.
        if (harm) {
            BlockPos hall = somewhere(level, p, r);
            if (hall != null && darktorch.abyss.mob.FloorAngels.come(level, hall, r)) return;
        }
        switch (r.nextInt(8)) {
            case 0, 1 -> come(level, p, FILER.get(), Filer.class, 4, 1 + r.nextInt(2));
            case 2 -> {
                if (harm) come(level, p, SHELVER.get(), Shelver.class, 1, 1);
            }
            case 3 -> come(level, p, BOOKWORM.get(), Bookworm.class, 1, 1);
            case 4, 5 -> {
                if (harm) come(level, p, PAPER_SKELETON.get(), PaperSkeleton.class, 3, 1 + r.nextInt(2));
            }
            case 6 -> {
                if (harm) come(level, p, INK_SILVERFISH.get(), InkSilverfish.class, 3, 1 + r.nextInt(3));
            }
            default -> {
                ear(level, p, r);
                if (r.nextInt(5) == 0) writes(level, p);
            }
        }
    }

    /** One of the Archive's hostile ones at this spot, as the dark halo calls them, in the shares they usually come in. Returns whether it came. */
    public static boolean one(ServerLevel level, BlockPos at, RandomSource r) {
        int k = r.nextInt(4);
        EntityType<? extends Mob> type = k == 0 ? SHELVER.get() : k == 1 ? INK_SILVERFISH.get() : PAPER_SKELETON.get();
        return level.noCollision(type.getSpawnAABB(at.getX() + 0.5, at.getY(), at.getZ() + 0.5)) && type.spawn(level, at, EntitySpawnReason.MOB_SUMMONED) != null;
    }

    private static @Nullable BlockPos somewhere(ServerLevel level, ServerPlayer p, RandomSource r) {
        double a = r.nextDouble() * Math.PI * 2, d = NEAR + r.nextDouble() * (FAR - NEAR);
        return GevurahBeasts.floor(level, BlockPos.containing(p.getX() + Math.cos(a) * d, p.getY() + 2, p.getZ() + Math.sin(a) * d), 6);
    }

    private static <T extends Mob> void come(ServerLevel level, ServerPlayer p, EntityType<T> type, Class<T> kind, int most, int n) {
        if (level.getEntitiesOfClass(kind, p.getBoundingBox().inflate(COUNTED, 9, COUNTED)).size() >= most) return;
        RandomSource r = level.getRandom();
        for (int tries = 0; tries < 10; tries++) {
            BlockPos at = somewhere(level, p, r);
            // What there is to meet has to be round a corner first.
            if (at == null || !level.noCollision(type.getSpawnAABB(at.getX() + 0.5, at.getY(), at.getZ() + 0.5)) || sees(level, p, Vec3.atCenterOf(at).add(0, 0.6, 0))) continue;
            for (int k = 0; k < n; k++) {
                BlockPos one = k == 0 ? at : GevurahBeasts.floor(level, at.offset(r.nextInt(5) - 2, 1, r.nextInt(5) - 2), 3);
                if (one != null) type.spawn(level, one, EntitySpawnReason.NATURAL);
            }
            return;
        }
    }

    /** Every place round one, the nearest first. */
    private static List<BlockPos> near(BlockPos at, int r, int up) {
        List<BlockPos> all = new ArrayList<>();
        for (BlockPos b : BlockPos.betweenClosed(at.offset(-r, -up, -r), at.offset(r, up, r))) all.add(b.immutable());
        all.sort(java.util.Comparator.comparingDouble(at::distSqr));
        return all;
    }

    private static boolean sees(ServerLevel level, ServerPlayer p, Vec3 at) {
        return level.clip(new net.minecraft.world.level.ClipContext(p.getEyePosition(), at, net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, p)).getType() == net.minecraft.world.phys.HitResult.Type.MISS;
    }

    private static boolean wall(ServerLevel level, BlockPos p) {
        BlockState s = level.getBlockState(p);
        return s.is(AbyssBlocks.HALL_PLASTER.get()) || s.is(AbyssBlocks.HALL_WAINSCOT.get());
    }

    /** The way out from a wall, if there's one beside that place, at the height of a head as well. */
    private static @Nullable Direction beside(ServerLevel level, BlockPos p) {
        for (Direction d : Direction.Plane.HORIZONTAL.shuffledCopy(level.getRandom())) if (wall(level, p.relative(d.getOpposite())) && level.isEmptyBlock(p) && level.isEmptyBlock(p.relative(d))) return d;
        return null;
    }

    private static void ear(ServerLevel level, ServerPlayer p, RandomSource r) {
        if (level.getEntitiesOfClass(WallEar.class, p.getBoundingBox().inflate(COUNTED, 5, COUNTED)).size() >= 2) return;
        for (int tries = 0; tries < 30; tries++) {
            BlockPos at = somewhere(level, p, r);
            if (at == null) continue;
            at = at.above();
            Direction out = beside(level, at);
            if (out == null || sees(level, p, Vec3.atCenterOf(at))) continue;
            WallEar.put(level, at, out);
            return;
        }
    }

    /** Only somebody who's being hunted is told so. */
    private static void writes(ServerLevel level, ServerPlayer p) {
        int n = hunting(level, p);
        if (n == 0 || !p.onGround() || !level.getEntitiesOfClass(WritingHand.class, p.getBoundingBox().inflate(40)).isEmpty()) return;
        Vec3 look = Vec3.directionFromRotation(0, p.getYRot());
        for (int tries = 0; tries < 40; tries++) {
            BlockPos at = p.blockPosition().offset(level.getRandom().nextInt(11) - 5, 1, level.getRandom().nextInt(11) - 5);
            Vec3 to = Vec3.atCenterOf(at).subtract(p.getEyePosition());
            if (to.horizontalDistanceSqr() < 4 || to.normalize().dot(look) < 0.5 || !AbyssRules.ready(level, at)) continue;
            Direction out = beside(level, at);
            if (out == null || !sees(level, p, Vec3.atCenterOf(at))) continue;
            WritingHand.come(level, at, out, p);
            return;
        }
    }

    static int hunting(ServerLevel level, LivingEntity p) {
        return level.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(48), m -> m.isAlive() && (m.getTarget() == p || m instanceof Filer f && p.getUUID().equals(f.after))).size();
    }

    // ---- The little golem ----

    /**
     * Clay the size of an inkwell. It sleeps folded up until something's loud, and then it has hold of whoever that was, by the leg. Twenty seconds
     * later it goes off with one thing they carry, to file it, and there's a slip to say where. Handed something, it does the same without a struggle.
     */
    public static class Filer extends Quiet {
        public static final int SLEEP = 1, WAKE = 2, CLING = 3, CARRY = 4;
        /** How long it holds on before it takes something, how long it's put out after being shaken off, and how long it runs with a thing at most. */
        public static final int HOLDS = 400;
        private static final int SULKS = 100, RUNS = 200;
        private static final double HEARS = 16;
        @Nullable UUID after;
        private long shaken = -1000, heardAt;

        public Filer(EntityType<? extends Animal> type, Level level) {
            super(type, level);
            setGuaranteedDrop(EquipmentSlot.MAINHAND);
            if (!level.isClientSide()) act(SLEEP);
        }

        @Override
        public int dies() {
            return 20;
        }

        public boolean laden() {
            return !getMainHandItem().isEmpty();
        }

        @Override
        protected void step(ServerLevel level) {
            noPhysics = act() == CLING;
            long now = level.getGameTime();
            ServerPlayer p = who(level, after);
            switch (act()) {
                case SLEEP -> {
                    getNavigation().stop();
                    if (laden() || now % 5 != 0) return;
                    Noise n = heard(this, HEARS, heardAt);
                    if (n != null && who(level, n.by) != null) wakes(n.by);
                }
                case WAKE -> {
                    if (p != null) turn(p.position().subtract(position()), 20);
                    if (at >= 16) act(0);
                }
                case CLING -> {
                    if (p == null || p.isSpectator() || p.distanceToSqr(this) > 36) {
                        go();
                        return;
                    }
                    Vec3 back = Vec3.directionFromRotation(0, p.yBodyRot + 115);
                    Vec3 to = p.position().add(back.scale(0.42));
                    setPos(to.x, to.y + 0.12, to.z);
                    setDeltaMovement(Vec3.ZERO);
                    needsSync = true;
                    turn(back.scale(-1), 180);
                    if (at % 60 == 30) playSound(SoundEvents.PACKED_MUD_STEP, 0.6f, 1.5f);
                    if (at >= HOLDS) takes(p);
                }
                case CARRY -> {
                    Vec3 from = p == null ? position() : p.position();
                    if (getNavigation().isDone()) {
                        Vec3 to = p == null ? DefaultRandomPos.getPos(this, 16, 5) : DefaultRandomPos.getPosAway(this, 20, 5, from);
                        if (to != null) getNavigation().moveTo(to.x, to.y, to.z, 1.35);
                    }
                    if (at >= RUNS || at > 60 && from.distanceToSqr(position()) > 24 * 24) files(level);
                }
                default -> {
                    if (laden()) {
                        act(CARRY);
                        return;
                    }
                    if (p == null || p.distanceToSqr(this) > 26 * 26 || now - shaken < SULKS) {
                        if (getNavigation().isDone() && random.nextInt(50) == 0) {
                            Vec3 to = DefaultRandomPos.getPos(this, 8, 3);
                            if (to != null) getNavigation().moveTo(to.x, to.y, to.z, 0.8);
                        }
                        if (at > 240) {
                            after = null;
                            heardAt = now;
                            act(SLEEP);
                        }
                        return;
                    }
                    if (now % 5 == 0) getNavigation().moveTo(p, 1.4);
                    if (distanceToSqr(p) < 1.7) act(CLING);
                }
            }
        }

        void wakes(UUID by) {
            if (act() != SLEEP || laden()) return;
            after = by;
            act(WAKE);
            playSound(SoundEvents.PACKED_MUD_PLACE, 0.7f, 1.6f);
        }

        private void go() {
            noPhysics = false;
            shaken = level().getGameTime();
            act(0);
        }

        /** Never a relic, nothing worn, and nothing that's ready to hand. */
        private void takes(ServerPlayer p) {
            List<Integer> could = new ArrayList<>();
            for (int k = 9; k < 36; k++) {
                ItemStack s = p.getInventory().getItem(k);
                if (!s.isEmpty() && !(s.getItem() instanceof RelicItem)) could.add(k);
            }
            noPhysics = false;
            if (could.isEmpty()) {
                go();
                return;
            }
            int k = could.get(random.nextInt(could.size()));
            holds(p.getInventory().removeItemNoUpdate(k));
        }

        private void holds(ItemStack what) {
            setItemSlot(EquipmentSlot.MAINHAND, what);
            setGuaranteedDrop(EquipmentSlot.MAINHAND);
            setPersistenceRequired();
            act(CARRY);
            playSound(SoundEvents.ITEM_PICKUP, 0.8f, 1.5f);
        }

        /** In the nearest thing with room in it, or failing that it sits down with it. Either way there's a slip. */
        private void files(ServerLevel level) {
            ItemStack what = getMainHandItem();
            String name = what.getHoverName().getString();
            int n = what.getCount();
            BlockPos where = blockPosition();
            for (BlockPos b : near(blockPosition(), 12, 3)) {
                if (!AbyssRules.ready(level, b) || !(level.getBlockEntity(b) instanceof RandomizableContainerBlockEntity box) || box.getLootTable() != null) continue;
                int slot = room(box);
                if (slot < 0) continue;
                box.setItem(slot, what.copy());
                box.setChanged();
                setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
                where = b;
                break;
            }
            ItemStack slip = new ItemStack(Items.PAPER);
            slip.set(DataComponents.CUSTOM_NAME, Component.translatable("item.darktorch.slip", name, n).withStyle(s -> s.withItalic(false)));
            slip.set(DataComponents.LORE, new ItemLore(List.of(Component.translatable("item.darktorch.slip.at", where.getX(), where.getY(), where.getZ()).withStyle(s -> s.withItalic(false).withColor(ChatFormatting.GRAY)))));
            ServerPlayer p = who(level, after);
            if (p == null || !p.addItem(slip)) spawnAtLocation(level, slip);
            after = null;
            getNavigation().stop();
            heardAt = level.getGameTime();
            act(SLEEP);
        }

        private static int room(Container box) {
            for (int k = 0; k < box.getContainerSize(); k++) if (box.getItem(k).isEmpty()) return k;
            return -1;
        }

        @Override
        public InteractionResult mobInteract(Player player, InteractionHand hand) {
            ItemStack s = player.getItemInHand(hand);
            if (s.isEmpty() && act() == SLEEP && laden()) {
                // Asked for, it's given back.
                if (!level().isClientSide()) {
                    player.setItemInHand(hand, getMainHandItem().copy());
                    setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
                }
                return InteractionResult.SUCCESS;
            }
            if (!s.isEmpty() && !laden()) {
                if (!level().isClientSide()) {
                    after = player.getUUID();
                    holds(s.copy());
                    player.setItemInHand(hand, ItemStack.EMPTY);
                }
                return InteractionResult.SUCCESS;
            }
            return super.mobInteract(player, hand);
        }

        @Override
        public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
            boolean held = act() == CLING;
            boolean hit = super.hurtServer(level, source, amount);
            if (hit && isAlive()) {
                if (source.getEntity() instanceof ServerPlayer p) after = p.getUUID();
                if (held) {
                    go();
                    Vec3 off = Vec3.directionFromRotation(0, getYRot() + 180);
                    setDeltaMovement(off.x * 0.4, 0.35, off.z * 0.4);
                } else if (act() == SLEEP) act(laden() ? CARRY : WAKE);
            }
            return hit;
        }

        /** For tests: it's been holding on to them that long. */
        public void clings(ServerPlayer to, int since) {
            after = to.getUUID();
            act(CLING);
            at = since;
        }

        @Override
        public boolean isPushable() {
            return act() != CLING && super.isPushable();
        }

        @Override
        public boolean removeWhenFarAway(double distance) {
            return !laden() && super.removeWhenFarAway(distance);
        }

        @Override
        protected SoundEvent getHurtSound(DamageSource source) {
            return SoundEvents.PACKED_MUD_HIT;
        }

        @Override
        protected SoundEvent getDeathSound() {
            return SoundEvents.PACKED_MUD_BREAK;
        }

        @Override
        protected void addAdditionalSaveData(ValueOutput out) {
            super.addAdditionalSaveData(out);
            if (after != null) out.putString("After", after.toString());
        }

        @Override
        protected void readAdditionalSaveData(ValueInput in) {
            super.readAdditionalSaveData(in);
            String s = in.getStringOr("After", "");
            after = s.isEmpty() ? null : UUID.fromString(s);
        }
    }

    // ---- The big golem ----

    /**
     * It works the shelves behind a stack of books and takes no notice of anybody until they're loud. Then it puts the books down, and almost nothing done
     * to its body matters. The word on its brow is bare then. Whoever takes the first letter off it has killed it.
     */
    public static class Shelver extends Fighter {
        public static final int WORK = 1, WALK = 2, HEARD = 3, SLAM = 4, SWAT = 5;
        /** When each blow lands and when it's over. */
        public static final int SLAM_LANDS = 20, SLAM_OVER = 40, SWAT_LANDS = 11, SWAT_OVER = 28;
        private static final double HEARS = 24;
        /** How many loud things in how long, and how long it keeps after somebody who's gone quiet. */
        private static final int TOO_MANY = 3, WITHIN = 100, FORGETS = 500;
        private int loud, next;
        private long lastHeard, first;

        public Shelver(EntityType<? extends Monster> type, Level level) {
            super(type, level);
            if (!level.isClientSide()) act(WORK);
        }

        @Override
        public int dies() {
            return 48;
        }

        /** With a stack in its arms it can't be got at. */
        public boolean bare() {
            return act() != WORK && act() != WALK && !(act() == HEARD && at < 13);
        }

        @Override
        protected void step(ServerLevel level) {
            long now = level.getGameTime();
            Noise n = heard(this, HEARS, lastHeard);
            if (n != null) {
                lastHeard = n.when;
                if (now - first > WITHIN) {
                    first = now;
                    loud = 0;
                }
                loud++;
                if ((loud >= TOO_MANY || getTarget() != null) && who(level, n.by) instanceof ServerPlayer p) hears(p);
            }
            LivingEntity to = getTarget();
            if (to != null && (!to.isAlive() || to.distanceToSqr(this) > 40 * 40 || now - lastHeard > FORGETS || to instanceof Player p && !AbyssRules.canHurt(p))) {
                setTarget(null);
                to = null;
            }
            switch (act()) {
                case WORK -> {
                    if (at > 120 && random.nextInt(60) == 0) {
                        Vec3 at = DefaultRandomPos.getPos(this, 12, 3);
                        if (at != null && getNavigation().moveTo(at.x, at.y, at.z, 0.6)) act(WALK);
                    }
                }
                case WALK -> {
                    if (getNavigation().isDone()) act(WORK);
                }
                case HEARD -> {
                    if (to != null) turn(to.position().subtract(position()), 8);
                    if (at >= 24) act(0);
                }
                case SLAM -> {
                    if (to != null && at < SLAM_LANDS - 5) turn(to.position().subtract(position()), 7);
                    if (at == SLAM_LANDS) lands(level, 3.9, 0.35, 1, 0.55);
                    if (at >= SLAM_OVER) rests(14);
                }
                case SWAT -> {
                    if (to != null && at < SWAT_LANDS - 3) turn(to.position().subtract(position()), 9);
                    if (at == SWAT_LANDS) lands(level, 4.1, -0.1, 0.65f, 0.2);
                    if (at >= SWAT_OVER) rests(10);
                }
                default -> {
                    if (to == null) {
                        if (at > 60) act(WORK);
                        return;
                    }
                    if (now % 5 == 0) getNavigation().moveTo(to, 1.15);
                    getLookControl().setLookAt(to, 20, 20);
                    if (tickCount < next || to.distanceToSqr(this) > 3.5 * 3.5 || !getSensing().hasLineOfSight(to)) return;
                    getNavigation().stop();
                    act(random.nextInt(5) < 3 ? SLAM : SWAT);
                    playSound(SoundEvents.PACKED_MUD_STEP, 1.6f, 0.5f);
                }
            }
        }

        private void rests(int ticks) {
            next = tickCount + ticks;
            act(0);
        }

        /** Everybody in front of it, as far round as that. */
        private void lands(ServerLevel level, double far, double round, float hard, double up) {
            Vec3 way = Vec3.directionFromRotation(0, yBodyRot);
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(far, 1, far), e -> e != this && e.isAlive() && !(e instanceof Quiet) && !(e instanceof Shelver))) {
                Vec3 to = e.position().subtract(position()).multiply(1, 0, 1);
                if (to.length() - e.getBbWidth() / 2 > far || to.lengthSqr() > 0.6 && to.normalize().dot(way) < round) continue;
                if (e.hurtServer(level, level.damageSources().mobAttack(this), (float) getAttributeValue(Attributes.ATTACK_DAMAGE) * hard)) {
                    Vec3 off = act() == SWAT ? Vec3.directionFromRotation(0, yBodyRot - 60) : way;
                    e.push(off.x * 0.7, up, off.z * 0.7);
                    e.needsSync = true;
                }
            }
            Vec3 at = position().add(way.scale(2));
            if (act() == SLAM) level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, level.getBlockState(BlockPos.containing(at).below())), at.x, getY() + 0.1, at.z, 40, 0.9, 0.1, 0.9, 0.15);
            playSound(act() == SLAM ? SoundEvents.MACE_SMASH_GROUND : SoundEvents.PLAYER_ATTACK_KNOCKBACK, 1.4f, 0.6f);
        }

        void hears(LivingEntity by) {
            lastHeard = level().getGameTime();
            setTarget(by);
            if (act() != WORK && act() != WALK) return;
            getNavigation().stop();
            act(HEARD);
            playSound(SoundEvents.BOOK_PUT, 1.6f, 0.5f);
        }

        /** Where the first letter is now, about. */
        public Vec3 letter() {
            // It bows with a slam, and that brings it down to where a sword is.
            double bow = act() == SLAM ? Math.clamp((at - 17) / 3.0, 0, 1) * Math.clamp((38 - at) / 10.0, 0, 1) * Math.toRadians(45) : 0;
            double up = 2.31, on = 0.72, y = 0.75 + up * Math.cos(bow) - on * Math.sin(bow), z = on * Math.cos(bow) + up * Math.sin(bow);
            Vec3 way = Vec3.directionFromRotation(0, yBodyRot), left = Vec3.directionFromRotation(0, yBodyRot - 90);
            return position().add(way.scale(z)).add(left.scale(0.34)).add(0, y, 0);
        }

        @Override
        public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
            if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return super.hurtServer(level, source, amount);
            Entity with = source.getDirectEntity();
            AABB letter = new AABB(letter(), letter()).inflate(0.34);
            boolean struck = false;
            if (bare() && with instanceof Player p) struck = letter.contains(p.getEyePosition()) || letter.clip(p.getEyePosition(), p.getEyePosition().add(p.getLookAngle().scale(p.entityInteractionRange() + 1))).isPresent();
            else if (bare() && with instanceof Projectile shot) struck = letter.inflate(0.1).clip(shot.position().subtract(shot.getDeltaMovement()), shot.position().add(shot.getDeltaMovement().scale(2))).isPresent();
            if (struck) {
                level.sendParticles(ParticleTypes.CRIT, letter().x, letter().y, letter().z, 24, 0.15, 0.15, 0.15, 0.3);
                playSound(SoundEvents.CHISELED_BOOKSHELF_PICKUP_ENCHANTED, 2, 0.6f);
                return super.hurtServer(level, source, Float.MAX_VALUE);
            }
            boolean hit = super.hurtServer(level, source, amount * 0.1f);
            if (source.getEntity() instanceof ServerPlayer p && AbyssRules.canHurt(p)) hears(p);
            return hit;
        }

        @Override
        public boolean isPushable() {
            return false;
        }

        @Override
        public int getMaxHeadYRot() {
            return 25;
        }

        @Override
        protected SoundEvent getHurtSound(DamageSource source) {
            return SoundEvents.PACKED_MUD_HIT;
        }

        @Override
        protected SoundEvent getDeathSound() {
            return SoundEvents.PACKED_MUD_BREAK;
        }

        @Override
        protected void playStepSound(BlockPos pos, BlockState state) {
            playSound(SoundEvents.PACKED_MUD_STEP, 1, 0.5f);
        }

        @Override
        public float getVoicePitch() {
            return 0.5f;
        }
    }

    // ---- The hand that writes ----

    private static final String WRITTEN = "darktorch_written";

    /** Fingers of a man's hand. It writes on the wall how many things are after you, and it's never wrong. */
    public static class WritingHand extends Quiet {
        public static final int COME = 1, WRITE = 2, POINT = 3, GO = 4;
        private @Nullable UUID of;

        public WritingHand(EntityType<? extends Animal> type, Level level) {
            super(type, level);
            setNoGravity(true);
            noPhysics = true;
            if (!level.isClientSide()) act(COME);
        }

        static void come(ServerLevel level, BlockPos at, Direction out, ServerPlayer for_) {
            WritingHand h = WRITING_HAND.get().create(level, EntitySpawnReason.EVENT);
            if (h == null) return;
            Vec3 on = Vec3.atBottomCenterOf(at).add(out.getStepX() * 0.12, 0, out.getStepZ() * 0.12);
            h.snapTo(on.x, on.y + 0.1, on.z, out.getOpposite().toYRot(), 0);
            h.yBodyRot = h.yHeadRot = h.getYRot();
            h.of = for_.getUUID();
            level.addFreshEntity(h);
        }

        @Override
        public int dies() {
            return 1;
        }

        @Override
        protected void step(ServerLevel level) {
            getNavigation().stop();
            setDeltaMovement(Vec3.ZERO);
            switch (act()) {
                case COME -> {
                    if (at >= 24) act(WRITE);
                }
                case WRITE -> {
                    if (at % 8 == 0) playSound(SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, 0.35f, 1.6f);
                    if (at < 48) return;
                    ServerPlayer p = who(level, of);
                    writes(level, p == null ? 0 : hunting(level, p));
                    act(POINT);
                }
                case POINT -> {
                    if (at >= 40) act(GO);
                }
                default -> {
                    if (at >= 24) discard();
                }
            }
        }

        private void writes(ServerLevel level, int n) {
            Direction in = Direction.fromYRot(getYRot());
            CompoundTag text = new CompoundTag(), all = new CompoundTag();
            // Kept as a tally, in fives.
            text.putString("text", "|".repeat(Math.min(n, 20)).replaceAll("(.{5})", "$1 ").trim());
            text.putString("color", "#2a1a18");
            all.put("text", text);
            all.putInt("background", 0);
            Display.TextDisplay on = EntityTypes.TEXT_DISPLAY.create(level, EntitySpawnReason.EVENT);
            if (on == null || n == 0) return;
            on.load(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), all));
            Vec3 at = Vec3.atCenterOf(blockPosition()).add(in.getStepX() * 0.49, 0.2, in.getStepZ() * 0.49);
            on.snapTo(at.x, at.y, at.z, in.getOpposite().toYRot(), 0);
            on.addTag(WRITTEN);
            level.addFreshEntity(on);
        }

        @Override
        public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
            return source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && super.hurtServer(level, source, amount);
        }

        @Override
        public boolean isPickable() {
            return false;
        }

        @Override
        public boolean isPushable() {
            return false;
        }

        @Override
        protected void doPush(Entity other) {}
    }

    // ---- The bookworm ----

    /** It eats its way through the shelves, and nobody mends where it's been. Paper makes it go on. */
    public static class Bookworm extends Quiet {
        public static final int EAT = 1, CURL = 2;
        private static final int MEALS = 4, CHEWS = 48;
        private int left = 2, rests = 100;
        private @Nullable BlockPos meal;

        public Bookworm(EntityType<? extends Animal> type, Level level) {
            super(type, level);
        }

        @Override
        public int dies() {
            return 18;
        }

        static boolean eats(BlockState s) {
            return s.is(AbyssBlocks.ARCHIVE_SHELF.get()) || s.is(AbyssBlocks.ARCHIVE_SHELF_WORN.get()) || s.is(AbyssBlocks.ARCHIVE_SHELF_EMPTY.get()) || s.is(AbyssBlocks.CARD_DRAWERS.get()) || s.is(AbyssBlocks.PIGEONHOLES.get())
                    || s.is(AbyssBlocks.HALL_WAINSCOT.get()) || s.is(AbyssBlocks.HALL_PLASTER.get()) || s.is(AbyssBlocks.HALLWOOD_PLANKS.get()) || s.is(Blocks.BOOKSHELF);
        }

        @Override
        protected void step(ServerLevel level) {
            Player p = level.getNearestPlayer(this, 3.5);
            boolean startled = p != null && !p.isCrouching() && !p.isSpectator() && p.getDeltaMovement().horizontalDistanceSqr() > 0.012;
            if (startled && act() != CURL) {
                getNavigation().stop();
                meal = null;
                act(CURL);
                return;
            }
            switch (act()) {
                case CURL -> {
                    if (startled) at = Math.min(at, 15);
                    if (at > 80) act(0);
                }
                case EAT -> {
                    if (meal == null || !eats(level.getBlockState(meal))) {
                        act(0);
                        return;
                    }
                    turn(Vec3.atBottomCenterOf(meal).subtract(position()), 20);
                    if (at % 12 == 4) {
                        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, level.getBlockState(meal)), getX() + (meal.getX() + 0.5 - getX()) * 0.55, getY() + 0.3, getZ() + (meal.getZ() + 0.5 - getZ()) * 0.55, 8, 0.12, 0.12, 0.12, 0.02);
                        playSound(SoundEvents.CHISELED_BOOKSHELF_PICKUP, 0.6f, 1.6f);
                    }
                    if (at < CHEWS) return;
                    level.setBlock(meal, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
                    Vec3 in = Vec3.atBottomCenterOf(meal);
                    getMoveControl().setWantedPosition(in.x, in.y, in.z, 1);
                    // On through the same wall, if there's more of it.
                    BlockPos on = meal.relative(Direction.getApproximateNearest(in.subtract(position()).multiply(1, 0, 1)));
                    left--;
                    rests = left > 0 ? 40 : 2400;
                    meal = left > 0 && eats(level.getBlockState(on)) ? on : null;
                    act(0);
                }
                default -> {
                    if (rests > 0) rests--;
                    if (rests == 0 && left <= 0) left = MEALS;
                    if (meal != null) {
                        if (rests == 0 && position().distanceToSqr(Vec3.atBottomCenterOf(meal)) < 1.9) act(EAT);
                        else if (at % 20 == 0) getNavigation().moveTo(meal.getX() + 0.5, meal.getY(), meal.getZ() + 0.5, 1);
                        if (at > 300) meal = null;
                        return;
                    }
                    if (rests == 0 && at % 20 == 0 && level.getGameRules().get(GameRules.MOB_GRIEFING)) for (BlockPos b : near(blockPosition(), 5, 0)) if (AbyssRules.ready(level, b) && eats(level.getBlockState(b))) {
                        meal = b;
                        at = 1;
                        return;
                    }
                    if (getNavigation().isDone() && random.nextInt(80) == 0) {
                        Vec3 to = DefaultRandomPos.getPos(this, 6, 2);
                        if (to != null) getNavigation().moveTo(to.x, to.y, to.z, 1);
                    }
                }
            }
        }

        @Override
        public InteractionResult mobInteract(Player player, InteractionHand hand) {
            ItemStack s = player.getItemInHand(hand);
            if (!s.is(Items.PAPER) && !s.is(Items.BOOK)) return super.mobInteract(player, hand);
            if (!level().isClientSide()) {
                s.consume(1, player);
                left = MEALS;
                rests = 0;
                act(0);
                playSound(SoundEvents.CHISELED_BOOKSHELF_PICKUP, 0.8f, 1.8f);
            }
            return InteractionResult.SUCCESS;
        }
    }

    // ---- The ear in the wall ----

    /** What's loud within twelve blocks of it, every golem on that storey hears. */
    public static class WallEar extends Quiet {
        public static final int HEARD = 1;
        private static final double HEARS = 12, TELLS = 64;
        private long lastHeard;

        public WallEar(EntityType<? extends Animal> type, Level level) {
            super(type, level);
            setNoGravity(true);
            noPhysics = true;
        }

        public static @Nullable WallEar put(ServerLevel level, BlockPos at, Direction out) {
            WallEar e = WALL_EAR.get().create(level, EntitySpawnReason.NATURAL);
            if (e == null) return null;
            e.snapTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, out.toYRot(), 0);
            e.yBodyRot = e.yHeadRot = e.getYRot();
            level.addFreshEntity(e);
            return e;
        }

        @Override
        public int dies() {
            return 1;
        }

        @Override
        protected void step(ServerLevel level) {
            setDeltaMovement(Vec3.ZERO);
            if (act() == HEARD && at >= 24) act(0);
            Noise n = act() == HEARD ? null : heard(this, HEARS, lastHeard);
            if (n == null || !(who(level, n.by) instanceof ServerPlayer p)) return;
            lastHeard = n.when;
            act(HEARD);
            playSound(SoundEvents.SCULK_CLICKING, 0.7f, 0.7f);
            AABB storey = getBoundingBox().inflate(TELLS, 5, TELLS);
            for (Shelver s : level.getEntitiesOfClass(Shelver.class, storey)) s.hears(p);
            for (Filer f : level.getEntitiesOfClass(Filer.class, storey)) f.wakes(p.getUUID());
        }

        @Override
        public boolean isPushable() {
            return false;
        }

        @Override
        protected void doPush(Entity other) {}

        @Override
        protected @Nullable SoundEvent getHurtSound(DamageSource source) {
            return null;
        }

        @Override
        protected SoundEvent getDeathSound() {
            return SoundEvents.CALCITE_STEP;
        }
    }

    // ---- The ordinary ones ----

    /** Paper over bones, and it goes up like paper. */
    public static class PaperSkeleton extends Skeleton {
        public PaperSkeleton(EntityType<? extends Skeleton> type, Level level) {
            super(type, level);
        }

        @Override
        protected void populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty) {
            setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(AbyssBlocks.LETTER_KNIFE.get()));
            setDropChance(EquipmentSlot.MAINHAND, 0.06f);
        }

        @Override
        public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
            return super.hurtServer(level, source, source.is(DamageTypeTags.IS_FIRE) ? amount * 3 : amount);
        }
    }

    /** It has been in the ink. */
    public static class InkSilverfish extends Silverfish {
        public InkSilverfish(EntityType<? extends Silverfish> type, Level level) {
            super(type, level);
        }

        @Override
        public void die(DamageSource source) {
            super.die(source);
            if (level() instanceof ServerLevel level) level.sendParticles(ParticleTypes.SQUID_INK, getX(), getY() + 0.1, getZ(), 14, 0.2, 0.05, 0.2, 0.02);
        }
    }
}
