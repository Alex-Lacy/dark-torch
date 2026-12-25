package darktorch.relic;

import darktorch.DarkTorchMod;
import darktorch.abyss.Abyss;
import darktorch.abyss.Slabs;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

/**
 * The Lot (relics/build-entries/04-daat.md): on each floor entered the lot is cast, a small boon or (one time in three) a
 * small bane, a plain stat until you leave the floor. Coming back within 20 minutes gives the same cast, and taking the Lot
 * off and on again never casts anew. Outside the Abyss each dimension is a floor. A second Lot does nothing.
 */
public final class TheLot extends RelicItem {
    public TheLot(Properties properties) {
        super(properties, Grade.ASSIAH, false);
    }

    /** The casts: six boons, then three banes. */
    public enum Cast {
        HEART(Attributes.MAX_HEALTH, 2, AttributeModifier.Operation.ADD_VALUE),
        FLEET(Attributes.MOVEMENT_SPEED, 0.05, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL),
        STRONG(Attributes.ATTACK_DAMAGE, 0.05, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL),
        LIGHT_FALL(Attributes.FALL_DAMAGE_MULTIPLIER, -0.1, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL),
        DIGGER(Attributes.BLOCK_BREAK_SPEED, 0.1, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL),
        UNSEEN(null, 0, null),
        HALF_HEART(Attributes.MAX_HEALTH, -1, AttributeModifier.Operation.ADD_VALUE),
        SLOW(Attributes.MOVEMENT_SPEED, -0.03, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL),
        HARD_FALL(Attributes.FALL_DAMAGE_MULTIPLIER, 0.05, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);

        final Holder<Attribute> attribute;
        final double amount;
        final AttributeModifier.Operation op;

        Cast(Holder<Attribute> attribute, double amount, AttributeModifier.Operation op) {
            this.attribute = attribute;
            this.amount = amount;
            this.op = op;
        }

        public boolean boon() {
            return ordinal() < HALF_HEART.ordinal();
        }
    }

    static final int KEEP = 20 * 60 * 20, BOONS = 6;
    /** How much less far mobs notice you with the unseen boon. */
    static final double UNSEEN_BY = 0.9;
    private static final String KEY = "darktorch_lot";
    private static final Identifier ID = DarkTorchMod.id("the_lot");

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> out, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, out, flag);
        Integer c = stack.get(Relics.LOT.get());
        if (c != null && c >= 0 && c < Cast.values().length)
            out.accept(Component.translatable("item.darktorch.the_lot.here", Component.translatable("item.darktorch.the_lot.cast." + Cast.values()[c].name().toLowerCase(java.util.Locale.ROOT))).withStyle(Cast.values()[c].boon() ? ChatFormatting.GREEN : ChatFormatting.RED));
    }

    /** Which floor someone is on, as the Lot counts them. */
    static String floor(ServerPlayer p) {
        String dim = p.level().dimension().identifier().toString();
        return p.level().dimension() == Abyss.LEVEL ? dim + "#" + Slabs.slabAt((long) Math.floor(p.getX()), (long) Math.floor(p.getZ())) : dim;
    }

    /** Every second: casts on a new floor, keeps the cast while worn, and rests it while not. */
    static void tick(ServerPlayer p) {
        boolean worn = Relics.isWorn(p, Relics.THE_LOT.get());
        CompoundTag t = p.getPersistentData().getCompoundOrEmpty(KEY);
        String here = floor(p);
        long now = p.level().getGameTime();
        // Leaving a floor: the cast stays on record for 20 minutes, against coming straight back.
        if (!here.equals(t.getStringOr("floor", "")) && !t.getStringOr("floor", "").isEmpty()) {
            t.putString("left", t.getStringOr("floor", ""));
            t.putInt("leftCast", t.getIntOr("cast", -1));
            t.putLong("leftAt", now);
            t.putInt("cast", -1);
        }
        t.putString("floor", here);
        if (worn && t.getIntOr("cast", -1) < 0) {
            boolean back = here.equals(t.getStringOr("left", "")) && now - t.getLongOr("leftAt", Long.MIN_VALUE / 2) < KEEP && t.getIntOr("leftCast", -1) >= 0;
            int cast = back ? t.getIntOr("leftCast", -1) : roll(p);
            t.putInt("cast", cast);
        }
        p.getPersistentData().put(KEY, t);
        Cast c = worn ? cast(p) : null;
        for (Cast each : Cast.values()) if (each.attribute != null && (c == null || each.attribute != c.attribute)) set(p, each.attribute, 0);
        if (c != null && c.attribute != null) set(p, c.attribute, c.amount, c.op);
        if (worn) {
            int shown = c == null ? -1 : c.ordinal();
            for (ItemStack s : Relics.worn(p))
                if (s.is(Relics.THE_LOT.get()) && s.getOrDefault(Relics.LOT.get(), -1) != shown) {
                    Relics.change(p, Relics.THE_LOT.get(), st -> st.set(Relics.LOT.get(), shown));
                    break;
                }
        }
        if (p.getHealth() > p.getMaxHealth()) p.setHealth(p.getMaxHealth());
    }

    private static int roll(ServerPlayer p) {
        var r = p.getRandom();
        return r.nextInt(3) < 2 ? r.nextInt(BOONS) : BOONS + r.nextInt(Cast.values().length - BOONS);
    }

    /** The cast someone has now, or null. */
    public static Cast cast(Player p) {
        int c = p.getPersistentData().getCompoundOrEmpty(KEY).getIntOr("cast", -1);
        return c < 0 || c >= Cast.values().length ? null : Cast.values()[c];
    }

    /** For tests: sets the cast outright. */
    public static void force(ServerPlayer p, Cast c) {
        CompoundTag t = p.getPersistentData().getCompoundOrEmpty(KEY);
        t.putString("floor", floor(p));
        t.putInt("cast", c.ordinal());
        p.getPersistentData().put(KEY, t);
    }

    static double seen(LivingEntity e) {
        return e instanceof Player p && Relics.isWorn(p, Relics.THE_LOT.get()) && cast(p) == Cast.UNSEEN ? UNSEEN_BY : 1;
    }

    private static void set(ServerPlayer p, Holder<Attribute> attribute, double amount) {
        set(p, attribute, amount, AttributeModifier.Operation.ADD_VALUE);
    }

    private static void set(ServerPlayer p, Holder<Attribute> attribute, double amount, AttributeModifier.Operation op) {
        AttributeInstance a = p.getAttribute(attribute);
        if (a == null) return;
        AttributeModifier now = a.getModifier(ID);
        if (now != null && now.amount() == amount && now.operation() == op) return;
        if (now == null && amount == 0) return;
        a.removeModifier(ID);
        if (amount != 0) a.addPermanentModifier(new AttributeModifier(ID, amount, op));
    }
}
