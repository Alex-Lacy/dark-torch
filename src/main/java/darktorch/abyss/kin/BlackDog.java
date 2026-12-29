package darktorch.abyss.kin;

import darktorch.abyss.AbyssBlocks;
import darktorch.abyss.AbyssRules;
import darktorch.abyss.mob.GevurahBeasts;
import darktorch.compat.Claims;
import darktorch.relic.ClarentItem;
import java.util.List;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.jspecify.annotations.Nullable;

/**
 * It comes out of the dark on Yesod, walks beside you for a while and goes. Moondew drunk from your hand makes it yours, and then it goes where you go,
 * more or less, and isn't any help. Now and then it bites something, for its own amusement. AL, 29 December: tameable, can't be hurt, "mostly minds its
 * own business". What tames it and what it bites are the panel's picks (batch 31), not AL's.
 */
public class BlackDog extends Quiet implements OwnableEntity {
    public static final int SIT = 1, LOOK = 2, LEAVE = 3, NIP = 4;
    private static final int LOOKS = 60, LEAVES = 48, NIPS = 14, BITES_AT = 6;
    /** How many blows from somebody else send it off, and for how long. */
    private static final int BLOWS = 3, AWAY = 6000;
    /** How far you may go before it follows, before it runs, and before it's simply there again. */
    private static final double FOLLOWS = 7, RUNS = 15, LOST = 48;
    private static final float BITE = 3;
    private static final String KEY = "darktorch_black_dog";

    private int stays = 3000, still, blows, bored = 600, chase;
    private boolean going;
    private @Nullable Player beside;
    private @Nullable UUID owner;
    private @Nullable LivingEntity prey;

    public BlackDog(EntityType<? extends Animal> type, Level level) {
        super(type, level);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
    }

    @Override
    public int dies() {
        return 26;
    }

    @Override
    public @Nullable EntityReference<LivingEntity> getOwnerReference() {
        return owner == null ? null : EntityReference.of(owner);
    }

    /** Whether one is walking with them. */
    public static boolean with(ServerPlayer p) {
        return !p.level().getEntitiesOfClass(BlackDog.class, p.getBoundingBox().inflate(16), d -> d.beside == p && !d.going).isEmpty();
    }

    // ---- Whose it is ----

    /** What somebody's dog is, kept with them: which one it is, when it's back if it was sent off, and what they call it. */
    private static CompoundTag kept(Player p) {
        return p.getPersistentData().getCompoundOrEmpty(Player.PERSISTED_NBT_TAG).getCompoundOrEmpty(KEY);
    }

    private static void keep(Player p, @Nullable CompoundTag dog) {
        CompoundTag t = p.getPersistentData().getCompoundOrEmpty(Player.PERSISTED_NBT_TAG);
        if (dog == null) t.remove(KEY);
        else t.put(KEY, dog);
        p.getPersistentData().put(Player.PERSISTED_NBT_TAG, t);
    }

    public static boolean has(Player p) {
        return kept(p).contains("is");
    }

    private void keep(Player p, long back) {
        CompoundTag t = new CompoundTag();
        t.putString("is", getStringUUID());
        t.putLong("back", back);
        if (getCustomName() != null) t.store("name", net.minecraft.network.chat.ComponentSerialization.CODEC, getCustomName());
        keep(p, t);
    }

    public void tame(Player p) {
        owner = p.getUUID();
        beside = p;
        going = false;
        setPersistenceRequired();
        keep(p, 0);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (owner != null || !held.is(AbyssBlocks.MOONDEW.get())) return super.mobInteract(player, hand);
        if (!(level() instanceof ServerLevel level)) return InteractionResult.SUCCESS;
        if (has(player) || going) return InteractionResult.FAIL;
        held.consume(1, player);
        ItemStack bottle = new ItemStack(net.minecraft.world.item.Items.GLASS_BOTTLE);
        if (!player.hasInfiniteMaterials() && !player.addItem(bottle)) spawnAtLocation(level, bottle);
        tame(player);
        playSound(SoundEvents.GENERIC_DRINK.value(), 0.8f, 0.7f);
        level.sendParticles(ParticleTypes.HEART, getX(), getY(1.1), getZ(), 5, 0.4, 0.3, 0.4, 0);
        player.sendSystemMessage(Component.translatable("entity.darktorch.black_dog.tamed").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
        return InteractionResult.SUCCESS_SERVER;
    }

    /** It turns up again, wherever its owner is, if it was left behind or sent off and it's been long enough. */
    public static void follows(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || (p.tickCount + p.getId()) % 40 != 0 || !p.isAlive() || p.isSpectator() || !has(p)) return;
        CompoundTag dog = kept(p);
        ServerLevel level = p.level();
        if (level.getGameTime() < dog.getLongOr("back", 0) || !p.onGround()) return;
        BlackDog old = null;
        UUID is = UUID.fromString(dog.getStringOr("is", ""));
        for (ServerLevel l : level.getServer().getAllLevels()) if (l.getEntity(is) instanceof BlackDog d) old = d;
        if (old != null && old.level() == level && old.distanceTo(p) < LOST) return;
        BlockPos at = behind(level, p, level.getRandom(), old == null ? 12 : 9);
        if (at == null) return;
        BlackDog now = QuietBeasts.BLACK_DOG.get().spawn(level, at, EntitySpawnReason.TRIGGERED);
        if (now == null) return;
        dog.read("name", net.minecraft.network.chat.ComponentSerialization.CODEC).ifPresent(now::setCustomName);
        if (old != null) {
            now.setCustomName(old.getCustomName());
            old.discard();
        }
        now.tame(p);
    }

