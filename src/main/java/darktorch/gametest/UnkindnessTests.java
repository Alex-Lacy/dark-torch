package darktorch.gametest;

import static darktorch.gametest.FightGameTests.check;
import static darktorch.gametest.FightGameTests.done;
import static darktorch.gametest.FightGameTests.ring;

import darktorch.abyss.Bodies;
import darktorch.fight.FightMobs;
import darktorch.fight.Prop;
import darktorch.fight.Unkindness;
import darktorch.fight.Unkindness.Act;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** The Unkindness: into one body after another, off with a piece when there's none, and nothing left to wear in the end. */
final class UnkindnessTests {
    private UnkindnessTests() {}

    private static void to(ServerPlayer p, Vec3 at) {
        p.snapTo(at.x, at.y, at.z);
        p.setDeltaMovement(Vec3.ZERO);
        p.setOnGround(true);
    }

    private static List<Mob> bodies(ServerLevel level, Unkindness b) {
        return level.getEntitiesOfClass(Mob.class, b.getBoundingBox().inflate(40), m -> Bodies.of(m) != null && m.isAlive());
    }

    private static Mob host(ServerLevel level, Unkindness b) {
        return b.host() != null && level.getEntity(b.host()) instanceof Mob m && m.isAlive() ? m : null;
    }

    private static void starts(ServerLevel level, Unkindness b) {
        b.begins(level);
        for (Mob m : bodies(level, b)) m.addTag(Bodies.ANYWHERE);
    }

    private static void kills(ServerLevel level, Mob m, ServerPlayer p) {
        m.damageCooldownTime = 0;
        m.hurtServer(level, level.damageSources().playerAttack(p), 1000);
    }

    private static void swats(ServerLevel level, Prop bird, ServerPlayer p) {
        bird.hurtServer(level, level.damageSources().playerAttack(p), 12);
    }

    /** Killed, it goes into the next one and is as strong again. */
    static void next(GameTestHelper helper) {
        Mob[] was = {null};
        ring(helper, FightMobs.UNKINDNESS.get(), 24, (b, p, t) -> {
            ServerLevel level = helper.getLevel();
            to(p, p.position());
            if (t == 1) starts(level, b);
            Mob m = host(level, b);
            if (was[0] == null && b.act() == Act.WEARS && m != null && Bodies.of(m).does() == Bodies.Does.WALKS) {
                check(helper, b.alive() == 7 && Bodies.of(m).ridden() && m.getMaxHealth() > 30, "seven of them make it stronger: " + b.alive() + " " + m.getMaxHealth());
                was[0] = m;
                kills(level, m, p);
            }
            if (was[0] != null && b.act() == Act.WEARS && m != null && m != was[0]) {
                check(helper, Bodies.of(m).ridden() && b.alive() == 7 && !Unkindness.piece(m), "it's in another whole one, and there are never more than seven: " + b.alive());
                done(helper, b, p);
            }
            check(helper, t < 900, "it never got into another: " + b.act());
        });
    }

    /** Never more than two in two seconds, and each that's gone is a seventh of what it adds. */
    static void two(GameTestHelper helper) {
        ring(helper, FightMobs.UNKINDNESS.get(), 24, (b, p, t) -> {
            ServerLevel level = helper.getLevel();
            to(p, p.position());
            if (t == 1) {
                starts(level, b);
                for (Prop q : b.flock()) swats(level, q, p);
                check(helper, b.alive() == 5, "two and no more: " + b.alive());
            }
            if (t == 50) {
                for (Prop q : b.flock()) swats(level, q, p);
                check(helper, b.alive() == 3 || b.act() != Act.CROSSES, "and two again: " + b.alive());
                done(helper, b, p);
            }
        });
    }

