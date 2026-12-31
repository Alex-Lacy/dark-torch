package darktorch.garden.fledge.client;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import darktorch.garden.fledge.Fledge;
import darktorch.garden.fledge.FledgeBird;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import org.jspecify.annotations.Nullable;

/**
 * /garden_fledge_show, in development only: puts birds and eggs of any look, doing anything, where a camera can see them. They are on this screen and nowhere else.
 * <pre>
 * bird [chick|flier|stray] [order] [down] [crown] [1-3] [tail, or tail=bob] [act] [at=x,y,z] [yaw=] [from=down] [kept=crown,wings,tail] [tips=down] [path=circle|climb|catch]
 * egg [down] [filled 0-6] [crack 0-2] [askew] [mark=0-4] [at=] [yaw=] [act=hatch|peep|turn|rock]
 * basket [down] [filled] [crack] [askew] [mark=] [peep] [noegg] [rider=stray|down,crown,pairs,tail] [duck] [lean]
 * fist [as for bird]    clear
 * </pre>
 */
final class FledgeShow {
    private static final Map<FledgeBird, Shown> SHOWN = new WeakHashMap<>();
    private static @Nullable SlingLook sling;
    private static int ids = -7_000_000;

    /** A stand of a bird or an egg. */
    static final class Shown {
        BirdLook look;
        @Nullable EggLook egg;
        Does does = Does.SIT;
        String path = "", act = "";
        Vec3 at;
        float yaw;
        long since;

        BirdLook.Doing doing() {
            if (!path.equals("catch")) return new BirdLook.Doing(does, since);
            long t = into() % CATCH;
            return t < 6 ? new BirdLook.Doing(Does.STOOP, now() - t) : t < 26 ? new BirdLook.Doing(Does.STOOP, now() - t) : t < 34 ? new BirdLook.Doing(Does.FLARE, now() - t + 26)
                    : new BirdLook.Doing(Does.LAND, now() - t + 34);
        }

        long into() {
            return now() - since;
        }

        EggState eggState(float partial) {
            EggState s = new EggState();
            s.look = egg;
            s.kept = egg.kept();
            s.also = egg.also();
            s.yaw = yaw;
            float t = into() + partial;
            switch (act) {
                case "hatch" -> s.hatch = t;
                case "peep" -> s.peep = t % 80;
                case "turn" -> s.turn = t % 40;
                case "rock" -> s.rock = t % 60;
                default -> {}
            }
            return s;
        }

        /** Where a moving one is, this many ticks after it set off. */
        Vec3 where(long t) {
            Vec3 ahead = Vec3.directionFromRotation(0, yaw);
            return switch (path) {
                case "circle" -> {
                    double a = t * 0.07;
                    yield at.add(Math.cos(a) * 5, 2 + Math.sin(a * 2), Math.sin(a) * 5);
                }
                case "climb" -> at.add(ahead.scale(t % 80 * 0.2)).add(0, t % 80 * 0.15, 0);
                // As in spec 9: a dive to three blocks off, a flare, and a landing.
                case "catch" -> {
                    long n = t % CATCH;
                    if (n >= 34) yield at;
                    double left = n < 26 ? 1 - Math.pow(n / 26.0, 1.6) : 0, slow = n < 26 ? 1 : 1 - Math.pow((n - 26) / 8.0, 0.6);
                    yield at.subtract(ahead.scale(3 * slow + 12 * left)).add(0, 1.2 * slow + 6 * left * left, 0);
                }
                default -> at;
            };
        }
    }

    private static final int CATCH = 90;

    private FledgeShow() {}

    static @Nullable Shown of(FledgeBird bird) {
        return SHOWN.isEmpty() ? null : SHOWN.get(bird);
    }

    static @Nullable SlingLook sling(Player player) {
        return player == Minecraft.getInstance().player ? sling : null;
    }

    private static long now() {
        return Minecraft.getInstance().level.getGameTime();
    }

    static void forget() {
        SHOWN.clear();
        sling = null;
    }

    /** After the world's own tick, so that each has where it was and where it is. */
    static void tick() {
        for (var e : SHOWN.entrySet()) {
            Shown s = e.getValue();
            if (s.path.isEmpty()) continue;
            Vec3 to = s.where(s.into());
            e.getKey().setPos(to);
        }
    }

