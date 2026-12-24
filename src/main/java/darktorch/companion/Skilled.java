package darktorch.companion;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.jspecify.annotations.Nullable;
import darktorch.companion.script.Vm;

/** The Eleventh using a skill it wrote, for real. Everything it does goes through the same doors as its other work. */
final class Skilled implements Body {
    /** Ticks a skill may go on for, and steps of its script in each. */
    private static final int LONGEST = 6000;
    /** How far a script gets in one tick, at most; well under half a millisecond. */
    static final int STEPS = 20_000;

    final Learned skill;
    /** Whether its owner had wished for something, rather than it having thought of this by itself. */
    final boolean wished, fighting;
    private final Eleventh pet;
    private final ServerPlayer owner;
    private final ServerLevel level;
    private final Vm vm;
    private final Set<BlockPos> placed = new HashSet<>(), cuts = new HashSet<>();
    private final long began;
    private String cutShort = "";

    Skilled(Eleventh pet, ServerPlayer owner, Learned skill, Map<String, Object> settings, boolean wished, boolean fighting) {
        this.pet = pet;
        this.owner = owner;
        this.skill = skill;
        this.wished = wished;
        this.fighting = fighting;
        level = owner.level();
        began = level.getGameTime();
        if (pet.cutLast() != null) cuts.add(pet.cutLast());
        vm = new Vm(skill.code, Abilities.NAMES, new Abilities(this), settings, Abilities.MOST_USES);
    }

    /** One tick of it. True once it's over. */
    boolean step() {
        if (level.getGameTime() - began > LONGEST) {
            cutShort = "it took too long";
            return true;
        }
        return vm.run(STEPS) != Vm.State.GOING;
    }

    boolean well() {
        return cutShort.isEmpty() && vm.state() == Vm.State.DONE;
    }

    String result() {
        return !cutShort.isEmpty() ? cutShort : vm.state() == Vm.State.FAILED ? vm.error() : vm.result();
    }

    static @Nullable Container container(ServerLevel level, BlockPos p) {
        if (!level.isLoaded(p) || !(level.getBlockEntity(p) instanceof BaseContainerBlockEntity c)) return null;
        // One that nobody has opened yet is for its owner to open.
        if (c instanceof RandomizableContainerBlockEntity r && r.getLootTable() != null) return null;
        BlockState s = level.getBlockState(p);
        if (s.getBlock() instanceof ChestBlock chest) return ChestBlock.getContainer(chest, s, level, p, false);
        return s.is(net.minecraft.world.level.block.Blocks.BARREL) ? c : null;
    }

    @Override public BlockGetter world() { return level; }
    @Override public boolean loaded(BlockPos p) { return level.isLoaded(p) && !level.isOutsideBuildHeight(p); }
    @Override public boolean lives(BlockPos p) { return loaded(p) && level.isPositionEntityTicking(p); }
    @Override public Vec3 me() { return pet.position(); }
    @Override public double health() { return pet.getHealth(); }
    @Override public Vec3 owner() { return owner.position(); }
    @Override public long time() { return level.getGameTime(); }
    @Override public boolean night() { return level.isDarkOutside(); }
    @Override public int light(BlockPos p) { return level.isLoaded(p) ? level.getBrightness(LightLayer.BLOCK, p) : 0; }
    @Override public void head(Vec3 to) { pet.heads(to); }
    @Override public void halt() { pet.heads(pet.position()); }
    @Override public @Nullable String barred(BlockPos p, boolean putting) { return (putting ? Work.allowedToPut(level, p, owner) : Work.allowed(level, p, owner)) ? null : "it isn't allowed to there"; }
    @Override public boolean own(BlockPos p) { return placed.contains(p); }
    @Override public Collection<BlockPos> begun() { return cuts; }
    @Override public void knock(BlockPos p, double done) { pet.knocksAt(p, done); }

    @Override
    public @Nullable List<ItemStack> take(BlockPos p) {
        boolean log = level.getBlockState(p).is(net.minecraft.tags.BlockTags.LOGS);
        List<ItemStack> got = Work.take(level, p, owner, pet);
        if (got != null && log) {
            pet.cut(p);
            cuts.add(p);
        }
        placed.remove(p);
        return got;
    }