    private static void burns(ServerLevel level, ServerPlayer p, Mob m, int t) {
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.FLINT_AND_STEEL));
        if (t % 4 == 0) p.interactOn(m, InteractionHand.MAIN_HAND, Vec3.ZERO);
    }

    /** With nothing else about, off with a piece; more than three won't let it burn, and three can't help it. */
    static void piece(GameTestHelper helper) {
        int[] seen = {0, 0};
        ring(helper, FightMobs.UNKINDNESS.get(), 30, (b, p, t) -> {
            ServerLevel level = helper.getLevel();
            if (t == 1) starts(level, b);
            Mob m = host(level, b);
            to(p, p.position());
            if (seen[0] == 0 && b.act() == Act.WEARS && m != null && Bodies.of(m).does() == Bodies.Does.WALKS) {
                for (Mob o : bodies(level, b)) if (o != m) o.discard();
                kills(level, m, p);
                seen[0] = 1;
            }
            // Of what it was wearing only the piece is to be left.
            if (seen[0] >= 2) for (Mob o : bodies(level, b)) if (!Unkindness.piece(o)) o.discard();
            Mob piece = b.piece() != null && level.getEntity(b.piece()) instanceof Mob q && q.isAlive() ? q : null;
            if (seen[0] == 1 && b.act() == Act.CARRIES) seen[0] = 2;
            if (seen[0] == 2 && b.act() == Act.CIRCLES && piece != null) {
                check(helper, piece.getMaxHealth() < 13 && Unkindness.piece(piece), "a third of what it was: " + piece.getMaxHealth());
                to(p, piece.position().add(1.5, 0, 0));
                burns(level, p, piece, t);
            }
            if (seen[0] == 2 && b.act() == Act.SNATCHES) seen[0] = 3;
            if (seen[0] == 3 && b.act() == Act.CARRIES) {
                check(helper, piece != null, "it was off before it burned");
                seen[0] = 4;
            }
            if (seen[0] >= 2 && b.alive() > (seen[0] < 4 ? 5 : 3)) for (Prop q : b.flock()) swats(level, q, p);
            if (seen[0] == 4 && b.alive() <= 3 && piece != null && Bodies.of(piece).does() == Bodies.Does.LIES) {
                to(p, piece.position().add(1.5, 0, 0));
                burns(level, p, piece, t);
                if (piece.isRemoved()) seen[0] = 5;
            }
            if (b.act() == Act.TEARS) {
                check(helper, seen[0] >= 4, "it was over too soon: " + seen[0]);
                seen[1]++;
            }
            if (seen[1] > 0 && b.isRemoved()) {
                check(helper, !level.getEntitiesOfClass(ItemEntity.class, b.getBoundingBox().inflate(12)).isEmpty(), "it leaves something");
                done(helper, b, p);
            }
            check(helper, t < 1400, "it never came to it: " + seen[0] + " " + b.act() + " " + b.alive());
        });
    }

    /** The ball goes through where somebody stood, and not through where they've gone. */
    static void stoops(GameTestHelper helper) {
        int[] seen = {0};
        ring(helper, FightMobs.UNKINDNESS.get(), 30, (b, p, t) -> {
            ServerLevel level = helper.getLevel();
            if (t == 1) starts(level, b);
            Mob m = host(level, b);
            to(p, p.position());
            if (seen[0] == 0 && b.act() == Act.WEARS && m != null) {
                for (Mob o : bodies(level, b)) o.discard();
                seen[0] = 1;
            }
            Mob piece = b.piece() != null && level.getEntity(b.piece()) instanceof Mob q ? q : null;
            if (piece == null) return;
            if (b.act() == Act.STOOPS && b.since() == 2) {
                to(p, piece.position().add(3, 0, 3));
                p.hurtTime = 0;
                seen[0]++;
            }
            if (b.act() == Act.STOOPS && seen[0] == 3 && b.since() == Unkindness.LOCK + 2) to(p, p.position().add(6, 0, -6));
            if (b.act() == Act.CIRCLES && b.since() == 1 && seen[0] == 2) check(helper, p.hurtTime > 0 || p.getLastDamageSource() != null, "it went through them");
            if (b.act() == Act.STOOPS && seen[0] == 3) check(helper, p.hurtTime == 0, "and here there was nobody");
            if (seen[0] == 3 && b.act() != Act.STOOPS) done(helper, b, p);
            check(helper, t < 1000, "it never came down twice: " + seen[0] + " " + b.act());
        });
    }

    /** Two come out and round behind. */
    static void eyes(GameTestHelper helper) {
        int[] seen = {0};
        ring(helper, FightMobs.UNKINDNESS.get(), 24, (b, p, t) -> {
            ServerLevel level = helper.getLevel();
            if (t == 1) starts(level, b);
            Mob m = host(level, b);
            if (m == null) return;
            to(p, m.position().add(0, 0, 9));
            if (seen[0] == 0 && b.act() == Act.WEARS && Bodies.of(m).does() == Bodies.Does.WALKS) {
                b.does("OPENS");
                p.hurtTime = 0;
                seen[0] = 1;
            }
            if (b.act() == Act.PECKS) {
                if (seen[0] == 1) check(helper, b.flock().size() == 2 && b.alive() == 7, "two of them are out: " + b.flock().size());
                seen[0] = Math.max(seen[0], p.hurtTime > 0 ? 3 : 2);
            }
            if (seen[0] >= 2 && b.act() == Act.WEARS) {
                check(helper, seen[0] == 3, "they should have struck");
                check(helper, b.flock().isEmpty() && b.alive() == 7, "and gone back in: " + b.flock().size());
                done(helper, b, p);
            }
            check(helper, t < 800, "it never came to it: " + seen[0] + " " + b.act());
        });
    }

    /** Up where no body can follow, it's birds; and down again, they let go. */
    static void aloft(GameTestHelper helper) {
        int[] seen = {0};
        ring(helper, FightMobs.UNKINDNESS.get(), 24, (b, p, t) -> {
            ServerLevel level = helper.getLevel();
            Vec3 o = helper.absoluteVec(new Vec3(1.5, 1, 1.5)), top = o.add(6, 5, 6);
            if (t == 1) {
                starts(level, b);
                for (int y = 0; y < 5; y++) level.setBlock(BlockPos.containing(o.add(6, y, 6)), Blocks.STONE.defaultBlockState(), 3);
            }
            to(p, seen[0] < 2 ? top : o.add(3, 0, 3));
            if (b.act() == Act.MOBS && seen[0] == 0) seen[0] = 1;
            if (seen[0] == 1 && b.flock().stream().filter(q -> q.state() == Unkindness.CLINGS).count() >= 5) {
                check(helper, bodies(level, b).stream().noneMatch(m -> Bodies.of(m).ridden()), "the body it dropped should be only a body");
                seen[0] = 2;
            }
            if (seen[0] == 2 && b.act() != Act.MOBS) {
                check(helper, b.act() == Act.CROSSES, "it goes back into something: " + b.act());
                done(helper, b, p);
            }
            check(helper, t < 1000, "it never came to it: " + seen[0] + " " + b.act() + " at " + b.position().subtract(o) + ", them at " + p.position().subtract(o) + " on the ground " + p.onGround() + ", bodies " + bodies(level, b).stream().map(m -> m.position().subtract(o) + " ground " + m.onGround() + " no mind " + m.isNoAi()).toList());
        });
    }
}
