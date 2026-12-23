package darktorch.companion;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/**
 * What an owner says to go to Claude, or not. Where the server lets Elevenths think with it, each owner is asked once,
 * and nothing they say or do is sent to anybody before they have said yes. /eleventh think and /eleventh simple change it.
 */
final class Agreeing {
    private Agreeing() {}

    static void register(IEventBus bus) {
        bus.addListener((RegisterCommandsEvent e) -> e.getDispatcher().register(Commands.literal("eleventh")
                .then(Commands.literal("think").executes(c -> answer(c, true)))
                .then(Commands.literal("simple").executes(c -> answer(c, false)))));
    }

    static void ask(ServerPlayer p) {
        p.sendSystemMessage(text("ask").withStyle(ChatFormatting.GOLD).append(" ").append(button("think", ChatFormatting.GREEN)).append(" ").append(button("simple", ChatFormatting.GRAY)));
    }

    private static MutableComponent text(String what) {
        return Component.translatable("message.darktorch.eleventh.claude." + what);
    }

    private static Component button(String what, ChatFormatting color) {
        String command = "/eleventh " + what;
        return text(what).withStyle(s -> s.withColor(color).withClickEvent(new ClickEvent.RunCommand(command)).withHoverEvent(new HoverEvent.ShowText(Component.literal(command))));
    }

    private static int answer(CommandContext<CommandSourceStack> c, boolean yes) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        Eleventh pet = CompanionEvents.of(p);
        if (pet == null) {
            c.getSource().sendFailure(text("none"));
            return 0;
        }
        pet.mind().answer(p.getUUID(), yes);
        c.getSource().sendSuccess(() -> text(!yes ? "is_simple" : Claude.on() ? "thinks" : "would_think"), false);
        return 1;
    }
}
