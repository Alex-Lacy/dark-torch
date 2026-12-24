package darktorch.companion;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import darktorch.DarkTorchMod;
import darktorch.companion.script.ScriptError;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * The Eleventh working out how to do something it has never done. A larger Claude writes the skill as a small script and
 * sets a practice for it; the skill is then tried in a dream, four times over with everything turned round and moved, and
 * once on a copy of where its owner really is. Only one that comes through all five is kept. If it doesn't, what went
 * wrong goes back to be mended, a couple of times, before it gives up.
 */
final class Study {
    /** Twice the quick model, which costs next to nothing, and then the larger one, once. */
    static final int TRIES = 3;
    /** All it may take, from the wish to a skill that works. Nobody waits longer than this for a toddler. */
    static final int SECONDS = 60;
    /** The same, but tests are less patient still. */
    static int seconds = SECONDS;
    /** With less left than this there's no use in asking again. */
    private static final int TOO_LATE = 8;
    private static final int TOKENS = 6000, TOKENS_LARGER = 4000;
    /** How long all of them together may dream in each tick of the server, an eighth of what it has. */
    private static final long EACH_TICK = 6_000_000;
    private static int tick, dreaming, dreamt = 1;

    enum Stage { ASKING, DREAMING, DONE, GAVE_UP }

    /** The one skill it is shown, as an example of how they're written. It is tried in the game tests too. */
    static final String EXAMPLE = """
            -- bring_logs: cuts logs from wild trees and brings them to its owner.
            -- kind: a wood such as "oak", or "any". amount: how many logs.
            function run(args)
              local want = args.kind == "any" and "logs" or args.kind .. "_log"
              local got = 0
              local refused = {}
              for round = 1, 10 do
                if got >= args.amount then break end
                local found = find_blocks(want, 32, 24)
                local worked = false
                for _, b in ipairs(found) do
                  local key = b.x .. "," .. b.y .. "," .. b.z
                  if got < args.amount and not refused[key] and fly_to(b.x + 0.5, b.y + 0.5, b.z + 0.5, 3) then
                    if mine(b.x, b.y, b.z) then got = got + 1 worked = true else refused[key] = true end
                  end
                end
                if not worked then break end
              end
              if got == 0 then return "found no " .. args.kind .. " trees" end
              local o = owner()
              fly_to(o.x, o.y + 1, o.z, 3)
              for _, s in ipairs(pack()) do give_owner(s.item, s.count) end
              return "brought " .. got .. " logs"
            end
            """;

