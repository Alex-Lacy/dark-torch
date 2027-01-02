package darktorch.relic;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import darktorch.DarkTorchMod;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/**
 * Five of Yesod's relics (relics/build-entries/10-yesod.md): Moon Boots, the Coat of Many Colours, the Silver Swarm, the
 * Pectoral of Righteousness and Twenty Pieces of Silver.
 */
public final class YesodRelics {
    private YesodRelics() {}

    // ---- Moon Boots ----

    private static final Identifier MOON = DarkTorchMod.id("moon_boots");
    /** About four blocks of jump under four tenths of the pull: a gentle fall, and no harm landing. */
    static final double MOON_GRAVITY = -0.6, MOON_JUMP = 0.06;

    /** Every tick, for everyone: you weigh what you would on the Moon, unless you sneak to drop. */
    static void moon(ServerPlayer p) {
        boolean on = Relics.isWorn(p, Relics.MOON_BOOTS.get());
        Rings.set(p, Attributes.GRAVITY, MOON, on && !p.isShiftKeyDown() ? MOON_GRAVITY : 0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        Rings.set(p, Attributes.JUMP_STRENGTH, MOON, on ? MOON_JUMP : 0, AttributeModifier.Operation.ADD_VALUE);
        Rings.set(p, Attributes.FALL_DAMAGE_MULTIPLIER, MOON, on ? -1 : 0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }

    /** Each landing lifts the dust, and leaves two prints in it. */
    static void moonLands(net.neoforged.neoforge.event.entity.living.LivingFallEvent event) {
        if (event.getEntity() instanceof ServerPlayer p && event.getDistance() > 1.5 && Relics.isWorn(p, Relics.MOON_BOOTS.get())) RelicShow.at(p.level(), RelicShow.Kind.LANDING, p.position(), net.minecraft.world.phys.Vec3.directionFromRotation(0, p.getYRot()), 80);
    }

    /** The price: every blow throws a wearer four times as far. */
    static void moonKnock(net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent event) {
        if (event.getEntity() instanceof Player p && Relics.isWorn(p, Relics.MOON_BOOTS.get())) event.setStrength(event.getStrength() * 4);
    }

    // ---- The Coat of Many Colours ----

    public enum Harm { BLADE, ARROW, FIRE, BLAST, POISON, LIGHTNING }
    static final float COAT_KEEPS = 0.65f;
    private static final String COAT = "darktorch_coat_colour";

    /** Its own look, which is no metal's; otherwise netherite's in everything. */
    static final net.minecraft.world.item.equipment.ArmorMaterial COAT_CLOTH = cloth(net.minecraft.world.item.equipment.ArmorMaterials.NETHERITE, "coat_of_many_colours");
    /** Diamond in everything but its look, which is scales. */
    static final net.minecraft.world.item.equipment.ArmorMaterial KOI_SCALES = cloth(net.minecraft.world.item.equipment.ArmorMaterials.DIAMOND, "carps_tail");

    private static net.minecraft.world.item.equipment.ArmorMaterial cloth(net.minecraft.world.item.equipment.ArmorMaterial like, String look) {
        return new net.minecraft.world.item.equipment.ArmorMaterial(like.durability(), like.defense(), like.enchantmentValue(), net.minecraft.sounds.SoundEvents.ARMOR_EQUIP_LEATHER, like.toughness(), like.knockbackResistance(),
                like.repairIngredient(), net.minecraft.resources.ResourceKey.create(net.minecraft.world.item.equipment.EquipmentAssets.ROOT_ID, DarkTorchMod.id(look)));
    }

    /** What kind of harm a blow is, or null for one the coat doesn't know (a fall, the void, hunger). */
    public static Harm kind(DamageSource s) {
        if (s.is(DamageTypeTags.IS_LIGHTNING)) return Harm.LIGHTNING;
        if (s.is(DamageTypeTags.IS_EXPLOSION)) return Harm.BLAST;
        if (s.is(DamageTypeTags.IS_FIRE)) return Harm.FIRE;
        if (s.is(DamageTypeTags.IS_PROJECTILE)) return Harm.ARROW;
        if (s.is(DamageTypes.MAGIC) || s.is(DamageTypes.INDIRECT_MAGIC) || s.is(DamageTypes.WITHER)) return Harm.POISON;
        if (s.getEntity() instanceof LivingEntity && s.getDirectEntity() == s.getEntity()) return Harm.BLADE;
        return null;
    }

    /** The coat takes the colour of the last harm, and 35% off that kind until a different kind strikes. */
    static void coat(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof Player p) || !p.getItemBySlot(EquipmentSlot.CHEST).is(Relics.COAT_OF_MANY_COLOURS.get())) return;
        Harm k = kind(event.getSource());
        if (k == null) return;
        if (k.name().equals(p.getPersistentData().getStringOr(COAT, ""))) event.setAmount(event.getAmount() * COAT_KEEPS);
        p.getPersistentData().putString(COAT, k.name());
        p.getItemBySlot(EquipmentSlot.CHEST).set(Relics.COAT_COLOUR.get(), k.name().toLowerCase(java.util.Locale.ROOT));
        // Envy: the kin of whatever struck you come for you first.
        if (event.getSource().getEntity() instanceof Mob by)
            for (Mob kin : p.level().getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(16), m -> m != by && m.getType() == by.getType() && m.isAlive()))
                kin.setTarget(p);
    }

    public static String colour(Player p) {
        return p.getPersistentData().getStringOr(COAT, "");
    }

    // ---- The Silver Swarm ----

    private static final String SWARM = "darktorch_silver_swarm";

    /** Hurt below half, the swarm pours out. */
    static void swarmWakes(net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer p && Relics.isWorn(p, Relics.SILVER_SWARM.get()) && p.isAlive() && p.getHealth() < p.getMaxHealth() / 2)
            p.getPersistentData().putBoolean(SWARM, true);
    }

    /** For tests: as if just hurt below half. */
    public static void wake(ServerPlayer p) {
        p.getPersistentData().putBoolean(SWARM, true);
    }

    /** Every second: a heart mended, until you're back at half. */
    static void swarm(ServerPlayer p) {
        if (!p.getPersistentData().getBooleanOr(SWARM, false)) return;
        if (!Relics.isWorn(p, Relics.SILVER_SWARM.get()) || p.getHealth() >= p.getMaxHealth() / 2) {
            p.getPersistentData().remove(SWARM);
            return;
        }
        if (!feed(p)) {
            p.getPersistentData().remove(SWARM);
            return;
        }
        p.heal(Math.min(2, p.getMaxHealth() / 2 - p.getHealth()));
        RelicShow.on(p, RelicShow.Kind.SWARM, 24);
    }

    /** Each heart costs three hunger; with none left, a twentieth of the metal you wear. Returns false when there's nothing left to eat. */
    public static boolean feed(ServerPlayer p) {
        var food = p.getFoodData();
        if (food.getFoodLevel() >= 3) {
            food.setFoodLevel(food.getFoodLevel() - 3);
            return true;
        }
        food.setFoodLevel(0);
        boolean ate = false;
        for (EquipmentSlot slot : new EquipmentSlot[] {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack armour = p.getItemBySlot(slot);
            if (armour.isEmpty() || !armour.isDamageableItem()) continue;
            armour.hurtAndBreak(Math.max(1, armour.getMaxDamage() / 20), p, slot);
            ate = true;
        }
        return ate;
    }

    // ---- The Pectoral of Righteousness ----

    static final float UNHARMED = 0.5f, UNHARMED_PLAYER = 0.6f, UNHARMED_BOSS = 0.75f;
    /** Whom each wearer has harmed. Forgotten on a restart, and an enemy is forgotten when it dies. */
    private static final Map<UUID, Set<UUID>> HARMED = new HashMap<>();

    static void righteous(LivingIncomingDamageEvent event) {
        LivingEntity hurt = event.getEntity();
        // A wearer who strikes something has harmed it, from then on.
        if (event.getSource().getEntity() instanceof Player by && by != hurt && Relics.isWorn(by, Relics.PECTORAL_OF_RIGHTEOUSNESS.get()))
            HARMED.computeIfAbsent(by.getUUID(), k -> new HashSet<>()).add(hurt.getUUID());
        if (!(hurt instanceof Player p) || !Relics.isWorn(p, Relics.PECTORAL_OF_RIGHTEOUSNESS.get())) return;
        if (!(event.getSource().getEntity() instanceof LivingEntity from) || from == p) return;
        if (HARMED.getOrDefault(p.getUUID(), Set.of()).contains(from.getUUID())) return;
        event.setAmount(event.getAmount() * (from instanceof Player ? UNHARMED_PLAYER : ClarentItem.great(from) ? UNHARMED_BOSS : UNHARMED));
    }

    static void forgotten(net.neoforged.neoforge.event.entity.living.LivingDeathEvent event) {
        UUID dead = event.getEntity().getUUID();
        for (Set<UUID> s : HARMED.values()) s.remove(dead);
    }

    // ---- Twenty Pieces of Silver ----

    public static final int BOUGHT = 20 * 20;
    public static final double FRIENDS = 16;
    private static final String SOLD = "darktorch_silver_until", SOLD_BY = "darktorch_silver_by";

    public static final class Silver extends Item {
        public Silver(Properties properties) {
            super(properties);
        }

        @Override
        public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
            if (!(target instanceof Mob mob) || !(player.level() instanceof ServerLevel)) return InteractionResult.PASS;
            if (ClarentItem.huge(mob) || mob.getPersistentData().contains(SOLD)) return InteractionResult.FAIL;
            buy(mob, player);
            stack.hurtAndBreak(1, player, hand);
            return InteractionResult.SUCCESS_SERVER;
        }
    }

    /** It pockets the coin, and turns on the nearest of its own kind for 20 seconds; with none near, it only pockets it. */
    public static Mob buy(Mob mob, Player by) {
        long now = mob.level().getGameTime();
        mob.getPersistentData().putLong(SOLD, now + BOUGHT);
        mob.getPersistentData().putString(SOLD_BY, by.getStringUUID());
        mob.level().playSound(null, mob.blockPosition(), SoundEvents.CHAIN_PLACE, SoundSource.NEUTRAL, 0.8f, 1.6f);
        Mob friend = null;
        double best = FRIENDS * FRIENDS;
        for (Mob m : mob.level().getEntitiesOfClass(Mob.class, mob.getBoundingBox().inflate(FRIENDS), m -> m != mob && m.getType() == mob.getType() && m.isAlive())) {
            double d = m.distanceToSqr(mob);
            if (d < best) {
                best = d;
                friend = m;
            }
        }
        if (friend == null) {
            mob.getPersistentData().putLong(SOLD, now);
            return null;
        }
        mob.setTarget(friend);
        RelicShow.on(mob, RelicShow.Kind.COIN, BOUGHT);
        return friend;
    }

    public static boolean bought(LivingEntity e) {
        return e.level().getGameTime() < e.getPersistentData().getLongOr(SOLD, 0);
    }

    /** While it's bought, it won't turn back on players. */
    static void staysBought(net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent event) {
        if (bought(event.getEntity()) && event.getNewAboutToBeSetTarget() instanceof Player) event.setCanceled(true);
    }

    /** When the server stops: nothing of this world is carried into the next one. */
    static void forgetWorld() {
        HARMED.clear();
    }
}
