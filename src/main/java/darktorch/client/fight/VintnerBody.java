package darktorch.client.fight;

import darktorch.client.LordOfTheVintageAnimations;
import darktorch.client.LordOfTheVintageModel;
import darktorch.client.RevellerAnimations;
import darktorch.client.RevellerModel;
import darktorch.fight.Reveller;
import darktorch.fight.Vintner;
import darktorch.fight.Vintner.Act;
import net.minecraft.util.Mth;

/** The Lord of the Vintage and his guests, and what's round them. */
final class VintnerBody {
    private VintnerBody() {}

    private static final String CLAY = "terracotta", WOOD = "darktorch:abyss/stripped_laurelwood_log", WINE = "darktorch:abyss/wine", BRONZE = "cut_copper", GOLD = "gold_block";
    /** How far down it goes in his cup, in the units he's drawn in. */
    private static final float WINE_FALLS = 5;

    static final Played.Look<Vintner> LOOK = new Played.Look<Vintner>("netzach/lord_of_the_vintage", LordOfTheVintageModel::createBodyLayer).sized(1, 1.2)
            .stands(LordOfTheVintageAnimations.IDLE, LordOfTheVintageAnimations.WALK, 1).dies(LordOfTheVintageAnimations.DEATH, 40)
            .on(Act.POURS, LordOfTheVintageAnimations.TOAST_GUEST, 0, 0.3, 6, 0.75, 10, 1.7, Vintner.POUR, 2.5).on(Act.DANCES, LordOfTheVintageAnimations.TOAST_DANCE, 0, 0.3, 12, 1, 20, 1.9, 80, 4.3)
            .on(Act.WAKES, LordOfTheVintageAnimations.TOAST_DEAD, 0, 0.3, 8, 1, 14, 2, Vintner.WAKE, 2.6, 36, 3.5).on(Act.LOW, LordOfTheVintageAnimations.HOOK_LOW, Vintner.LOW, 0.9)
            .on(Act.HIGH, LordOfTheVintageAnimations.HOOK_HIGH, Vintner.HIGH, 1.1).on(Act.CALLS, LordOfTheVintageAnimations.CALL).on(Act.NODS, LordOfTheVintageAnimations.NOD).on(Act.CHANGES, LordOfTheVintageAnimations.CHANGE)
            .on(Act.STAMPS, LordOfTheVintageAnimations.TREAD, Vintner.STAMP, 1.2).on(Act.ROWS, LordOfTheVintageAnimations.TREAD_ROW, Vintner.ROW, 1.2).on(Act.DIPS, LordOfTheVintageAnimations.DIP, Vintner.DIP, 1.5)
            .on(Act.BEAMS, LordOfTheVintageAnimations.BEAM, Vintner.BEAM, 2.5).on(Act.DOWN, LordOfTheVintageAnimations.DOWNED, Vintner.OPEN, 6).on(Act.LIES, LordOfTheVintageAnimations.FALL)
            .on(Act.GETS_UP, LordOfTheVintageAnimations.RISE).on(Act.BURNS, LordOfTheVintageAnimations.LIE).reads(VintnerBody::read).shape((p, s) -> {
                // A band of his cup for each quarter of what's in it, and the wine goes down with them.
                for (int k = 0; k < 4; k++) p.apply("band_" + k).visible = s.more[0] > k + 0.5f;
                p.apply("wine").visible = s.more[0] > 0.1f;
                p.apply("wine").y += (1 - Math.min(1, s.more[0] / 4)) * WINE_FALLS;
                p.apply("sandal_left").visible = p.apply("sandal_right").visible = s.form == 0;
            });

    private static final String[] CLOTHS = {"white", "red", "green", "yellow", "purple"};

    static final Played.Look<Reveller> GUEST = new Played.Look<Reveller>("netzach/reveller", RevellerModel::createBodyLayer).sized(1, 0.5).dull()
            .stands(RevellerAnimations.IDLE, RevellerAnimations.MOVE, 1.4).on(Reveller.Act.DANCES, RevellerAnimations.DANCE).on(Reveller.Act.RINGS, RevellerAnimations.DANCE)
            .on(Reveller.Act.CARRIES, RevellerAnimations.CARRY).on(Reveller.Act.SWINGS, RevellerAnimations.SWING, Reveller.SWING, 0.7).on(Reveller.Act.LIES, RevellerAnimations.LIE)
            .on(Reveller.Act.RISES, RevellerAnimations.RISE, Reveller.RISE, 1).reads(VintnerBody::guest).shape((p, s) -> {
                int kind = (int) s.more[1];
                boolean carries = s.is(Reveller.Act.CARRIES);
                for (int k = 0; k < CLOTHS.length; k++) p.apply("cloth_" + CLOTHS[k]).visible = p.apply("skirt_" + CLOTHS[k]).visible = k == kind;
                p.apply("mask_laughs").visible = kind % 2 == 0;
                p.apply("mask_weeps").visible = kind % 2 != 0;
                p.apply("jug").visible = carries;
                p.apply("staff").visible = !carries;
            });

