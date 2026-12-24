package darktorch.companion;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;

/** What the Eleventh makes of a line of chat: the names of things, and about a dozen words. No AI, only a word list. */
final class Hearing {
    private Hearing() {}

    enum Word { COME, STAY, STOP, GOOD, SORRY, BAD, DANCE, SLEEP, LOOK, PLAY, HELLO, ATTACK, GO, SKILLS, THINGS, HUNGRY, SING, FEEL }

    /** A thing somebody wants: the skill that gets it (null if none does), what to look for, and its picture. */
    record Want(Skill skill, Predicate<BlockState> blocks, Item picture) {}

    /** What was heard. {@code many} is how many they said, or 0, and {@code then} the orders after this one. {@code asked} is true when the line wants something, not only mentions it. */
    record Heard(Set<Word> words, Want want, int many, List<Heard> then, boolean asked, boolean empty) {}

    static final int MOST_AT_ONCE = 64;
    private static final Map<String, Integer> NUMBERS = Map.ofEntries(Map.entry("two", 2), Map.entry("three", 3), Map.entry("four", 4), Map.entry("five", 5), Map.entry("six", 6), Map.entry("eight", 8), Map.entry("ten", 10),
            Map.entry("dozen", 12), Map.entry("twelve", 12), Map.entry("sixteen", 16), Map.entry("twenty", 20));
    private static final Map<String, Word> WORDS = new HashMap<>();
    private static final Set<String> ASKING = Set.of("need", "want", "get", "some", "find", "fetch", "bring", "chop", "mine", "dig", "harvest", "grab", "collect", "gather", "catch", "place", "put", "set", "make", "build", "give", "pick",
            "where", "please", "pls", "more", "light", "help");

    private static void words(Word w, String... all) {
        for (String s : all) WORDS.put(s, w);
    }

    static {
        words(Word.COME, "come", "here", "follow", "heel");
        words(Word.STAY, "stay", "wait");
        words(Word.STOP, "stop", "enough", "leave", "drop");
        words(Word.GOOD, "good", "thanks", "thank", "thx", "ty", "nice", "great", "love", "cute", "clever", "awesome", "yay", "bravo", "miss", "hug", "cuddle");
        words(Word.SORRY, "sorry", "apologise", "apologize");
        words(Word.BAD, "bad", "stupid", "dumb", "useless", "annoying", "idiot", "ugly", "hate");
        words(Word.DANCE, "dance", "party", "spin", "trick");
        words(Word.FEEL, "feel", "feeling", "ok", "okay");
        words(Word.SING, "sing", "song", "hum");
        words(Word.SLEEP, "sleep", "nap", "bed", "goodnight");
        words(Word.HELLO, "hello", "hi", "hey", "hiya", "yo", "morning");
        words(Word.ATTACK, "attack", "protect", "kill", "fight", "hit", "bite", "hunt", "slay", "defend", "save", "help");
        words(Word.GO, "away", "far", "explore", "fly", "shoo", "wander", "scout");
        words(Word.THINGS, "things", "stuff", "items", "belongings");
        words(Word.HUNGRY, "hungry", "eat", "snack");
        words(Word.SKILLS, "skills", "abilities", "tricks");
        words(Word.PLAY, "play", "hide", "seek", "game", "boo");
        words(Word.LOOK, "look", "watch", "see");
    }

    private static Map<String, Want> things;

