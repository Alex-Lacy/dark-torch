package darktorch.garden.makeshift.play;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.Mark;
import darktorch.garden.makeshift.doing.Doing;
import darktorch.garden.makeshift.life.LifeActs;
import darktorch.garden.makeshift.parts.Touch;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/** Puts the parts of play together: which come first, and what runs every tick. */
public final class Play {
    private Play() {}

    public static final List<Supplier<Doing>> URGENT = List.of(Statue::new);
    public static final List<Supplier<Doing>> IDLE = List.of(Performs::new, TapsBrow::new, Friends::new);
    public static final Map<Mark, Supplier<Doing>> WANTS = Map.ofEntries(
            Map.entry(Mark.FIST, FistWant::new),
            Map.entry(Mark.BELL, BellWant::new),
            Map.entry(Mark.DARK, DarkWant::new),
            Map.entry(Mark.EYE, EyeWant::new),
            Map.entry(Mark.ECHO, EchoWant::new));

    /** What it was born to do before it settles into something that looks like this: played now, and how many ticks it takes. 0 if there is nothing. */
    public static int before(Makeshift m, int act) {
        return act == LifeActs.SLEEP ? Habits.beforeSitting(m) : 0;
    }

    /** Whether it is about to play one of its signature moves, as soon as it's asked. */
    public static boolean performs(Makeshift m) {
        return Performs.ready(m);
    }

    /** A nudge from a player's hand. */
    static final float NUDGE = 2;

    public static final List<Touch> TOUCHES = List.of(new Touch() {
        @Override
        public InteractionResult use(Makeshift m, Player p, InteractionHand hand, int place) {
            return Stamps.press(m, p, hand);
        }
    }, new Touch() {
        @Override
        public InteractionResult use(Makeshift m, Player p, InteractionHand hand, int place) {
            if (hand != InteractionHand.MAIN_HAND || !p.getMainHandItem().isEmpty()) return InteractionResult.PASS;
            if (p instanceof ServerPlayer && !Learning.pat(m, p)) Knocked.pat(m, p);
            return InteractionResult.SUCCESS;
        }

        @Override
        public boolean hit(Makeshift m, Player p) {
            Knocked.knock(m, p.getViewVector(1), NUDGE, p);
            return true;
        }
    });

    public static void register(IEventBus modBus) {
        Stamps.register(modBus);
        modBus.addListener(PlayTests::onRegister);
        NeoForge.EVENT_BUS.addListener(PlayCommands::register);
        // A wet sponge is a block too, and could be worn. On a marked brow it wipes, before anyone thinks of wearing it.
        NeoForge.EVENT_BUS.addListener((PlayerInteractEvent.EntityInteract e) -> {
            if (!(e.getTarget() instanceof Makeshift m) || m.mark() == Mark.NONE || !e.getItemStack().is(Items.WET_SPONGE) || m.lookedAt(e.getEntity()) != Makeshift.HEAD) return;
            e.setCancellationResult(Stamps.press(m, e.getEntity(), e.getHand()));
            e.setCanceled(true);
        });
    }

    public static void tick(Makeshift m) {
        PlayActs.tick(m);
        Knocked.tick(m);
        Stilts.tick(m);
        Learning.tick(m);
        Habits.tick(m);
        Habits.beats(m);
        Dawdles.tick(m);
        Glances.tick(m);
        BellWant.tick(m);
        EyeWant.tick(m);
        Stamps.teach(m);
    }
}
