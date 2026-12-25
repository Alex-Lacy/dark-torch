package darktorch.abyss.mob;

import darktorch.abyss.Grove;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * The King of the Wood: whoever won last, with their face and what they fought with, or if nobody has, a figure in a bark
 * mask. He fights one person, evenly, and says what he's about to do with his whole body. Everything on him is a picture and
 * none of it ever falls. {@link Grove} keeps the ring and the record.
 */
public class WoodKing extends Monster {
    // ---- Starting numbers, for Balance. What's aimed for is a duel of a minute and a half to three minutes. ----
    public static final double HEALTH = 450;
    /** What each relic of the winner's adds, and the most they add together. */
    private static final double EACH_RELIC = 0.1, MOST_MORE = 0.5;
    private static final double LUNGE = 4, CUT = 3, RIPOSTE = 3, PUNISH = 2;
    /** Armour: his own, and the most of the winner's that counts. */
    private static final double ARMOUR = 12, MOST_ARMOUR = 18;
    /** Enchantments on what he wears take off no more than this share. */
    private static final float ENCHANTED = 0.25f;
    private static final int GUARD_HOLDS = 160, GIFTS_APART = 200, OUT_OF_REACH = 60;

    // ---- Timed to the movements ----
    public static final int STEPS_OUT = 24, ENTERS = 60, SPEAR_OUT = 16, SPEAR_IN = 38, DRAWN = 52, LUNGE_LANDS = 16, LUNGE_OPEN = 46, LUNGE_DONE = 48, CUT_LANDS = 14, CUT_OPEN = 34, CUT_DONE = 36, PUNISH_LANDS = 6, PUNISH_DONE = 14, STAGGERS = 40,
            GIFT_GOES = 24, GIFT_DONE = 36, THROW_GOES = 28, THROW_DONE = 40, SHOOTS = 24, SHOOT_DONE = 34, KNEELS = 24, WREATH_OFF = 48, WALKS_PAST = 64, YIELDS = 150;

    public enum Act { OUT, ENTER, CIRCLE, GUARD, LUNGE, CUT, PUNISH, STAGGER, WIDE, POINTS, GROUND, THROW, SHOOT, YIELD, LEAVE, LIKENESS }

