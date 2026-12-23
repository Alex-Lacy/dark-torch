package darktorch.claude;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpRequest;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.PosixFilePermissions;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import net.neoforged.fml.loading.FMLPaths;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The server owner's account with Claude: the key, whether it works, and what has been spent, one for everything in the
 * mod. The key is read from a file outside the world and the config folder, which both get shared, or from the
 * environment. It is only ever sent to Anthropic, and never given out, logged or put in a message.
 */
public final class Account {
    /** Whether anything can be asked at all. */
    public enum State { READY, OFF, NO_KEY, BAD_KEY, NO_COUNT }

    static final Logger LOG = LoggerFactory.getLogger(Account.class);
    static final String VARIABLE = "DARKTORCH_CLAUDE_KEY";
    private static final String KEY_FILE = """
            # Your Claude API key goes on a line of its own below, without a # in front.
            #
            # 1. Get one at https://platform.claude.com/settings/keys
            # 2. Paste it at the bottom of this file and save.
            # 3. In the game or the server's console, run: /darktorch claude reload
            #
            # It is used for the Book of Raziel and its machine, and for the Eleventh. They send what players say to them, players' names
            # and how they have played to Anthropic, once each player has agreed to it.
            # Your account is charged for it, up to dollarsPerMonth in config/darktorch-claude.toml.
            # Don't share this file. Players never need it and are never sent it.
            # Without a key nothing is sent and nothing costs anything.

            """;

    private final Path folder;
    private URI service = Claude.ANTHROPIC;
    private String key = "";
    private boolean badKey;
    /** The service's own words for why it refused the key. */
    private String trouble = "";
    private @Nullable Purse purse;
    private final Map<String, Long> busy = new ConcurrentHashMap<>();

    private static @Nullable Account current;

    /** The one for this game. Made the first time it is asked for. */
    public static synchronized Account current() {
        if (current == null) current = new Account(FMLPaths.GAMEDIR.get().resolve("darktorch-claude"));
        return current;
    }

    /** For tests, which answer for themselves: {@code use} one of their own, then put back what this returns. */
    public static synchronized Account swap(Account with) {
        Account was = current();
        current = with;
        return was;
    }

    /** Only tests make their own. */
    public Account(Path folder) {
        this.folder = folder.toAbsolutePath().normalize();
    }

    /** Where the key, the count, logs and test results are kept: beside the world, not in it. */
    public Path folder() {
        return folder;
    }

    public Path keyFile() {
        return folder.resolve("key.txt");
    }

    /** Reads the key and the count again. Before that, brings over what an earlier version kept elsewhere, and makes the key file if there is none. */
    public void load() {
        try {
            Moving.over(folder);
            if (!Files.exists(keyFile())) writeKeyFile(keyFile(), "");
        } catch (IOException e) {
            LOG.error("Claude: can't make {}: {}", keyFile(), e.toString());
        }
        String found = System.getenv(VARIABLE);
        if (found == null || found.isBlank()) found = keyIn(keyFile());
        // For testing against a stand-in on this computer (see darktorch.gametest.FakeClaude).
        String url = System.getProperty("darktorch.claude.url");
        use(url == null ? Claude.ANTHROPIC : URI.create(url), found.strip());
    }

    /** Begins afresh with this key. */
    public void use(URI service, String key) {
        this.service = service;
        badKey = false;
        trouble = "";
        busy.clear();
        // Once read, the count stays the same one, or what is being spent meanwhile would be lost.
        if (purse == null) try {
            purse = new Purse(folder.resolve("spent.json"), YearMonth::now);
        } catch (IOException e) {
            LOG.error("Claude: not used, because {}", e.getMessage());
        }
        this.key = key;
        if (!key.isEmpty() && !key.matches("[\\x21-\\x7E]+")) {
            this.key = "";
            badKey = true;
            trouble = "it has spaces or odd characters in it";
            LOG.error("Claude: the key has spaces or odd characters in it, so it wasn't used.");
        }
    }

    static void writeKeyFile(Path file, String key) throws IOException {
        Files.createDirectories(file.getParent());
        try {
            Files.createFile(file, PosixFilePermissions.asFileAttribute(PosixFilePermissions.fromString("rw-------")));
        } catch (UnsupportedOperationException e) {
            Files.createFile(file); // Windows, where a folder of the user's own is theirs already.
        }
        Files.writeString(file, KEY_FILE + key + (key.isEmpty() ? "" : "\n"), StandardOpenOption.WRITE);
    }

