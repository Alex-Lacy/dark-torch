package darktorch.garden.makeshift.life;

import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.Record;
import darktorch.garden.makeshift.Records;
import darktorch.garden.makeshift.game.Crew;
import darktorch.garden.makeshift.parts.Touch;
import net.minecraft.commands.Commands;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/** What its owner's hands can do to it: swap a block of it, give it one it lacks, name it, pick it up, and wake it. */
public final class Hands implements Touch {
    @Override
    public InteractionResult use(Makeshift m, Player player, InteractionHand hand, int place) {
        ItemStack held = player.getItemInHand(hand);
        boolean block = Family.fits(held), tag = held.is(Items.NAME_TAG) && held.has(DataComponents.CUSTOM_NAME);
        // The client only knows what it can see. The server says who may.
        if (!(player instanceof ServerPlayer p)) return tag ? InteractionResult.CONSUME : block || m.act() == LifeActs.ASK || m.act() == LifeActs.SLEEP && held.isEmpty() ? InteractionResult.SUCCESS : InteractionResult.PASS;
        if (p.isSpectator()) return InteractionResult.PASS;
        Record r = Records.of(m);
        if (!r.woken) {
            Living.wakes(m, r, p);
            return InteractionResult.SUCCESS_SERVER;
        }
        boolean owner = p.getUUID().equals(r.owner);
        if (tag) {
            // Nobody else's tag does anything, and they keep it.
            if (!owner) return InteractionResult.CONSUME;
            r.name = held.get(DataComponents.CUSTOM_NAME).getString();
            r.changed();
            m.setCustomName(Component.literal(r.name));
            held.consume(1, p);
            return InteractionResult.SUCCESS_SERVER;
        }
        if (block) {
            if (!mayRebuild(m, r, p)) return InteractionResult.PASS;
            if (m.headOut() || Living.of(m).leaving) return InteractionResult.CONSUME;
            if (r.size() < 3) add(m, r, p, held);
            else swap(m, r, p, held, place);
            return InteractionResult.SUCCESS_SERVER;
        }
        if (owner && hand == InteractionHand.MAIN_HAND && Living.asks(m, p)) {
            goesIn(m, p);
            return InteractionResult.SUCCESS_SERVER;
        }
        if (held.isEmpty() && hand == InteractionHand.MAIN_HAND && m.act() == LifeActs.SLEEP) {
            Living.rouse(m);
            return InteractionResult.SUCCESS_SERVER;
        }
        return InteractionResult.PASS;
    }

    /** Its owner may. So may whoever a wild one came to find. One put there by a command came for nobody, and only an operator may; a crew's body is nobody's to take. */
    public static boolean mayRebuild(Makeshift m, Record r, ServerPlayer p) {
        if (crew(m)) return false;
        if (r.owner != null) return r.owner.equals(p.getUUID());
        if (r.meant != null) return r.meant.equals(p.getUUID());
        return Commands.hasPermission(Commands.LEVEL_GAMEMASTERS).test(p.createCommandSourceStack());
    }

    /** Whether it is one of a crew's. */
    private static boolean crew(Makeshift m) {
        return Crew.member(m);
    }

    private static BlockState from(ItemStack s) {
        return ((BlockItem) s.getItem()).getBlock().defaultBlockState();
    }

    /** One block for another, in the same moment, so that there is never one too many or too few. */
    public static void swap(Makeshift m, Record r, ServerPlayer p, ItemStack held, int place) {
        BlockState now = from(held), was = r.blocks[place];
        if (was != null && was.getBlock() == now.getBlock()) return;
        held.consume(1, p);
        r.wear(place, now);
        m.wear(place, now);
        if (r.owner == null) mine(m, r, p);
        r.changed();
        if (was != null) give(p, new ItemStack(was.getBlock()));
        Living.of(m).awakeUntil = m.level().getGameTime() + Living.STAYS_UP;
        Living.scene(m, LifeActs.SWAP + place, LifeActs.SWAP_TICKS, p, null);
    }

    /** The next block goes under what there is of it. */
    public static void add(Makeshift m, Record r, ServerPlayer p, ItemStack held) {
        int place = r.blocks[Makeshift.HEAD] == null ? Makeshift.HEAD : r.blocks[Makeshift.BELLY] == null ? Makeshift.BELLY : Makeshift.FEET;
        BlockState b = from(held);
        held.consume(1, p);
        r.wear(place, b);
        m.wear(place, b);
        r.state = Record.AWAKE;
        if (r.owner == null) mine(m, r, p);
        r.changed();
        if (r.size() == 3) Living.scene(m, LifeActs.GET_UP, LifeActs.GET_UP_TICKS, p, null);
        else Living.scene(m, LifeActs.HOP_ON, LifeActs.HOP_ON_TICKS, p, null);
    }

    /** A wild one is theirs from now on. */
    public static void mine(Makeshift m, Record r, ServerPlayer p) {
        r.owner = m.owner = p.getUUID();
        r.home = Bodies.here(m);
        r.changed();
        met(p, r);
    }

    public static void met(ServerPlayer p, Record r) {
        if (r.from < 0) return;
        var finds = Records.finds(p.level(), p.getUUID());
        finds.met |= 1 << r.from;
        finds.changed();
        // Meeting one is what teaches how to make a stamp for it.
        p.level().getServer().getRecipeManager().byKey(Life.STAMP).ifPresent(recipe -> p.awardRecipes(java.util.List.of(recipe)));
    }

    /** It yawns, shuts its dots and hops in. Until it has, it is still where it was. */
    public static void goesIn(Makeshift m, ServerPlayer p) {
        Living l = Living.of(m);
        if (l.leaving) return;
        l.leaving = true;
        Living.scene(m, LifeActs.GO_IN, LifeActs.GO_IN_TICKS, p, () -> {
            l.leaving = false;
            if (p.isAlive() && !p.isRemoved() && p.level() == m.level()) pocket(m, p);
        });
    }

    /** Into the pack as an item, and its blocks beside it. */
    public static void pocket(Makeshift m, ServerPlayer p) {
        pocket(Records.of(m), m, p);
    }

    /** The same for one whose body may be out of reach, or gone. */
    public static void pocket(Record r, @Nullable Makeshift m, ServerPlayer p) {
        if (r.state == Record.POCKETED || !p.getUUID().equals(r.owner)) return;
        Sitting.gone(p.level().getServer(), m, r);
        BlockState[] had = r.blocks.clone();
        for (int i = 0; i < 3; i++) r.blocks[i] = null;
        r.state = Record.POCKETED;
        r.serial++;
        if (r.home == null) r.home = m != null ? Bodies.here(m) : GlobalPos.of(p.level().dimension(), p.blockPosition());
        r.changed();
        if (m != null) m.discard();
        give(p, SomebodyItem.of(r));
        for (BlockState b : had) if (b != null) give(p, new ItemStack(b.getBlock()));
    }

    /** Into the pack, or at their feet. A full creative pack would swallow it. */
    public static void give(ServerPlayer p, ItemStack s) {
        boolean full = p.getInventory().getFreeSlot() < 0 && p.getInventory().getSlotWithRemainingSpace(s) < 0;
        if (full || !p.getInventory().add(s)) p.drop(s, false, net.minecraft.util.Prediction.SERVER_ONLY);
    }
}