    private static final EntityDataAccessor<Integer> ACT = SynchedEntityData.defineId(WoodKing.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<ResolvableProfile> WHO = SynchedEntityData.defineId(WoodKing.class, EntityDataSerializers.RESOLVABLE_PROFILE);
    private static final EntityDataAccessor<Boolean> FACED = SynchedEntityData.defineId(WoodKing.class, EntityDataSerializers.BOOLEAN);
    /** The relics he's seen to wear, by name. */
    private static final EntityDataAccessor<String> WORN = SynchedEntityData.defineId(WoodKing.class, EntityDataSerializers.STRING);

    private final ServerBossEvent bar = new ServerBossEvent(UUID.randomUUID(), Component.translatable("entity.darktorch.wood_king"), BossEvent.BossBarColor.YELLOW, BossEvent.BossBarOverlay.PROGRESS);
    private Grove.@Nullable Place place;
    private @Nullable UUID against;
    private List<Gifts> gifts = List.of();
    private int gift, giftCd = 60;
    private double might = 1, longer;
    private ItemStack arms = ItemStack.EMPTY;
    private int since, next = 30, guardCd, guards, lowered, punishCd, away, side = 1, dodgeCd;
    private boolean bared, hit, goes;
    private float ready = 1;
    private Vec3 way = Vec3.ZERO, spot = Vec3.ZERO;

    // ---- Client only ----
    private int began;
    private Act was = Act.OUT;

    public WoodKing(EntityType<? extends WoodKing> type, Level level) {
        super(type, level);
        xpReward = 60;
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, HEALTH).add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.FOLLOW_RANGE, 64).add(Attributes.STEP_HEIGHT, 1.1).add(Attributes.KNOCKBACK_RESISTANCE, 0.8);
    }

    // ---- Who he is ----

    /** Steps out to meet somebody. */
    public void comes(Grove.Place at, LivingEntity challenger, Grove.@Nullable Reign king) {
        place = at;
        against = challenger.getUUID();
        dress(king);
        act(Act.OUT);
    }

    /** The one who has just won, on their way to the tree. */
    public void passes(Grove.Place at, Grove.@Nullable Reign king) {
        place = at;
        dress(king);
        act(Act.LIKENESS);
    }

    private void dress(Grove.@Nullable Reign king) {
        double wears = 0;
        ItemStack weapon = ItemStack.EMPTY;
        List<ItemStack> relics = List.of();
        if (king != null) {
            entityData.set(WHO, king.who());
            entityData.set(FACED, true);
            for (EquipmentSlot slot : EquipmentSlot.values()) {
                ItemStack s = king.has().getOrDefault(slot, ItemStack.EMPTY);
                if (slot == EquipmentSlot.MAINHAND) weapon = s;
                else if (slot.isArmor()) {
                    setItemSlot(slot, s.copy());
                    wears += RisenPlayer.worth(slot, s);
                }
            }
            relics = king.relics();
            StringBuilder names = new StringBuilder();
            for (ItemStack s : relics) names.append(BuiltInRegistries.ITEM.getKey(s.getItem())).append(' ');
            entityData.set(WORN, names.toString().strip());
            setCustomName(Component.translatable("entity.darktorch.wood_king.of", king.name()));
            bar.setName(getCustomName());
        }
        arms = weapon.isEmpty() ? new ItemStack(Items.IRON_SWORD) : weapon.copy();
        // Never weaker than he is in himself, nor half as strong again.
        double own = RisenPlayer.worth(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD)), theirs = RisenPlayer.worth(EquipmentSlot.MAINHAND, arms);
        might = Mth.clamp(1 + (theirs - own) * 0.07, 1, 1.5);
        longer = arms.is(ItemTags.SPEARS) || arms.is(Items.TRIDENT) ? 1.3 : 0;
        getAttribute(Attributes.ARMOR).setBaseValue(Mth.clamp(wears, ARMOUR, MOST_ARMOUR) - wears);
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(HEALTH * (1 + Math.min(MOST_MORE, relics.size() * EACH_RELIC)));
        setHealth(getMaxHealth());
        gifts = Gifts.in(relics);
        for (EquipmentSlot slot : EquipmentSlot.values()) setDropChance(slot, 0);
    }

    public ResolvableProfile profile() {
        return entityData.get(WHO);
    }

    /** Whether he wears somebody's face, or the mask. */
    public boolean faced() {
        return entityData.get(FACED);
    }

    public List<Item> worn() {
        List<Item> out = new ArrayList<>();
        for (String id : entityData.get(WORN).split(" ")) if (!id.isEmpty()) out.add(BuiltInRegistries.ITEM.getValue(Identifier.parse(id)));
        return out;
    }

    // ---- Synced ----

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ACT, 0);
        builder.define(WHO, ResolvableProfile.Static.EMPTY);
        builder.define(FACED, false);
        builder.define(WORN, "");
    }

    public Act act() {
        return Act.values()[Math.floorMod(entityData.get(ACT), Act.values().length)];
    }

    public float age(float partial) {
        return tickCount - began + partial;
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (!ACT.equals(key)) return;
        if (was != act()) began = tickCount;
        was = act();
    }

    public void act(Act to) {
        entityData.set(ACT, to.ordinal());
        since = 0;
        hit = false;
        getNavigation().stop();
    }

    private @Nullable ServerPlayer foe(ServerLevel level) {
        return against != null && level.getPlayerByUUID(against) instanceof ServerPlayer p && p.isAlive() ? p : null;
    }

    // ---- What he does ----

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        since++;
        next--;
        guardCd--;
        guards--;
        lowered--;
        punishCd--;
        dodgeCd--;
        giftCd--;
        if (place == null) {
            // Called up by hand, or the grove has forgotten him.
            if (tickCount > 40) discard();
            return;
        }
        ServerPlayer p = foe(level);
        bar(level, p);
        if (goes && act() != Act.YIELD && act() != Act.LEAVE) act(Act.LEAVE);
        Act a = act();
        if (p == null && a != Act.YIELD && a != Act.LEAVE && a != Act.LIKENESS) return;
        switch (a) {
            case OUT -> {
                Vec3 to = place.spear().add(place.out().scale(-0.7));
                if (since < STEPS_OUT + 30 && position().distanceTo(to) > 0.6) {
                    getNavigation().moveTo(to.x, to.y, to.z, 0.75);
                    if (since > STEPS_OUT) step(to.subtract(position()), 0.16);
                    return;
                }
                face(Grove.yaw(place.out()), 180);
                act(Act.ENTER);
            }
            case ENTER -> {
                face(Grove.yaw(place.out()), 20);
                if (since == SPEAR_OUT) {
                    spears(level).forEach(Entity::discard);
                    sound(Voices.KING_SPEAR.get(), 1.2f, 0.8f);
                }
                if (since == SPEAR_IN) {
                    GroveSpear.plant(level, place.spear());
                    sound(Voices.KING_SPEAR_LANDS.get(), 1.2f, 0.9f);
                }
                if (since == DRAWN) {
                    setItemSlot(EquipmentSlot.MAINHAND, arms.copy());
                    sound(Voices.KING_DRAWS.get(), 1.2f, 1);
                }
                if (since >= ENTERS) act(Act.GUARD);
            }
            case CIRCLE, GUARD -> circle(level, p);
            case LUNGE -> lunge(level, p);
            case CUT -> cut(level, p);
            case PUNISH -> {
                look(p, 30);
                if (since == PUNISH_LANDS) {
                    sound(Voices.KING_CUT.get(), 0.7f, 1.6f);
                    if (reaches(p, 3.4 + longer, 0.3) && Blows.hit(level, this, p, (hit ? RIPOSTE : PUNISH) * might)) Blows.push(p, p.position().subtract(position()), 0.35, 0.1);
                }
                if (since >= PUNISH_DONE) act(Act.GUARD);
            }
            case STAGGER -> {
                if (since >= STAGGERS) {
                    // He gives ground.
                    Blows.push(this, position().subtract(p.position()), 0.7, 0.2);
                    act(Act.GUARD);
                }
            }
            case WIDE, POINTS, GROUND -> gift(level, p);
            case THROW -> {
                look(p, 20);
                if (since == 6) sound(Voices.KING_SPEAR.get(), 1.4f, 1);
                if (since == 1) setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
                if (since == 8) spears(level).forEach(Entity::discard);
                if (since == THROW_GOES) {
                    sound(Voices.KING_THROWS.get(), 1.6f, 0.8f);
                    GroveSpear.fling(level, this, p, getEyePosition().add(getLookAngle().scale(0.6)).add(0, 0.3, 0));
                }
                if (since >= THROW_DONE) {
                    setItemSlot(EquipmentSlot.MAINHAND, arms.copy());
                    GroveSpear.plant(level, place.spear());
                    away = 0;
                    act(Act.CIRCLE);
                }
            }
            case SHOOT -> {
                look(p, 30);
                if (since == 1) startUsingItem(net.minecraft.world.InteractionHand.MAIN_HAND);
                if (since == SHOOTS) {
                    stopUsingItem();
                    AbstractArrow arrow = ProjectileUtil.getMobArrow(this, new ItemStack(Items.ARROW), 1, getMainHandItem());
                    double x = p.getX() - getX(), y = p.getY(0.4) - arrow.getY(), z = p.getZ() - getZ();
                    arrow.shoot(x, y + Math.hypot(x, z) * 0.06, z, 2.6f, 2);
                    arrow.pickup = AbstractArrow.Pickup.DISALLOWED;
                    level.addFreshEntity(arrow);
                    sound(net.minecraft.sounds.SoundEvents.ARROW_SHOOT, 1, 0.9f);
                }
                if (since >= SHOOT_DONE) act(Act.CIRCLE);
            }
            case YIELD -> yields(level, p);
            case LEAVE, LIKENESS -> toTree(level);
        }
    }

    private List<GroveSpear> spears(ServerLevel level) {
        return level.getEntitiesOfClass(GroveSpear.class, getBoundingBox().inflate(40), s -> !s.flies());
    }

    /** The bow's no use close to, and nor is a sword from the shore. */
    private boolean shoots() {
        return arms.getItem() instanceof ProjectileWeaponItem;
    }

    /** Round and round each other, his weapon across him, until one of them does something. */
    private void circle(ServerLevel level, ServerPlayer p) {
        look(p, 25);
        Vec3 to = p.position().subtract(position());
        double d = to.horizontalDistance();
        if (shoots()) {
            boolean close = d < 4;
            ItemStack now = getMainHandItem();
            if (close == now.getItem() instanceof ProjectileWeaponItem) setItemSlot(EquipmentSlot.MAINHAND, close ? new ItemStack(Items.IRON_SWORD) : arms.copy());
        }
        // Somebody he can't get at.
        boolean beyond = to.y > 3.2 || d > 11 || Grove.outside(place, p.position());
        away = beyond ? away + 1 : Math.max(0, away - 3);
        if (away > OUT_OF_REACH) {
            act(Act.THROW);
            return;
        }
        boolean mask = lowered > 0;
        Act stance = d < 6.5 && !mask && to.y < 3 && guardCd <= GUARD_HOLDS - STAGGERS ? Act.GUARD : Act.CIRCLE;
        if (act() != stance) {
            entityData.set(ACT, stance.ordinal());
            since = 0;
        }
        if (since % 50 == 49) side = random.nextBoolean() ? 1 : -1;
        if (bared && !gifts.isEmpty() && giftCd <= 0 && d < 12) {
            Gifts g = gifts.get(gift % gifts.size());
            // He won't throw his arms wide at somebody who isn't there.
            if (g.stance != Gifts.Stance.WIDE || d < g.reach + 1) {
                gift++;
                giftCd = GIFTS_APART;
                current = g;
                sound(Voices.KING_WREATH.get(), 2, 1);
                act(Act.valueOf(g.stance.name()));
                return;
            }
        }
        Vec3 flat = to.multiply(1, 0, 1).normalize(), round = new Vec3(-flat.z, 0, flat.x).scale(side);
        // An arrow on a string is worth stepping aside for.
        if (p.isUsingItem() && p.getUseItem().getItem() instanceof ProjectileWeaponItem && d > 4 && dodgeCd <= 0) {
            dodgeCd = 26;
            side = -side;
            Blows.push(this, round, 0.55, 0.12);
        }
        if (shoots() && d > 4.5) {
            step(d < 8 ? flat.scale(-1).add(round.scale(0.5)) : round, 0.12);
            if (next <= 0) {
                next = 30 + random.nextInt(25);
                act(Act.SHOOT);
            }
            return;
        }
        if (d > 5.5) {
            if (tickCount % 6 == 0) getNavigation().moveTo(p, 1.05);
            return;
        }
        getNavigation().stop();
        step(round.add(flat.scale(d > 3.6 ? 0.7 : d < 2.4 ? -0.8 : 0)), d > 3.6 || d < 2.4 ? 0.11 : 0.075);
        if (next > 0 || to.y > 2.5) return;
        // Without gifts of theirs, the second half is only quicker.
        next = (int) ((22 + random.nextInt(24)) * (bared && gifts.isEmpty() ? 0.55 : bared ? 0.8 : 1));
        if (random.nextInt(4) == 0 && lowered < -80) {
            lowered = 30;
            return;
        }
        if (d < 3 && random.nextFloat() < 0.65f || d < 2.3) {
            sound(Voices.KING_BREATH.get(), 1.1f, 1);
            act(Act.CUT);
        } else {
            sound(Voices.KING_FOOT.get(), 1.4f, 1);
            act(Act.LUNGE);
        }
    }

    /** Straight, a long way, and committed to it before it goes. Step aside. */
    private void lunge(ServerLevel level, ServerPlayer p) {
        // The line's drawn four tenths of a second before he goes: long enough for somebody walking sideways to be off it.
        if (since < LUNGE_LANDS - 8) {
            look(p, 25);
            way = Vec3.directionFromRotation(0, getYRot());
        }
        if (since == LUNGE_LANDS - 4) Grove.leaves(level, position().add(0, 0.1, 0), 6, 0.3);
        if (since >= LUNGE_LANDS && since < LUNGE_LANDS + 4) {
            setDeltaMovement(way.x * 1.2, Math.min(getDeltaMovement().y, 0), way.z * 1.2);
            if (since == LUNGE_LANDS) sound(Voices.KING_LUNGE.get(), 1.2f, 1.1f);
        } else if (since == LUNGE_LANDS + 4) setDeltaMovement(getDeltaMovement().multiply(0.2, 1, 0.2));
        if (since >= LUNGE_LANDS && since <= LUNGE_LANDS + 4 && !hit && runs(p, 2 + longer)) {
            hit = true;
            if (Blows.hit(level, this, p, LUNGE * might)) {
                sound(Voices.KING_RING.get(), 1.4f, 1.2f);
                Blows.push(p, way, 0.6, 0.25);
            }
        }
        if (since >= (hit ? LUNGE_LANDS + 14 : LUNGE_DONE)) {
            next = Math.max(next, 12);
            act(Act.GUARD);
        }
    }

    /** Short, quick, and it follows you round. Step back. */
    private void cut(ServerLevel level, ServerPlayer p) {
        if (since < CUT_LANDS) look(p, 25);
        if (since == CUT_LANDS - 5) {
            way = Vec3.directionFromRotation(0, getYRot());
            setDeltaMovement(way.x * 0.35, getDeltaMovement().y, way.z * 0.35);
        }
        if (since == CUT_LANDS) {
            sound(Voices.KING_CUT.get(), 1.1f, 0.8f);
            if (reaches(p, 2.4 + longer * 0.5, 0.35)) {
                hit = true;
                if (Blows.hit(level, this, p, CUT * might)) Blows.push(p, p.position().subtract(position()), 0.4, 0.1);
            }
        }
        if (since >= (hit ? CUT_LANDS + 10 : CUT_DONE)) {
            next = Math.max(next, 10);
            act(Act.GUARD);
        }
    }

    /** Whether somebody's on the line of his lunge, as wide as a body and no wider. */
    private boolean runs(LivingEntity e, double far) {
        Vec3 to = e.position().subtract(position());
        double on = to.x * way.x + to.z * way.z, off = Math.abs(to.x * way.z - to.z * way.x), wide = e.getBbWidth() / 2;
        return to.y < 2.4 && to.y > -2 && on > -0.4 && on - wide < far && off < 0.5 + wide;
    }

    /** Whether somebody's within so far of his front, measured to the edge of them. {@code cos} is how wide the front is. */
    private boolean reaches(LivingEntity e, double far, double cos) {
        Vec3 to = e.position().subtract(position()), flat = to.multiply(1, 0, 1);
        if (to.y > 2.4 || to.y < -2 || flat.length() - e.getBbWidth() / 2 > far) return false;
        return flat.length() < 0.6 || flat.normalize().dot(Vec3.directionFromRotation(0, getYRot())) > cos;
    }

    private Gifts current = Gifts.FLAME;

    private void gift(ServerLevel level, ServerPlayer p) {
        Gifts g = current;
        if (since < GIFT_GOES - 6) {
            look(p, 25);
            spot = p.position();
            way = p.position().add(0, 1, 0).subtract(position().add(0, 1.3, 0)).normalize();
        }
        if (since < GIFT_GOES && since % 2 == 0) switch (g.stance) {
            case WIDE -> ring(level, position(), g.reach);
            case GROUND -> ring(level, spot, g.reach);
            case POINTS -> {
                for (double d = 1; d < 9; d += 1.1) level.sendParticles(net.minecraft.core.particles.ParticleTypes.WAX_ON, getX() + way.x * d, getY() + 1.3 + way.y * d, getZ() + way.z * d, 1, 0.02, 0.02, 0.02, 0);
            }
        }
        if (since == GIFT_GOES) g.use(level, this, p, spot, way);
        if (since >= GIFT_DONE) {
            next = Math.max(next, 16);
            act(Act.GUARD);
        }
    }

    private void ring(ServerLevel level, Vec3 at, double wide) {
        for (int k = 0; k < 20; k++) {
            double a = (k + since * 0.13) * Math.PI / 10;
            level.sendParticles(net.minecraft.core.particles.ParticleTypes.WAX_ON, at.x + Math.cos(a) * wide, at.y + 0.15, at.z + Math.sin(a) * wide, 1, 0, 0, 0, 0);
        }
    }

    private void step(Vec3 to, double fast) {
        Vec3 want = to.multiply(1, 0, 1).normalize().scale(fast * (isInWater() ? 0.6 : 1)), v = getDeltaMovement();
        setDeltaMovement(v.x + (want.x - v.x) * 0.45, v.y, v.z + (want.z - v.z) * 0.45);
    }

    private void look(LivingEntity at, float most) {
        Vec3 to = at.getEyePosition().subtract(getEyePosition());
        face(Grove.yaw(to), most);
        setXRot(Mth.clamp((float) -Math.toDegrees(Math.atan2(to.y, to.horizontalDistance())), -60, 60));
    }

    private void face(float yaw, float most) {
        setYRot(Mth.approachDegrees(getYRot(), yaw, most));
        yBodyRot = yHeadRot = getYRot();
    }

    // ---- What can be done to him ----

    /** Somebody's blow at him is coming, and how ready their arm is. */
    public void swung(Player p, float how) {
        if (p.getUUID().equals(against)) ready = how;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return super.hurtServer(level, source, amount);
        Act a = act();
        Entity by = source.getEntity();
        if (a == Act.OUT || a == Act.ENTER || a == Act.YIELD || a == Act.LEAVE || a == Act.LIKENESS) return false;
        // Poison and fire they've put on him go on working. Nothing else that isn't theirs does.
        if (by == null ? !(source.is(DamageTypes.MAGIC) || source.is(DamageTypes.WITHER) || source.is(DamageTypes.ON_FIRE)) : !by.getUUID().equals(against)) {
            if (by != null) Grove.dull(level, position());
            return false;
        }
        if (by instanceof ServerPlayer p) {
            Vec3 from = p.position().subtract(position()).multiply(1, 0, 1).normalize();
            boolean front = from.dot(Vec3.directionFromRotation(0, getYRot())) > 0.2, shot = source.getDirectEntity() instanceof Projectile;
            float how = shot ? 1 : ready;
            ready = 1;
            if (a == Act.GUARD && front) {
                if (!shot && p.getMainHandItem().is(ItemTags.AXES) && guardCd <= 0 && how > 0.85f) {
                    guardCd = GUARD_HOLDS;
                    sound(Voices.KING_BROKEN.get(), 1.5f, 0.8f);
                    level.sendParticles(net.minecraft.core.particles.ParticleTypes.CRIT, getX(), getY() + 1.2, getZ(), 14, 0.3, 0.4, 0.3, 0.3);
                    act(Act.STAGGER);
                    return super.hurtServer(level, source, Blows.capped(this, amount * 0.5f));
                }
                sound(Voices.KING_GUARDS.get(), 1, 0.9f + random.nextFloat() * 0.2f);
                level.sendParticles(net.minecraft.core.particles.ParticleTypes.CRIT, getX() + from.x * 0.6, getY() + 1.3, getZ() + from.z * 0.6, 6, 0.1, 0.2, 0.1, 0.2);
                if (!shot) {
                    act(Act.PUNISH);
                    hit = true;
                }
                return false;
            }
            if (!shot && how < 0.8f && punishCd <= 0 && a != Act.STAGGER && a != Act.PUNISH && distanceTo(p) < 4) {
                punishCd = 24;
                act(Act.PUNISH);
            }
        }
        boolean hurt = super.hurtServer(level, source, Blows.capped(this, amount));
        if (hurt) Grove.leaves(level, place == null ? position() : place.at(1, 0).add(0, 6, 0), 5, 2.5);
        if (hurt && !bared && getHealth() < getMaxHealth() / 2 && place != null) {
            bared = true;
            giftCd = 40;
            Grove.falls(level, place);
        }
        return hurt;
    }

    @Override
    protected float getDamageAfterMagicAbsorb(DamageSource source, float amount) {
        return Math.max(super.getDamageAfterMagicAbsorb(source, amount), amount * (1 - ENCHANTED));
    }

    /** He doesn't die of it. He gives it up. */
    @Override
    public void die(DamageSource source) {
        if (level() instanceof ServerLevel level && place != null && against != null && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && act() != Act.YIELD) {
            setHealth(1);
            dead = false;
            removeAllEffects();
            clearFire();
            setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
            act(Act.YIELD);
            sound(Voices.KING_YIELDS.get(), 1.2f, 0.7f);
            Grove.won(level, this);
            return;
        }
        super.die(source);
    }

    private void yields(ServerLevel level, @Nullable ServerPlayer p) {
        setDeltaMovement(getDeltaMovement().multiply(0, 1, 0));
        if (p != null) look(p, 12);
        if (since == WREATH_OFF) sound(Voices.KING_WREATH.get(), 1.2f, 0.8f);
        if (since == WALKS_PAST) Grove.likeness(level, this);
        if (since > YIELDS - 40 && since % 3 == 0) Grove.leaves(level, position().add(0, 0.8, 0), 8, 0.35);
        if (since < YIELDS) return;
        Grove.crowned(level, this);
        Grove.leaves(level, position().add(0, 0.8, 0), 60, 0.5);
        discard();
    }

    /** Lost, or tired of waiting: the spear's planted already, and he walks into the tree and is gone. */
    public void goes() {
        goes = true;
    }

    /** Beaten, and the crown's changing hands. */
    public boolean settling() {
        return act() == Act.YIELD || act() == Act.LIKENESS;
    }

    private void toTree(ServerLevel level) {
        Vec3 to = place.at(1.5, 0), left = to.subtract(position());
        boolean there = left.horizontalDistance() < 1.1;
        if (!there && since < 260) {
            if (since % 10 == 1) getNavigation().moveTo(to.x, to.y, to.z, act() == Act.LIKENESS ? 0.62 : 0.7);
            if (getNavigation().isDone()) step(left, 0.1);
            Vec3 v = getDeltaMovement();
            if (v.horizontalDistanceSqr() > 0.001) face(Grove.yaw(v), 15);
            setXRot(0);
            return;
        }
        Grove.leaves(level, position().add(0, 1, 0), 50, 0.4);
        sound(Voices.KING_BRANCH.get(), 1, 0.6f);
        if (spears(level).isEmpty()) GroveSpear.plant(level, place.spear());
        discard();
    }

    private void bar(ServerLevel level, @Nullable ServerPlayer p) {
        Act a = act();
        bar.setVisible(a != Act.OUT && a != Act.LIKENESS && a != Act.LEAVE);
        bar.setProgress(a == Act.YIELD ? 0 : Math.clamp(getHealth() / getMaxHealth(), 0, 1));
        for (ServerPlayer q : level.players()) if (q.distanceToSqr(this) < 40 * 40) bar.addPlayer(q);
        else bar.removePlayer(q);
    }

    /** Whoever goes out of sight of it stops seeing its bar, even if they went somewhere so far off that nothing here runs any more. */
    @Override
    public void stopSeenByPlayer(net.minecraft.server.level.ServerPlayer p) {
        super.stopSeenByPlayer(p);
        bar.removePlayer(p);
    }

    @Override
    public void remove(RemovalReason reason) {
        bar.removeAllPlayers();
        super.remove(reason);
    }

    @Override protected void dropAllDeathLoot(ServerLevel level, DamageSource source) {}
    @Override public boolean isPushable() { return act() != Act.YIELD && act() != Act.LIKENESS && super.isPushable(); }
    @Override public boolean canPickUpLoot() { return false; }
    @Override public boolean canBeLeashed() { return false; }
    @Override public boolean removeWhenFarAway(double distance) { return false; }
    @Override public boolean shouldBeSaved() { return false; }
    @Override public boolean causeFallDamage(double distance, float multiplier, DamageSource source) { return false; }
    @Override public float getWalkTargetValue(BlockPos pos, net.minecraft.world.level.LevelReader level) { return 0; }

    private void sound(SoundEvent sound, float volume, float pitch) {
        level().playSound(null, getX(), getY() + 1, getZ(), sound, getSoundSource(), volume, pitch);
    }

    @Override protected @Nullable SoundEvent getAmbientSound() { return null; }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return Voices.KING_HURT.get(); }
    @Override protected SoundEvent getDeathSound() { return Voices.KING_YIELDS.get(); }
}
