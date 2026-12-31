package darktorch.relic;

import darktorch.DarkTorchMod;
import io.netty.buffer.ByteBuf;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * The Hiding Place: sneak and keep still and you turn to two stones, stacked, of whatever stone is about
 * (relics/round-2026-12-29-a.md section 8, and the panel's notes in section 10). Whatever was hunting you loses you, and nothing new
 * notices you, but bosses and the floors' great fights aren't fooled. You see out through one crack, the way you were looking when you
 * closed. Any step opens it, and so do harm, a blast close by, and anyone striking the stone.
 */
@EventBusSubscriber(modid = DarkTorchMod.MODID)
public final class HidingPlace {
    private HidingPlace() {}

    /** How long to keep still, crouched, before the stone closes. */
    public static final int CLOSES = 60;
    /** A blast this near opens it. */
    public static final double BLAST = 4;
    /** How far off whatever was hunting you loses you as you close. */
    private static final double HUNTERS = 64;
    private static final TagKey<EntityType<?>> BOSSES = TagKey.create(Registries.ENTITY_TYPE, DarkTorchMod.id("bosses"));

    /** Shut or not, the way the crack faces, and the stone. */
    public record Stone(boolean shut, float facing, BlockState of) {
        public static final Stone OPEN = new Stone(false, 0, Blocks.STONE.defaultBlockState());
        public static final StreamCodec<ByteBuf, Stone> STREAM = StreamCodec.composite(ByteBufCodecs.BOOL, Stone::shut, ByteBufCodecs.FLOAT, Stone::facing,
                ByteBufCodecs.idMapper(Block.BLOCK_STATE_REGISTRY), Stone::of, Stone::new);
    }

    /** Where someone has been keeping still, and how long; or where they closed. */
    private record Still(Vec3 at, int ticks) {}

    private static final Map<Player, Still> STILL = new WeakHashMap<>();

    /**
     * What the stacked stones give when they're mined: the relic, if none is out, and that claims it; otherwise nothing, and the find
     * gives its bones. Only the first skeleton opened while none is held gets it.
     */
    public static ItemStack gift(ServerLevel level) {
        return RelicRegister.of(level).claim(Relics.HIDING_PLACE.get()) ? RelicRegister.of(level).again(Relics.HIDING_PLACE.get()) : ItemStack.EMPTY;
    }

    public static Stone stone(Player p) {
        return p.getExistingData(Relics.STONE).orElse(Stone.OPEN);
    }

    public static boolean shut(Player p) {
        return stone(p).shut;
    }

    @SubscribeEvent
    static void tick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer p) still(p);
    }

    /** Each tick: counts the stillness, closes, or opens on a step. */
    public static void still(ServerPlayer p) {
        Still s = STILL.get(p);
        if (shut(p)) {
            if (!Relics.isWorn(p, Relics.HIDING_PLACE.get()) || s == null || s.at.distanceToSqr(p.position()) > 0.01 || p.isSpectator()) open(p);
            return;
        }
        if (!Relics.isWorn(p, Relics.HIDING_PLACE.get()) || !p.isShiftKeyDown() || p.getAbilities().flying || p.isPassenger() || p.isSpectator()) {
            STILL.remove(p);
            return;
        }
        if (s == null || s.at.distanceToSqr(p.position()) > 1e-4) s = new Still(p.position(), 0);
        s = new Still(s.at, s.ticks + 1);
        STILL.put(p, s);
        if (s.ticks >= CLOSES) close(p);
    }

    public static void close(ServerPlayer p) {
        ServerLevel level = p.level();
        p.setData(Relics.STONE, new Stone(true, p.getYRot(), about(level, p.blockPosition())));
        STILL.put(p, new Still(p.position(), 0));
        for (Mob m : level.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(HUNTERS), m -> m.getTarget() == p && fooledBy(m))) {
            m.setTarget(null);
            if (m.getBrain().hasMemoryValue(MemoryModuleType.ATTACK_TARGET)) m.getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
        }
        level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.STONE_PLACE, SoundSource.PLAYERS, 1, 0.7f);
    }

    public static void open(Player p) {
        STILL.remove(p);
        if (!shut(p)) return;
        p.setData(Relics.STONE, Stone.OPEN);
        p.level().playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.STONE_BREAK, SoundSource.PLAYERS, 0.8f, 0.8f);
    }

    /** Whether a creature takes the stone for stone: everything but bosses and the floors' great fights. */
    public static boolean fooledBy(LivingEntity e) {
        return !e.getType().builtInRegistryHolder().is(BOSSES) && !(e instanceof darktorch.fight.Fight<?>);
    }

    /** The stone that's about: what's underfoot, if it's a whole block that draws as one, and plain stone otherwise. */
    static BlockState about(ServerLevel level, BlockPos feet) {
        for (BlockPos at : new BlockPos[] {feet.below(), feet.below(2)}) {
            BlockState s = level.getBlockState(at);
            if (s.isSolidRender() && s.getRenderShape() == RenderShape.MODEL && !s.hasBlockEntity()) return s.getBlock().defaultBlockState();
        }
        return Blocks.STONE.defaultBlockState();
    }

    @SubscribeEvent
    static void hunts(LivingChangeTargetEvent event) {
        if (event.getNewAboutToBeSetTarget() instanceof Player p && shut(p) && fooledBy(event.getEntity())) event.setCanceled(true);
    }

    @SubscribeEvent
    static void hurt(LivingIncomingDamageEvent event) {
        if (event.getEntity() instanceof Player p && !p.level().isClientSide()) open(p);
    }

    @SubscribeEvent
    static void struck(AttackEntityEvent event) {
        if (event.getTarget() instanceof Player p && !p.level().isClientSide()) open(p);
    }

    @SubscribeEvent
    static void blast(ExplosionEvent.Detonate event) {
        Vec3 at = event.getExplosion().center();
        for (Player p : event.getLevel().players()) if (shut(p) && p.position().distanceTo(at) <= BLAST) open(p);
    }

    @SubscribeEvent
    static void left(PlayerEvent.PlayerLoggedOutEvent event) {
        STILL.remove(event.getEntity());
        event.getEntity().setData(Relics.STONE, Stone.OPEN);
    }
}
