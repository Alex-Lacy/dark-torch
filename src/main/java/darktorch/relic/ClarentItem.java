package darktorch.relic;

import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;

/**
 * Clarent (abyss-relics.md 27.7): Briah, held, unique, a sword a little above netherite. It eats what it kills: each
 * kill is a soul, players and bosses many. At 100 souls it stirs and strikes harder at bosses and crowned heads; at 1,000
 * it wakes, and once a minute one blow sweeps out to 8 blocks. It rewards being stolen by murder: taken from the body of
 * someone its new holder killed, it keeps every soul; come by any other way, it is asleep at nothing. A real day without
 * a kill costs it a tenth of its souls.
 *
 * <p>It wants treason: every 20 minutes it is held, it names a death (the nearest boss, else the nearest crowned head,
 * else the player who has stood longest beside its holder), and gives that holder 10 minutes. Given that death it gains
 * ten times the souls; refused three times, it loses a stage. It never names a player its holder could not harm. It
 * speaks in fixed lines, in the hotbar; speaking through Raziel's code is a later, optional step.
 *
 * <p>PROVISIONAL numbers, not yet confirmed by AL or Balance: 50 souls a player or boss, 100 and 1,000, +30%, 8 blocks,
 * a minute, a tenth a day, a want every 20 minutes, 10 minutes to give it, 64 blocks to look, three refusals.
 */
public final class ClarentItem extends RelicItem {
    public static final int STIRRING = 100, AWAKE = 1000, GREAT = 50, SWEEP = 8, SWEEP_EVERY = 1200;
    public static final float CROWNED = 1.3f;
    public static final int WANT_EVERY = 24_000, WANT_FOR = 12_000, LOOK = 64, REFUSALS = 3;
    static final String WANT = "darktorch_clarent_want", WANT_UNTIL = "darktorch_clarent_want_until", NEXT_WANT = "darktorch_clarent_next_want", REFUSED = "darktorch_clarent_refused";
    /** How long each other player has stood beside each holder, in seconds. */
    private static final java.util.Map<UUID, java.util.Map<UUID, Integer>> BESIDE = new java.util.HashMap<>();
    static final String SWEPT = "darktorch_clarent_swept";

    ClarentItem(Properties properties) {
        super(properties, Grade.BRIAH, true);
    }

    /** Whose it is, who murdered its last holder (if anyone did), and when it last fed. */
    public record Hold(UUID holder, java.util.Optional<UUID> murderer, long fed) {
        static final com.mojang.serialization.Codec<Hold> CODEC = com.mojang.serialization.codecs.RecordCodecBuilder.create(i -> i.group(
                UUIDUtil.CODEC.fieldOf("holder").forGetter(Hold::holder), UUIDUtil.CODEC.optionalFieldOf("murderer").forGetter(Hold::murderer),
                com.mojang.serialization.Codec.LONG.fieldOf("fed").forGetter(Hold::fed)).apply(i, Hold::new));
    }

    public static int souls(ItemStack stack) {
        return stack.getOrDefault(Relics.SOULS.get(), 0);
    }

