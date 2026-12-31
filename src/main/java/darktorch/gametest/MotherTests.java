package darktorch.gametest;

import static darktorch.gametest.FightGameTests.check;
import static darktorch.gametest.FightGameTests.done;
import static darktorch.gametest.FightGameTests.ring;

import darktorch.fight.FightMobs;
import darktorch.fight.Prop;
import darktorch.fight.WeepingMother;
import darktorch.fight.WeepingMother.Act;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** What the Weeping Mother's fight stands on: what stops an arrow and what doesn't, and how many have to come home. */
final class MotherTests {
    private MotherTests() {}

    private interface Each {
        void tick(WeepingMother m, ServerPlayer p, int since);
    }

    private static void bowl(GameTestHelper helper, Each each) {
        ring(helper, FightMobs.WEEPING_MOTHER.get(), 32, (m, p, t) -> {
            if (t == 2) {
                m.begins(helper.getLevel());
                m.still();
            }
            if (t >= 2) each.tick(m, p, t - 2);
        });
    }

    private static void to(ServerPlayer p, Vec3 at) {
        p.snapTo(at.x, at.y, at.z);
        p.setDeltaMovement(Vec3.ZERO);
        p.setOnGround(true);
    }

    static void breaks(GameTestHelper helper) {
        bowl(helper, (m, p, t) -> {
            to(p, m.position().add(0, 0, 28));
            if (t == 1 || t == 40) m.shoot(helper.getLevel(), false, 2);
            if (t == 30) check(helper, m.cracks(2) == 1, "one arrow should crack it: " + m.cracks(2));
            if (t < 70) return;
            check(helper, m.cracks(2) == 2, "and a second break it: " + m.cracks(2));
            done(helper, m, p);
        });
    }

    static void roof(GameTestHelper helper) {
        bowl(helper, (m, p, t) -> {
            ServerLevel level = helper.getLevel();
            to(p, m.position().add(0, 0, 28));
            BlockPos over = m.child(1) == null ? null : m.child(1).blockPosition().above(3);
            if (t == 1 || t == 40) {
                over = m.child(1).blockPosition().above(3);
                level.setBlock(over, Blocks.COBBLESTONE.defaultBlockState(), 3);
                var put = new net.neoforged.neoforge.event.level.BlockEvent.EntityPlaceEvent(net.neoforged.neoforge.common.util.BlockSnapshot.create(level.dimension(), level, over), Blocks.AIR.defaultBlockState(), p);
                net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(put);
                check(helper, !put.isCanceled(), "somebody should be able to put a block down in her bowl");
                m.shoot(level, t == 40, 1);
            }
            if (t == 30) check(helper, m.cracks(1) == 0 && level.isEmptyBlock(over), "the block should take a plumb shot, and go");
            if (t < 70) return;
            check(helper, m.cracks(1) == 2, "a heavy one goes through it: " + m.cracks(1));
            done(helper, m, p);
        });
    }

    static void shield(GameTestHelper helper) {
        bowl(helper, (m, p, t) -> {
            Prop c = m.child(3);
            to(p, c.position().add(0.6, 0, 0));
            p.setXRot(-85);
            if (t == 0) p.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
            if (!p.isUsingItem()) p.startUsingItem(InteractionHand.OFF_HAND);
            if (t == 15) m.shoot(helper.getLevel(), false, 3);
            if (t < 45) return;
            check(helper, m.cracks(3) == 0, "the child should be whole");
            check(helper, p.getHealth() >= p.getMaxHealth(), "and nobody hurt: " + p.getHealth());
            done(helper, m, p);
        });
    }

