package darktorch.relic;

import darktorch.abyss.mob.NetzachMobs;
import darktorch.abyss.mob.YesodMobs;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundStopSoundPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WallClimberNavigation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.FurnaceMenu;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.FurnaceBlockEntity;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import org.jspecify.annotations.Nullable;

/**
 * The Hermit (relics/build-entries/10-yesod.md, with the council's fix): a block hermit crab of your own. Give it a chest, a barrel,
 * a furnace, a crafting table or a jukebox and it wears it, works it and follows you, climbing walls but never flying. Anything else
 * it wears as a hat. Struck, it shuts itself up for 10 seconds and can't be hurt, then is soft for 30. Only its owner opens it, one at
 * a time. Killed, it spills what it held. It is picked up only with nothing in its shell, and there is one to a player. A wild crab
 * offered one of the five becomes yours. Provisional, for AL's review.
 */
public final class HermitCrab extends PathfinderMob {
    public static final String OWNS = "darktorch_hermit";
    static final int SHUT = 200, SOFT = 600;
    static final double REACH = 8;

    private static final EntityDataAccessor<Optional<BlockState>> WEARS = SynchedEntityData.defineId(HermitCrab.class, EntityDataSerializers.OPTIONAL_BLOCK_STATE);
    private static final EntityDataAccessor<Boolean> SHUT_IN = SynchedEntityData.defineId(HermitCrab.class, EntityDataSerializers.BOOLEAN);

    private @Nullable UUID owner;
    private final SimpleContainer hold = new SimpleContainer(27) {
        @Override
        public boolean stillValid(Player p) {
            return near(p);
        }
    };
    private ItemStack disc = ItemStack.EMPTY;
    private long played = Long.MIN_VALUE / 2;
    private @Nullable Shell furnace;
    private long shutUntil = Long.MIN_VALUE / 2, softUntil = Long.MIN_VALUE / 2;
    private @Nullable UUID user;

