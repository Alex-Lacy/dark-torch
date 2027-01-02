package darktorch.relic;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import org.jspecify.annotations.Nullable;

/**
 * The Stone Child (relics/round-2026-12-31-b.md, sections 2, 6 and 7): the youngest of the Weeping Mother's fourteen, who goes with
 * the first player to seat all fourteen with none broken and mended. She follows, can't be hurt and never fights. Every 15 to 25
 * minutes she holds something up in both hands and waits until you take it; the time runs only while her hands are empty, and she
 * offers the next only once you've been 16 blocks from where you took the last. No cap a day (AL). Strike something that hasn't
 * struck you and she sits and gives nothing until it strikes you back or you walk away from it.
 *
 * <p>She is kept on her player, not in the world: her body here is only a body. When it's lost (another dimension, a long way off,
 * the game left) a new one comes to them from what the player keeps.
 */
public final class StoneChild extends darktorch.abyss.kin.Quiet {
    public static final int HOLD = 1, SIT = 2, GIVE = 3, GLAD = 4;
    /** From 15 to 25 minutes (Balance, file 39). */
    public static final int SOONEST = 15 * 60 * 20, LATEST = 25 * 60 * 20;
    /** Rolled before the bands; then small 80, useful 17, fine 3 in 100. */
    public static final int FAVOR_IN = 500;
    public static final double SMALL = 0.80, USEFUL = 0.17, AWAY = 16, WALKED_OFF = 16;
    static final double FOLLOWS = 2.5, CATCHES_UP = 20, LOST = 48;
    private static final int GIVES = 36, GLAD_FOR = 18;
    private static final String KEPT = "darktorch_stone_child";

    public @Nullable UUID owner;
    private int body;

    public StoneChild(EntityType<? extends Animal> type, Level level) {
        super(type, level);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
    }

    @Override
    public int dies() {
        return 20;
    }

    // ---- What her player keeps ----

    static CompoundTag kept(Player p) {
        return p.getPersistentData().getCompoundOrEmpty(Player.PERSISTED_NBT_TAG).getCompoundOrEmpty(KEPT);
    }

    static void keep(Player p, CompoundTag t) {
        CompoundTag all = p.getPersistentData().getCompoundOrEmpty(Player.PERSISTED_NBT_TAG);
        all.put(KEPT, t);
        p.getPersistentData().put(Player.PERSISTED_NBT_TAG, all);
    }

    public static boolean hasHer(Player p) {
        return kept(p).getBooleanOr("has", false);
    }

    /** The gift in her hands, or empty. */
    public static ItemStack holding(Player p) {
        CompoundTag t = kept(p);
        return t.get("holding") == null ? ItemStack.EMPTY : ItemStack.OPTIONAL_CODEC.parse(p.registryAccess().createSerializationContext(NbtOps.INSTANCE), t.get("holding")).result().orElse(ItemStack.EMPTY);
    }

    static void hold(Player p, ItemStack s) {
        CompoundTag t = kept(p);
        if (s.isEmpty()) t.remove("holding");
        else ItemStack.OPTIONAL_CODEC.encodeStart(p.registryAccess().createSerializationContext(NbtOps.INSTANCE), s).result().ifPresent(n -> t.put("holding", n));
        keep(p, t);
    }

    /** Ticks until her next gift, counted only while her hands are empty and she isn't sitting. */
    public static int waits(Player p) {
        return kept(p).getIntOr("wait", 0);
    }

    public static void waits(Player p, int ticks) {
        CompoundTag t = kept(p);
        t.putInt("wait", ticks);
        keep(p, t);
    }

    /** Whether they've been far enough from where they took the last. */
    public static boolean walked(Player p) {
        return kept(p).getBooleanOr("walked", true);
    }

    /** What she sits for, if anything. */
    public static boolean sulks(Player p) {
        return kept(p).getString("sulk").isPresent();
    }

    // ---- Going with them ----