    private static String rules() {
        StringBuilder b = new StringBuilder("""
                You write skills for a small flying creature in a Minecraft mod, the companion of one player, its owner. It decides for itself what to do; you are how it learns to do something new. A skill is a script in a subset of Lua 5.2 with a function run(args). args holds its settings by name.

                The language has: numbers, strings, tables, local and nested functions, if, while, repeat, for (both kinds), break, and, or, not, .., #, //, %. Built in: print, tostring, tonumber, type, error, pairs, ipairs, unpack, starts_with(s,x), ends_with(s,x), contains(s,x), math.*, table.insert/remove/sort/concat/unpack, string.sub/len/lower/upper/find(plain text)/format. It does not have: goto, varargs, metatables, require, pcall, string patterns, os or io.

                These abilities are the only way to see or touch the game. y is up. Blocks have whole-number places; the middle of one is x+0.5, z+0.5. Coordinates are the world's own, so never assume where the ground is: ask owner(), me() or ground().
                """);
        for (String[] a : Abilities.ALL) b.append(a[0]).append(a[1]).append('\n');
        return b.append("""

                How to write one:
                - Be quick and brief: think little, and write the shortest script that does it. You have well under a minute.
                - Abilities return false and a reason instead of raising an error. Check them. Never ask again and again for something that was refused.
                - Keep every loop bounded. A skill must finish within three minutes, and it may use abilities 4000 times.
                - Anything particular in the wish becomes a setting with a sensible default, so that the skill can be used again for other things: a kind, an amount, a distance.
                - Working things out takes time too. Going through a few hundred places once is fine; comparing each of them with every other is not: look at a sample, or sort them.
                - Put all the work inside run(args). Outside it, only define functions.
                - Things to bring go to the owner with give_owner, near them, at the end. What is still in the pack when it ends is handed over anyway.
                - Return a few words saying what happened, honestly: "brought 6 logs", "found no birch trees".
                - Never damage what somebody may have built, and don't hoard: do what was wished for and stop.
                - Fighting: the creature has 16 health and gets 1 back every 3 seconds once nothing has hurt it for 5. Zombies and the like only hit what is within 2 blocks of them and can't climb, so 4 to 8 blocks above them it is safe, and can still shoot. Skeletons shoot about 15 blocks at what they can see: against them only cover or distance helps, so go for them one at a time, and hide while there is still health left. A monster has about 20 health, so shooting one dead takes 10 shots and 20 seconds. Fly up before the first shot, not after, and look again with monsters() between shots, since they walk.

                You also set the practice the skill has to pass before it is used. test.scene lays things out on level grass, in open country. Places are counted from the space the owner's feet are in: x and z sideways, y 0 the space above the grass, y -1 the grass itself. Each thing has every field; put 0 (or "") in those that don't matter.
                - box: fills from x,y,z to x2,y2,z2 with the block "kind". "air" digs a hole. A crop comes out ripe, and needs a box of farmland at y -1 below it.
                - tree: a small wild tree of "kind" (oak, acacia, ...) standing at x, z, with y 0. Its five logs are at y 0 to 4, with leaves round the top.
                - chest: a chest at x,y,z holding "amount" of the item "kind", or empty with amount 0.
                - monster: a zombie or skeleton ("kind") at x,y,z, hunting the owner. One the creature has hurt turns on it for ten seconds. Two or three are plenty.
                - animal: a cow, pig, sheep, chicken or rabbit ("kind") at x,y,z, standing still. Killed, it leaves its raw meat lying there.
                - owner_has: the owner carries "amount" of the item "kind", for borrow().
                Keep everything within 28 blocks. Put in things that should be left alone as well as the ones that are wanted, so that the test shows the difference.
                test.expect says what must have happened by the end: "gave" (to the owner, by item), "mined" (by block), "placed" (by block), "stored" (in chests, kind "any") or "killed" (by kind), with a kind (or "any"), at_least, and at_most (-1 for no limit). At least one must have at_least 1 or more. The practice is run four times, each time turned a quarter round and in another place, and then once on a copy of the real surroundings, where it must not break even if there is nothing there to do.

                Fields of the answer: name (two or three words joined by _), does (one plain sentence), settings (each setting with its default, as text), code (the script), test (scene, expect, and the settings to practise with), use_now (the settings that suit the wish as it stands).

                An example of a skill:
                """).append(EXAMPLE).toString();
    }

    private static final JsonObject SHAPE = Claude.fields("name", Claude.text(), "does", Claude.text(), "settings", Claude.settings(), "code", Claude.text(),
            "test", Claude.fields(
                    "scene", Claude.list(Claude.fields("what", Claude.choice(List.of("box", "tree", "chest", "monster", "animal", "owner_has")), "kind", Claude.text(), "x", Claude.whole(), "y", Claude.whole(), "z", Claude.whole(),
                            "x2", Claude.whole(), "y2", Claude.whole(), "z2", Claude.whole(), "amount", Claude.whole())),
                    "expect", Claude.list(Claude.fields("what", Claude.choice(List.of("gave", "mined", "placed", "stored", "killed")), "kind", Claude.text(), "at_least", Claude.whole(), "at_most", Claude.whole())),
                    "settings", Claude.settings()),
            "use_now", Claude.settings());