    public HermitCrab(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        setPersistenceRequired();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(WEARS, Optional.empty());
        builder.define(SHUT_IN, false);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new Follow());
        goalSelector.addGoal(2, new RandomLookAroundGoal(this));
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new WallClimberNavigation(this, level);
    }

    @Override
    public boolean onClimbable() {
        return horizontalCollision;
    }

    public @Nullable BlockState wears() {
        return entityData.get(WEARS).orElse(null);
    }

    public boolean shut() {
        return entityData.get(SHUT_IN);
    }

    public @Nullable UUID owner() {
        return owner;
    }

    /** The five blocks it works. */
    public enum Works { CHEST, BARREL, FURNACE, CRAFTING_TABLE, JUKEBOX, HAT }

    public Works works() {
        BlockState b = wears();
        if (b == null) return Works.HAT;
        if (darktorch.abyss.FloorChestBlock.is(b)) return Works.CHEST;
        if (b.is(Blocks.BARREL)) return Works.BARREL;
        if (b.is(Blocks.FURNACE)) return Works.FURNACE;
        if (b.is(Blocks.CRAFTING_TABLE)) return Works.CRAFTING_TABLE;
        if (b.is(Blocks.JUKEBOX)) return Works.JUKEBOX;
        return Works.HAT;
    }

    public static boolean works(ItemStack s) {
        return s.getItem() instanceof net.minecraft.world.item.BlockItem i && darktorch.abyss.FloorChestBlock.is(i.getBlock().defaultBlockState()) || s.is(Blocks.BARREL.asItem()) || s.is(Blocks.FURNACE.asItem()) || s.is(Blocks.CRAFTING_TABLE.asItem()) || s.is(Blocks.JUKEBOX.asItem());
    }

    /** Nothing in its shell: no chest goods, no furnace goods, no disc. */
    public boolean empty() {
        return hold.isEmpty() && disc.isEmpty() && (furnace == null || furnace.isEmpty());
    }

    boolean near(Player p) {
        return isAlive() && p.distanceToSqr(this) < REACH * REACH;
    }

    /** Puts it on, or with nothing to put on takes it off. */
    public void wear(@Nullable BlockState b) {
        entityData.set(WEARS, Optional.ofNullable(b));
        furnace = b != null && b.is(Blocks.FURNACE) ? new Shell(this) : null;
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel level)) return;
        long now = level.getGameTime();
        entityData.set(SHUT_IN, now < shutUntil);
        if (furnace != null) furnace.work(level);
        if (!disc.isEmpty() && works() == Works.JUKEBOX) {
            var song = JukeboxSong.fromStack(disc);
            if (song.isPresent() && now - played > song.get().value().lengthInTicks() + 20) {
                played = now;
                level.playSound(null, this, song.get().value().soundEvent(), SoundSource.RECORDS, 4f, 1f);
            }
        }
        if (user != null && !(level.getPlayerByUUID(user) instanceof Player p && p.containerMenu != p.inventoryMenu)) user = null;
    }

    @Override
    public boolean isInvulnerableTo(ServerLevel level, DamageSource source) {
        return level.getGameTime() < shutUntil || super.isInvulnerableTo(level, source);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        long now = level.getGameTime();
        if (now < shutUntil) return false;
        boolean soft = now < softUntil;
        boolean hit = super.hurtServer(level, source, soft ? amount * 2 : amount);
        if (hit && isAlive() && !soft) {
            shutUntil = now + SHUT;
            softUntil = shutUntil + SOFT;
            getNavigation().stop();
            level.playSound(null, blockPosition(), SoundEvents.SHULKER_CLOSE, SoundSource.NEUTRAL, 1f, 1.2f);
        }
        return hit;
    }

    @Override
    public boolean isImmobile() {
        return shut() || super.isImmobile();
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean killedByPlayer) {
        super.dropCustomDeathLoot(level, source, killedByPlayer);
        for (ItemStack s : spill()) spawnAtLocation(level, s);
        BlockState b = wears();
        if (b != null) spawnAtLocation(level, new ItemStack(b.getBlock()));
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        forgetOwner();
    }

    private List<ItemStack> spill() {
        List<ItemStack> out = new ArrayList<>(hold.removeAllItems());
        if (!disc.isEmpty()) out.add(disc);
        disc = ItemStack.EMPTY;
        if (furnace != null) for (int i = 0; i < 3; i++) out.add(furnace.removeItemNoUpdate(i));
        stopSong();
        out.removeIf(ItemStack::isEmpty);
        return out;
    }

    private void forgetOwner() {
        if (owner != null && level() instanceof ServerLevel level && level.getServer().getPlayerList().getPlayer(owner) instanceof ServerPlayer p
                && getUUID().toString().equals(p.getPersistentData().getStringOr(OWNS, ""))) p.getPersistentData().remove(OWNS);
    }

    private void stopSong() {
        if (!(level() instanceof ServerLevel level)) return;
        played = Long.MIN_VALUE / 2;
        for (ServerPlayer p : level.players()) if (p.distanceToSqr(this) < 96 * 96) p.connection.send(new ClientboundStopSoundPacket(null, SoundSource.RECORDS));
    }

    @Override
    protected InteractionResult mobInteract(Player p, InteractionHand hand) {
        if (!(level() instanceof ServerLevel level)) return InteractionResult.SUCCESS;
        if (owner == null || !owner.equals(p.getUUID())) {
            p.sendOverlayMessage(Component.translatable("relic.darktorch.hermit.not_yours"));
            return InteractionResult.FAIL;
        }
        if (shut()) return InteractionResult.FAIL;
        ItemStack held = p.getItemInHand(hand);
        // Moving house: a block on an empty shell, or a better one for an empty one.
        if (held.getItem() instanceof BlockItem bi && !(works() == Works.JUKEBOX && JukeboxSong.fromStack(held).isPresent())) {
            if (!empty()) return InteractionResult.FAIL;
            BlockState old = wears();
            wear(bi.getBlock().defaultBlockState());
            held.consume(1, p);
            if (old != null) give(p, new ItemStack(old.getBlock()));
            level.playSound(null, blockPosition(), SoundEvents.ARMOR_EQUIP_TURTLE.value(), SoundSource.NEUTRAL, 1f, 1f);
            return InteractionResult.SUCCESS_SERVER;
        }
        if (p.isSecondaryUseActive() && held.isEmpty()) {
            if (!empty()) return InteractionResult.FAIL;
            BlockState old = wears();
            if (old != null) {
                wear(null);
                give(p, new ItemStack(old.getBlock()));
            } else {
                pickUp(p);
            }
            return InteractionResult.SUCCESS_SERVER;
        }
        if (works() == Works.JUKEBOX) {
            if (disc.isEmpty() && JukeboxSong.fromStack(held).isPresent()) {
                disc = held.split(1);
                played = Long.MIN_VALUE / 2;
            } else if (!disc.isEmpty()) {
                give(p, disc);
                disc = ItemStack.EMPTY;
                stopSong();
            }
            return InteractionResult.SUCCESS_SERVER;
        }
        return open(p) ? InteractionResult.SUCCESS_SERVER : InteractionResult.PASS;
    }

    /** Opens what it wears, for its owner, one person at a time. */
    public boolean open(Player p) {
        if (user != null && !user.equals(p.getUUID())) return false;
        Component name = getName();
        var menu = switch (works()) {
            case CHEST, BARREL -> new SimpleMenuProvider((id, inv, who) -> ChestMenu.threeRows(id, inv, hold), name);
            case FURNACE -> new SimpleMenuProvider((id, inv, who) -> furnace.menu(id, inv), name);
            case CRAFTING_TABLE -> new SimpleMenuProvider((id, inv, who) -> new CraftingMenu(id, inv, ContainerLevelAccess.create(level(), blockPosition())) {
                @Override
                public boolean stillValid(Player player) {
                    return near(player);
                }
            }, name);
            default -> null;
        };
        if (menu == null) return false;
        user = p.getUUID();
        p.openMenu(menu);
        return true;
    }

    private void give(Player p, ItemStack s) {
        if (!p.getInventory().add(s) && level() instanceof ServerLevel level) p.spawnAtLocation(level, s);
    }

    public void pickUp(Player p) {
        forgetOwner();
        discard();
        give(p, new ItemStack(Relics.HERMIT.get()));
    }

    // ---- saving ----

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
        out.storeNullable("Owner", UUIDUtil.CODEC, owner);
        BlockState b = wears();
        if (b != null) out.store("Wears", BlockState.CODEC, b);
        List<ItemStack> goods = new ArrayList<>();
        for (int i = 0; i < hold.getContainerSize(); i++) goods.add(hold.getItem(i));
        out.store("Hold", ItemStack.OPTIONAL_CODEC.listOf(), goods);
        out.store("Disc", ItemStack.OPTIONAL_CODEC, disc);
        if (furnace != null) out.store("Furnace", ItemStack.OPTIONAL_CODEC.listOf(), List.of(furnace.getItem(0), furnace.getItem(1), furnace.getItem(2)));
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
        owner = in.read("Owner", UUIDUtil.CODEC).orElse(null);
        wear(in.read("Wears", BlockState.CODEC).orElse(null));
        var goods = in.read("Hold", ItemStack.OPTIONAL_CODEC.listOf()).orElse(List.of());
        for (int i = 0; i < Math.min(goods.size(), hold.getContainerSize()); i++) hold.setItem(i, goods.get(i));
        disc = in.read("Disc", ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);
        if (furnace != null) {
            var f = in.read("Furnace", ItemStack.OPTIONAL_CODEC.listOf()).orElse(List.of());
            for (int i = 0; i < Math.min(3, f.size()); i++) furnace.setItem(i, f.get(i));
        }
    }

    /** For tests: the game clock doesn't run inside one. */
    public void openUp() {
        shutUntil = softUntil = Long.MIN_VALUE / 2;
        entityData.set(SHUT_IN, false);
    }

    /** For tests. */
    public SimpleContainer hold() {
        return hold;
    }

    public @Nullable FurnaceBlockEntity furnace() {
        return furnace;
    }

    public boolean isUser(Player p) {
        return user != null && user.equals(p.getUUID());
    }

    // ---- making one ----

    /** A new one for this player, wearing that, if they have none yet. */
    public static @Nullable HermitCrab mine(ServerLevel level, Player p, Vec3 at, @Nullable BlockState wearing) {
        if (!p.getPersistentData().getStringOr(OWNS, "").isEmpty()) {
            p.sendOverlayMessage(Component.translatable("relic.darktorch.hermit.one"));
            return null;
        }
        HermitCrab c = NetzachMobs.HERMIT.get().create(level, EntitySpawnReason.MOB_SUMMONED);
        if (c == null) return null;
        c.snapTo(at.x, at.y, at.z, p.getYRot() + 180, 0);
        c.owner = p.getUUID();
        c.wear(wearing);
        level.addFreshEntity(c);
        p.getPersistentData().putString(OWNS, c.getUUID().toString());
        return c;
    }

    /** A wild crab offered one of the five moves into it, and is yours. */
    public static void offered(PlayerInteractEvent.EntityInteract event) {
        if (!(event.getTarget() instanceof YesodMobs.Crab wild) || !(event.getLevel() instanceof ServerLevel level)) return;
        ItemStack held = event.getItemStack();
        if (!works(held)) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS_SERVER);
        Player p = event.getEntity();
        HermitCrab c = mine(level, p, wild.position(), ((BlockItem) held.getItem()).getBlock().defaultBlockState());
        if (c == null) return;
        held.consume(1, p);
        wild.discard();
        level.playSound(null, c.blockPosition(), SoundEvents.ARMOR_EQUIP_TURTLE.value(), SoundSource.NEUTRAL, 1f, 1f);
    }

    /** Picked up: a small empty crab curled on its back. Set it down to have it back. */
    public static final class Curled extends RelicItem {
        public Curled(Properties properties) {
            super(properties, Grade.YETZIRAH, false);
        }

        @Override
        public InteractionResult useOn(UseOnContext context) {
            Player p = context.getPlayer();
            if (p == null) return InteractionResult.PASS;
            if (!(context.getLevel() instanceof ServerLevel level)) return InteractionResult.SUCCESS;
            BlockPos at = context.getClickedPos().relative(context.getClickedFace());
            if (mine(level, p, Vec3.atBottomCenterOf(at), null) == null) return InteractionResult.FAIL;
            context.getItemInHand().consume(1, p);
            return InteractionResult.SUCCESS_SERVER;
        }
    }

    // ---- what it carries ----

    /** A furnace that isn't in the world: placed below it, out of reach of the blocks, so lighting up never sets a block anywhere. */
    static final class Shell extends FurnaceBlockEntity {
        private final HermitCrab crab;

        Shell(HermitCrab crab) {
            super(new BlockPos(crab.getBlockX(), crab.level().getMinY() - 16, crab.getBlockZ()), Blocks.FURNACE.defaultBlockState());
            this.crab = crab;
            setLevel(crab.level());
        }

        void work(ServerLevel level) {
            serverTick(level, getBlockPos(), getBlockState(), this);
        }

        FurnaceMenu menu(int id, Inventory inv) {
            return new FurnaceMenu(id, inv, this, dataAccess);
        }

        @Override
        public boolean stillValid(Player p) {
            return crab.near(p);
        }
    }

    /** Keeps up with its owner on foot, and climbs. It can't fly, so it waits below. */
    final class Follow extends Goal {
        Follow() {
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        private @Nullable Player who() {
            return owner == null ? null : level().getPlayerByUUID(owner);
        }

        @Override
        public boolean canUse() {
            Player p = who();
            return p != null && !shut() && distanceToSqr(p) > 9 && distanceToSqr(p) < 48 * 48;
        }

        @Override
        public boolean canContinueToUse() {
            Player p = who();
            return p != null && !shut() && distanceToSqr(p) > 4;
        }

        @Override
        public void tick() {
            Player p = who();
            if (p == null) return;
            getLookControl().setLookAt(p, 10, getMaxHeadXRot());
            if (tickCount % 10 == 0) getNavigation().moveTo(p, 1.2);
        }

        @Override
        public void stop() {
            getNavigation().stop();
        }
    }
}
