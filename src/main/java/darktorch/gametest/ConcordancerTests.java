package darktorch.gametest;

import static darktorch.gametest.FightGameTests.check;
import static darktorch.gametest.FightGameTests.done;
import static darktorch.gametest.FightGameTests.ring;
import static darktorch.gametest.FightGameTests.wound;

import darktorch.fight.Concordancer;
import darktorch.fight.Concordancer.Act;
import darktorch.fight.Concordancer.Deed;
import darktorch.fight.FightMobs;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.WritableBookContent;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/** The Concordancer: what brings him, what puts a book out, and what comes of doing what's written. */
final class ConcordancerTests {
    private ConcordancerTests() {}

    private static void to(ServerPlayer p, Vec3 at) {
        p.snapTo(at.x, at.y, at.z);
        p.setDeltaMovement(Vec3.ZERO);
        p.setOnGround(true);
    }

    /** Somebody's own book on his lectern, and no other. */
    static void book(GameTestHelper helper) {
        ring(helper, FightMobs.CONCORDANCER.get(), 18, (b, p, t) -> {
            ServerLevel level = helper.getLevel();
            to(p, b.home().add(0, 0, 5));
            BlockPos at = BlockPos.containing(b.home()).above();
            if (t == 1) level.setBlock(at, Blocks.LECTERN.defaultBlockState(), 3);
            if (t == 10) LecternBlock.tryPlaceBook(p, level, at, level.getBlockState(at), new ItemStack(Items.WRITABLE_BOOK));
            if (t == 30) {
                check(helper, b.act() == Act.ABSENT && !b.isPickable(), "there's nothing written in that one: " + b.act());
                level.setBlock(at, Blocks.AIR.defaultBlockState(), 3);
            }
            if (t == 40) level.setBlock(at, Blocks.LECTERN.defaultBlockState(), 3);
            if (t == 50) {
                ItemStack mine = new ItemStack(Items.WRITABLE_BOOK);
                mine.set(DataComponents.WRITABLE_BOOK_CONTENT, new WritableBookContent(List.of(Filterable.passThrough("I came, and I swung a sword"))));
                LecternBlock.tryPlaceBook(p, level, at, level.getBlockState(at), mine);
            }
            if (t == 70) {
                check(helper, b.act() == Act.ARRIVES && !b.isInvisible() && b.joined(p), "he comes for that: " + b.act());
                done(helper, b, p);
            }
        });
    }