    static final String CANT_ASK = "it can't ask just now";

    final String wish;
    private final String brief;
    private Stage stage = Stage.ASKING;
    private boolean sent;
    private long began;
    /** Whether it was Claude that couldn't be reached, and nothing to do with how hard the thing is. */
    boolean unasked;
    int tries;
    double cost;
    /** What went wrong the last time. */
    String wrong = "", report = "";
    /** Each step it took and how long that was, for whoever is trying it out. */
    final StringBuilder diary = new StringBuilder();
    private long since;
    private @Nullable Learned learned;
    private Map<String, Object> now = Map.of();
    private Dream.@Nullable Scene scene;
    private @Nullable JsonObject answer;
    private @Nullable Dream dream;
    private int turn;

    /** {@code like} is a skill it has that comes close, if there is one. */
    Study(String wish, List<Learned> known, @Nullable Learned like) {
        this.wish = wish;
        StringBuilder b = new StringBuilder("What it wants to be able to do: ").append(wish);
        if (!known.isEmpty()) {
            b.append("\n\nSkills it has written before (give this one another name, unless it is meant to replace one):");
            for (Learned l : known) b.append("\n- ").append(l.name).append(": ").append(l.what);
        }
        if (like != null) b.append("\n\nThe closest of them, to start from").append(like.last.isEmpty() ? "" : " (the last time: " + like.last + ")").append(":\n").append(like.code);
        brief = b.toString();
    }

    private String model() {
        return tries < TRIES - 1 ? Claude.MODEL.get() : Claude.LARGER_MODEL.get();
    }

    /** What it asks: the wish, and if it has tried already, what it wrote and what came of that. Never more than one message, so it stays short. */
    private JsonArray question() {
        StringBuilder b = new StringBuilder(brief);
        if (answer != null) b.append("\n\nThis was written for it already:\n").append(answer).append("\n\n").append(wrong).append('\n').append(report)
                .append("\nFind what caused it, mend the script (or the test, if that was what was wrong), and give the whole answer again.");
        JsonArray talk = new JsonArray();
        talk.add(Claude.says("user", new JsonPrimitive(b.toString())));
        return talk;
    }

    private long secondsLeft() {
        return seconds - (System.nanoTime() - began) / 1_000_000_000L;
    }

    private void note(String what) {
        long now = System.nanoTime();
        diary.append(String.format(java.util.Locale.ROOT, "  %.1fs %s\n", (now - since) / 1e9, what));
        since = now;
    }

    Stage stage() { return stage; }
    @Nullable Learned learned() { return learned; }
    /** The settings that suit what it was wished for. */
    Map<String, Object> now() { return now; }

    /** A tick's worth. The owner is only looked at, to dream of where they are; without one that part is left out. */
    Stage step(ServerLevel level, @Nullable ServerPlayer owner, Vec3 me) {
        if (stage == Stage.DONE || stage == Stage.GAVE_UP) return stage;
        if (began == 0) began = since = System.nanoTime();
        long left = secondsLeft();
        if (!sent && left <= (stage == Stage.ASKING ? TOO_LATE : 0)) {
            unasked = tries == 0;
            giveUp("it ran out of time" + (wrong.isEmpty() ? "" : "; the last trouble: " + wrong));
        } else if (stage == Stage.ASKING && !sent) {
            // Told to come back later, it waits, as long as its time lasts.
            if (Claude.busy(model())) return stage;
            String model = model();
            sent = Claude.ask(level.getServer(), owner == null ? Claude.NOBODY : owner.getUUID(), model, "low", tries < TRIES - 1 ? TOKENS : TOKENS_LARGER, Duration.ofSeconds(left), rules(), question(), SHAPE, r -> answered(r, model));
            if (sent) tries++;
            else {
                unasked = cost == 0;
                giveUp(CANT_ASK);
            }
        } else if (stage == Stage.DREAMING) dream(level, owner, me);
        return stage;
    }

