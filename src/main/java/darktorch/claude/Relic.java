package darktorch.claude;

import java.util.function.Consumer;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;

/** Something in the mod that thinks with Claude, on the one key and within the one budget. All of it is called on the server's thread. */
public interface Relic {
    /** Its name in the count of what was spent, and in the settings: "raziel". */
    String id();

    /** Whether the owner has it on. */
    boolean enabled();

    /** The most of the month's budget it may use, from 0 to 1. */
    double share();

    /** One line for an operator: whether it is awake, and if it isn't, why and what to do about it. */
    Component state();

    /** The key or the settings may have changed. Begins afresh with {@link Account#current()}. */
    void reload();

    /**
     * Tries itself out on the real Claude, for {@code most} dollars at the very most, changing nothing in the world, and
     * writes what came of it to a file in {@link Account#folder()}. {@code done} is given one line about it when it is over.
     * False if it can't begin, and then {@link #state()} should say why.
     */
    boolean test(CommandSourceStack asker, double most, Consumer<Component> done);
}