    /** Three that land, and he has them. Five more in a row cost two hearts, and not ten. */
    static void blade(GameTestHelper helper) {
        int[] seen = {0, 0};
        float[] had = {0, 0};
        ring(helper, FightMobs.CONCORDANCER.get(), 18, (b, p, t) -> {
            ServerLevel level = helper.getLevel();
            to(p, b.home().add(0, 0, 6));
            if (t == 1) b.begins(level);
            if (b.act() == Act.ARRIVES || b.act() == Act.ABSENT) return;
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_SWORD));
            if (seen[0] < 3 && b.cited() == null && t % 25 == 0) {
                int was = b.notch(Deed.BLADE);
                wound(b, p, 10);
                wound(b, p, 10);
                check(helper, b.notch(Deed.BLADE) == was + 1, "one that lands is one notch, and two in a second are no more: " + was + " " + b.notch(Deed.BLADE));
                seen[0]++;
            }
            if (b.cited() == Deed.BLADE && b.act() == Act.STALKS && seen[1] == 0) {
                seen[1] = t;
                had[0] = b.left();
                p.setHealth(p.getMaxHealth());
                p.hurtTime = 0;
                for (int k = 0; k < 5; k++) {
                    b.damageCooldownTime = 0;
                    b.hurtServer(level, level.damageSources().playerAttack(p), 20);
                }
                check(helper, b.left() == had[0], "none of them lands");
                check(helper, p.getMaxHealth() - p.getHealth() < 6.5, "and they cost two hearts in all, or three when it is hard: " + p.getHealth());
                check(helper, p.getCooldowns().isOnCooldown(p.getMainHandItem()), "the sword's gone grey");
            }
            if (seen[1] > 0 && b.cited() == null) {
                check(helper, t - seen[1] > Concordancer.CITED + 60, "five seconds more of it: " + (t - seen[1]));
                check(helper, b.act() != Act.REFUTED && b.notch(Deed.BLADE) == 0, "it isn't refuted, and the book's back: " + b.act());
                done(helper, b, p);
            }
            check(helper, t < 1300, "it never came to it: " + b.act() + " " + b.cited());
        });
    }

    /** Leave it alone, and he's wrong. */
    static void refuted(GameTestHelper helper) {
        int[] seen = {0};
        ring(helper, FightMobs.CONCORDANCER.get(), 18, (b, p, t) -> {
            ServerLevel level = helper.getLevel();
            to(p, b.home().add(0, 0, 6));
            if (t == 1) b.begins(level);
            if (b.act() == Act.STALKS && seen[0] == 0) {
                b.notch(Deed.LEAP, 3);
                b.notch(Deed.SHOT, 2);
                seen[0] = 1;
            }
            if (b.cited() == Deed.LEAP) seen[0] = 2;
            if (b.act() == Act.REFUTED) {
                check(helper, seen[0] == 2 && b.notch(Deed.LEAP) == 0 && b.notch(Deed.SHOT) == 1, "that one's back, and the other half back: " + b.notch(Deed.LEAP) + " " + b.notch(Deed.SHOT));
                done(helper, b, p);
            }
            check(helper, t < 900, "he was never wrong: " + b.act() + " " + b.cited());
        });
    }

    /** What's grey isn't used, and isn't used up; and trying it is known. */
    static void meal(GameTestHelper helper) {
        boolean[] seen = {false};
        ring(helper, FightMobs.CONCORDANCER.get(), 18, (b, p, t) -> {
            ServerLevel level = helper.getLevel();
            to(p, b.home().add(0, 0, 6));
            if (t == 1) b.begins(level);
            if (b.act() == Act.STALKS && b.cited() == null && !seen[0]) {
                p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.GOLDEN_APPLE, 3));
                b.notch(Deed.MEAL, 3);
                seen[0] = true;
            }
            if (b.cited() == Deed.MEAL && b.act() == Act.STALKS && b.since() > 2) {
                p.hurtTime = 0;
                p.gameMode.useItem(p, level, p.getMainHandItem(), InteractionHand.MAIN_HAND);
                check(helper, !p.isUsingItem() && p.getMainHandItem().getCount() == 3, "it can't be eaten");
                check(helper, p.hurtTime > 0, "and he knows they tried");
                done(helper, b, p);
            }
            check(helper, t < 600, "it never came to it: " + b.act() + " " + b.cited());
        });
    }

    /** Three blows at its foot, and it's over on him. */
    static void shelf(GameTestHelper helper) {
        ring(helper, FightMobs.CONCORDANCER.get(), 18, (b, p, t) -> {
            ServerLevel level = helper.getLevel();
            to(p, b.home().add(-7.5, 0, 9));
            if (t == 1) b.begins(level);
            if (t < Concordancer.ARRIVE + 10) return;
            BlockPos foot = BlockPos.containing(b.home()).offset(-6, 0, 9);
            if (t == Concordancer.ARRIVE + 10) {
                check(helper, b.standing() == 12, "all of them stand: " + b.standing());
                for (int k = 0; k < 3; k++) NeoForge.EVENT_BUS.post(new PlayerInteractEvent.LeftClickBlock(p, foot, Direction.WEST, PlayerInteractEvent.LeftClickBlock.Action.START));
                check(helper, b.standing() == 11 && level.getBlockState(foot).isAir(), "one is going over: " + b.standing());
            }
            if (b.act() != Act.PINNED) b.snapTo(b.home().x - 3, b.home().y, b.home().z + 9.5);
            if (t == Concordancer.ARRIVE + 25) {
                check(helper, b.act() == Act.PINNED, "it has him under it: " + b.act());
                done(helper, b, p);
            }
        });
    }

    /** Two of a row, one after the other, on whoever's between them. */
    static void falls(GameTestHelper helper) {
        int[] seen = {0};
        ring(helper, FightMobs.CONCORDANCER.get(), 18, (b, p, t) -> {
            ServerLevel level = helper.getLevel();
            to(p, b.home().add(3, 0, 9.5));
            if (t == 1) b.begins(level);
            if (t < Concordancer.ARRIVE + 10) return;
            if (seen[0] == 0) {
                p.hurtTime = 0;
                b.does("LEANS");
                seen[0] = 1;
            }
            if (b.standing() == 11 || p.hurtTime == 0 && b.standing() == 12) p.hurtTime = 0;
            if (seen[0] == 1 && b.act() == Act.STALKS) {
                check(helper, b.standing() == 10, "a row of two is down: " + b.standing());
                check(helper, p.getLastDamageSource() != null && p.getLastDamageSource().is(darktorch.fight.Fight.CRUSH), "and it was on them: " + p.getLastDamageSource());
                done(helper, b, p);
            }
            check(helper, t < 500, "it never went over: " + b.act());
        });
    }
}
