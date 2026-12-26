package darktorch.fight;

import com.mojang.serialization.Codec;
import darktorch.DarkTorchMod;
import darktorch.abyss.Abyss;
import darktorch.abyss.AbyssLight;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.Netzach;
import darktorch.abyss.Slabs;
import java.util.function.Supplier;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.entity.player.PlayerWakeUpEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * Somebody who has lost a leg to Atalanta: there's no running on the other until they've rested at a camp, or slept a night, or died. Everybody
 * can see that it's gone.
 */
public final class Lame {
    private Lame() {}

    /** How long they've to keep still for it. */
    public static final int RESTS = 200;
    private static final double CAMP = 14;

    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, DarkTorchMod.MODID);
    private static final Supplier<AttachmentType<Boolean>> LAME = ATTACHMENTS.register("lame", () -> AttachmentType.builder(() -> false)
            .serialize(Codec.BOOL.fieldOf("lame"), b -> b).sync(ByteBufCodecs.BOOL.cast()).build());
    /** How long they've been still at a camp, and where. */
    private record Still(Vec3 at, int ticks) {}

    private static final java.util.Map<Player, Still> STILL = new java.util.WeakHashMap<>();

    static void register(IEventBus modBus, IEventBus gameBus) {
        ATTACHMENTS.register(modBus);
        gameBus.addListener((PlayerTickEvent.Post e) -> {
            if (!is(e.getEntity()) || e.getEntity().getAbilities().instabuild) return;
            // A player's own game decides whether they run, so this is asked on both sides.
            e.getEntity().setSprinting(false);
            if (e.getEntity() instanceof ServerPlayer p) rests(p);
        });
        gameBus.addListener((PlayerWakeUpEvent e) -> {
            if (e.getEntity() instanceof ServerPlayer p && is(p) && !e.wakeImmediately() && !e.updateLevel()) mends(p);
        });
    }

    public static boolean is(Player p) {
        return p.getExistingData(LAME.get()).orElse(false);
    }

    public static void lames(ServerPlayer p) {
        p.setData(LAME.get(), true);
        STILL.remove(p);
        p.setSprinting(false);
        p.sendOverlayMessage(Component.translatable("message.darktorch.lame"));
    }

    public static void mends(ServerPlayer p) {
        p.setData(LAME.get(), false);
        STILL.remove(p);
        p.sendOverlayMessage(Component.translatable("message.darktorch.lame.mends"));
        p.level().sendParticles(ParticleTypes.HAPPY_VILLAGER, p.getX(), p.getY() + 0.4, p.getZ(), 10, 0.25, 0.3, 0.25, 0);
        p.level().playSound(null, p.blockPosition(), SoundEvents.BONE_MEAL_USE, SoundSource.PLAYERS, 0.9f, 0.8f);
    }

    private static void rests(ServerPlayer p) {
        Still s = STILL.get(p);
        if (s == null || s.at.distanceToSqr(p.position()) > 0.25) {
            STILL.put(p, new Still(p.position(), 0));
            return;
        }
        int n = s.ticks + 1;
        // Where they are is only looked at now and then.
        if (n % 20 == 0 && !camped(p)) n = 0;
        if (n == 20) p.sendOverlayMessage(Component.translatable("message.darktorch.lame.rests"));
        STILL.put(p, new Still(s.at, n));
        if (n >= RESTS) mends(p);
    }

    /** Whether they're at a camp of any floor's. */
    static boolean camped(ServerPlayer p) {
        ServerLevel level = p.level();
        if (level.dimension() != Abyss.LEVEL) return false;
        if (Netzach.bower(level, p.position()) != null) return true;
        int slab = Slabs.slabAt((long) Math.floor(p.getX()), (long) Math.floor(p.getZ()));
        return Lairs.about(AbyssLight.map(level), slab, p.position(), CAMP, CAMP).stream()
                .anyMatch(i -> i.kind() == AbyssMap.Kind.CAMP && Math.hypot(i.x() - p.getX(), i.z() - p.getZ()) < CAMP && Math.abs(i.y() - p.getY()) < CAMP);
    }
}
