package darktorch.abyss;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import darktorch.DarkTorchMod;
import darktorch.abyss.mob.Dulcinea;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Prediction;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

/** What {@link Dulcinea} is owed and what she owes, player by player. Every blow anyone takes in Yesod is counted toward lifting her spell, for them alone. */
public final class Lashes {
    private Lashes() {}

    /** The book's number, how many each half heart of harm is worth, and the most half hearts one blow can count for. */
    public static final int ALL = 3300, WORTH = 10, MOST = 20;
    private static final int LOAN = 6;

    /** How one player stands with her: the lashes they've taken, whether they've lent her the obols, and whether she's paid them back. */
    record Suit(int lashes, boolean lent, boolean repaid) {
        private static final Codec<Suit> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.INT.fieldOf("lashes").forGetter(Suit::lashes), Codec.BOOL.fieldOf("lent").forGetter(Suit::lent), Codec.BOOL.fieldOf("repaid").forGetter(Suit::repaid)).apply(i, Suit::new));
        private static final Suit NONE = new Suit(0, false, false);

        boolean free() {
            return lashes >= ALL;
        }
    }

    private static final class Book extends SavedData {
        private static final Codec<Book> CODEC = Codec.unboundedMap(net.minecraft.core.UUIDUtil.STRING_CODEC, Suit.CODEC).xmap(Book::new, b -> Map.copyOf(b.suits));
        private static final SavedDataType<Book> TYPE = new SavedDataType<>(DarkTorchMod.id("dulcinea"), () -> new Book(Map.of()), CODEC);
        private final Map<UUID, Suit> suits;

        private Book(Map<UUID, Suit> suits) {
            this.suits = new HashMap<>(suits);
        }
    }

    /** Kept with the overworld, so that it's the same wherever she's met. */
    private static Book book(ServerPlayer p) {
        return p.level().getServer().overworld().getDataStorage().computeIfAbsent(Book.TYPE);
    }

    static Suit suit(ServerPlayer p) {
        return book(p).suits.getOrDefault(p.getUUID(), Suit.NONE);
    }

    private static void set(ServerPlayer p, Suit s) {
        Book b = book(p);
        b.suits.put(p.getUUID(), s);
        b.setDirty();
        AbyssNet.lashes(p, s.lashes);
    }

    static void hurt(LivingDamageEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer p && !event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY) && Yesod.here(p.level(), p.blockPosition())) take(p, event.getInflictedDamage());
    }

    /** Counts a blow. */
    public static void take(ServerPlayer p, float harm) {
        Suit s = suit(p);
        int more = Math.round(Math.min(harm, MOST) * WORTH);
        if (more <= 0 || s.free()) return;
        set(p, new Suit(Math.min(ALL, s.lashes + more), s.lent, s.repaid));
        if (s.lashes + more < ALL) return;
        p.sendOverlayMessage(line("last"));
        p.level().playSound(null, p.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.5f, 0.6f);
    }

    /** Sets how many somebody has taken, for whoever is testing, and has them meet her afresh. */
    static int set(net.minecraft.commands.CommandSourceStack source, int lashes) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer p = source.getPlayerOrException();
        set(p, new Suit(lashes, suit(p).lent, false));
        GREETED.remove(p.getUUID());
        source.sendSuccess(() -> Component.literal("You have taken " + lashes + " lashes."), false);
        return 1;
    }

    /** What this client's own player has taken. */
    public static volatile int mine;

    // ---- Her side of it ----

    private static Component line(String key) {
        return Component.translatable("message.darktorch.dulcinea." + key);
    }

    private static void say(ServerPlayer p, Dulcinea d, String key) {
        p.sendOverlayMessage(line(key));
        d.speak();
        d.level().playSound(null, d.blockPosition(), SoundEvents.SAND_STEP, SoundSource.NEUTRAL, 0.8f, 1.4f);
    }

    /** Whether it's herself this player sees. */
    public static boolean lady(int lashes, Level level, net.minecraft.core.BlockPos at) {
        return lashes >= ALL && (!Yesod.here(level, at) || Moon.phase(Yesod.time(level)) == Moon.FULL);
    }

    /** When each player last had her say something without being asked. */
    private static final Map<UUID, Long> GREETED = new HashMap<>();
    private static final int AGAIN = 2400;

    static void clear() {
        GREETED.clear();
    }

    /** Somebody has come up to her. */
    public static void met(ServerPlayer p, Dulcinea d) {
        long now = d.level().getGameTime();
        Long last = GREETED.get(p.getUUID());
        if (p.isSpectator() || last != null && now - last < AGAIN) return;
        GREETED.put(p.getUUID(), now);
        Suit s = suit(p);
        if (lady(s.lashes, d.level(), d.blockPosition())) return;
        say(p, d, s.free() ? "still" : p.getHealth() < p.getMaxHealth() * 0.6f ? "terrible" : "sieve");
    }

    public static void asked(ServerPlayer p, Dulcinea d) {
        Suit s = suit(p);
        GREETED.put(p.getUUID(), d.level().getGameTime());
        if (lady(s.lashes, d.level(), d.blockPosition())) {
            say(p, d, "count");
            if (!s.repaid) repay(p, d, s);
        } else if (s.free()) say(p, d, "still");
        else if (s.lent) say(p, d, p.getHealth() < p.getMaxHealth() * 0.6f ? "terrible" : "sieve");
        else {
            ItemStack held = p.getMainHandItem();
            if (held.is(AbyssBlocks.OBOL.get()) && held.getCount() >= LOAN) {
                held.consume(LOAN, p);
                set(p, new Suit(s.lashes, true, false));
                give(p, new ItemStack(AbyssBlocks.APRON.get()));
                say(p, d, "sieve");
            } else say(p, d, "obols");
        }
    }

    /** The obols if she had them, and her favour whether she did or not. She has her apron back if it's there to be had. */
    private static void repay(ServerPlayer p, Dulcinea d, Suit s) {
        set(p, new Suit(s.lashes, s.lent, true));
        if (s.lent) {
            give(p, new ItemStack(AbyssBlocks.OBOL.get(), LOAN));
            p.getInventory().clearOrCountMatchingItems(i -> i.is(AbyssBlocks.APRON.get()), false, 1, p.inventoryMenu.getCraftSlots());
        }
        give(p, new ItemStack(AbyssBlocks.DULCINEAS_FAVOUR.get()));
        d.level().playSound(null, d.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.NEUTRAL, 1.5f, 1.2f);
    }

    private static void give(ServerPlayer p, ItemStack stack) {
        p.getInventory().placeItemBackInInventory(stack, Prediction.SERVER_ONLY);
    }

    /** Her pledge. There's a stitch in it for every lash. */
    static final class Apron extends Item {
        Apron(Properties p) {
            super(p);
        }

        @Override
        @SuppressWarnings("deprecation")
        public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> out, TooltipFlag flag) {
            out.accept(Component.translatable("item.darktorch.country_apron.stitches", String.format(java.util.Locale.ROOT, "%,d", mine), String.format(java.util.Locale.ROOT, "%,d", ALL)).withStyle(ChatFormatting.GRAY));
        }
    }
}
