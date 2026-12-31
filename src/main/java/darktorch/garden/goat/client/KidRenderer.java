package darktorch.garden.goat.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import darktorch.DarkTorchMod;
import darktorch.client.GoatKidAnimations;
import darktorch.client.GoatKidModel;
import darktorch.abyss.Abyss;
import darktorch.abyss.AbyssMap;
import darktorch.abyss.Moon;
import darktorch.abyss.Slabs;
import darktorch.abyss.Yesod;
import darktorch.garden.goat.Flourish;
import darktorch.garden.goat.GoatRecord;
import darktorch.garden.goat.Kid;
import darktorch.garden.goat.Mark;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Draws a goat: its body, its owner's colours, and up to four marks. A mark whose art isn't here yet is simply not drawn. */
final class KidRenderer extends MobRenderer<Kid, KidRenderer.State, KidRenderer.Body> {
    static final ModelLayerLocation LAYER = new ModelLayerLocation(DarkTorchMod.id("garden_goat_kid"), "main");
    private static final String SKINS = "textures/entity/garden/goat/garden_goat_kid";
    /** The model is a block high to the crown. */
    private static final float SCALE = 0.9f;
    /** What it turns over about, in blocks off the ground. */
    private static final float MIDDLE = 0.45f;
    /** Ticks into their coming in at which its horns are seen. */
    private static final int THROUGH = 26;
    /** Degrees a third eye turns to either side, and up and down. */
    private static final float EYE_TURNS = 40;
    private static final String[] BANDS = {"_band_front", "_band_middle", "_band_back"};

    static final class State extends LivingEntityRenderState {
        Kid.Act act = Kid.Act.IDLE;
        /** Ticks into it. */
        float into;
        /** What it was doing before, how far that had got, and which way whoever's looking is from its front, in radians. */
        Kid.Act before = Kid.Act.IDLE;
        float beforeInto, looker;
        /** Where its owner is from its eyes, as a head would turn to them, in radians. */
        float ownerYaw, ownerPitch;
        boolean owned;
        final Map<Mark.Place, Mark> worn = new EnumMap<>(Mark.Place.class);
        final int[] bands = new int[3];
        boolean old;
        /** How far through a hop, or below nought, and how far through the air. */
        float hop, aloft, flubbing;
        int style, flub;
        double sunk;
        boolean ladenHorns, ladenEyes, belled, bare;
        /** The shape and length of its own horns, or below nought until they've come in. */
        int horns = -1, hornLength, reach, golds;
        /** How far its buds lean to each shape. */
        final float[] leans = new float[GoatRecord.KINDS];
        @Nullable Flourish trick;
        /** The one mark that swells, and whether there's a light in its third eye. */
        @Nullable Mark flares;
        boolean glints;
        /** The colours of its beads, and the phase of the Moon it's under. */
        int[] beads = {};
        int moon;
    }

    private final Identifier skin, old;
    private final @Nullable Identifier glow, oldGlow;
    private final @Nullable Identifier[] bands = new Identifier[3];
    /** The Moon in its eye, lit and shining, for each of its phases. */
    private final @Nullable Identifier[] moons = new Identifier[8], moonGlows = new Identifier[8];
    /** A model for each bead, that draws nothing else: every bead has a colour of its own. */
    private final Body[] beads = new Body[Kid.THREAD];
    private final Map<Mark, Identifier> over = new EnumMap<>(Mark.class), glows = new EnumMap<>(Mark.class);

