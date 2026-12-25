package darktorch.relic;

import darktorch.DarkTorchMod;
import darktorch.abyss.Abyss;
import darktorch.abyss.Slabs;
import java.util.EnumSet;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/**
 * The Seven Rings of Iarchas (relics-pass-1-proposals.md section 3): one plain ring for each planet and each floor from
 * Binah to Yesod. On its own floor a ring counts double. The seven forge into the Week, which is all seven in one ring.
 * The same ring twice (or a ring and the Week) counts once. Numbers are builder's guesses for Balance.
 */
public final class Rings {
    private Rings() {}

    /** A planet, its floor (the slab, counted from Keter as 0), and its ring's id. */
    public enum Planet {
        SATURN(2, "ring_of_saturn"), JUPITER(4, "ring_of_jupiter"), MARS(5, "ring_of_mars"), SUN(6, "ring_of_the_sun"),
        VENUS(7, "ring_of_venus"), MERCURY(8, "ring_of_mercury"), MOON(9, "ring_of_the_moon");

        public final int floor;
        public final String id;

        Planet(int floor, String id) {
            this.floor = floor;
            this.id = id;
        }
    }

    /** Knockback resistance, hearts, melee damage, movement and sneaking speed, for one ring off its floor. */
    static final double SATURN = 0.2, JUPITER = 2, MARS = 1, MERCURY = 0.1, MOON_SNEAK = 0.15;
    /** Fire and lava damage taken, healing received, and how far mobs notice you, for one ring off its floor. */
    static final float SUN = 0.7f, VENUS = 1.25f, MOON_SEEN = 0.85f;

    /** Which planets someone wears, and on which they stand. */
    static Set<Planet> worn(Player p) {
        Set<Planet> on = EnumSet.noneOf(Planet.class);
        for (ItemStack s : Relics.worn(p)) {
            if (s.is(Relics.THE_WEEK.get())) on.addAll(EnumSet.allOf(Planet.class));
            for (Planet planet : Planet.values()) if (s.is(Relics.ring(planet))) on.add(planet);
        }
        return on;
    }

    /** How strongly a planet's ring works for this player: 0, 1, or 2 on its own floor. */
    static int power(Player p, Planet planet) {
        if (!worn(p).contains(planet)) return 0;
        boolean home = p.level().dimension() == Abyss.LEVEL && Slabs.slabAt((long) Math.floor(p.getX()), (long) Math.floor(p.getZ())) == planet.floor;
        return home ? 2 : 1;
    }

    private static final Identifier ID = DarkTorchMod.id("rings_of_iarchas");

    /** Every half second: the plain stats, as attribute modifiers. */
    static void tick(ServerPlayer p) {
        set(p, Attributes.KNOCKBACK_RESISTANCE, SATURN * power(p, Planet.SATURN), AttributeModifier.Operation.ADD_VALUE);
        set(p, Attributes.MAX_HEALTH, JUPITER * power(p, Planet.JUPITER), AttributeModifier.Operation.ADD_VALUE);
        set(p, Attributes.ATTACK_DAMAGE, MARS * power(p, Planet.MARS), AttributeModifier.Operation.ADD_VALUE);
        // The Cestus of Eryx: one more on every blow, with a weapon or none. Its own modifier, so it adds to Mars's ring.
        set(p, Attributes.ATTACK_DAMAGE, CESTUS, Relics.isWorn(p, Relics.CESTUS_OF_ERYX.get()) ? CESTUS_DAMAGE : 0, AttributeModifier.Operation.ADD_VALUE);
        set(p, Attributes.MOVEMENT_SPEED, MERCURY * power(p, Planet.MERCURY), AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        set(p, Attributes.SNEAKING_SPEED, MOON_SNEAK * power(p, Planet.MOON), AttributeModifier.Operation.ADD_VALUE);
        // Goliath's Greaves: netherite's own tenth of knockback and four tenths more, so half; and 5% slower.
        boolean greaves = p.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.LEGS).is(Relics.GOLIATHS_GREAVES.get());
        set(p, Attributes.KNOCKBACK_RESISTANCE, GREAVES, greaves ? GREAVES_KNOCKBACK : 0, AttributeModifier.Operation.ADD_VALUE);
        set(p, Attributes.MOVEMENT_SPEED, GREAVES, greaves ? -GREAVES_SLOW : 0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        if (p.getHealth() > p.getMaxHealth()) p.setHealth(p.getMaxHealth());
    }

    private static void set(ServerPlayer p, Holder<Attribute> attribute, double amount, AttributeModifier.Operation op) {
        set(p, attribute, ID, amount, op);
    }

    private static final Identifier CESTUS = DarkTorchMod.id("cestus_of_eryx");
    static final double CESTUS_DAMAGE = 1;
    private static final Identifier GREAVES = DarkTorchMod.id("goliaths_greaves");
    static final double GREAVES_KNOCKBACK = 0.4, GREAVES_SLOW = 0.05;

    private static void set(ServerPlayer p, Holder<Attribute> attribute, Identifier id, double amount, AttributeModifier.Operation op) {
        AttributeInstance a = p.getAttribute(attribute);
        if (a == null) return;
        AttributeModifier now = a.getModifier(id);
        if ((now == null ? 0 : now.amount()) == amount) return;
        a.removeModifier(id);
        if (amount != 0) a.addPermanentModifier(new AttributeModifier(id, amount, op));
    }

    /** The Sun's ring: fire and lava hurt less. */
    static void hurt(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof Player p) || !event.getSource().is(DamageTypeTags.IS_FIRE)) return;
        int n = power(p, Planet.SUN);
        if (n > 0) event.setAmount(event.getAmount() * (float) Math.pow(SUN, n));
    }

    /** Venus's ring: healing does more. */
    static void healed(LivingHealEvent event) {
        if (!(event.getEntity() instanceof Player p)) return;
        int n = power(p, Planet.VENUS);
        if (n > 0) event.setAmount(event.getAmount() * (1 + (VENUS - 1) * n));
    }

    /** The Moon's ring: mobs notice you from less far. */
    static double seen(LivingEntity e) {
        return e instanceof Player p ? Math.pow(MOON_SEEN, power(p, Planet.MOON)) : 1;
    }

    static boolean isRing(Item item) {
        if (item == Relics.THE_WEEK.get()) return true;
        for (Planet planet : Planet.values()) if (item == Relics.ring(planet)) return true;
        return false;
    }
}