    static void register(RegisterClientCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("garden_fledge_show").then(Commands.argument("what", StringArgumentType.greedyString()).executes(FledgeShow::show)));
    }

    private static int show(CommandContext<CommandSourceStack> c) {
        Minecraft mc = Minecraft.getInstance();
        List<String> words = new ArrayList<>(List.of(StringArgumentType.getString(c, "what").split(" +")));
        String what = words.removeFirst();
        switch (what) {
            case "clear" -> {
                SHOWN.keySet().forEach(FledgeBird::discard);
                forget();
                FistBird.hide(mc.player.getUUID());
            }
            case "bird", "egg" -> {
                Shown s = new Shown();
                s.at = mc.player.position();
                s.since = now();
                if (what.equals("bird")) s.look = bird(words, s);
                else s.egg = egg(words, s);
                FledgeBird body = new FledgeBird(Fledge.BIRD.get(), mc.level);
                body.setId(ids--);
                body.snapTo(s.where(0), s.yaw, 0);
                body.setYBodyRot(s.yaw);
                body.setYHeadRot(s.yaw);
                SHOWN.put(body, s);
                mc.level.addEntity(body);
            }
            case "basket" -> {
                BirdLook rider = null;
                for (String w : words) if (w.startsWith("rider=")) rider = bird(new ArrayList<>(List.of(("flier," + w.substring(6)).split(","))), new Shown());
                sling = new SlingLook(words.contains("noegg") ? null : egg(words, new Shown()), rider, words.contains("duck"), words.contains("lean"), false, -1);
            }
            case "fist" -> FistBird.show(mc.player.getUUID(), bird(words, new Shown()), now());
            default -> {
                return 0;
            }
        }
        return 1;
    }

    private static void place(String word, Shown s) {
        if (word.startsWith("yaw=")) s.yaw = Float.parseFloat(word.substring(4));
        if (word.startsWith("path=")) s.path = word.substring(5);
        if (word.startsWith("act=")) s.act = word.substring(4);
        if (!word.startsWith("at=")) return;
        String[] n = word.substring(3).split(",");
        s.at = new Vec3(Double.parseDouble(n[0]), Double.parseDouble(n[1]), Double.parseDouble(n[2]));
    }

    private static BirdLook bird(List<String> words, Shown s) {
        boolean chick = false, stray = false, order = false;
        String down = "DUN", tail = "STUB", from = null, tips = null, kept = "";
        BirdLook.Head crown = BirdLook.Head.BARE;
        int pairs = 1;
        for (String w : words) {
            String up = w.toUpperCase(Locale.ROOT);
            place(w, s);
            if (w.startsWith("from=")) from = up.substring(5);
            else if (w.startsWith("tips=")) tips = up.substring(5);
            // A bob is a tail and also something a bird does.
            else if (w.startsWith("tail=")) tail = up.substring(5);
            else if (w.startsWith("kept=")) kept = w.substring(5);
            else if (w.contains("=")) continue;
            else if (w.equals("chick")) chick = true;
            else if (w.equals("stray")) stray = true;
            else if (w.equals("order")) order = true;
            else if (w.equals("flier")) chick = false;
            else if (Palette.knows(up)) down = up;
            else if (BirdLook.Head.named(up) != BirdLook.Head.BARE) crown = BirdLook.Head.named(up);
            else if (w.length() == 1 && Character.isDigit(w.charAt(0))) pairs = Mth.clamp(w.charAt(0) - '0', 1, 3);
            else if (Does.named(up).name().equals(up)) s.does = Does.named(up);
            else tail = up;
        }
        String origin = from == null ? down : from;
        return new BirdLook(chick, stray, down, crown, kept.contains("crown"), origin, pairs, kept.contains("wings"), origin, tail, kept.contains("tail"), origin, tips, order);
    }

    private static EggLook egg(List<String> words, Shown s) {
        String fill = null;
        int filled = -1, crack = 0, mark = 0, also = 0;
        for (String w : words) {
            place(w, s);
            if (Palette.knows(w.toUpperCase(Locale.ROOT))) fill = w.toUpperCase(Locale.ROOT);
            else if (w.startsWith("mark=")) mark = w.charAt(5) - '0';
            else if (w.startsWith("also=")) also = w.charAt(5) - '0';
            else if (w.length() == 1 && Character.isDigit(w.charAt(0))) {
                if (filled < 0) filled = w.charAt(0) - '0';
                else crack = w.charAt(0) - '0';
            }
        }
        return new EggLook(fill, null, filled < 0 ? EggLook.FULL : filled, crack, words.contains("askew"), mark, also, words.contains("peep") ? now() : -1);
    }
}
