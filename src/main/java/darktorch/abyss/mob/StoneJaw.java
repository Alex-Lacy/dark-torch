package darktorch.abyss.mob;

import net.minecraft.world.entity.EntityEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.EvokerFangs;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** A Hierophant's stone jaw: it comes up out of the floor open, and shuts. It hurts as an evoker's fangs do, and when they do. */
public class StoneJaw extends EvokerFangs {
    private static final byte BITES = 4;
    private int wait, since = -1;

    public StoneJaw(EntityType<? extends StoneJaw> type, Level level) {
        super(type, level);
    }

    StoneJaw(Level level, double x, double y, double z, float turn, int wait, LivingEntity by) {
        this(TiferetMobs.STONE_JAW.get(), level);
        this.wait = wait;
        setOwner(by);
        setYRot(turn * (180 / (float) Math.PI));
        setPos(x, y, z);
    }

    @Override
    public void tick() {
        if (!level().isClientSide() && wait > 0) wait--;
        else super.tick();
    }

    @Override
    public void handleEntityEvent(@EntityEvent.Value byte id) {
        super.handleEntityEvent(id);
        if (id == BITES) since = tickCount;
    }

    /** Ticks since it began to come up, on the client; below 0 before that. */
    public float biting(float partial) { return since < 0 ? -1 : tickCount - since + partial; }

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        super.addAdditionalSaveData(out);
        out.putInt("Wait", wait);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        super.readAdditionalSaveData(in);
        wait = in.getIntOr("Wait", 0);
    }
}