    static int stage(int souls) {
        return souls >= AWAKE ? 2 : souls >= STIRRING ? 1 : 0;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> out, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, out, flag);
        out.accept(Component.translatable("item.darktorch.clarent.stage." + stage(souls(stack)), souls(stack)).withStyle(ChatFormatting.DARK_RED));
    }

    /** Whoever comes to hold it: it remembers a murder, and forgets everything else. Hunger is reckoned here too. */
    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity holder, EquipmentSlot slot) {
        if (!(holder instanceof ServerPlayer p) || (level.getGameTime() + p.getId()) % 20 != 0) return;
        long now = System.currentTimeMillis();
        Hold hold = stack.get(Relics.HOLD.get());
        if (hold == null || !hold.holder().equals(p.getUUID())) {
            boolean murdered = hold != null && hold.murderer().map(p.getUUID()::equals).orElse(false);
            if (!murdered) stack.set(Relics.SOULS.get(), 0);
            else p.sendSystemMessage(Component.translatable("message.darktorch.clarent.murder").withStyle(ChatFormatting.DARK_RED), true);
            stack.set(Relics.HOLD.get(), new Hold(p.getUUID(), java.util.Optional.empty(), now));
            return;
        }
        long days = (now - hold.fed()) / 86_400_000L;
        if (days > 0) {
            int souls = souls(stack);
            for (long d = 0; d < days; d++) souls -= souls / 10;
            stack.set(Relics.SOULS.get(), souls);
            stack.set(Relics.HOLD.get(), new Hold(hold.holder(), hold.murderer(), hold.fed() + days * 86_400_000L));
        }
        if (p.getMainHandItem() == stack || p.getOffhandItem() == stack) want(p, stack);
    }

    // ---- Treason ----

    /** Once a second while held: count who stands beside, name a death when it's time, and count a refusal when it lapses. */
    static void want(ServerPlayer p, ItemStack stack) {
        ServerLevel level = p.level();
        long now = level.getGameTime();
        var beside = BESIDE.computeIfAbsent(p.getUUID(), u -> new java.util.HashMap<>());
        for (ServerPlayer o : level.players()) if (o != p && o.distanceTo(p) <= 16) beside.merge(o.getUUID(), 1, Integer::sum);
        var data = p.getPersistentData();
        if (data.contains(WANT)) {
            if (data.getLongOr(WANT_UNTIL, 0L) > now) return;
            data.remove(WANT);
            int refused = data.getIntOr(REFUSED, 0) + 1;
            if (refused >= REFUSALS) {
                refused = 0;
                int souls = souls(stack);
                stack.set(Relics.SOULS.get(), souls >= AWAKE ? STIRRING : 0);
                say(p, "lessened");
            } else say(p, "refused");
            data.putInt(REFUSED, refused);
            data.putLong(NEXT_WANT, now + WANT_EVERY);
            return;
        }
        if (data.getLongOr(NEXT_WANT, 0L) == 0L) data.putLong(NEXT_WANT, now + WANT_EVERY);
        if (data.getLongOr(NEXT_WANT, 0L) > now) return;
        LivingEntity mark = choose(p, beside);
        data.putLong(NEXT_WANT, now + WANT_EVERY);
        if (mark == null) return;
        name(p, mark);
    }

    /** Names a death and gives the holder 10 minutes. */
    public static void name(ServerPlayer p, LivingEntity mark) {
        p.getPersistentData().putString(WANT, mark.getUUID().toString());
        p.getPersistentData().putLong(WANT_UNTIL, p.level().getGameTime() + WANT_FOR);
        p.sendSystemMessage(Component.translatable("message.darktorch.clarent.wants", mark.getDisplayName()).withStyle(ChatFormatting.DARK_RED, ChatFormatting.ITALIC), true);
        mark.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.GLOWING, 100, 0, false, false), p);
    }

    /** The floor's boss, else the nearest crowned head, else whoever has stood beside you longest. */
    @org.jspecify.annotations.Nullable
    static LivingEntity choose(ServerPlayer p, java.util.Map<UUID, Integer> beside) {
        var near = p.level().getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(LOOK), e -> e != p && e.isAlive() && (!(e instanceof Player o) || p.canHarmPlayer(o)));
        near.sort(java.util.Comparator.comparingDouble(e -> e.distanceToSqr(p)));
        for (LivingEntity e : near) if (great(e)) return e;
        for (LivingEntity e : near) if (crowned(e)) return e;
        UUID longest = null;
        int most = 0;
        for (var en : beside.entrySet()) if (en.getValue() > most) {
            most = en.getValue();
            longest = en.getKey();
        }
        if (longest != null && p.level().getPlayerByUUID(longest) instanceof ServerPlayer o && o.isAlive() && p.canHarmPlayer(o)) return o;
        return null;
    }

    static void say(ServerPlayer p, String line) {
        p.sendSystemMessage(Component.translatable("message.darktorch.clarent." + line).withStyle(ChatFormatting.DARK_RED, ChatFormatting.ITALIC), true);
    }

    /** Fed by each kill of its blade. */
    static void killed(LivingDeathEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer p) || event.getSource().getDirectEntity() != p) return;
        ItemStack stack = p.getMainHandItem();
        if (!stack.is(Relics.CLARENT.get())) return;
        LivingEntity dead = event.getEntity();
        int gain = dead instanceof Player || great(dead) ? GREAT : 1;
        boolean wanted = dead.getUUID().toString().equals(p.getPersistentData().getStringOr(WANT, ""));
        if (wanted) {
            gain *= 10;
            p.getPersistentData().remove(WANT);
            p.getPersistentData().putInt(REFUSED, 0);
            say(p, "given");
        } else if (p.getRandom().nextInt(8) == 0) say(p, "fed");
        int was = souls(stack), now = was + gain;
        feed(p, stack, now);
        if (stage(now) > stage(was)) {
            p.sendSystemMessage(Component.translatable("message.darktorch.clarent.stage." + stage(now)).withStyle(ChatFormatting.DARK_RED, ChatFormatting.ITALIC), true);
            p.level().playSound(null, p.blockPosition(), SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 1f, 0.5f);
        }
    }

    /** Sets its souls and marks it fed now. */
    public static void feed(ServerPlayer p, ItemStack stack, int souls) {
        stack.set(Relics.SOULS.get(), souls);
        stack.set(Relics.HOLD.get(), new Hold(p.getUUID(), java.util.Optional.empty(), System.currentTimeMillis()));
    }

    /** A boss, near enough: something with a great deal of health. */
    /** Bosses, by name (the darktorch:bosses tag): not anything with a lot of health, or twenty iron golems would wake it. */
    public static final net.minecraft.tags.TagKey<net.minecraft.world.entity.EntityType<?>> BOSSES =
            net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ENTITY_TYPE, darktorch.DarkTorchMod.id("bosses"));

    public static boolean great(LivingEntity e) {
        return e.getType().builtInRegistryHolder().is(BOSSES);
    }

    /** A boss, or anything as big as one (100 health or more): what the Soot Jar can't hold and the Gauntlet won't challenge. */
    public static boolean huge(LivingEntity e) {
        return great(e) || e.getMaxHealth() >= 100;
    }

    /** Wearing a crown: anything on the head whose name says so. */
    static boolean crowned(LivingEntity e) {
        ItemStack head = e.getItemBySlot(EquipmentSlot.HEAD);
        return !head.isEmpty() && net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(head.getItem()).getPath().contains("crown");
    }

    /** Stirring, it bites harder at bosses and the crowned. Awake, once a minute a blow sweeps out to 8 blocks. */
    static void hit(LivingDamageEvent.Pre event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer p) || event.getSource().getDirectEntity() != p) return;
        ItemStack stack = p.getMainHandItem();
        if (!stack.is(Relics.CLARENT.get())) return;
        int stage = stage(souls(stack));
        LivingEntity e = event.getEntity();
        if (stage >= 1 && (great(e) || crowned(e))) event.setNewDamage(event.getNewDamage() * CROWNED);
        if (stage < 2) return;
        long now = p.level().getGameTime();
        if (p.getPersistentData().getLongOr(SWEPT, 0L) > now) return;
        p.getPersistentData().putLong(SWEPT, now + SWEEP_EVERY);
        sweep(p, e, event.getNewDamage());
    }

    /** One pale arc, 8 blocks out in front. */
    static void sweep(ServerPlayer p, LivingEntity first, float damage) {
        ServerLevel level = p.level();
        Vec3 look = p.getViewVector(1).multiply(1, 0, 1).normalize();
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(SWEEP, 2, SWEEP), x -> x != p && x != first && x.isAlive())) {
            Vec3 to = e.position().subtract(p.position()).multiply(1, 0, 1);
            if (to.length() > SWEEP || to.normalize().dot(look) < 0.5) continue;
            if (e instanceof Player other && !p.canHarmPlayer(other)) continue;
            e.hurtServer(level, p.damageSources().playerAttack(p), damage * 0.75f);
        }
        for (int k = -6; k <= 6; k++) {
            Vec3 d = look.yRot(k * 0.09f).scale(SWEEP);
            level.sendParticles(ParticleTypes.SWEEP_ATTACK, p.getX() + d.x, p.getY() + 1, p.getZ() + d.z, 1, 0, 0, 0, 0);
        }
        level.playSound(null, p.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.5f, 0.6f);
    }

    /** Its holder murdered: the sword on their body remembers who did it. */
    static void dropped(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer dead) || !(event.getSource().getEntity() instanceof ServerPlayer killer) || killer == dead) return;
        for (ItemEntity drop : event.getDrops()) {
            ItemStack s = drop.getItem();
            if (!s.is(Relics.CLARENT.get())) continue;
            Hold h = s.get(Relics.HOLD.get());
            s.set(Relics.HOLD.get(), new Hold(dead.getUUID(), java.util.Optional.of(killer.getUUID()), h == null ? System.currentTimeMillis() : h.fed()));
        }
    }

    /** When the server stops: nothing of this world is carried into the next one. */
    static void forgetWorld() {
        BESIDE.clear();
    }
}
