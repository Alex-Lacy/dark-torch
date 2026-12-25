package darktorch.abyss;

import com.mojang.serialization.Codec;
import darktorch.DarkTorchMod;
import darktorch.king.King;
import darktorch.king.TitheCofferBlock;
import darktorch.relic.LittleArk;
import darktorch.relic.RelicRegister;
import darktorch.relic.Relics;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import org.jspecify.annotations.Nullable;

/** One-of-a-kind relics that lie in a place of their own, and are only there while there isn't one anywhere else. */
@EventBusSubscriber(modid = DarkTorchMod.MODID)
public final class RelicSites {
    private RelicSites() {}

    /** Where the heap of ash is on Keter's first island, from the middle of it. */
    static final int HEAP_X = 6, HEAP_Z = -6;
    /** How near someone has to be for the heap to be looked at. */
    private static final double NEAR = 48;
    /** An ark that ran aground when its hill was made. It's there only while nobody has one, and is theirs who first touches it. */
    static final String AGROUND = "darktorch.aground";

    /** On top of the heap on Keter's first island, in the world's own coordinates. */
    public static @Nullable BlockPos heap(ServerLevel abyss) {
        for (AbyssMap.Island i : AbyssLight.map(abyss).islands(AbyssMap.KETER, -30, -30, 30, 30, Slabs.MIN_Y, Slabs.MAX_Y))
            if (i.kind() == AbyssMap.Kind.ARRIVAL) return BlockPos.containing(Slabs.realX(AbyssMap.KETER, 0) + Math.floor(i.x()) + HEAP_X, Math.floor(i.y()) + 2, Slabs.realZ(AbyssMap.KETER, 0) + Math.floor(i.z()) + HEAP_Z);
        return null;
    }

    /** Puts the Divider back in its heap, if there's none in the world. True if it's just been put there. */
    public static boolean glove(ServerLevel abyss, BlockPos at) {
        if (!abyss.isLoaded(at) || !abyss.getBlockState(at).isAir() || !abyss.getBlockState(at.below()).isSolid()) return false;
        if (!RelicRegister.of(abyss).claim(Relics.DIVIDER.get())) return false;
        ItemFrame frame = new ItemFrame(abyss, at, Direction.UP);
        frame.setInvisible(true);
        frame.setItem(new ItemStack(Relics.DIVIDER.get()), false);
        frame.setRotation(1);
        abyss.addFreshEntity(frame);
        return true;
    }