    static void read(Vintner e, FightState s) {
        s.more[0] = e.cup();
        s.more[1] = (float) Math.min(1, e.getDeltaMovement().horizontalDistance() * 12);
    }

    // ---- The Lord ----

    static void guest(Reveller e, FightState s) {
        s.more[0] = (float) Math.min(1, e.getDeltaMovement().horizontalDistance() * 9);
        s.more[1] = e.getId() % 5;
    }

    static void prop(Rig r, FightRenderers.PropState s) {
        switch (s.kind) {
            case "cup" -> {
                if (s.state == 1) r.move(0, 0.4, 0).lean(180);
                r.stand(CLAY, 0.24, 0.05, 0.24).push().move(0, 0.04, 0).stand(CLAY, 0.09, 0.14, 0.09).pop().push().move(0, 0.16, 0).stand(CLAY, 0.34, 0.24, 0.34);
                if (s.state == 0) r.move(0, 0.24, 0).stand(WINE, 0.27, 0.012, 0.27);
                r.pop();
            }
            case "pool" -> {
                float w = Math.min(1, s.since / 8);
                double wide = s.wide * w;
                r.tint(0xE0FFFFFF);
                for (int k = 0; k < 4; k++) r.push().turn(k * 45).box(WINE, -wide / 2, 0, -wide * 0.28, wide / 2, 0.03 + k * 0.004, wide * 0.28).pop();
                r.plain();
            }
            case "wine" -> r.turn(s.since * 20).round(WINE, 0.5, 0.5, 0.5).nod(45).round(WINE, 0.4, 0.4, 0.4);
            case "rope" -> {
                if (s.state != 0) r.push().move(0, 0.4, 0).lean(34).stand("hay_block_side", 0.16, 1.6, 0.16).pop();
                else r.stand("hay_block_side", 0.16, 7, 0.16).push().move(0, 1.1, 0).stand("red_wool", 0.24, 0.3, 0.24).pop();
                r.stand(BRONZE, 0.5, 0.12, 0.5).push().move(0, 0.1, 0).lean(90).round("iron_block", 0.12, 0.44, 0.12).pop();
            }
            case "beam" -> {
                // The press, hung over half of his hall, and its stone.
                float down = s.state == 0 ? 1 - Mth.clamp(s.since / 40, 0, 1) : Mth.clamp(s.since / 3, 0, 1);
                // It starts up there: nothing has let it go yet.
                if (s.state == 0 && s.since > s.age - 1) down = 0;
                r.push().move(0, 5.6 - 5.5 * down, 0);
                r.box(WOOD, -6.8, 0, -0.9, 6.8, 1.5, 0.9).box(WOOD, -6.4, 0.1, -2.2, 6.4, 0.9, -1.1).box(WOOD, -6.4, 0.1, 1.1, 6.4, 0.9, 2.2);
                for (int k = -2; k < 3; k++) r.push().move(k * 2.8, -0.02, 0).box(BRONZE, -0.2, 0, -2.3, 0.2, 1.6, 2.3).pop();
                r.push().move(0, -0.5, 0).box("darktorch:abyss/polished_travertine", -6.2, 0, -2.4, 6.2, 0.55, 2.4).pop();
                r.pop();
            }
            case "flame" -> {
                if (s.state != 0) for (int k = 0; k < 3; k++) r.push().move(k * 0.35 - 0.35, 0.1, 0).turn(k * 60).bright(true).sheet("fire_0", 0.9, s.state == 2 ? 1.5 : 0.8).pop();
                else r.push().move(0, 0.5, 0).turn(s.age * 3).tint(0xA0FFD070).bright(true).round(GOLD, 0.16, 0.16, 0.16).pop();
            }
        }
    }
}
