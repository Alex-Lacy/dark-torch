package darktorch.client.fight;

import darktorch.client.DistantProxyAnimations;
import darktorch.client.DistantProxyModel;
import darktorch.fight.DistantProxy;
import darktorch.fight.DistantProxy.Act;
import net.minecraft.util.Mth;

/** What was in the Astrologer: which movement goes with what it's doing, and the two lines out of its hands. */
final class ProxyBody {
    private ProxyBody() {}

    /** Its look has to be known of before the game asks what shapes there are. */
    static void load() {}

    private static final String GLOW = "white_concrete", TILE = "darktorch:abyss/polished_sagestone", STONE = "darktorch:abyss/sagestone";

    static final Played.Look<DistantProxy> LOOK = new Played.Look<DistantProxy>("chokmah/distant_proxy", DistantProxyModel::createBodyLayer).sized(0.9375, 0.5)
            .stands(DistantProxyAnimations.STANDS, DistantProxyAnimations.WALKS, 1).strides(2.56)
            .on(Act.RISES, DistantProxyAnimations.RISES, DistantProxy.RISE, 4.5).on(Act.TIDE, DistantProxyAnimations.TIDE, DistantProxy.TIDE, 5.5).on(Act.EBB, DistantProxyAnimations.EBB, DistantProxy.EBB, 2)
            .on(Act.THROWS, DistantProxyAnimations.THROWS, DistantProxy.THROW, 1.8).on(Act.LOBS, DistantProxyAnimations.LOBS, DistantProxy.LOB, 1.3).on(Act.HANDS, DistantProxyAnimations.HANDS, DistantProxy.SWEEP, 1.5)
            .on(Act.STAMPS, DistantProxyAnimations.STAMPS, DistantProxy.STAMP, 1.5).on(Act.HUNGERS, DistantProxyAnimations.HUNGERS).on(Act.LADEN, DistantProxyAnimations.LADEN).on(Act.KNEELS, DistantProxyAnimations.KNEELS)
            .on(Act.FOLDS, DistantProxyAnimations.FOLDS, DistantProxy.FOLD, 2)
            .reads((e, s) -> {
                s.more[0] = e.out();
                s.more[1] = e.pull();
                s.more[2] = Mth.clamp(1 - e.shine(), 0, 1);
                // How far over its brightest, while it flares.
                s.more[4] = Mth.clamp(e.shine() - 1, 0, 1);
                s.more[3] = e.cracked();
                // It's only hurt when it shows it.
                if (e.act() != Act.LADEN) s.hasRedOverlay = false;
                // It shines except while it is laden.
                s.lightCoords = DragonBody.lit(s.lightCoords, Math.round(Mth.lerp(Mth.clamp(e.shine(), 0, 1), 6, 15)));
            }).skins(DistantProxyLayer::skin).layer(DistantProxyLayer::new);

    static void prop(Rig r, FightRenderers.PropState s) {
        if (s.kind.equals("star")) {
            // They go by at arm's length here, so they're smaller, and there's no haze round them to hide it behind.
            AstrologerBody.star(r, s, 0.7f);
            return;
        }
        if (s.kind.equals("rubble")) {
            // A tile of the chart, or a lump of the dome.
            double w = 0.9 - s.state * 0.2;
            r.push().move(0, 0.4, 0).turn(s.age * 13 + s.yaw).nod(s.age * 19).round(s.state == 0 ? TILE : STONE, w, s.state == 0 ? 0.5 : w, w).pop();
            return;
        }
        if (s.kind.equals("wave")) {
            // What the ebb sends out, as wide as it has got: 3 blocks to begin with, and half a block more a tick.
            double out = 3 + s.age * 0.5, w = out * Math.tan(Math.toRadians(3.75)) + 0.01;
            int a = (int) Mth.clamp((18 - out) * 60, 0, 200);
            r.bright(true);
            for (int k = 0; k < 48; k++) r.push().turn(k * 7.5f).tint(a / 3 << 24 | 0xC8CCD4).box(GLOW, -w, 0, out - 0.45, w, 0.5, out - 0.1).tint(a << 24 | 0xF4F6FF).box(GLOW, -w, 0, out - 0.1, w, 0.55, out).pop();
            r.plain();
            return;
        }
        if (!s.kind.equals("line")) {
            AstrologerBody.prop(r, s);
            return;
        }
        // It comes from the hand it's held out in: his right is level, and his left points down.
        boolean down = s.count < 0, bites = (s.state & 1024) != 0;
        double run = (s.state & 1023) / 8.0, high = down ? 0.35 : 1.4, w = bites ? 0.07 : 0.035;
        r.bright(true).turn(-s.bossYaw - (down ? -90 : 90)).tint(down ? bites ? 0xFF7FB2FF : 0xE088B4F0 : bites ? 0xFFF2F2EE : 0xE0D8D8D8);
        if (down) r.push().move(0, 0.9, 0.55).nod(33).box(GLOW, -w, -w, 0, w, w, 1).pop();
        r.box(GLOW, -w, high - w, down ? 1.35 : 0.7, w, high + w, run);
        // The low one lights the floor under it, so there's no taking one for the other.
        if (down) r.tint(bites ? 0x705090FF : 0x305090FF).box(GLOW, -0.35, 0.02, 1.35, 0.35, 0.04, run);
        if (bites) r.tint(down ? 0x385090FF : 0x38C8CCD4).box(GLOW, -w * 3, high - w * 3, down ? 1.35 : 0.7, w * 3, high + w * 3, run);
        r.plain();
    }
}
