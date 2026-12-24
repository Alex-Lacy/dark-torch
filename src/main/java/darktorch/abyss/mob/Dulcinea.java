package darktorch.abyss.mob;

import darktorch.abyss.Lashes;
import darktorch.abyss.Moon;
import darktorch.abyss.Yesod;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * A country girl winnowing grain by a bright Moon. Don Quixote was told she was the lady Dulcinea under a spell, and that it would take 3,300
 * lashes to lift it. Each player sees her as she is for them. What she says and who has paid is in {@link Lashes}.
 */
public class Dulcinea extends PathfinderMob {
    /** How long she stops work to say something. */
    public static final int SPEAKS = 64;
    private static final byte SPEAK = 90;
    /** The tick she last began to speak, on either side. */
    public int spoke = -1000;
    /** The tick she last answered somebody. Holding use asks five times a second. */
    public int answered = -1000;

    public Dulcinea(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        setPersistenceRequired();
    }

    /** She's only in her field while the Moon is bright. Out of Yesod she's always there. */
    public boolean out() {
        if (!Yesod.here(level(), blockPosition())) return true;
        int phase = Moon.phase(Yesod.time(level()));
        return phase == Moon.FULL || phase == 1 || phase == 7;
    }

    public void speak() {
        spoke = tickCount;
        level().broadcastEntityEvent(this, SPEAK);
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == SPEAK) spoke = tickCount;
        else super.handleEntityEvent(id);
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (!out()) return;
        Player p = level.getNearestPlayer(this, 7);
        if (p == null) return;
        if (tickCount - spoke < SPEAKS) getLookControl().setLookAt(p, 10, 20);
        if (tickCount % 20 == 0 && p instanceof ServerPlayer s) Lashes.met(s, this);
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND || !out()) return InteractionResult.PASS;
        if (player instanceof ServerPlayer p && tickCount - answered >= SPEAKS / 2) {
            answered = tickCount;
            Lashes.asked(p, this);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean isInvisible() {
        return super.isInvisible() || !out();
    }

    @Override
    public boolean isPickable() {
        return super.isPickable() && out();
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