    @SubscribeEvent
    static void tick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.dimension() != Abyss.LEVEL || level.getGameTime() % 100 != 0 || level.players().isEmpty() || RelicRegister.of(level).isOut(Relics.DIVIDER.get())) return;
        BlockPos at = heap(level);
        if (at != null && level.players().stream().anyMatch(p -> p.distanceToSqr(at.getX(), at.getY(), at.getZ()) < NEAR * NEAR)) glove(level, at);
    }

    // ---- Lying in a place that's made with the land ----

    /** What's laid out somewhere says which relic it is in a tag that starts like this. */
    private static final String LAID = "darktorch.laid:";

    private static @Nullable String laid(Entity e) {
        for (String t : e.entityTags()) if (t.startsWith(LAID)) return t.substring(LAID.length());
        return null;
    }

    /** A relic by its name, or null while there's none called that. */
    static @Nullable Item relic(String name) {
        return BuiltInRegistries.ITEM.getOptional(DarkTorchMod.id(name)).orElse(null);
    }

    static String tag(String name) {
        return LAID + name;
    }

    /** Lays a relic flat on the ground, to be seen only while nobody has it. y is the block it lies in. */
    static void lay(AbyssGenerator.Builder b, long x, int y, long z, String name) {
        if (!b.inside(x, z)) return;
        BlockPos at = new BlockPos((int) Slabs.realX(b.slab, x), y, (int) Slabs.realZ(b.slab, z));
        CompoundTag t = new CompoundTag();
        t.putString("id", "minecraft:item_frame");
        t.store("Pos", Vec3.CODEC, new Vec3(at.getX() + 0.5, y + 0.03, at.getZ() + 0.5));
        t.store("block_pos", BlockPos.CODEC, at);
        t.store("Facing", Direction.LEGACY_ID_CODEC, Direction.UP);
        t.putBoolean("Invisible", true);
        t.putBoolean("Fixed", true);
        t.store("Tags", Codec.STRING.listOf(), List.of(tag(name)));
        b.entity(t);
    }

    /**
     * What's laid out shows itself only while nobody has that relic. It isn't theirs, or anyone's, until it's taken: claimed any sooner, one that
     * was flown past would be shut away there for good.
     */
    @SubscribeEvent
    static void joins(EntityJoinLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        if (event.getEntity() instanceof LittleArk ark && ark.entityTags().contains(AGROUND)) {
            if (RelicRegister.of(level).isOut(Relics.LITTLE_ARK.get())) event.setCanceled(true);
            return;
        }
        if (!(event.getEntity() instanceof ItemFrame frame)) return;
        String name = laid(frame);
        if (name == null) return;
        Item item = relic(name);
        if (item == null || RelicRegister.of(level).isOut(item)) event.setCanceled(true);
        else frame.setItem(new ItemStack(item), false);
    }

    /** Somebody reaches for one. True if that was what this was, whether or not they got it. */
    static boolean take(ServerLevel level, Entity from, Player p) {
        if (from instanceof LittleArk ark && ark.entityTags().contains(AGROUND)) {
            if (RelicRegister.of(level).claim(Relics.LITTLE_ARK.get())) {
                ark.removeTag(AGROUND);
                return false;
            }
            gone(level, ark);
            return true;
        }
        String name = laid(from);
        if (name == null) return false;
        from.removeTag(tag(name));
        Item item = relic(name);
        boolean got = item != null && RelicRegister.of(level).claim(item);
        if (got) give(level, p, new ItemStack(item));
        if (from instanceof ItemFrame) {
            if (got) from.discard();
            else gone(level, from);
        }
        return got || from instanceof ItemFrame;
    }

    static void give(ServerLevel level, Player p, ItemStack relic) {
        level.playSound(null, p.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.6f, 0.8f);
        if (!p.getInventory().add(relic)) p.spawnAtLocation(level, relic);
    }

    /** Someone found another in the meantime, so this never was it. */
    private static void gone(ServerLevel level, Entity e) {
        level.sendParticles(ParticleTypes.WHITE_ASH, e.getX(), e.getY() + 0.3, e.getZ(), 24, 0.3, 0.2, 0.3, 0);
        level.playSound(null, e.blockPosition(), SoundEvents.SAND_BREAK, SoundSource.BLOCKS, 0.7f, 0.7f);
        e.discard();
    }

    @SubscribeEvent
    static void reaches(PlayerInteractEvent.EntityInteract event) {
        if (event.getLevel() instanceof ServerLevel level && !event.getEntity().isSpectator() && take(level, event.getTarget(), event.getEntity())) {
            event.setCancellationResult(InteractionResult.SUCCESS_SERVER);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    static void strikes(AttackEntityEvent event) {
        if (event.getEntity().level() instanceof ServerLevel level && !event.getEntity().isSpectator() && take(level, event.getTarget(), event.getEntity())) event.setCanceled(true);
    }

    /** The one plant in a dead garden that still moves. */
    @SubscribeEvent
    static void stirs(EntityTickEvent.Post event) {
        if (event.getEntity() instanceof ItemFrame frame && frame.tickCount % 8 == 0 && frame.level() instanceof ServerLevel level && SEED.equals(laid(frame))) {
            frame.setRotation(frame.getRotation() + (level.getRandom().nextInt(5) == 0 ? 7 : 1) & 7);
            if (frame.tickCount % 40 == 0) level.sendParticles(ParticleTypes.HAPPY_VILLAGER, frame.getX(), frame.getY() + 0.2, frame.getZ(), 2, 0.25, 0.1, 0.25, 0);
        }
    }

    static final String SEED = "mile_a_minute_seed";

    // ---- In a Coffer whose palace is dead ----

    /** One dead Coffer in so many has the Devourer at the bottom of it. */
    private static final int COFFERS = 18;

    /** Whether the Devourer is at the bottom of the Coffer that stands here, if it's anywhere. */
    public static boolean fed(BlockPos coffer) {
        return AbyssMap.unit(AbyssMap.mix(0x44455652L, coffer.getX(), coffer.getY(), coffer.getZ()), 0) * COFFERS < 1;
    }

    @SubscribeEvent
    static void opens(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !level.getBlockState(event.getPos()).is(King.COFFER.get()) || !(level.getBlockEntity(event.getPos()) instanceof TitheCofferBlock.Coffer c) || !c.dead) return;
        Item item = relic("devourer");
        if (item == null || !fed(event.getPos()) || !RelicRegister.of(level).claim(item)) return;
        give(level, event.getEntity(), new ItemStack(item));
        event.getEntity().sendOverlayMessage(Component.translatable("message.darktorch.abyss.coffer_fed"));
        event.setCancellationResult(InteractionResult.SUCCESS_SERVER);
        event.setCanceled(true);
    }
}