    /** Every block and item by its plain name ("dark oak log"), worked out once from the registries. */
    private static Map<String, Want> things() {
        if (things != null) return things;
        Map<String, Want> m = new HashMap<>();
        for (Item item : BuiltInRegistries.ITEM) if (item != Items.AIR) m.put(BuiltInRegistries.ITEM.getKey(item).getPath().replace('_', ' '), new Want(null, null, item));
        for (Block b : BuiltInRegistries.BLOCK) {
            BlockState s = b.defaultBlockState();
            String path = Work.path(b);
            if (s.is(BlockTags.LOGS) && path.endsWith("_log") && !path.startsWith("stripped")) {
                String kind = path.substring(0, path.length() - 4).replace('_', ' ');
                Want w = new Want(Skill.CHOP, x -> x.is(b), b.asItem());
                for (String tail : new String[] {"", " log", " wood", " tree"}) m.put(kind + tail, w);
            } else if (Work.ore(s)) {
                String kind = path.replace("deepslate_", "").replace("nether_", "").replace("_ore", "").replace('_', ' ');
                Want w = new Want(Skill.DIG, x -> Work.ore(x) && Work.path(x.getBlock()).contains(kind.replace(' ', '_')), b.asItem());
                m.put(kind + " ore", w);
                if (!path.contains("deepslate")) m.put(kind, w);
            } else if (b instanceof CropBlock) {
                String kind = path.replace('_', ' ');
                Want w = new Want(Skill.HARVEST, x -> x.is(b) && Work.ripe(x), grown(b));
                m.put(kind, w);
                m.put(singular(kind), w);
            }
        }
        Want wood = new Want(Skill.CHOP, x -> x.is(BlockTags.LOGS), Items.OAK_LOG);
        for (String s : new String[] {"wood", "log", "tree"}) m.put(s, wood);
        // The first floor of the Abyss goes by two names, and its wood grows in branches as thick as houses.
        Want crownwood = m.get("crownwood");
        if (crownwood != null) for (String s : new String[] {"keter wood", "keter log", "keter tree", "keter branch", "crown wood", "crownwood branch"}) m.put(s, crownwood);
        m.put("branch", wood);
        Want ore = new Want(Skill.DIG, Work::common, Items.RAW_IRON);
        for (String s : new String[] {"ore", "metal"}) m.put(s, ore);
        Want food = new Want(Skill.HARVEST, Work::ripe, Items.WHEAT);
        for (String s : new String[] {"crop", "farm", "harvest", "food"}) m.put(s, food);
        Want light = new Want(Skill.LIGHT, BlockState::canBeReplaced, Items.TORCH);
        for (String s : new String[] {"torch", "light", "dark"}) m.put(s, light);
        for (Block b : new Block[] {Blocks.STONE, Blocks.GRANITE, Blocks.DIORITE, Blocks.ANDESITE, Blocks.DEEPSLATE, Blocks.TUFF, Blocks.SAND, Blocks.RED_SAND, Blocks.GRAVEL, Blocks.CLAY})
            m.put(Work.path(b).replace('_', ' '), new Want(Skill.GATHER, x -> x.is(b), b.asItem()));
        Want stone = new Want(Skill.GATHER, x -> x.is(Blocks.STONE) || x.is(Companion.ABYSS_STONE), Items.COBBLESTONE), earth = new Want(Skill.GATHER, x -> x.is(BlockTags.SUBSTRATE_OVERWORLD) || x.is(Companion.ABYSS_EARTH), Items.DIRT), fish = new Want(Skill.FISH, Work::water, Items.COD);
        for (Block b : BuiltInRegistries.BLOCK) if (Work.abyssal(b.defaultBlockState())) m.put(Work.path(b).replace('_', ' '), new Want(Skill.GATHER, x -> x.is(b), b.asItem()));
        for (String s : new String[] {"stone", "cobblestone", "cobble", "rock"}) m.put(s, stone);
        for (String s : new String[] {"dirt", "earth", "soil", "hole"}) m.put(s, earth);
        for (String s : new String[] {"fish", "cod", "salmon", "fishing"}) m.put(s, fish);
        // Plain words that happen to be item names, and would have it perk up at every other sentence.
        for (String s : new String[] {"bow", "map", "lead", "book", "bed", "saddle", "stick", "bone", "string", "paper", "bowl", "clock", "brush"}) m.remove(s);
        return things = m;
    }

    /** The want behind a picture it has been asked for before, or null if it can't get one. */
    static Want of(Item picture) {
        for (Want w : things().values()) if (w.skill() != null && w.picture() == picture) return w;
        return null;
    }

    /** The crop itself, not the seeds that a block of it counts as: wheat, a carrot, a beetroot. */
    static Item grown(Block b) {
        String kind = Work.path(b).replace('_', ' ');
        for (String name : new String[] {kind, singular(kind)}) {
            Item item = BuiltInRegistries.ITEM.getValue(Identifier.withDefaultNamespace(name.replace(' ', '_')));
            if (item != Items.AIR) return item;
        }
        return b.asItem();
    }

    static String singular(String w) {
        if (w.endsWith("oes")) return w.substring(0, w.length() - 2);
        if (w.endsWith("ches")) return w.substring(0, w.length() - 2);
        return w.length() > 3 && w.endsWith("s") && !w.endsWith("ss") ? w.substring(0, w.length() - 1) : w;
    }

    static List<String> split(String line) {
        String plain = line.toLowerCase(Locale.ROOT).replaceAll("[^\\p{L}\\p{N} ]", " ").strip();
        return plain.isEmpty() ? List.of() : List.of(plain.split("\\s+"));
    }

    static Heard hear(List<String> line) {
        // "Three wood and some stone" is two orders, one after the other.
        int and = line.indexOf("and");
        if (and > 0 && and < line.size() - 1) {
            Heard first = hear(line.subList(0, and)), rest = hear(line.subList(and + 1, line.size()));
            if (first.want != null && rest.want != null) {
                List<Heard> then = new java.util.ArrayList<>(List.of(rest));
                then.addAll(rest.then);
                return new Heard(first.words, first.want, first.many, then, first.asked || rest.asked, false);
            }
        }
        List<Heard> then = List.of();
        Set<Word> words = new HashSet<>();
        boolean asked = false;
        int many = 0;
        for (String w : line) {
            Word word = WORDS.get(w);
            // "Stuff" is anything at all, unless it's yours.
            if (word != null && (word != Word.THINGS || line.contains("my"))) words.add(word);
            if (ASKING.contains(w)) asked = true;
            if (w.matches("\\d{1,3}")) many = Math.min(MOST_AT_ONCE, Integer.parseInt(w));
            else if (w.equals("stack")) many = MOST_AT_ONCE;
            else if (NUMBERS.containsKey(w)) many = NUMBERS.get(w);
        }
        // "What can you do?", "what do you know?"
        if (line.contains("what") && (line.contains("do") || line.contains("know") || line.contains("learn") || line.contains("learned")) && line.contains("you")) words.add(Word.SKILLS);
        // The longest name wins, so "dark oak wood" is not "oak wood", and that is not "wood".
        Want want = null;
        search:
        for (int n = Math.min(4, line.size()); n > 0; n--) {
            for (int i = 0; i + n <= line.size(); i++) {
                String phrase = String.join(" ", line.subList(i, i + n));
                want = things().get(phrase);
                if (want == null) want = things().get(singular(phrase));
                if (want != null) break search;
            }
        }
        return new Heard(words, want, many, then, asked || many > 0, words.isEmpty() && want == null);
    }
}