    /** The first line that isn't empty or a remark, whatever the editor put round it. Empty if there is none. */
    static String keyIn(Path file) {
        try {
            if (!Files.isRegularFile(file)) return "";
            for (String line : words(Files.readAllBytes(file)).split("\\R")) {
                String s = line.strip().replaceAll("^[\"'`]+|[\"'`]+$", "").strip();
                if (!s.isEmpty() && !s.startsWith("#")) return s;
            }
        } catch (IOException e) {
            LOG.error("Claude: can't read {}", file);
        }
        return "";
    }

    /** Notepad may save as UTF-16, and may mark the start of the file. */
    private static String words(byte[] b) {
        Charset as = b.length > 1 && b[0] == (byte) 0xFF && b[1] == (byte) 0xFE ? StandardCharsets.UTF_16LE : b.length > 1 && b[0] == (byte) 0xFE && b[1] == (byte) 0xFF ? StandardCharsets.UTF_16BE : StandardCharsets.UTF_8;
        try {
            return as.newDecoder().decode(ByteBuffer.wrap(b)).toString().replace("\uFEFF", "");
        } catch (CharacterCodingException e) {
            return new String(b, StandardCharsets.ISO_8859_1);
        }
    }

    // ---- Asking ----

    public State state() {
        if (!ClaudeConfig.ENABLED.get()) return State.OFF;
        if (badKey) return State.BAD_KEY;
        if (key.isEmpty()) return State.NO_KEY;
        return purse == null ? State.NO_COUNT : State.READY;
    }

    /** The service's own words for why it refused the key, or empty. */
    public String trouble() {
        return trouble;
    }

    /** The service refused the key itself, or the account can't pay. Nothing more is asked until {@link #load}. */
    public void refused(String why) {
        badKey = true;
        trouble = why;
        LOG.warn("Claude refused the key, so nothing more is asked until /darktorch claude reload: {}", why);
    }

    /** A line to Claude for one relic, which never begins what could take it past the budget. It keeps working with this key if the account is loaded again meanwhile. */
    public Claude line(Relic relic) {
        return new Claude(service, key, new Claude.Guard() {
            @Override
            public boolean promise(double worst) {
                return Account.this.promise(relic, worst);
            }

            @Override
            public void release(double worst) {
                Account.this.release(worst);
            }
        });
    }

    /** The start of a request to /v1/messages with the key on it, for a relic that does its own sending. It must {@link #promise} first. */
    public HttpRequest.Builder request() {
        return Claude.request(service, key);
    }

    /** Whether this model said to come back later. That goes for the whole account. */
    public boolean busy(String model) {
        Long until = busy.get(model);
        return until != null && System.nanoTime() - until < 0;
    }

    public void busyFor(String model, long ms) {
        busy.put(model, System.nanoTime() + ms * 1_000_000);
    }

    // ---- Money ----

    /** The month's budget, in dollars. */
    public static double budget() {
        return ClaudeConfig.DOLLARS.get();
    }

    public double spent() {
        return purse == null ? 0 : purse.total();
    }

    public double spent(Relic relic) {
        return purse == null ? 0 : purse.by(relic.id());
    }

    public double spent(Relic relic, UUID player) {
        return purse == null ? 0 : purse.by(relic.id(), player);
    }

    /** Dollars this relic may still cost this month: what is left of its share, or of the whole if that is less. */
    public double left(Relic relic) {
        return purse == null ? 0 : Math.max(0, Math.min(budget() - purse.total(), budget() * relic.share() - purse.by(relic.id())));
    }

    /** Sets aside the worst a request could cost, so that several at once can't pass the budget together. False if there isn't room for it. */
    public synchronized boolean promise(Relic relic, double worst) {
        return purse != null && purse.promise(worst, left(relic));
    }

    /** What was set aside is free again, once what it did cost has been counted. */
    public void release(double worst) {
        if (purse != null) purse.promise(-worst, Double.MAX_VALUE);
    }

    /** Counts it at once, for this run of the server even if it can't be written down. Safe from any thread. */
    public void spend(Relic relic, UUID player, double dollars) {
        if (purse == null) return;
        try {
            purse.spend(relic.id(), player, dollars);
        } catch (IOException e) {
            LOG.error("Claude: can't write down what was spent: {}", e.toString());
        }
    }

    /** Everything that uses it, for the commands. */
    static final List<Relic> RELICS = new CopyOnWriteArrayList<>();

    /** Once, when the mod is made. */
    public static void add(Relic relic) {
        RELICS.add(relic);
    }
}