    private void giveUp(String why) {
        wrong = why;
        stage = Stage.GAVE_UP;
        learned = null;
    }

    private void answered(Claude.@Nullable Reply r, String model) {
        sent = false;
        note(model + (r == null ? " gave no answer: " + Claude.trouble : " wrote " + r.written() + " tokens for $" + String.format(java.util.Locale.ROOT, "%.4f", r.cost())));
        if (r == null) {
            if (Claude.busy(model)) tries--; // It only has to wait its turn: that wasn't a try.
            else if (Claude.trouble.startsWith(Claude.UNFINISHED) && tries < TRIES) wrong = "The answer was too long and broke off. Write a shorter one.";
            else {
                unasked = cost == 0 && !Claude.trouble.startsWith(Claude.UNFINISHED) && !Claude.trouble.contains("Timeout");
                giveUp("no answer came" + (Claude.trouble.isEmpty() ? "" : ": " + Claude.trouble));
            }
            return;
        }
        cost += r.cost();
        answer = r.answer();
        try {
            JsonObject a = r.answer();
            String name = Learned.plain(a.get("name").getAsString()), does = a.get("does").getAsString();
            if (name.isEmpty()) name = "something_new";
            learned = new Learned(name, does.length() > 200 ? does.substring(0, 200) : does, a.get("code").getAsString(), Learned.settings(a.getAsJsonArray("settings")));
            scene = Dream.Scene.read(a.getAsJsonObject("test"));
            now = learned.with(Learned.settings(a.getAsJsonArray("use_now")));
            turn = 0;
            dream = null;
            stage = Stage.DREAMING;
        } catch (ScriptError e) {
            failed("The test can't be set up: " + e.getMessage(), "");
        } catch (RuntimeException e) {
            failed("The answer wasn't in the agreed shape: " + e, "");
        }
    }

    /** Tries out one it was handed, instead of asking for one. For the game tests. */
    void practise(Learned skill, JsonObject test) {
        learned = skill;
        scene = Dream.Scene.read(test);
        now = learned.with(scene.settings());
        stage = Stage.DREAMING;
        tries = TRIES;
    }

    private void dream(ServerLevel level, @Nullable ServerPlayer owner, Vec3 me) {
        boolean here = turn == 4;
        if (dream == null) {
            try {
                dream = here ? new Dream(level, owner, me).trying(learned.code, now) : new Dream(level, scene, turn).trying(learned.code, learned.with(scene.settings()));
            } catch (ScriptError e) {
                failed("The test can't be set up: " + e.getMessage(), "");
                return;
            }
        }
        if (!dream.step(share(level.getServer().getTickCount()))) return;
        String why = dream.failure(here ? null : scene), report = dream.report();
        dream = null;
        note("practice " + (here ? "where they are" : String.valueOf(turn + 1)) + (why.isEmpty() ? " passed" : " failed: " + why));
        if (!why.isEmpty()) {
            failed((here ? "It passed on the practice ground, but not on the copy of the real surroundings: " : "It failed the practice (turned " + turn * 90 + " degrees): ") + why, report);
            return;
        }
        turn++;
        if (turn == 4 && owner == null || turn > 4) stage = Stage.DONE;
    }

    /** An equal part of the time there is for it, going by how many were dreaming a tick ago. */
    private static long share(int now) {
        if (now != tick) {
            dreamt = Math.max(1, dreaming);
            dreaming = 0;
            tick = now;
        }
        dreaming++;
        return EACH_TICK / dreamt;
    }

    private void failed(String why, String report) {
        wrong = why;
        this.report = report;
        dream = null;
        DarkTorchMod.LOGGER.debug("The Eleventh's try {} at '{}' failed: {}\n{}", tries, wish, why, report);
        if (tries >= TRIES) {
            giveUp(why);
            return;
        }
        stage = Stage.ASKING;
    }
}