    static void seven(GameTestHelper helper) {
        int[] up = {0};
        bowl(helper, (m, p, t) -> {
            to(p, m.position().add(0, 0, 28));
            if (t == 1) m.does("HOME_7");
            if (t == 5) m.does("BREAK_REST");
            if (t == 0) {
                // Whoever else's test this is may have had it.
                darktorch.relic.RelicRegister.of(helper.getLevel()).lost(darktorch.relic.Relics.MOTHERS_TEAR.get());
            }
            if (t == 3) check(helper, m.tear() != null && m.tear().getBbHeight() < 1.2, "with seven home it should be small: " + (m.tear() == null ? "none" : m.tear().getBbHeight()));
            if (m.act() == Act.SWEET && !m.isRemoved()) {
                if (++up[0] < 50) return;
                check(helper, m.given() && !m.sweet(), "seven home should be enough, and not make the water sweet");
                check(helper, !helper.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(m.position(), m.position()).inflate(20)).isEmpty(), "her Tear should have fallen, or what's there in its place");
                done(helper, m, p);
            }
            check(helper, t < 300, "it never ended: " + m.act());
        });
    }

    /** All fourteen, and it's known who brought the last of them, and only the first time. */
    static void fourteen(GameTestHelper helper) {
        java.util.UUID other = java.util.UUID.randomUUID();
        bowl(helper, (m, p, t) -> {
            to(p, m.position().add(0, 0, 28));
            if (t == 1) {
                // Somebody else sets nine of them there, and this one the rest.
                for (int k = 0; k < 13; k++) m.seats(k < 9 ? other : p.getUUID(), k);
                m.does("BRING");
            }
            if (m.act() != Act.YOUNGEST && t < 250) return;
            check(helper, m.act() == Act.YOUNGEST, "the last should be waiting to be fetched: " + m.act());
            var level = helper.getLevel();
            check(helper, WeepingMother.first(level) == null, "nobody has brought them all yet");
            m.mended(3, true);
            m.seats(p.getUUID(), 13);
            check(helper, m.homes() == 14, "all of them should be home: " + m.homes());
            check(helper, m.earned(p.getUUID()) == null && WeepingMother.first(level) == null, "with one mended nobody has earned it");
            m.mended(3, false);
            m.seats(p.getUUID(), 13);
            check(helper, other.equals(m.earned(p.getUUID())) && other.equals(WeepingMother.first(level)), "it should be whoever set the most, not the last: " + WeepingMother.first(level));
            for (int k = 7; k < 9; k++) m.seats(p.getUUID(), k);
            check(helper, p.getUUID().equals(m.earned(p.getUUID())), "of two alike, whoever set the last");
            check(helper, other.equals(WeepingMother.first(level)), "and whoever was first should stay so");
            done(helper, m, p);
        });
    }

    static void one(GameTestHelper helper) {
        bowl(helper, (m, p, t) -> {
            to(p, m.position().add(0, 0, 28));
            if (t == 1) m.does("HOME_1");
            if (t == 5) m.does("BREAK_REST");
            if (t < 250) return;
            check(helper, !m.given() && m.act() == Act.WEEPS, "with one home she weeps on: " + m.act());
            done(helper, m, p);
        });
    }

    static void carried(GameTestHelper helper) {
        bowl(helper, (m, p, t) -> {
            Vec3 o = m.position();
            if (t == 0) return;
            if (t == 1) {
                to(p, m.child(4).position().add(0.8, 0, 0));
                p.interactOn(m.child(4), InteractionHand.MAIN_HAND, Vec3.ZERO);
                double pace = p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED);
                check(helper, pace < 0.08, "somebody carrying should be slowed: " + pace);
            }
            if (t == 20) check(helper, m.child(4).distanceTo(p) < 2, "it should be on their shoulder");
            if (t == 25) to(p, o.add(0, 1, 4));
            if (t < 30) return;
            check(helper, m.homes() == 1 && p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED) > 0.09, "it should be in her lap, and they free of it: " + m.homes());
            check(helper, helper.getLevel().getBlockState(BlockPos.containing(o.add(0, 0, 4))).isSolid(), "there's nothing to stand on");
            done(helper, m, p);
        });
    }
}