    KidRenderer(EntityRendererProvider.Context context) {
        super(context, new Body(context.bakeLayer(LAYER)), 0.3f);
        ResourceManager all = context.getResourceManager();
        skin = DarkTorchMod.id(SKINS + ".png");
        old = is(all, "_old") instanceof Identifier i ? i : skin;
        for (int k = 0; k < 3; k++) bands[k] = is(all, BANDS[k]);
        for (Mark m : Mark.values()) {
            String name = "_" + m.getSerializedName();
            if (is(all, name) instanceof Identifier i) over.put(m, i);
            if (is(all, name + "_glow") instanceof Identifier i) glows.put(m, i);
        }
        for (int k = 0; k < moons.length; k++) {
            moons[k] = is(all, "_yesod_" + k);
            moonGlows[k] = is(all, "_yesod_" + k + "_glow");
        }
        for (int k = 0; k < beads.length; k++) {
            beads[k] = new Body(context.bakeLayer(LAYER));
            beads[k].onlyBead(k + 1);
        }
        glow = is(all, "_glow");
        oldGlow = is(all, "_old_glow");
        addLayer(new RenderLayer<>(this) {
            @Override
            public void submit(PoseStack pose, SubmitNodeCollector to, int light, State s, float yRot, float xRot) {
                if (s.isInvisible) return;
                for (Mark m : s.worn.values()) if (over.get(m) instanceof Identifier i) to.order(1).submitModel(getParentModel(), s, pose, RenderTypes.entityTranslucent(i), light, OverlayTexture.NO_OVERLAY, s.outlineColor);
                if (s.worn.containsValue(Mark.YESOD)) {
                    if (moons[s.moon] != null) to.order(1).submitModel(getParentModel(), s, pose, RenderTypes.entityTranslucent(moons[s.moon]), light, OverlayTexture.NO_OVERLAY, s.outlineColor);
                    if (moonGlows[s.moon] != null) to.order(4).submitModel(getParentModel(), s, pose, RenderTypes.entityTranslucentEmissive(moonGlows[s.moon]), light, OverlayTexture.NO_OVERLAY, s.outlineColor);
                }
                if (!s.old) for (int k = 0; k < Math.min(beads.length, s.beads.length); k++) to.order(1).submitModel(beads[k], s, pose, RenderTypes.entityCutout(skin), light, OverlayTexture.NO_OVERLAY, 0xFF000000 | s.beads[k], null, s.outlineColor);
                if (!s.old && !s.belled && !s.bare) for (int k = 0; k < 3; k++) if (bands[k] != null) to.order(2).submitModel(getParentModel(), s, pose, RenderTypes.entityTranslucent(bands[k]), light, OverlayTexture.NO_OVERLAY, 0xFF000000 | s.bands[k], null, s.outlineColor);
                Identifier eyes = s.old && oldGlow != null ? oldGlow : glow;
                if (eyes != null) to.order(3).submitModel(getParentModel(), s, pose, RenderTypes.entityTranslucentEmissive(eyes), light, OverlayTexture.NO_OVERLAY, s.outlineColor);
                for (Mark m : s.worn.values()) if (glows.get(m) instanceof Identifier i) to.order(4).submitModel(getParentModel(), s, pose, RenderTypes.entityTranslucentEmissive(i), light, OverlayTexture.NO_OVERLAY, s.outlineColor);
            }
        });
    }

