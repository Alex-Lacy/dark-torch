package darktorch.garden.makeshift.play;

import darktorch.DarkTorchMod;
import darktorch.ModBlocks;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.Mark;
import darktorch.garden.makeshift.Record;
import darktorch.garden.makeshift.Records;
import darktorch.garden.makeshift.play.more.MarksOne;
import darktorch.garden.makeshift.play.more.MarksTwo;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jspecify.annotations.Nullable;

/** The stamps: a blank one, carved for good against the thing that has the want in it, and pressed on a makeshift's brow as often as you like. */
public final class Stamps {
    private Stamps() {}

    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(DarkTorchMod.MODID);
    public static final DeferredItem<BlankStamp> BLANK = ITEMS.registerItem("garden_makeshift_blank_stamp", BlankStamp::new);
    public static final Map<Mark, DeferredItem<CarvedStamp>> CARVED = new EnumMap<>(Mark.class);
    public static final ResourceKey<Recipe<?>> RECIPE = ResourceKey.create(Registries.RECIPE, DarkTorchMod.id("garden_makeshift_blank_stamp"));

    static {
        for (Mark m : Mark.values()) if (m != Mark.NONE) CARVED.put(m, ITEMS.registerItem("garden_makeshift_" + m.id() + "_stamp", p -> new CarvedStamp(p.stacksTo(1), m)));
    }

    public static void register(IEventBus modBus) {
        ITEMS.register(modBus);
        modBus.addListener((BuildCreativeModeTabContentsEvent e) -> {
            if (!e.getTabKey().equals(ModBlocks.TAB.key())) return;
            e.accept(BLANK.get());
            CARVED.values().forEach(i -> e.accept(i.get()));
        });
    }

    /** The want a blank stamp takes from this block, if it has one. */
    public static @Nullable Mark in(Level level, BlockPos pos, BlockState b) {
        if (b.is(Blocks.PISTON) || b.is(Blocks.STICKY_PISTON)) return Mark.FIST;
        if (b.is(Blocks.NOTE_BLOCK)) return Mark.BELL;
        if (b.is(Blocks.LADDER)) return Mark.LADDER;
        if (b.is(ModBlocks.DARK_TORCH.get()) || b.is(ModBlocks.DARK_WALL_TORCH.get())) return Mark.DARK;
        if (b.is(Blocks.OBSERVER)) return Mark.EYE;
        Mark more = MarksOne.in(level, pos, b);
        return more != null ? more : MarksTwo.in(level, pos, b);
    }

    /** From what fluid is there, if any is. */
    public static @Nullable Mark inFluid(Level level, BlockPos pos) {
        FluidState f = level.getFluidState(pos);
        if (f.isEmpty()) return null;
        Mark more = MarksOne.inFluid(level, pos, f);
        return more != null ? more : MarksTwo.inFluid(level, pos, f);
    }

    /** From something that isn't a block. */
    public static @Nullable Mark of(Entity e) {
        Mark more = MarksOne.of(e);
        return more != null ? more : MarksTwo.of(e);
    }

    /** From the air. */
    public static @Nullable Mark inAir(Player p) {
        Mark more = MarksOne.inAir(p);
        return more != null ? more : MarksTwo.inAir(p);
    }

    /** What a player holding a blank stamp is looking at: the want in it, where it is, and whether it isn't a block, a fluid or the air. */
    public record Seen(Mark mark, BlockPos at, boolean entity) {}

    /** Asked for the glint and for the act alike: whatever stands in the way, then the block, then any fluid before the block, and with no block in reach the air. */
    public static @Nullable Seen seen(Player p) {
        Vec3 eye = p.getEyePosition(), way = p.getViewVector(1).scale(p.entityInteractionRange());
        HitResult block = p.pick(p.blockInteractionRange(), 1, false);
        boolean hit = block.getType() == HitResult.Type.BLOCK;
        double far = hit ? Math.min(way.lengthSqr(), eye.distanceToSqr(block.getLocation())) : way.lengthSqr();
        EntityHitResult e = ProjectileUtil.getEntityHitResult(p, eye, eye.add(way), p.getBoundingBox().expandTowards(way).inflate(1), o -> !o.isSpectator() && o.isPickable(), far);
        Mark mark = e == null ? null : of(e.getEntity());
        if (mark != null) return new Seen(mark, e.getEntity().blockPosition(), true);
        if (hit && block instanceof BlockHitResult b) {
            mark = in(p.level(), b.getBlockPos(), p.level().getBlockState(b.getBlockPos()));
            if (mark != null) return new Seen(mark, b.getBlockPos(), false);
        }
        Seen fluid = fluid(p, block);
        if (fluid != null || hit) return fluid;
        mark = inAir(p);
        return mark == null ? null : new Seen(mark, p.blockPosition(), false);
    }

    /** The fluid they are looking at, if it is nearer than the block. */
    private static @Nullable Seen fluid(Player p, HitResult block) {
        if (!(p.pick(p.blockInteractionRange(), 1, true) instanceof BlockHitResult f) || f.getType() != HitResult.Type.BLOCK) return null;
        Vec3 eye = p.getEyePosition();
        if (block.getType() == HitResult.Type.BLOCK && f.getLocation().distanceToSqr(eye) >= block.getLocation().distanceToSqr(eye) - 1.0e-6) return null;
        Mark mark = inFluid(p.level(), f.getBlockPos());
        return mark == null ? null : new Seen(mark, f.getBlockPos(), false);
    }

    public static void mark(Makeshift m, Mark mark) {
        m.mark(mark);
        Record r = Records.of(m);
        r.mark = mark.ordinal();
        if (mark != Mark.NONE) r.marksWorn |= 1L << mark.ordinal();
        r.changed();
    }

    /** A stamp pressed on its brow, or its brow wiped. Only by whoever it belongs to. */
    public static InteractionResult press(Makeshift m, Player p, InteractionHand hand) {
        ItemStack held = p.getItemInHand(hand);
        Mark mark = held.getItem() instanceof CarvedStamp s ? s.mark : null;
        boolean wipes = held.is(Items.WET_SPONGE) || held.is(Items.POTION) && held.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).is(Potions.WATER);
        if (mark == null && !wipes) return InteractionResult.PASS;
        // Who owns it, only the server knows.
        if (!(p instanceof ServerPlayer)) return InteractionResult.SUCCESS;
        if (!p.getUUID().equals(m.owner)) return InteractionResult.FAIL;
        if (m.block(Makeshift.HEAD) == null || wipes && m.mark() == Mark.NONE) return InteractionResult.CONSUME;
        mark(m, wipes ? Mark.NONE : mark);
        PlayActs.play(m, PlayActs.TAPS_BROW);
        Noise.make(m, wipes ? SoundEvents.SPONGE_ABSORB : SoundEvents.WOOD_PLACE, 0.7f, wipes ? 1.3f : 1.5f);
        return InteractionResult.SUCCESS_SERVER;
    }

    /** Whoever has a makeshift knows how to make a blank stamp. */
    public static void teach(Makeshift m) {
        if (m.tickCount % 40 == 5 && Habits.owner(m) instanceof ServerPlayer p && !p.getRecipeBook().contains(RECIPE)) p.awardRecipesByKey(List.of(RECIPE));
    }

    /** Pressed on a brow, never used up. */
    public static final class CarvedStamp extends Item {
        final Mark mark;

        CarvedStamp(Properties p, Mark mark) {
            super(p);
            this.mark = mark;
        }
    }
}