    /** Somewhere to stand behind somebody, out of their sight. */
    static @Nullable BlockPos behind(ServerLevel level, Player p, RandomSource r, double far) {
        for (int t = 0; t < 6; t++) {
            Vec3 back = Vec3.directionFromRotation(0, p.getYRot() + 180 + r.nextInt(80) - 40).scale(far - t);
            BlockPos at = GevurahBeasts.floor(level, BlockPos.containing(p.position().add(back)).above(4), 12);
            if (at != null) return at;
        }
        return null;
    }

    // ---- What it does ----

    @Override
    protected void step(ServerLevel level) {
        if (going) {
            goes(level);
            return;
        }
        if (owner != null) {
            mine(level);
            return;
        }
        if (beside == null || !beside.isAlive() || beside.isRemoved()) beside = level.getNearestPlayer(this, 32);
        if (beside == null || --stays <= 0) {
            leave();
            return;
        }
        still = beside.getKnownMovement().horizontalDistanceSqr() < 0.0025 ? still + 1 : 0;
        Vec3 by = beside.position().add(Vec3.directionFromRotation(0, beside.getYRot() + 90).scale(1.8));
        double d = by.distanceTo(position());
        // It knows what's in the bottle.
        boolean dew = beside.isHolding(AbyssBlocks.MOONDEW.get()) && !has(beside) && distanceTo(beside) < 6;
        if (dew) {
            getNavigation().stop();
            turn(beside.position().subtract(position()), 12);
            if (act() != LOOK || at >= LOOKS) act(LOOK);
            if (tickCount % 20 == 0) level.sendParticles(ParticleTypes.END_ROD, getX(), getY(1), getZ(), 1, 0.3, 0.2, 0.3, 0.01);
        } else if (act() == LOOK) {
            getNavigation().stop();
            if (at >= LOOKS) act(0);
        } else if (d > 2.6) {
            if (act() != 0) act(0);
            if (tickCount % 5 == 0) getNavigation().moveTo(by.x, by.y, by.z, d > 7 ? 1.6 : 1.1);
            if (d > 40) leave();
        } else if (still > 40 && act() == 0) {
            getNavigation().stop();
            turn(Vec3.directionFromRotation(0, beside.getYRot()), 30);
            act(SIT);
        } else if (act() == SIT && random.nextInt(300) == 0) act(LOOK);
    }

    private void goes(ServerLevel level) {
        if (act() == LEAVE && at < LEAVES) {
            getNavigation().stop();
            return;
        }
        if (act() != 0) act(0);
        Player p = level.getNearestPlayer(this, 64);
        if (p == null || p.distanceToSqr(this) > 26 * 26 || at > 400) discard();
        else if (!QuietBeasts.runs(this, p.position(), 0.7) && at > 60) discard();
    }

