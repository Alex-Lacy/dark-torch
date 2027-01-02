package darktorch.garden.makeshift.play;

import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.Mark;
import darktorch.garden.makeshift.doing.Doing;
import darktorch.garden.makeshift.life.LifeActs;
import darktorch.garden.makeshift.parts.Touch;
import darktorch.garden.makeshift.play.more.FamiliesOne;
import darktorch.garden.makeshift.play.more.FamiliesTwo;
import darktorch.garden.makeshift.play.more.MarksOne;
import darktorch.garden.makeshift.play.more.MarksTwo;
import java.util.ArrayList;
import java.util.HashMap;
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

    public static final List<Supplier<Doing>> URGENT = gathered(List.of(Statue::new), FamiliesOne.URGENT, FamiliesTwo.URGENT, MarksOne.URGENT, MarksTwo.URGENT);
    public static final List<Supplier<Doing>> IDLE = gathered(List.of(Performs::new, TapsBrow::new, Friends::new), FamiliesOne.IDLE, FamiliesTwo.IDLE, MarksOne.IDLE, MarksTwo.IDLE);
    public static final Map<Mark, Supplier<Doing>> WANTS = wants();

    private static Map<Mark, Supplier<Doing>> wants() {
        Map<Mark, Supplier<Doing>> all = new HashMap<>(Map.of(Mark.FIST, FistWant::new, Mark.BELL, BellWant::new, Mark.DARK, DarkWant::new, Mark.EYE, EyeWant::new, Mark.ECHO, EchoWant::new));
        for (var more : List.of(FamiliesOne.WANTS, FamiliesTwo.WANTS, MarksOne.WANTS, MarksTwo.WANTS)) all.putAll(more);
        return Map.copyOf(all);
    }

    /** What is built in first, and then what each of the others adds. */
    @SafeVarargs
    private static <T> List<T> gathered(List<T>... each) {
        List<T> all = new ArrayList<>();
        for (List<T> one : each) all.addAll(one);
        return List.copyOf(all);
    }

    /** What it was born to do before it settles into something that looks like this: played now, and how many ticks it takes. 0 if there is nothing. */
    public static int before(Makeshift m, int act) {
        return act == LifeActs.SLEEP ? Habits.beforeSitting(m) : 0;
    }

    /** Whether it is about to play one of its signature moves, as soon as it's asked. */
    public static boolean performs(Makeshift m) {
        return Performs.ready(m);
    }

    /** A nudge from a player's hand. */
    public static final float NUDGE = 2;

    public static final List<Touch> TOUCHES = gathered(List.of(new Touch() {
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
    }), FamiliesOne.TOUCHES, FamiliesTwo.TOUCHES, MarksOne.TOUCHES, MarksTwo.TOUCHES);

    public static void register(IEventBus modBus) {
        Stamps.register(modBus);
        modBus.addListener(PlayTests::onRegister);
        FamiliesOne.register(modBus);
        FamiliesTwo.register(modBus);
        MarksOne.register(modBus);
        MarksTwo.register(modBus);
        NeoForge.EVENT_BUS.addListener(PlayCommands::register);
        // A wet sponge is a block too, and could be worn. On a marked brow it wipes, before anyone thinks of wearing it.
        NeoForge.EVENT_BUS.addListener((PlayerInteractEvent.EntityInteract e) -> {
            if (e.getItemStack().getItem() instanceof BlankStamp) {
                // It takes the want and leaves whoever had it as they were.
                Mark mark = Stamps.of(e.getTarget());
                if (mark == null) return;
                e.setCancellationResult(e.getEntity() instanceof ServerPlayer p ? BlankStamp.carve(e.getItemStack(), p, e.getHand(), mark, e.getTarget().blockPosition()) : InteractionResult.SUCCESS);
                e.setCanceled(true);
                return;
            }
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
        Clasps.tick(m);
        FamiliesOne.tick(m);
        FamiliesTwo.tick(m);
        MarksOne.tick(m);
        MarksTwo.tick(m);
    }
}
