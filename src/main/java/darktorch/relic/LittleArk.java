package darktorch.relic;

import darktorch.abyss.mob.NetzachMobs;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.animal.equine.AbstractChestedHorse;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * The Little Ark (relics/build-entries/05-chesed.md, with the council's fix): a wooden ark three blocks each way. Lead or knock
 * a mob in at its door and it goes aboard: four kinds, two of each, eight in all. Open the hatch and choose who comes out; monsters
 * come out dazed for 5 seconds and no friend of yours. Sneak and use it with an empty hand to pack it up, everyone in it. Carried
 * full, it is too heavy to fly or glide with. Broken by force, everyone aboard is let out on the spot. Provisional, for AL's review.
 */
public final class LittleArk extends Entity {
    public static final int PLACES = 8, KINDS = 4, EACH = 2, DAZED = 100;
    private static final String ABOARD = "Aboard";
    private static final String SHAPE = "darktorch_ark_shape";
    private static final EntityDataAccessor<Integer> COUNT = SynchedEntityData.defineId(LittleArk.class, EntityDataSerializers.INT);
    /** Who is seen at each of the eight windows, four bits a window: 0 for nobody, otherwise a {@link Shape} and one. */
    private static final EntityDataAccessor<Integer> WINDOWS = SynchedEntityData.defineId(LittleArk.class, EntityDataSerializers.INT);
    private final List<CompoundTag> aboard = new ArrayList<>();
    private int knocks;
    /** How far down the door is, 1 for all the way, now and a tick ago. Only for drawing; below 0 until it is first seen. */
    private float ramp = -1, rampBefore = -1;

    public LittleArk(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(COUNT, 0);
        builder.define(WINDOWS, 0);
    }

    /** What is painted at a window: not the creature, but the kind of thing it is. */
    public enum Shape {
        WALKS, STANDS, CRAWLS, FLIES;

        static Shape of(Mob m) {
            if (m.getNavigation() instanceof net.minecraft.world.entity.ai.navigation.FlyingPathNavigation || m instanceof net.minecraft.world.entity.animal.chicken.Chicken
                    || m instanceof net.minecraft.world.entity.ambient.Bat || m instanceof net.minecraft.world.entity.monster.Phantom || m instanceof net.minecraft.world.entity.monster.Ghast) return FLIES;
            if (m.is(net.minecraft.tags.EntityTypeTags.ARTHROPOD)) return CRAWLS;
            return m instanceof net.minecraft.world.entity.animal.Animal || m.getBbHeight() < 1.6f * m.getBbWidth() ? WALKS : STANDS;
        }
    }

    /** Who is painted at this window, or null if it is dark. */
    public @Nullable Shape window(int i) {
        int shape = entityData.get(WINDOWS) >> 4 * i & 15;
        return shape == 0 || shape > Shape.values().length ? null : Shape.values()[shape - 1];
    }

    private void light() {
        int windows = 0;
        for (int i = 0; i < Math.min(PLACES, aboard.size()); i++) windows |= Math.clamp(aboard.get(i).getIntOr(SHAPE, 0) + 1, 1, Shape.values().length) << 4 * i;
        entityData.set(COUNT, aboard.size());
        entityData.set(WINDOWS, windows);
    }

    public int count() {
        return entityData.get(COUNT);
    }

    @Override
    public boolean canBeCollidedWith(@Nullable Entity other) {
        return true;
    }

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    /** The door is on its front: a block's width, at the bottom. */
    AABB door() {
        Vec3 front = Vec3.directionFromRotation(0, getYRot());
        Vec3 at = position().add(front.scale(1.9));
        return new AABB(at.x - 0.7, getY(), at.z - 0.7, at.x + 0.7, getY() + 2, at.z + 0.7);
    }

    @Override
    public void tick() {
        super.tick();
        // Only the server moves it. The game stops with an error if a player's own side tries to.
        if (level().isClientSide()) {
            float want = count() >= PLACES ? 0 : 1;
            rampBefore = ramp < 0 ? want : ramp;
            ramp = ramp < 0 ? want : net.minecraft.util.Mth.approach(ramp, want, 0.1f);
            return;
        }
        if (!onGround()) setDeltaMovement(getDeltaMovement().add(0, -0.04, 0).scale(0.98));
        else setDeltaMovement(Vec3.ZERO);
        move(net.minecraft.world.entity.MoverType.SELF, getDeltaMovement());
        if (!(level() instanceof ServerLevel level) || tickCount % 5 != 0 || recalled(level)) return;
        for (Mob m : level.getEntitiesOfClass(Mob.class, door(), Mob::isAlive)) if (takes(m)) board(level, m);
    }

    /** How far down the door is drawn: it starts and ends gently, whichever way it goes. */
    public float ramp(float partial) {
        if (ramp < 0) return count() >= PLACES ? 0 : 1;
        float at = net.minecraft.util.Mth.lerp(partial, rampBefore, ramp);
        return at * at * (3 - 2 * at);
    }

    /** The shared check: who may be taken. Refuses the Warden, anything under the Pall (it would come back and go aboard too), bosses and anything as big, villagers, players, someone else's animals, mobs with chests, and mobs holding a relic or something they picked up. */
    public static boolean mayCapture(Mob m, @Nullable Player by) {
        if (m instanceof Warden || Pall.covered(m) || ClarentItem.great(m) || ClarentItem.huge(m) || m instanceof AbstractVillager) return false;
        if (m instanceof OwnableEntity o && o.getOwnerReference() != null && (by == null || !o.getOwnerReference().matches(by))) return false;
        if (m instanceof AbstractChestedHorse h && h.hasChest()) return false;
        if (m instanceof darktorch.abyss.mob.RisenPlayer || m instanceof Sleepwalker || m instanceof HermitCrab || m instanceof darktorch.king.KingOfTithes) return false;
        for (var slot : net.minecraft.world.entity.EquipmentSlot.values()) {
            ItemStack s = m.getItemBySlot(slot);
            if (!s.isEmpty() && (Grade.of(s) != null || m.canPickUpLoot())) return false;
        }
        return true;
    }

    /** Room for it: eight places, four kinds, two of each. */
    public boolean takes(Mob m) {
        if (!mayCapture(m, null) || aboard.size() >= PLACES) return false;
        Map<String, Integer> kinds = kinds();
        String kind = EntityType.getKey(m.getType()).toString();
        if (!kinds.containsKey(kind) && kinds.size() >= KINDS) return false;
        return kinds.getOrDefault(kind, 0) < EACH;
    }

    private Map<String, Integer> kinds() {
        Map<String, Integer> out = new HashMap<>();
        for (CompoundTag t : aboard) out.merge(t.getStringOr("id", ""), 1, Integer::sum);
        return out;
    }

    public void board(ServerLevel level, Mob m) {
        var out = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, level.registryAccess());
        m.saveWithoutId(out);
        CompoundTag tag = out.buildResult();
        tag.putString("id", EntityType.getKey(m.getType()).toString());
        for (String gone : new String[] {"Motion", "leash", "Passengers", "Fire", "HurtTime"}) tag.remove(gone);
        m.dropLeash();
        m.discard();
        tag.putInt(SHAPE, Shape.of(m).ordinal());
        aboard.add(tag);
        light();
        level.playSound(null, blockPosition(), SoundEvents.WOODEN_DOOR_CLOSE, SoundSource.NEUTRAL, 0.8f, 0.9f);
    }

    /** One comes out at the door: a monster dazed, and no friend. */
    public @Nullable Mob release(ServerLevel level, int i) {
        if (i < 0 || i >= aboard.size()) return null;
        CompoundTag tag = aboard.remove(i);
        light();
        var type = kind(tag);
        if (type == null || !(type.create(level, EntitySpawnReason.MOB_SUMMONED) instanceof Mob m)) return null;
        m.load(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), tag));
        Vec3 at = door().getCenter();
        m.snapTo(at.x, getY(), at.z, getYRot(), 0);
        m.setDeltaMovement(Vec3.ZERO);
        m.setTarget(null);
        if (m instanceof Enemy) {
            m.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, DAZED, 9, false, true));
            m.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, DAZED, 4, false, true));
            m.addEffect(new MobEffectInstance(MobEffects.NAUSEA, DAZED, 0, false, true));
        }
        level.addFreshEntity(m);
        level.playSound(null, blockPosition(), SoundEvents.WOODEN_DOOR_OPEN, SoundSource.NEUTRAL, 0.8f, 0.9f);
        return m;
    }

    @Override
    public InteractionResult interact(Player p, InteractionHand hand, Vec3 location) {
        if (!(level() instanceof ServerLevel level)) return InteractionResult.SUCCESS;
        if (!p.getItemInHand(hand).isEmpty() || hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        if (p.isSecondaryUseActive()) {
            ItemStack packed = pack(level);
            if (!p.getInventory().add(packed)) p.spawnAtLocation(level, packed);
            return InteractionResult.SUCCESS_SERVER;
        }
        if (aboard.isEmpty()) return InteractionResult.PASS;
        p.openMenu(new SimpleMenuProvider((id, inv, who) -> new Hatch(id, inv, this), Component.translatable("entity.darktorch.little_ark")));
        return InteractionResult.SUCCESS_SERVER;
    }

    private static final String ISSUE = "darktorch_issue";

    /** It's the ark there is now ({@link Recall}). */
    public void issue(ServerLevel level) {
        int n = RelicRegister.of(level).issue(Relics.LITTLE_ARK.get());
        if (n > 0) getPersistentData().putInt(ISSUE, n);
    }

    /** One that has been recalled lets everyone out where it stands, and is gone. */
    private boolean recalled(ServerLevel level) {
        if (entityTags().contains(darktorch.abyss.RelicSites.AGROUND) || getPersistentData().getIntOr(ISSUE, 0) == RelicRegister.of(level).issue(Relics.LITTLE_ARK.get())) return false;
        while (!aboard.isEmpty()) release(level, 0);
        discard();
        return true;
    }

    /** Packed up, with everyone in it. */
    public ItemStack pack(ServerLevel level) {
        ItemStack s = RelicRegister.of(level).again(Relics.LITTLE_ARK.get());
        if (!aboard.isEmpty()) {
            CompoundTag t = new CompoundTag();
            ListTag list = new ListTag();
            list.addAll(aboard);
            t.put(ABOARD, list);
            s.set(net.minecraft.core.component.DataComponents.CUSTOM_DATA, CustomData.of(t));
        }
        aboard.clear();
        discard();
        level.playSound(null, blockPosition(), SoundEvents.WOOD_BREAK, SoundSource.NEUTRAL, 1f, 0.8f);
        return s;
    }

    public static int aboard(ItemStack s) {
        CustomData d = s.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA);
        return d == null ? 0 : d.copyTag().getListOrEmpty(ABOARD).size();
    }

    /** Broken by force: everyone aboard is let out where it stands, and the ark comes back as itself, empty. */
    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (isRemoved() || !(source.getEntity() instanceof Player) && !source.is(net.minecraft.tags.DamageTypeTags.IS_EXPLOSION)) return false;
        if (++knocks < 4) {
            level.playSound(null, blockPosition(), SoundEvents.WOOD_HIT, SoundSource.NEUTRAL, 1f, 0.8f);
            return true;
        }
        while (!aboard.isEmpty()) release(level, 0);
        spawnAtLocation(level, RelicRegister.of(level).again(Relics.LITTLE_ARK.get()));
        discard();
        return true;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        out.store(ABOARD, CompoundTag.CODEC.listOf(), List.copyOf(aboard));
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        aboard.clear();
        aboard.addAll(in.read(ABOARD, CompoundTag.CODEC.listOf()).orElse(List.of()));
        light();
    }

    static @Nullable EntityType<?> kind(CompoundTag tag) {
        var id = net.minecraft.resources.Identifier.tryParse(tag.getStringOr("id", ""));
        return id == null ? null : net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getOptional(id).orElse(null);
    }

    public List<String> passengers() {
        List<String> out = new ArrayList<>();
        for (CompoundTag t : aboard) out.add(t.getStringOr("id", ""));
        return out;
    }

    /** The hatch: one egg-shaped token for each aboard; take one and it comes out. */
    static final class Hatch extends ChestMenu {
        private final LittleArk ark;

        Hatch(int id, Inventory inv, LittleArk ark) {
            super(MenuType.GENERIC_9x1, id, inv, tokens(ark), 1);
            this.ark = ark;
        }

        private static Container tokens(LittleArk ark) {
            SimpleContainer c = new SimpleContainer(9) {
                @Override
                public ItemStack removeItem(int slot, int count) {
                    if (ark.level() instanceof ServerLevel level && slot < ark.aboard.size()) ark.release(level, slot);
                    refill(this, ark);
                    return ItemStack.EMPTY;
                }

                @Override
                public boolean canPlaceItem(int slot, ItemStack stack) {
                    return false;
                }

                @Override
                public boolean stillValid(Player p) {
                    return ark.isAlive() && p.distanceToSqr(ark) < 64;
                }
            };
            refill(c, ark);
            return c;
        }

        private static void refill(SimpleContainer c, LittleArk ark) {
            for (int i = 0; i < 9; i++) {
                ItemStack token = ItemStack.EMPTY;
                if (i < ark.aboard.size()) {
                    var type = kind(ark.aboard.get(i));
                    var egg = type == null ? java.util.Optional.<net.minecraft.core.Holder<net.minecraft.world.item.Item>>empty() : SpawnEggItem.byId(type);
                    token = egg.map(h -> new ItemStack(h.value())).orElse(new ItemStack(net.minecraft.world.item.Items.NAME_TAG));
                    if (type != null) token.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME, type.getDescription().copy());
                }
                c.getItems().set(i, token);
            }
        }

        @Override
        public ItemStack quickMoveStack(Player p, int slot) {
            if (slot < 9 && ark.level() instanceof ServerLevel level && slot < ark.aboard.size()) {
                ark.release(level, slot);
                refill((SimpleContainer) getContainer(), ark);
            }
            return ItemStack.EMPTY;
        }
    }

    // ---- the folded ark ----

    public static final class Folded extends RelicItem {
        public Folded(Properties properties) {
            super(properties, Grade.YETZIRAH, true);
        }

        /** Set down where you may build, with whoever was aboard. */
        @Override
        public InteractionResult useOn(UseOnContext context) {
            Player p = context.getPlayer();
            if (p == null) return InteractionResult.PASS;
            if (!(context.getLevel() instanceof ServerLevel level)) return InteractionResult.SUCCESS;
            BlockPos at = context.getClickedPos().relative(context.getClickedFace());
            if (!level.mayInteract(p, at) || !p.mayBuild()) return InteractionResult.FAIL;
            return setDown(level, p, Vec3.atBottomCenterOf(at), context.getItemInHand()) != null ? InteractionResult.SUCCESS_SERVER : InteractionResult.FAIL;
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<Component> out, net.minecraft.world.item.TooltipFlag flag) {
            super.appendHoverText(stack, context, display, out, flag);
            out.accept(Component.translatable("item.darktorch.little_ark.aboard", aboard(stack)).withStyle(net.minecraft.ChatFormatting.GRAY));
        }
    }

    public static @Nullable LittleArk setDown(ServerLevel level, Player p, Vec3 at, ItemStack folded) {
        return setDown(level, p, at, folded, true);
    }

    /** {@code room}: whether to ask for room first (game tests are smaller than the ark). */
    public static @Nullable LittleArk setDown(ServerLevel level, Player p, Vec3 at, ItemStack folded, boolean room) {
        LittleArk ark = NetzachMobs.LITTLE_ARK.get().create(level, EntitySpawnReason.SPAWN_ITEM_USE);
        if (ark == null) return null;
        ark.snapTo(at.x, at.y, at.z, p.getYRot() + 180, 0);
        if (room && !level.noCollision(ark, ark.getBoundingBox().deflate(0.05))) return null;
        CustomData d = folded.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA);
        if (d != null) for (Tag t : d.copyTag().getListOrEmpty(ABOARD)) if (t instanceof CompoundTag c) ark.aboard.add(c);
        ark.entityData.set(COUNT, ark.aboard.size());
        ark.issue(level);
        level.addFreshEntity(ark);
        folded.consume(1, p);
        return ark;
    }

    /** Every 10 ticks: carried full, no flying or gliding. */
    static void heavy(ServerPlayer p) {
        boolean full = false;
        for (ItemStack s : p.getInventory()) if (s.is(Relics.LITTLE_ARK.get()) && aboard(s) > 0) full = true;
        if (!full) return;
        if (p.isFallFlying()) p.stopFallFlying();
        if (p.getAbilities().flying && !p.isCreative() && !p.isSpectator()) {
            p.getAbilities().flying = false;
            p.onUpdateAbilities();
        }
    }
}