    /** In its own time: it follows when you're some way off, and wanders, sits and looks at things when you aren't. */
    private void mine(ServerLevel level) {
        Player p = level.getPlayerByUUID(owner);
        beside = p;
        if (p == null || !p.isAlive()) {
            getNavigation().stop();
            if (act() == 0 && at > 60) act(SIT);
            return;
        }
        // Another one is with them now.
        if (tickCount % 40 == 0 && !kept(p).getStringOr("is", "").equals(getStringUUID())) {
            discard();
            return;
        }
        if (act() == NIP) {
            getNavigation().stop();
            if (prey != null) turn(prey.position().subtract(position()), 30);
            if (at == BITES_AT && prey != null && may(level, prey) && prey.distanceTo(this) < 3.2) bites(level, prey);
            if (at >= NIPS) {
                prey = null;
                act(0);
            }
            return;
        }
        double d = p.distanceTo(this);
        if (d > (getNavigation().isDone() ? FOLLOWS : 3.5) && prey == null) {
            if (act() != 0) act(0);
            if (tickCount % 5 == 0) getNavigation().moveTo(p, d > RUNS ? 1.6 : 1);
            return;
        }
        if (prey != null) {
            if (act() != 0) act(0);
            if (++chase > 140 || !may(level, prey) || d > LOST / 2) prey = null;
            else if (prey.distanceTo(this) < 1.4 + prey.getBbWidth() / 2 + getBbWidth() / 2) act(NIP);
            else if (tickCount % 5 == 0) getNavigation().moveTo(prey, 1.3);
            return;
        }
        if (--bored <= 0) {
            bored = 900 + random.nextInt(2400);
            List<LivingEntity> near = level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(9, 3, 9), e -> may(level, e) && hasLineOfSight(e));
            if (!near.isEmpty()) {
                prey = near.get(random.nextInt(near.size()));
                chase = 0;
                return;
            }
        }
        if (act() == SIT) {
            if (random.nextInt(300) == 0) act(LOOK);
            else if (random.nextInt(500) == 0) act(0);
        } else if (act() == LOOK) {
            if (at >= LOOKS) act(SIT);
        } else if (getNavigation().isDone() && at > 60) {
            if (random.nextInt(80) == 0) act(SIT);
            else if (random.nextInt(100) == 0) {
                Vec3 to = net.minecraft.world.entity.ai.util.DefaultRandomPos.getPos(this, 6, 3);
                if (to != null) getNavigation().moveTo(to.x, to.y, to.z, 0.9);
            }
        }
    }

    // ---- For its own amusement ----

    /** Friend or foe, but no player, villager or boss, nothing on land its owner may not touch, and nothing that's somebody's if it would be the end of it. */
    public boolean may(ServerLevel level, LivingEntity e) {
        if (e == this || !e.isAlive() || e.isRemoved() || e.isInvulnerable() || e instanceof Player || e instanceof AbstractVillager || e instanceof ArmorStand || e instanceof BlackDog || e instanceof darktorch.relic.Grim) return false;
        if (e.is(net.neoforged.neoforge.common.Tags.EntityTypes.BOSSES) || ClarentItem.great(e) || e instanceof darktorch.fight.Fight<?>) return false;
        return (!somebodys(level, e) || e.getHealth() > BITE + 1) && (owner == null || Claims.mayTake(level, e.blockPosition(), owner));
    }

    /** Tamed, named, on a lead, or an animal that has been fenced in. */
    private static boolean somebodys(ServerLevel level, LivingEntity e) {
        if (e.hasCustomName() || e instanceof OwnableEntity pet && pet.getOwnerReference() != null || e instanceof Mob m && m.isLeashed()) return true;
        if (e instanceof net.minecraft.world.entity.animal.equine.AbstractHorse h && h.isTamed()) return true;
        if (!(e instanceof Animal)) return false;
        for (BlockPos p : BlockPos.betweenClosed(e.blockPosition().offset(-6, -1, -6), e.blockPosition().offset(6, 1, 6))) {
            if (!AbyssRules.ready(level, p)) continue;
            BlockState b = level.getBlockState(p);
            if (b.is(BlockTags.FENCES) || b.is(BlockTags.FENCE_GATES) || b.is(BlockTags.WALLS)) return true;
        }
        return false;
    }

    /** Nobody's doing, as far as what's bitten can tell: if it turned on the dog it could never win. */
    public void bites(ServerLevel level, LivingEntity e) {
        e.hurtServer(level, damageSources().generic(), BITE);
        Vec3 off = e.position().subtract(position()).multiply(1, 0, 1).normalize().scale(0.3);
        e.push(off.x, 0.15, off.z);
        playSound(SoundEvents.FOX_BITE, 0.9f, 0.6f);
    }

    /** For tests: it's bored now. */
    public void bored() {
        bored = 1;
    }

    // ---- It can't be hurt ----

    private void leave() {
        if (going) return;
        going = true;
        getNavigation().stop();
        act(LEAVE);
    }

    /** You can't hurt it. A wild one won't stay, though, and somebody else's, where players may fight, has had enough after three blows and is gone a while. */
    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return super.hurtServer(level, source, amount);
        if (!(source.getEntity() instanceof Player by) || going) return false;
        if (owner == null) leave();
        else if (!by.getUUID().equals(owner) && level.isPvpAllowed() && level.getPlayerByUUID(owner) instanceof Player p && ++blows >= BLOWS) {
            keep(p, level.getGameTime() + AWAY);
            leave();
        }
        return false;
    }

    /** Only by something that gets round all that. Then it isn't theirs any more, and they may find another. */
    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (owner != null && level() instanceof ServerLevel level && level.getServer().getPlayerList().getPlayer(owner) instanceof Player p) keep(p, null);
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return owner == null && super.removeWhenFarAway(distance);
    }

    @Override
    public void setCustomName(@Nullable Component name) {
        super.setCustomName(name);
        if (owner != null && level() instanceof ServerLevel level && level.getPlayerByUUID(owner) instanceof Player p && !going) keep(p, 0);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
        out.storeNullable("owner", net.minecraft.core.UUIDUtil.CODEC, owner);
        out.putBoolean("going", going);
        out.putInt("blows", blows);
        out.putInt("bored", bored);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
        owner = in.read("owner", net.minecraft.core.UUIDUtil.CODEC).orElse(null);
        going = in.getBooleanOr("going", false);
        blows = in.getIntOr("blows", 0);
        bored = in.getIntOr("bored", 600);
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {}

    @Override
    public boolean isPushable() {
        return false;
    }
}