    /** The first to bring all fourteen home: she gets down and goes with them. Said once. */
    public static void goesWith(ServerPlayer p, Vec3 from) {
        if (hasHer(p)) return;
        CompoundTag t = kept(p);
        t.putBoolean("has", true);
        t.putInt("wait", SOONEST + p.getRandom().nextInt(LATEST - SOONEST + 1));
        t.putBoolean("walked", true);
        keep(p, t);
        StoneChild c = comes(p, from);
        if (c != null) c.playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 1, 1.2f);
        p.sendSystemMessage(Component.translatable("entity.darktorch.stone_child.tamed").withStyle(net.minecraft.ChatFormatting.GRAY, net.minecraft.ChatFormatting.ITALIC));
    }

    /** A body for her, beside them. */
    static @Nullable StoneChild comes(ServerPlayer p, Vec3 at) {
        ServerLevel level = p.level();
        StoneChild c = darktorch.abyss.mob.NetzachMobs.STONE_CHILD.get().create(level, net.minecraft.world.entity.EntitySpawnReason.MOB_SUMMONED);
        if (c == null) return null;
        CompoundTag t = kept(p);
        int n = t.getIntOr("body", 0) + 1;
        t.putInt("body", n);
        keep(p, t);
        c.owner = p.getUUID();
        c.body = n;
        c.snapTo(at.x, at.y, at.z, p.getYRot() + 180, 0);
        c.setItemSlot(EquipmentSlot.MAINHAND, holding(p));
        level.addFreshEntity(c);
        if (!holding(p).isEmpty()) c.act(HOLD);
        return c;
    }

    public static @Nullable StoneChild of(ServerPlayer p) {
        int n = kept(p).getIntOr("body", 0);
        for (StoneChild c : p.level().getEntitiesOfClass(StoneChild.class, p.getBoundingBox().inflate(LOST), c -> p.getUUID().equals(c.owner) && c.body == n && c.isAlive())) return c;
        return null;
    }

    /** Each second for whoever has her: a new body if hers is lost, and where they've walked. */
    static void tick(ServerPlayer p) {
        if (p.tickCount % 20 != 0 || !hasHer(p) || p.isSpectator()) return;
        CompoundTag t = kept(p);
        if (!t.getBooleanOr("walked", true) && p.position().distanceTo(new Vec3(t.getDoubleOr("tookX", 0), t.getDoubleOr("tookY", 0), t.getDoubleOr("tookZ", 0))) >= AWAY) {
            t.putBoolean("walked", true);
            keep(p, t);
        }
        if (t.getString("sulk").isPresent() && p.position().distanceTo(new Vec3(t.getDoubleOr("sulkX", 0), t.getDoubleOr("sulkY", 0), t.getDoubleOr("sulkZ", 0))) > WALKED_OFF) unsulk(p);
        if (of(p) == null && p.onGround()) comes(p, p.position().add(p.getLookAngle().multiply(-1.5, 0, -1.5)));
    }

    // ---- Following, and giving ----

    @Override
    protected void step(ServerLevel level) {
        Player p = owner == null ? null : level.getPlayerByUUID(owner);
        if (!(p instanceof ServerPlayer sp) || kept(p).getIntOr("body", 0) != body || !hasHer(p)) {
            discard();
            return;
        }
        double d = p.distanceTo(this);
        if (d > LOST) {
            discard();
            return;
        }
        if (act() == GIVE && tickCount - since() < GIVES || act() == GLAD && tickCount - since() < GLAD_FOR) {
            getNavigation().stop();
            lookAt(p);
            return;
        }
        if (act() == GIVE) act(HOLD);
        ItemStack held = holding(p);
        if (sulks(p)) {
            getNavigation().stop();
            if (act() != SIT) act(SIT);
            return;
        }
        if (held.isEmpty()) {
            if (act() == SIT || act() == HOLD || act() == GLAD) act(0);
            int w = waits(p);
            if (w > 0) waits(p, w - 1);
            else if (walked(p)) offer(sp);
        }
        if (p.isAlive() && d > CATCHES_UP && p.onGround()) {
            snapTo(p.getX(), p.getY(), p.getZ(), getYRot(), 0);
            getNavigation().stop();
        } else if (p.isAlive() && d > (held.isEmpty() ? FOLLOWS : 1.4)) {
            if (tickCount % 5 == 0) getNavigation().moveTo(p, d > 8 ? 1.6 : d > 4 ? 1.15 : 0.8);
        } else {
            getNavigation().stop();
            lookAt(p);
            if (held.isEmpty() && act() == 0 && p.getKnownMovement().horizontalDistanceSqr() < 0.0025 && tickCount % 60 == 0 && random.nextInt(4) == 0) act(SIT);
        }
    }

    private void lookAt(Player p) {
        getLookControl().setLookAt(p, 30, 30);
        turn(p.position().subtract(position()), 12);
    }

    /** She tugs at their sleeve, a small chime, and holds a thing up in both hands. */
    public void offer(ServerPlayer p) {
        ItemStack gift = gift(p, random);
        hold(p, gift);
        setItemSlot(EquipmentSlot.MAINHAND, gift.copy());
        act(GIVE);
        level().playSound(null, getX(), getY(), getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.NEUTRAL, 1, 1.5f);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (owner == null || !owner.equals(player.getUUID())) return super.mobInteract(player, hand);
        if (!(player instanceof ServerPlayer p)) return InteractionResult.SUCCESS;
        return take(p) ? InteractionResult.SUCCESS_SERVER : InteractionResult.PASS;
    }

    /** It's yours. */
    public boolean take(ServerPlayer p) {
        ItemStack gift = holding(p);
        if (gift.isEmpty()) return false;
        if (!p.getInventory().add(gift.copy())) p.spawnAtLocation(p.level(), gift.copy());
        hold(p, ItemStack.EMPTY);
        setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        CompoundTag t = kept(p);
        t.putInt("wait", SOONEST + random.nextInt(LATEST - SOONEST + 1));
        t.putBoolean("walked", false);
        t.putDouble("tookX", p.getX());
        t.putDouble("tookY", p.getY());
        t.putDouble("tookZ", p.getZ());
        keep(p, t);
        act(GLAD);
        playSound(SoundEvents.AMETHYST_BLOCK_RESONATE, 0.6f, 1.6f);
        return true;
    }

    // ---- Her pool ----

    /** One gift: A Child's Favor at 1 in 500, rolled first, then a band, and in it something she hasn't given before while any are left. */
    public static ItemStack gift(ServerPlayer p, RandomSource r) {
        if (r.nextInt(FAVOR_IN) == 0) return ChildsFavor.of(p);
        double roll = r.nextDouble();
        int band = roll < SMALL ? 0 : roll < SMALL + USEFUL ? 1 : 2;
        return from(p, band, r);
    }

    public static ItemStack from(ServerPlayer p, int band, RandomSource r) {
        List<Gift> pool = pool(p, band);
        CompoundTag t = kept(p);
        String key = "given" + band;
        ListTag given = t.getListOrEmpty(key);
        Set<String> had = new HashSet<>();
        for (int i = 0; i < given.size(); i++) given.getString(i).ifPresent(had::add);
        List<Gift> fresh = pool.stream().filter(g -> !had.contains(g.name)).toList();
        if (fresh.isEmpty()) {
            given = new ListTag();
            fresh = pool;
        }
        Gift g = fresh.get(r.nextInt(fresh.size()));
        given.add(StringTag.valueOf(g.name));
        t.put(key, given);
        keep(p, t);
        return g.make.make(p, r);
    }

    public interface Make {
        ItemStack make(ServerPlayer p, RandomSource r);
    }

    public record Gift(String name, Make make) {}

    private static final Map<Integer, List<Gift>> POOLS = new HashMap<>();

    /** Nothing from Dominion's home-region list: no raw metal, ingot, nugget, coal, diamond, log, sand, clay, wheat, honeycomb or slime (Balance, file 39). */
    static final Set<String> NEVER = Set.of("raw_", "ingot", "nugget", "coal", "diamond", "emerald", "_log", "_wood", "sand", "clay", "wheat", "honeycomb", "slime", "netherite", "spawn_egg", "shulker");

    public static boolean allowed(Item i) {
        String id = BuiltInRegistries.ITEM.getKey(i).getPath();
        return i != Items.AIR && NEVER.stream().noneMatch(id::contains) && !(i instanceof RelicItem r && (r.unique || r.grade.ordinal() > Grade.ASSIAH.ordinal()));
    }

    public static synchronized List<Gift> pool(ServerPlayer p, int band) {
        return POOLS.computeIfAbsent(band, b -> {
            List<Gift> out = new ArrayList<>();
            Set<Item> seen = new HashSet<>();
            java.util.function.Consumer<Item> one = i -> {
                if (allowed(i) && seen.add(i)) out.add(new Gift(BuiltInRegistries.ITEM.getKey(i).toString(), (q, r) -> new ItemStack(i)));
            };
            if (b == 0) {
                // Small things: a flower, a shell, a button, a candle, a dye, a seed, a berry, a bit of coloured glass, a pebble or plant of ours.
                for (var tag : List.of(tag("small_flowers"), tag("flowers"), tag("buttons"), ItemTags.WOODEN_BUTTONS, ItemTags.CANDLES)) BuiltInRegistries.ITEM.getTagOrEmpty(tag).forEach(h -> one.accept(h.value()));
                for (DyeColor c : DyeColor.values()) {
                    one.accept(BuiltInRegistries.ITEM.getValue(Identifier.withDefaultNamespace(c.getSerializedName() + "_dye")));
                    one.accept(BuiltInRegistries.ITEM.getValue(Identifier.withDefaultNamespace(c.getSerializedName() + "_stained_glass_pane")));
                }
                for (Item i : new Item[] {Items.DANDELION, Items.POPPY, Items.BLUE_ORCHID, Items.ALLIUM, Items.AZURE_BLUET, Items.OXEYE_DAISY, Items.CORNFLOWER, Items.LILY_OF_THE_VALLEY, Items.STONE_BUTTON, Items.CANDLE, Items.WHEAT_SEEDS, Items.BEETROOT_SEEDS, Items.MELON_SEEDS, Items.PUMPKIN_SEEDS, Items.TORCHFLOWER_SEEDS, Items.SWEET_BERRIES, Items.GLOW_BERRIES, Items.FEATHER, Items.FLINT,
                        Items.STRING, Items.BONE_MEAL, Items.PINK_PETALS, Items.SEA_PICKLE, Items.LILY_PAD, Items.FERN, Items.SHORT_GRASS, Items.DEAD_BUSH, Items.COCOA_BEANS, Items.APPLE, Items.COOKIE, Items.GLOW_LICHEN,
                        Items.MOSS_CARPET, Items.TURTLE_SCUTE, Items.PRISMARINE_SHARD, Items.AMETHYST_SHARD, Items.POINTED_DRIPSTONE, Items.PAPER, Items.SNOWBALL, Items.EGG, Items.BRICK, Items.SPIDER_EYE})
                    one.accept(i);
                for (String ours : new String[] {"cinder_bloom", "dead_rose", "dew_moss", "dry_moss", "fen_moss", "sun_moss", "ember_seed", "hermit_crab_shell", "votive_candle", "peacock_feather"})
                    BuiltInRegistries.ITEM.getOptional(darktorch.DarkTorchMod.id(ours)).ifPresent(one);
            } else if (b == 1) {
                // Useful: 4 to 8 arrows, 2 ender pearls, a cake, a weak potion, a name tag, a lead, a lantern, a Husk relic.
                out.add(new Gift("arrows", (q, r) -> new ItemStack(Items.ARROW, 4 + r.nextInt(5))));
                out.add(new Gift("ender_pearls", (q, r) -> new ItemStack(Items.ENDER_PEARL, 2)));
                out.add(new Gift("torches", (q, r) -> new ItemStack(Items.TORCH, 8)));
                out.add(new Gift("bread", (q, r) -> new ItemStack(Items.BREAD, 3)));
                for (var potion : List.of(Potions.SWIFTNESS, Potions.NIGHT_VISION, Potions.WATER_BREATHING, Potions.FIRE_RESISTANCE, Potions.HEALING, Potions.REGENERATION, Potions.LEAPING))
                    out.add(new Gift("potion/" + potion.getRegisteredName(), (q, r) -> PotionContents.createItemStack(Items.POTION, potion)));
                for (Item i : new Item[] {Items.CAKE, Items.NAME_TAG, Items.LEAD, Items.LANTERN, Items.SOUL_LANTERN, Items.SADDLE, Items.SPYGLASS, Items.COMPASS, Items.CLOCK, Items.SHEARS, Items.FISHING_ROD,
                        Items.BOOK, Items.GLASS_BOTTLE, Items.HONEY_BOTTLE, Items.PUMPKIN_PIE, Items.MUSHROOM_STEW, Items.GLOW_INK_SAC, Items.NAUTILUS_SHELL})
                    one.accept(i);
                for (Item i : BuiltInRegistries.ITEM) if (i instanceof RelicItem r && r.grade == Grade.HUSK && !r.unique) one.accept(i);
            } else {
                // Fine: a music disc, a golden apple, an enchanted book, one piece of finished gear with an enchantment, a non-unique Assiah relic.
                for (Item i : BuiltInRegistries.ITEM) if (new ItemStack(i).has(net.minecraft.core.component.DataComponents.JUKEBOX_PLAYABLE)) one.accept(i);
                one.accept(Items.GOLDEN_APPLE);
                out.add(new Gift("enchanted_book", (q, r) -> enchanted(q, r, new ItemStack(Items.BOOK))));
                for (Item i : new Item[] {Items.IRON_SWORD, Items.IRON_PICKAXE, Items.IRON_AXE, Items.IRON_SHOVEL, Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS, Items.BOW, Items.CROSSBOW,
                        Items.GOLDEN_HELMET, Items.GOLDEN_BOOTS, Items.CHAINMAIL_CHESTPLATE, Items.SHIELD, Items.TRIDENT})
                    out.add(new Gift("gear/" + BuiltInRegistries.ITEM.getKey(i).getPath(), (q, r) -> enchanted(q, r, new ItemStack(i))));
                for (RelicLoot.Relic r : RelicLoot.RELICS) if (r.grade() == Grade.ASSIAH && !r.unique()) one.accept(r.item().get());
            }
            return List.copyOf(out);
        });
    }

    private static net.minecraft.tags.TagKey<Item> tag(String name) {
        return net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, Identifier.withDefaultNamespace(name));
    }

    static ItemStack enchanted(ServerPlayer p, RandomSource r, ItemStack s) {
        return EnchantmentHelper.enchantItem(r, s, 12 + r.nextInt(19), p.registryAccess(), Optional.empty());
    }

    // ---- The rule of peace ----

    /** Who has struck whom lately, so that striking back doesn't count. */
    private static final Map<UUID, Map<UUID, Long>> STRUCK = new HashMap<>();
    static final long REMEMBERS = 20 * 60 * 5;

    static void blows(LivingIncomingDamageEvent event) {
        if (!(event.getEntity().level() instanceof ServerLevel level)) return;
        Entity by = event.getSource().getEntity();
        if (by == null || by == event.getEntity()) return;
        long now = level.getGameTime();
        if (event.getEntity() instanceof ServerPlayer p && hasHer(p)) {
            STRUCK.computeIfAbsent(p.getUUID(), k -> new HashMap<>()).put(by.getUUID(), now);
            if (kept(p).getString("sulk").filter(by.getStringUUID()::equals).isPresent()) unsulk(p);
        }
        if (by instanceof ServerPlayer p && hasHer(p) && !(event.getEntity() instanceof StoneChild)) struck(p, event.getEntity(), now);
    }

    /** They struck it. If it hadn't struck them, and isn't coming for them, she sits. */
    public static void struck(ServerPlayer p, Entity it, long now) {
        Map<UUID, Long> struck = STRUCK.getOrDefault(p.getUUID(), Map.of());
        Long when = struck.get(it.getUUID());
        if (when != null && now - when < REMEMBERS) return;
        if (it instanceof Mob m && m.getTarget() == p) return;
        CompoundTag t = kept(p);
        t.putString("sulk", it.getStringUUID());
        t.putDouble("sulkX", it.getX());
        t.putDouble("sulkY", it.getY());
        t.putDouble("sulkZ", it.getZ());
        keep(p, t);
    }

    static void unsulk(ServerPlayer p) {
        CompoundTag t = kept(p);
        t.remove("sulk");
        keep(p, t);
    }

    /** For tests: as if it struck them first. */
    public static void struckBy(ServerPlayer p, Entity it, long now) {
        STRUCK.computeIfAbsent(p.getUUID(), k -> new HashMap<>()).put(it.getUUID(), now);
    }

    /** For tests and films: her next gift now, or she goes with them if she hasn't yet. */
    public static void hurry(ServerPlayer p) {
        if (!hasHer(p)) goesWith(p, p.position().add(p.getLookAngle().multiply(1.5, 0, 1.5)));
        CompoundTag t = kept(p);
        t.putInt("wait", 0);
        t.putBoolean("walked", true);
        keep(p, t);
    }

    /** For films: a drawing of them in their pack. */
    public static void drawn(ServerPlayer p) {
        p.getInventory().add(ChildsFavor.of(p));
    }

    public static void forget(ServerPlayer p) {
        STRUCK.remove(p.getUUID());
        keep(p, new CompoundTag());
    }

    // ---- Her body ----

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) return super.hurtServer(level, source, amount);
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean canBeLeashed() {
        return false;
    }

}