    @Override
    public boolean place(BlockPos p, BlockState s) {
        if (!level.isUnobstructed(s, p, CollisionContext.empty()) || !pet.puts(p, s, owner)) return false;
        placed.add(p.immutable());
        return true;
    }

    @Override public List<ItemStack> pack() { return pet.carrying(); }
    @Override public void packed(List<ItemStack> more) { pet.keeps(more); }

    @Override
    public int borrow(Item i, int most) {
        // Unasked it only ever helps itself to torches.
        if (!wished && i != Items.TORCH) return 0;
        int n = 0;
        var inv = owner.getInventory();
        for (int k = 0; k < inv.getContainerSize() && n < most; k++) {
            ItemStack s = inv.getItem(k);
            if (!s.is(i) || !s.isComponentsPatchEmpty()) continue;
            n += inv.removeItem(k, most - n).getCount();
        }
        if (n > 0) pet.keeps(List.of(new ItemStack(i, n)));
        return n;
    }

    @Override
    public int hand(Item i, int most) {
        int n = 0;
        for (ItemStack s : pet.carrying()) if (s.is(i) && n < most) {
            ItemStack part = s.split(most - n);
            n += part.getCount();
            pet.toss(level, owner, part);
        }
        pet.keeps(List.of());
        return n;
    }

    @Override public @Nullable Container chest(BlockPos p) {
        Container c = container(level, p);
        return c instanceof BaseContainerBlockEntity b && !b.canOpen(owner) ? null : c;
    }

    @Override
    public int gather(double reach) {
        // What lies about among several people might be anybody's.
        for (ServerPlayer q : level.players()) if (q != owner && q.distanceToSqr(pet) < 24 * 24) return 0;
        int n = 0;
        for (ItemEntity e : level.getEntitiesOfClass(ItemEntity.class, pet.getBoundingBox().inflate(reach), e -> e.isAlive() && !e.hasPickUpDelay())) {
            pet.keeps(List.of(e.getItem().copy()));
            n += e.getItem().getCount();
            e.discard();
        }
        return n;
    }

    private List<Seen> look(double reach, java.util.function.Predicate<Mob> which) {
        List<Seen> out = new ArrayList<>();
        for (Mob m : level.getEntitiesOfClass(Mob.class, pet.getBoundingBox().inflate(reach), m -> m != pet && m.isAlive() && which.test(m)))
            out.add(new Seen(m.getId(), net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(m.getType()).getPath(), m.position(), m.getBbHeight(), m.getHealth(), clear(m.getEyePosition(), pet.getEyePosition())));
        return out;
    }

    @Override public List<Seen> monsters(double reach) { return look(reach, m -> m instanceof Enemy); }
    @Override public List<Seen> animals(double reach) { return look(reach, m -> m instanceof Animal); }

    @Override
    public boolean clear(Vec3 from, Vec3 to) {
        return level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, pet)).getType() == HitResult.Type.MISS;
    }

    @Override public boolean alive(int id) { return level.getEntity(id) instanceof Mob m && m.isAlive(); }

    @Override
    public @Nullable String spared(int id) {
        if (!wished) return "nobody asked it to hurt an animal";
        if (!(level.getEntity(id) instanceof LivingEntity e) || !Quarry.fair(e, owner)) return "that is somebody's, or has a name";
        return e.isBaby() ? "that is a young one" : null;
    }

    @Override
    public void strike(int id, float much, boolean far) {
        if (!(level.getEntity(id) instanceof LivingEntity foe)) return;
        Vec3 at = foe.position().add(0, foe.getBbHeight() / 2, 0), from = pet.getEyePosition();
        if (far) for (double k = 0; k <= 1; k += 0.6 / Math.max(1, from.distanceTo(at))) {
            Vec3 p = from.lerp(at, k);
            level.sendParticles(ParticleTypes.END_ROD, p.x, p.y, p.z, 1, 0, 0, 0, 0);
        }
        level.sendParticles(ParticleTypes.END_ROD, at.x, at.y, at.z, 5, 0.1, 0.1, 0.1, 0.08);
        pet.strikes(foe, much);
    }

    @Override public void show(Item item) { pet.pictures(item); }
}