    private static @Nullable Identifier is(ResourceManager all, String name) {
        Identifier id = DarkTorchMod.id(SKINS + name + ".png");
        return all.getResource(id).isPresent() ? id : null;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    protected AABB getBoundingBoxForCulling(Kid e, float partial) {
        return super.getBoundingBoxForCulling(e, partial).inflate(1);
    }

    @Override
    public void extractRenderState(Kid e, State s, float partial) {
        super.extractRenderState(e, s, partial);
        s.act = e.playing();
        s.into = Math.max(0, e.tickCount - e.since() + partial);
        s.before = e.before();
        s.beforeInto = e.beforeFor() + partial;
        var eye = net.minecraft.client.Minecraft.getInstance().gameRenderer.mainCamera().position();
        s.looker = (float) Mth.atan2(-(eye.x - e.getX()), eye.z - e.getZ()) - e.getYRot() * Mth.DEG_TO_RAD;
        s.owned = e.seenOwner() != null;
        if (e.seenOwner() instanceof net.minecraft.world.entity.Entity o) {
            Vec3 to = o.getEyePosition(partial).subtract(e.getEyePosition(partial));
            s.ownerYaw = (float) Mth.atan2(-to.x, to.z) - s.bodyRot * Mth.DEG_TO_RAD;
            s.ownerPitch = (float) -Mth.atan2(to.y, Math.sqrt(to.x * to.x + to.z * to.z));
        }
        s.worn.clear();
        for (Mark.Place p : Mark.Place.values()) if (e.worn(p) instanceof Mark m) s.worn.put(p, m);
        for (int k = 0; k < 3; k++) s.bands[k] = e.band(k);
        s.old = e.old();
        s.hop = e.through(partial);
        s.aloft = e.aloft(partial);
        s.flubbing = e.flubbing(partial);
        s.style = e.hopStyle();
        s.flub = e.flub();
        s.trick = e.trick();
        s.flares = e.flaring();
        s.glints = e.glints();
        s.ladenHorns = e.ladenHorns();
        s.ladenEyes = e.ladenEyes();
        s.belled = e.belled();
        s.bare = e.bare();
        s.horns = e.hornsSet() ? e.horns() : -1;
        s.hornLength = Math.max(1, e.hornLength());
        // They break through some way into that, and what's at their feet comes after.
        if (s.act == Kid.Act.HORNS_COME_IN && s.into < THROUGH) s.horns = -1;
        s.reach = s.golds = 0;
        for (int k = 1; k < GoatRecord.KINDS && s.act != Kid.Act.HORNS_COME_IN; k++) {
            if (e.canBeSure(k)) s.reach |= 1 << k - 1;
            if (e.sure(k)) s.golds |= 1 << k - 1;
        }
        for (int k = 0; k < s.leans.length; k++) s.leans[k] = e.leans(k, partial);
        s.sunk = e.sunk(partial);
        s.beads = e.beads();
        s.moon = s.worn.containsValue(Mark.YESOD) ? moon(e) : 0;
    }

    /** On Yesod its own Moon, and anywhere else whichever that world has. */
    private static int moon(Kid e) {
        if (e.level().dimension() == Abyss.LEVEL && Slabs.slabAt((long) Math.floor(e.getX()), (long) Math.floor(e.getZ())) == AbyssMap.YESOD) return Moon.phase(Yesod.time(e.level()));
        return e.level().environmentAttributes().getValue(net.minecraft.world.attribute.EnvironmentAttributes.MOON_PHASE, e.position()).index();
    }

    @Override
    public Identifier getTextureLocation(State s) {
        return s.old ? old : skin;
    }

    @Override
    public Vec3 getRenderOffset(State s) {
        return super.getRenderOffset(s).subtract(0, s.sunk, 0);
    }

    @Override
    protected void scale(State s, PoseStack pose) {
        pose.scale(SCALE, SCALE, SCALE);
    }

    @Override
    protected void setupRotations(State s, PoseStack pose, float bodyRot, float scale) {
        super.setupRotations(s, pose, bodyRot, scale);
        // Once round in the air, as a corkscrew.
        if (s.hop >= 0 && s.style == 4) pose.rotate(Axis.YP.rotationDegrees(360 * Mth.smoothstep(s.aloft)));
        if (s.hop >= 0 && s.trick != null) {
            float u = s.aloft, turned = Mth.smoothstep(u);
            // About its middle, not its feet.
            pose.translate(0, MIDDLE, 0);
            switch (s.trick) {
                case BACKFLIP -> pose.rotate(Axis.XP.rotationDegrees(360 * turned));
                case SPIN -> pose.rotate(Axis.YP.rotationDegrees(360 * turned));
                // Nose down once it's over the top, and level again as it lands.
                case DIVE -> pose.rotate(Axis.XP.rotationDegrees(-75 * Mth.sin(Mth.PI * Mth.clamp((u - 0.3f) / 0.7f, 0, 1))));
                case FLOAT -> pose.rotate(Axis.ZP.rotationDegrees(9 * Mth.sin(u * Mth.TWO_PI)));
                default -> {}
            }
            pose.translate(0, -MIDDLE, 0);
        }
        if (s.flubbing < 0) return;
        if (s.flub == 3) {
            // Rocks from side to side on its feet, less and less.
            float left = Mth.clamp(1 - s.flubbing / 16, 0, 1);
            pose.rotate(Axis.ZP.rotationDegrees(Mth.sin(s.flubbing * 0.9f) * 16 * left));
        }
    }

    /** Every movement by its name, whichever of them there are. */
    static final class Body extends GoatKidModel {
        private final Map<Kid.Act, KeyframeAnimation> acts = new EnumMap<>(Kid.Act.class), aged = new EnumMap<>(Kid.Act.class);
        private static final String[] EYES = {"mark_dizzy_left", "mark_dizzy_right"};
        private final KeyframeAnimation idle, pronk, tuck, held;
        /** The one bead it draws, or nought if it draws the goat. */
        private int only;
        private final Map<String, ModelPart> named = new HashMap<>();
        private final Map<Mark, List<ModelPart>> marks = new EnumMap<>(Mark.class);

        Body(ModelPart root) {
            super(root);
            idle = GoatKidAnimations.IDLE.bake(root);
            pronk = GoatKidAnimations.PRONK.bake(root);
            tuck = find("TUCK") instanceof AnimationDefinition d ? d.bake(root) : pronk;
            held = find("HELD_POSE") instanceof AnimationDefinition d ? d.bake(root) : pronk;
            for (Kid.Act a : Kid.Act.values()) if (a != Kid.Act.IDLE && find(a.name()) instanceof AnimationDefinition d) acts.put(a, d.bake(root));
            for (Kid.Act a : Kid.Act.values()) if (find(a.name() + "_OLD") instanceof AnimationDefinition d) aged.put(a, d.bake(root));
            var parts = root.createPartLookup();
            root.visit(new PoseStack(), (pose, path, index, cube) -> {
                for (String n : path.split("/")) if (parts.apply(n) instanceof ModelPart p) named.put(n, p);
            });
            for (Mark m : Mark.values()) {
                List<ModelPart> of = marks.computeIfAbsent(m, k -> new ArrayList<>());
                String name = "mark_" + m.getSerializedName();
                named.forEach((n, p) -> {
                    if (n.equals(name) || n.startsWith(name + "_")) of.add(p);
                });
            }
        }

        private static @Nullable AnimationDefinition find(String name) {
            try {
                return (AnimationDefinition) GoatKidAnimations.class.getField(name).get(null);
            } catch (ReflectiveOperationException e) {
                return null;
            }
        }

        /** Draws nothing of the whole goat but one of its beads. */
        void onlyBead(int n) {
            only = n;
            root().skipDraw = true;
            named.forEach((name, p) -> p.skipDraw = !name.equals("bead_" + n));
        }

        /** Whichever of its movements an old goat has its own way of, that. */
        private @Nullable KeyframeAnimation does(State s, Kid.Act act) {
            return s.old && aged.get(act) instanceof KeyframeAnimation a ? a : acts.get(act);
        }

        private void shows(String part, boolean is) {
            if (named.get(part) instanceof ModelPart p) p.visible = is;
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            super.setupAnim(state);
            if (!(state instanceof State s)) return;
            moves(s);
            watches(s);
        }

        /** The third eye stays on its owner, as far round as it goes, wherever the head has got to. */
        private void watches(State s) {
            if (!s.owned || !s.worn.containsValue(Mark.CHOKMAH) || !(named.get("head") instanceof ModelPart head)) return;
            float yaw = Mth.clamp(Mth.wrapDegrees((s.ownerYaw - head.yRot) * Mth.RAD_TO_DEG), -EYE_TURNS, EYE_TURNS) * Mth.DEG_TO_RAD, pitch = Mth.clamp(Mth.wrapDegrees((s.ownerPitch - head.xRot) * Mth.RAD_TO_DEG), -EYE_TURNS, EYE_TURNS) * Mth.DEG_TO_RAD;
            for (ModelPart p : marks.get(Mark.CHOKMAH)) {
                p.yRot += yaw;
                p.xRot += pitch;
                // Out a little as it turns, or its edge would go into the brow.
                p.z -= 1.6f * Math.max(Math.abs(Mth.sin(yaw)), Math.abs(Mth.sin(pitch)));
            }
        }

        private void moves(State s) {
            wears(s);
            if (s.hop >= 0 && s.hop < 1 && s.act != Kid.Act.SLIDE) {
                (s.trick == Flourish.BACKFLIP || s.trick == Flourish.DIVE ? tuck : s.trick == Flourish.POSE ? held : pronk).apply((long) (s.hop * 1000), 1);
                // Its head stays as it was, on whoever's looking, while the rest of it goes round.
                if (s.trick == Flourish.SPIN && named.get("head") instanceof ModelPart head) {
                    float in = Mth.clamp(Math.min(s.aloft, 1 - s.aloft) * 6, 0, 1);
                    head.yRot += Mth.wrapDegrees((s.looker * Mth.RAD_TO_DEG + 360 * Mth.smoothstep(s.aloft))) * Mth.DEG_TO_RAD * in;
                }
                return;
            }
            if (named.get("head") instanceof ModelPart head) head.yRot += s.yRot * Mth.DEG_TO_RAD;
            KeyframeAnimation does = s.act == Kid.Act.IDLE ? null : does(s, s.act);
            // What goes on and on comes in gently. The rest begin and end as it stands.
            KeyframeAnimation did = s.before == s.act ? null : does(s, s.before);
            boolean cut = did != null && s.before.ticks > 0 && s.beforeInto < s.before.ticks;
            float much = does == null ? 0 : s.act.ticks > 0 && !cut ? 1 : Mth.clamp(s.into / 5, 0, 1);
            // One thing breaking in on another before it's over: the first fades as the second comes in.
            if (much < 1 && cut) did.apply((long) (s.beforeInto * 50), 1 - much);
            else if (much < 1) (s.old && aged.get(Kid.Act.IDLE) instanceof KeyframeAnimation a ? a : idle).apply((long) (s.ageInTicks * 50), 1 - much);
            if (much > 0) does.apply((long) (s.into * 50), much);
            if ((s.act == Kid.Act.SHAKE_HEAD || s.act == Kid.Act.TILT && does == null) && named.get("head") instanceof ModelPart head) head.yRot += Mth.sin(s.into * 0.8f) * 0.6f * Mth.clamp((Kid.Act.SHAKE_HEAD.ticks - s.into) / 8, 0, 1);
            if (s.act == Kid.Act.FLARE) {
                float swell = 1 + 0.3f * Mth.sin(Mth.PI * Mth.clamp(s.into / Kid.Act.FLARE.ticks, 0, 1));
                for (Mark m : s.worn.values()) if (s.flares == null || s.flares == m) for (ModelPart p : marks.get(m)) {
                    p.xScale *= swell;
                    p.yScale *= swell;
                    p.zScale *= swell;
                }
            }
        }

        /** Every part that isn't always there is put in or out of sight each time, because all the goats share one model. */
        private void wears(State s) {
            for (Mark m : marks.keySet()) for (ModelPart p : marks.get(m)) p.visible = s.worn.containsValue(m);
            Mark horned = s.worn.get(Mark.Place.HORNS);
            boolean seven = s.ladenHorns && named.containsKey("laden_horns");
            if (seven && horned != null) for (ModelPart p : marks.get(horned)) p.visible = false;
            shows("laden_horns", seven);
            shows("laden_eyes", s.ladenEyes);
            boolean own = seven || horned != null && horned != Mark.SHOT && horned != Mark.WHEEL && !marks.get(horned).isEmpty();
            boolean grown = s.worn.size() == Mark.Place.values().length, hoary = s.old && named.containsKey("horns_old");
            shows("horns_old", !own && hoary);
            shows("horns_grown", !own && !hoary && (grown || s.old));
            shows("horns_buds", !own && !hoary && !grown && !s.old);
            shows("bead", grown && !s.old);
            for (int k = 1; k <= Kid.THREAD; k++) shows("bead_" + k, only == k);
            shows("bell", s.old || s.belled);
            shows("blanket", !s.old && !s.belled && !s.bare);
            shows("thread", !s.old);
            shows("beard_old", s.old || s.belled);
            shows("brows_old", s.old || s.belled);
            shows("chokmah_speck", s.glints && s.worn.containsValue(Mark.CHOKMAH));
            shows("cloud", s.worn.containsValue(Mark.CHESED));
            if (named.get("cloud") instanceof ModelPart c) c.y += Mth.sin(s.ageInTicks * 0.07f) * 0.8f;
            if (named.get("wheel_rim") instanceof ModelPart w) w.zRot += s.ageInTicks * 0.025f;
            if (named.get("wheel_eye") instanceof ModelPart w) w.yRot += Mth.wrapDegrees(s.looker * Mth.RAD_TO_DEG) * Mth.DEG_TO_RAD;
            for (String eye : EYES) if (named.get(eye) instanceof ModelPart d) d.zRot += s.ageInTicks * 0.08f;
            for (int k = 0; k < s.leans.length; k++) if (s.leans[k] > 0) leanBuds(k, s.leans[k]);
            // Its own, over all that. Seven small ones win.
            growHorns(seven || s.old ? -1 : s.horns, s.hornLength, horned == null ? null : horned.getSerializedName(), s.reach, s.golds);
        }
    }
}
