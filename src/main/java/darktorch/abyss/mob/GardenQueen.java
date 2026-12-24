package darktorch.abyss.mob;

import darktorch.abyss.Netzach;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/** Half of her is always somewhere else. She stands in the Bower, and the dead lie still near her. What she says is in {@link Netzach}. */
public class GardenQueen extends PathfinderMob {
    /** What she does besides stand there, and for how many ticks. */
    public enum Act {
        SPEAK(72), GIVE(52), STILL(48);

        public final int lasts;

        Act(int lasts) {
            this.lasts = lasts;
        }
    }

    private static final byte FIRST = 90;
    /** When the fruit leaves her hand. */
    private static final int HANDS_OVER = 21;
    /** What she's doing and the tick she began, on either side. */
    public @Nullable Act act;
    public int began;
    private final Map<UUID, Integer> giving = new HashMap<>();

    public GardenQueen(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        setPersistenceRequired();
    }

    /** Whatever she does, she does to its end, but a gift comes before anything. */
    public void does(Act what) {
        if (level().isClientSide() || what != Act.GIVE && act != null && tickCount - began < act.lasts) return;
        act = what;
        began = tickCount;
        level().broadcastEntityEvent(this, (byte) (FIRST + what.ordinal()));
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id >= FIRST && id < FIRST + Act.values().length) {
            act = Act.values()[id - FIRST];
            began = tickCount;
        } else super.handleEntityEvent(id);
    }

    /** Holds a pomegranate out to someone, who has it as it leaves her hand. */
    public void give(Player p) {
        if (giving.putIfAbsent(p.getUUID(), tickCount + HANDS_OVER) == null) does(Act.GIVE);
    }

    /** She's rooted: only her head follows you. */
    @Override
    protected BodyRotationControl createBodyControl() {
        return new BodyRotationControl(this) {
            @Override
            public void clientTick() {}
        };
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        giving.entrySet().removeIf(g -> {
            if (tickCount < g.getValue()) return false;
            if (level.getPlayerByUUID(g.getKey()) instanceof ServerPlayer p) Netzach.handed(p, this);
            return true;
        });
        Player p = level.getNearestPlayer(this, 12);
        if (p != null) getLookControl().setLookAt(p, 4, 20);
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand == InteractionHand.MAIN_HAND && player instanceof ServerPlayer p) Netzach.asked(p, this);
        return hand == InteractionHand.MAIN_HAND ? InteractionResult.SUCCESS : InteractionResult.PASS;
    }

    @Override
    public boolean isInvulnerableTo(ServerLevel level, DamageSource source) {
        return !source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY);
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void doPush(Entity other) {}

    @Override
    public boolean canBeLeashed() {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }
}
