package darktorch.claude;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.context.CommandContext;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;

/** /darktorch claude: for whoever runs the server, in the game or the console. The one place to look when something that uses Claude is quiet. */
public final class ClaudeCommand {
    private ClaudeCommand() {}

    /** Once every relic has been added, and has put its settings in {@link ClaudeConfig#BUILDER}. */
    public static void register(ModContainer container) {
        // Not SYNCED: a server's budget and limits are its owner's business.
        container.registerConfig(ModConfig.Type.LOCAL, ClaudeConfig.BUILDER.build(), "darktorch-claude.toml");
        NeoForge.EVENT_BUS.addListener(ClaudeCommand::commands);
        NeoForge.EVENT_BUS.addListener(ServerStoppingEvent.class, e -> testing = false);
    }

    private static void commands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("darktorch").then(Commands.literal("claude").requires(Commands.hasPermission(Commands.LEVEL_ADMINS))
                .executes(ClaudeCommand::status)
                .then(Commands.literal("reload").executes(ClaudeCommand::reload))
                .then(Commands.literal("on").executes(c -> turn(c, true)))
                .then(Commands.literal("off").executes(c -> turn(c, false)))
                .then(Commands.literal("test").then(Commands.argument("dollars at most", DoubleArgumentType.doubleArg(2, 100)).executes(ClaudeCommand::test)))));
    }

    private static void say(CommandSourceStack to, Component what) {
        to.sendSuccess(() -> what, false);
    }

    private static Component text(String key, Object... with) {
        return Component.translatable("darktorch.claude." + key, with);
    }

    static String money(double dollars) {
        return String.format(java.util.Locale.ROOT, "%.2f", dollars);
    }

    private static int status(CommandContext<CommandSourceStack> c) {
        Account a = Account.current();
        Account.State state = a.state();
        String key = a.keyFile().toString();
        say(c.getSource(), switch (state) {
            case READY -> text("ready").copy().withStyle(ChatFormatting.GREEN);
            case BAD_KEY -> text("bad_key", a.trouble(), key).copy().withStyle(ChatFormatting.RED);
            case OFF -> text("off").copy().withStyle(ChatFormatting.YELLOW);
            case NO_KEY -> text("no_key", key).copy().withStyle(ChatFormatting.YELLOW);
            case NO_COUNT -> text("no_count", a.folder().resolve("spent.json").toString()).copy().withStyle(ChatFormatting.RED);
        });
        if (state != Account.State.READY) return 0;
        for (Relic r : Account.RELICS) say(c.getSource(), text("relic", r.state(), money(a.spent(r)), money(Math.min(1, r.share()) * Account.budget())));
        say(c.getSource(), text("spent", money(a.spent()), money(Account.budget())));
        return 1;
    }

    private static int reload(CommandContext<CommandSourceStack> c) {
        Account.current().load();
        Account.RELICS.forEach(Relic::reload);
        return status(c);
    }

    private static int turn(CommandContext<CommandSourceStack> c, boolean on) {
        ClaudeConfig.ENABLED.set(on);
        ClaudeConfig.ENABLED.save();
        return reload(c);
    }

    // ---- Trying it all out ----

    private static boolean testing;

    /** One relic after another. It has cost about 40 cents, but begins nothing that could at worst go past the limit, so less than 2 dollars would stop it early. Each may use its part of what is left of the limit, so the first can't take it all. */
    private static int test(CommandContext<CommandSourceStack> c) {
        if (Account.current().state() != Account.State.READY) return status(c);
        if (testing) {
            say(c.getSource(), text("test.already"));
            return 0;
        }
        List<Relic> on = Account.RELICS.stream().filter(Relic::enabled).toList();
        double most = DoubleArgumentType.getDouble(c, "dollars at most");
        testing = true;
        say(c.getSource(), text("test.begins", money(most)));
        next(c.getSource(), new ArrayDeque<>(on), most, Account.current().spent());
        return 1;
    }

    private static void next(CommandSourceStack to, Deque<Relic> left, double most, double before) {
        Relic r = left.poll();
        if (r == null) {
            testing = false;
            say(to, text("test.over", money(Account.current().spent() - before), Account.current().folder().toString()));
            return;
        }
        double each = (most - (Account.current().spent() - before)) / (left.size() + 1);
        if (!r.test(to, each, told -> {
            say(to, told);
            next(to, left, most, before);
        })) {
            say(to, r.state());
            next(to, left, most, before);
        }
    }
}
