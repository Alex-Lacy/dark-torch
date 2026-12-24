package darktorch.client;

import darktorch.DarkTorchMod;
import darktorch.ModParticles;
import darktorch.darkness.DarknessEvents;
import it.unimi.dsi.fastutil.longs.LongIterator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.SectionPos;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import darktorch.block.Absorption;
import darktorch.block.DarkSource;
import darktorch.block.VoidMotes;
import darktorch.core.DarkCube;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import darktorch.darkness.DarknessField;
import net.minecraft.world.phys.Vec3;
import darktorch.armor.DarkArmor;
import darktorch.entity.AbyssalCreeper;
import darktorch.entity.AbyssalSheep;
import darktorch.entity.DarkCreeper;
import darktorch.entity.DarkSheep;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;

/**
 * Client-only: particle providers, re-meshing chunks when the darkness around them changes, and the
 * black fog that closes in when you walk into an abyssal core.
 */
@EventBusSubscriber(modid = DarkTorchMod.MODID, value = Dist.CLIENT)
public final class DarkTorchClient {
    private DarkTorchClient() {}

    @SubscribeEvent
    public static void particles(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ModParticles.VOID_MOTE.get(), VoidMoteParticle.Provider::new);
        event.registerSpriteSet(ModParticles.DARK_FLAME.get(), DarkFlameParticle.Provider::new);
        event.registerSpriteSet(ModParticles.VOID_FOG.get(), VoidFogParticle.Provider::new);
        event.registerSpriteSet(ModParticles.SOOT.get(), SootParticle.Provider::new);
    }

    @SubscribeEvent
    public static void fluidModels(net.neoforged.neoforge.client.event.RegisterFluidModelsEvent event) {
        event.register(fluidModel("dark_water", true), darktorch.DarkFluids.DARK_WATER, darktorch.DarkFluids.FLOWING_DARK_WATER);
        event.register(fluidModel("heavy_water", true), darktorch.abyss.HeavyWater.SOURCE, darktorch.abyss.HeavyWater.FLOWING);
        event.register(fluidModel("dark_lava", false), darktorch.DarkFluids.DARK_LAVA, darktorch.DarkFluids.FLOWING_DARK_LAVA);
        event.register(fluidModel("brightwater", true), darktorch.DarkFluids.BRIGHTWATER, darktorch.DarkFluids.FLOWING_BRIGHTWATER);
    }

    private static net.minecraft.client.renderer.block.FluidModel.Unbaked fluidModel(String name, boolean translucent) {
        var still = new net.minecraft.client.resources.model.sprite.Material(DarkTorchMod.id("block/" + name + "_still"), translucent);
        var flow = new net.minecraft.client.resources.model.sprite.Material(DarkTorchMod.id("block/" + name + "_flow"), translucent);
        return new net.minecraft.client.renderer.block.FluidModel.Unbaked(still, flow, still, (net.neoforged.neoforge.client.fluid.FluidTintSource) null);
    }

    @SubscribeEvent
    public static void renderers(net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers event) {
        DarkMobRenderers.register(event);
    }

    /** Halos and wings on every player (and mannequin) model. */
    @SubscribeEvent
    public static void layers(net.neoforged.neoforge.client.event.EntityRenderersEvent.AddLayers event) {
        for (var skin : event.getSkins()) {
            net.minecraft.client.renderer.entity.player.AvatarRenderer<net.minecraft.client.player.AbstractClientPlayer> player = event.getPlayerRenderer(skin);
            if (player != null) player.addLayer(new AngelGearLayer<>(player));
            net.minecraft.client.renderer.entity.player.AvatarRenderer<net.minecraft.client.entity.ClientMannequin> mannequin = event.getMannequinRenderer(skin);
            if (mannequin != null) mannequin.addLayer(new AngelGearLayer<>(mannequin));
        }
    }

    @SubscribeEvent
    public static void selfTest(net.neoforged.neoforge.client.event.ScreenEvent.Init.Post event) {
        if (SelfTest.ON) SelfTest.titleScreen(event);
    }

    @SubscribeEvent
    public static void setup(FMLClientSetupEvent event) {
        if (darktorch.endgame.Worn.curiosLoaded()) event.enqueueWork(CuriosRenderers::register);
        DarknessEvents.clientRedraw = sections -> {
            ClientLevel level = Minecraft.getInstance().level;
            if (level == null) return;
            LongIterator it = sections.iterator();
            while (it.hasNext()) {
                long s = it.nextLong();
                level.setSectionDirtyWithNeighbors(SectionPos.x(s), SectionPos.y(s), SectionPos.z(s));
            }
        };
    }

    /** Whether the camera is in abyssal range from something other than the player's own armour (set each tick). */
    private static volatile boolean inAbyssRange;
    /** The darkness at the eye when in abyssal range (1 at the outermost block), for the blindness ramp across the dusk. */
    private static volatile int rangeDark;

    /** How blind abyssal range makes you, by the darkness at your eye: a ramp across the 3-block dusk, then full. */
    static float rangeBlind(int dark) {
        return switch (dark) {
            case 0 -> 0f;
            case 1 -> 0.35f;
            case 2 -> 0.6f;
            case 3 -> 0.85f;
            default -> 1f;
        };
    }

    /** How far into a core the camera is (0..1), eased so the fog rolls in rather than snapping. */
    private static float inCore;
    private static long lastNanos;

    private static float coreFog() {
        long now = System.nanoTime();
        float dt = lastNanos == 0 ? 0f : Math.min(0.25f, (now - lastNanos) / 1e9f);
        lastNanos = now;
        float target = 0f;
        Minecraft mc = Minecraft.getInstance();
        DarknessField field = DarknessField.client();
        if (mc.player != null && field != null && !field.isEmpty()) {
            Vec3 eye = mc.player.getEyePosition();
            int depth = Abyss.seen(field.abyssAt((int) Math.floor(eye.x), (int) Math.floor(eye.y), (int) Math.floor(eye.z)));
            target = Math.min(1f, depth / 4f);
            // Anywhere in an abyssal source's range (not just its core) the dark closes in on you, unless
            // your abyssal set or halo lets you see through it.
            // ...ramping across the dusk at the rim (darkness 1, 2, 3 there), black from 4 in.
            if (inAbyssRange) target = Math.max(target, rangeBlind(rangeDark));
            // Under dark water (or in dark lava) you see a couple of blocks into black.
            if (mc.player.isEyeInFluid(darktorch.DarkFluids.DARK_WATER_TYPE.get())
                    || mc.player.isEyeInFluid(darktorch.DarkFluids.DARK_LAVA_TYPE.get())) target = Math.max(target, 0.8f);
        }
        // Closes in over about half a second, lifts a little slower.
        float rate = target > inCore ? 4f : 2.5f;
        inCore += (target - inCore) * Math.min(1f, rate * dt);
        if (inCore < 0.002f && target == 0f) inCore = 0f;
        return inCore;
    }

    /**
     * The blackout seen from inside a core, drawn over the finished frame. Shader packs replace vanilla fog
     * and relight the world as they like, but nothing draws over the screen after this, so the inside of
     * a core is black under every pack. The edges darken first, like eyes failing.
     */
    @SubscribeEvent
    public static void overlay(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.CAMERA_OVERLAYS, DarkTorchMod.id("abyss"), (graphics, delta) -> {
            float k = coreFog();
            if (k <= 0.001f) return;
            int w = graphics.guiWidth(), h = graphics.guiHeight();
            int all = Math.round(255 * Math.min(0.985f, k * k * 0.985f));
            graphics.fill(0, 0, w, h, all << 24);
            int edge = Math.round(255 * Math.min(1f, k * 1.3f) * 0.75f);
            int band = h / 3;
            graphics.fillGradient(0, 0, w, band, edge << 24, 0);
            graphics.fillGradient(0, h - band, w, h, 0, edge << 24);
        });
    }

    @SubscribeEvent
    public static void fogColour(ViewportEvent.ComputeFogColor event) {
        float k = coreFog();
        if (k <= 0f) return;
        float keep = 1f - k;
        event.setRed(event.getRed() * keep);
        event.setGreen(event.getGreen() * keep);
        event.setBlue(event.getBlue() * keep);
    }

    @SubscribeEvent
    public static void fog(ViewportEvent.RenderFog event) {
        float k = inCore;
        if (k <= 0f) return;
        // Deep in a core you see about three blocks into pure black.
        event.setNearPlaneDistance(event.getNearPlaneDistance() * (1f - k));
        event.setFarPlaneDistance(event.getFarPlaneDistance() + (3.5f - event.getFarPlaneDistance()) * k);
    }

    /** Camera shake (0..1), set each tick by what's going on nearby and eased off. */
    private static float shake;

    /** Abaddon shakes the world as it wakes, changes phase, slams down, calls Sunfall and dies. */
    private static void shake(Minecraft mc, ClientLevel level) {
        float target = 0f;
        for (Entity e : level.entitiesForRendering()) {
            if (!(e instanceof darktorch.endgame.Abaddon boss)) continue;
            double d = Math.sqrt(boss.distanceToSqr(mc.player));
            float near = (float) Math.max(0, 1 - d / 48);
            target = Math.max(target, near * boss.shake());
        }
        shake = Math.max(target, shake * 0.85f);
    }

    @SubscribeEvent
    public static void cameraShake(ViewportEvent.ComputeCameraAngles event) {
        if (shake < 0.01f) return;
        double t = System.nanoTime() / 1e9;
        float k = shake * 2.5f;
        event.setYaw(event.getYaw() + (float) (Math.sin(t * 37) * k));
        event.setPitch(event.getPitch() + (float) (Math.sin(t * 43 + 1) * k));
        event.setRoll(event.getRoll() + (float) (Math.sin(t * 29 + 2) * k * 0.6));
    }

    /** How far away moving darkness (mobs, armor, dropped items) is drawn, and how many at once. */
    private static final int AURA_RANGE = 64, MAX_AURAS = 24;
    /** Moving darkness re-flooded per tick at most; the rest catch up on the next. */
    private static final int MOVES_PER_TICK = 6;

    /** Strength of the small abyss a held corrupted singularity tears round its holder: black a block or two out, fading by five. */
    private static final int CORRUPT_HOLE = 6;

    private static boolean carries(Player player, net.minecraft.world.item.Item item) {
        var inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) if (inv.getItem(i).is(item)) return true;
        return false;
    }

    /** Your own shroud in first person: chance per abyssal piece per tick, ring radius, height above the feet, billow size and peak opacity. */
    private static final float SELF_CHANCE = 0.07f, SELF_SCALE = 0.5f, SELF_ALPHA = 0.55f;
    private static final double SELF_RING_MIN = 1.2, SELF_RING_MAX = 1.7, SELF_HEIGHT = 0.25;

    /**
     * Abyssal armor wraps its wearer in a shroud of black fog, thicker with each abyssal piece. Round your
     * own player it keeps low and back from the eyes, so it never fills the view.
     */
    private static void shroud(Minecraft mc, ClientLevel level, LivingEntity e, int abyssalPieces) {
        var random = level.getRandom();
        boolean self = e == mc.player && mc.options.getCameraType().isFirstPerson();
        if (self) {
            // The Abyssal Halo is what you see by in the Abyss, so by itself it puts no smoke in your view.
            if (darktorch.endgame.Worn.has((Player) e, darktorch.endgame.Endgame.ABYSSAL_HALO.get(), net.minecraft.world.entity.EquipmentSlot.HEAD) && --abyssalPieces <= 0) return;
            // Your own shroud, seen from inside: a thin, see-through ring low round your feet that walks with
            // you, so looking level the view is clear. Everyone else (and you in third person) sees the full cloud.
            if (random.nextFloat() >= SELF_CHANCE * abyssalPieces) return;
            double sr = SELF_RING_MIN + random.nextDouble() * (SELF_RING_MAX - SELF_RING_MIN);
            double st = random.nextDouble() * Math.PI * 2;
            double sx = sr * Math.cos(st), sz = sr * Math.sin(st);
            VoidFogParticle.following(level, e, e.getX() + sx, e.getY() + random.nextDouble() * SELF_HEIGHT, e.getZ() + sz, sx, sz, SELF_SCALE, SELF_ALPHA);
            if (random.nextFloat() < 0.5f) VoidMotes.vortex(level, random, 4 + abyssalPieces * 2, e.getX(), e.getY() + e.getBbHeight() * 0.5, e.getZ());
            return;
        }
        if (random.nextFloat() >= 0.18f * abyssalPieces) return;
        double r = (self ? 1.3 : 0.5) + random.nextDouble() * 0.7;
        double theta = random.nextDouble() * Math.PI * 2;
        double ox = r * Math.cos(theta), oz = r * Math.sin(theta);
        double oy = random.nextDouble() * e.getBbHeight() * (self ? 0.5 : 0.9);
        level.addParticle(ModParticles.VOID_FOG.get(), e.getX() + ox, e.getY() + oy, e.getZ() + oz, ox, 0, oz);
        if (random.nextFloat() < 0.5f) VoidMotes.vortex(level, random, 4 + abyssalPieces * 2, e.getX(), e.getY() + e.getBbHeight() * 0.5, e.getZ());
    }

    /** The darkness a held stack carries (0 if it isn't a dark item). */
    private static BlockState heldDark(ItemStack stack) {
        return stack.getItem() instanceof BlockItem bi && bi.getBlock() instanceof DarkSource
                && !(bi.getBlock() instanceof darktorch.block.MicroSunBlock) ? bi.getBlock().defaultBlockState() : null;
    }

    /**
     * Held dark items darken the world round whoever holds them, like a handheld light in reverse. The
     * client's darkness field carries them, so light, smooth lighting and shader packs (which light the
     * world from the same light values) all see it; the server carries its own copy (MovingDarkness).
     */
    /** Keeps the condenser recipes the server sends, for JEI (before JEI reads them). */
    @SubscribeEvent(priority = net.neoforged.bus.api.EventPriority.HIGHEST)
    public static void recipesReceived(net.neoforged.neoforge.client.event.RecipesReceivedEvent event) {
        var type = darktorch.endgame.CondensingRecipe.TYPE.get();
        var holders = new java.util.ArrayList<>(event.getRecipeMap().byType(type));
        holders.sort(java.util.Comparator.comparing(h -> h.id().toString()));
        var list = new java.util.ArrayList<darktorch.endgame.CondensingRecipe>();
        for (var h : holders) list.add(h.value());
        darktorch.endgame.CondensingRecipe.received = java.util.List.copyOf(list);
    }

    /** How near Abaddon its music takes over from the game's, in blocks. */
    private static final double MUSIC_RANGE = 64;
    private static net.minecraft.sounds.Music abaddonMusic;

    /**
     * While Abaddon is about (alive, within 64 blocks), its hymn plays instead of the game's music, on
     * repeat. Once it dies or you leave, whatever the game would play takes over at once, cutting the hymn off.
     */
    @SubscribeEvent
    public static void abaddonMusic(net.neoforged.neoforge.client.event.SelectMusicEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        boolean near = !mc.level.getEntitiesOfClass(darktorch.endgame.Abaddon.class, mc.player.getBoundingBox().inflate(MUSIC_RANGE),
                e -> e.isAlive() && e.distanceToSqr(mc.player) < MUSIC_RANGE * MUSIC_RANGE).isEmpty();
        if (near) {
            if (abaddonMusic == null) abaddonMusic = new net.minecraft.sounds.Music(darktorch.ModSounds.ABADDON_MUSIC, 0, 0, true);
            event.setMusic(abaddonMusic);
            return;
        }
        var playing = event.getPlayingMusic();
        if (playing == null || !playing.getIdentifier().equals(darktorch.ModSounds.ABADDON_MUSIC.getId())) return;
        // The hymn is still going but Abaddon isn't: hand back to the game's music, told to replace what's playing.
        var normal = event.getMusic();
        if (normal != null) event.setMusic(new net.minecraft.sounds.Music(normal.sound(), normal.minDelay(), normal.maxDelay(), true));
        else mc.getSoundManager().stop(playing);
    }

    @SubscribeEvent
    public static void heldDarkness(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null || mc.isPaused()) return;
        DarknessField field = DarknessField.of(level);
        field.carryBudget(MOVES_PER_TICK);
        IntOpenHashSet holding = new IntOpenHashSet();
        net.minecraft.world.item.Item corrupted = darktorch.ModBlocks.CORRUPTED_SINGULARITY.get().asItem();
        for (Player player : level.players()) {
            int strength = 0;
            boolean corruptHeld = false;
            for (ItemStack stack : new ItemStack[] {player.getMainHandItem(), player.getOffhandItem()}) {
                BlockState s = heldDark(stack);
                if (s == null) continue;
                strength = Math.max(strength, Absorption.of(s));
                if (stack.is(corrupted)) corruptHeld = true;
            }
            // A corrupted singularity darkens round you from anywhere in your inventory (only your own
            // inventory is known here; other players' show once it's in a hand).
            if (!corruptHeld && strength < DarkCube.MAX_STRENGTH && carries(player, corrupted)) strength = DarkCube.MAX_STRENGTH;
            if (strength <= 0) continue;
            // Held, even an abyssal item only drinks light: a blackout core round your own head would blind you.
            // The corrupted singularity is the exception: in hand it tears a small abyss round whoever holds it.
            Vec3 eye = player.getEyePosition();
            int ex = (int) Math.floor(eye.x), ey = (int) Math.floor(eye.y - 0.4), ez = (int) Math.floor(eye.z);
            if (DarkArmor.strength(player) < strength) {
                holding.add(player.getId());
                field.carry(player.getId(), ex, ey, ez, strength, false);
            }
            if (corruptHeld) {
                int hole = -1 - player.getId();
                holding.add(hole);
                field.carry(hole, ex, ey, ez, CORRUPT_HOLE, true, false);
            }
            // A small vortex round the hand, except your own in first person, where it would fill the view.
            if (player != mc.player || !mc.options.getCameraType().isFirstPerson()) {
                Vec3 hand = player.position().add(0, player.getBbHeight() * 0.55, 0);
                VoidMotes.vortex(level, level.getRandom(), Math.min(strength, 6), hand.x, hand.y, hand.z);
            }
        }
        // Dark mobs, anything wearing dark armor (armor stands too) and dropped dark items carry their darkness
        // with them. Only the nearest few: each one re-floods its darkness and re-meshes as it moves.
        if (mc.player != null) {
            Vec3 me = mc.player.position();
            java.util.List<Entity> near = new java.util.ArrayList<>();
            for (Entity e : level.entitiesForRendering()) {
                if (e.distanceToSqr(me) > AURA_RANGE * AURA_RANGE) continue;
                if (e instanceof LivingEntity living && e.distanceToSqr(me) < 48 * 48) {
                    int deep = DarkArmor.abyssalPieces(living);
                    if (deep > 0) shroud(mc, level, living, deep);
                }
                if (holding.contains(e.getId())) continue;
                if (e instanceof LivingEntity || e instanceof ItemEntity) near.add(e);
            }
            near.sort(java.util.Comparator.comparingDouble(e -> e.distanceToSqr(me)));
            int carried = 0;
            for (Entity e : near) {
                if (carried >= MAX_AURAS) break;
                int strength;
                boolean abyssal;
                if (e instanceof darktorch.endgame.Abaddon boss) {
                    // It drinks the light round it; in the Eclipse it becomes a true abyss (its wheels still burn in the black).
                    if (boss.isDeadOrDying()) continue;
                    strength = boss.phase() == darktorch.endgame.Abaddon.ECLIPSE ? 15 : 12;
                    abyssal = boss.phase() == darktorch.endgame.Abaddon.ECLIPSE;
                } else if (e instanceof AbyssalSheep || e instanceof AbyssalCreeper) {
                    strength = 15;
                    abyssal = true;
                } else if (e instanceof DarkSheep || e instanceof DarkCreeper) {
                    strength = 14;
                    abyssal = false;
                } else if (e instanceof ItemEntity item) {
                    BlockState s = heldDark(item.getItem());
                    if (s == null) continue;
                    strength = Absorption.of(s);
                    abyssal = false;
                } else {
                    LivingEntity living = (LivingEntity) e;
                    strength = DarkArmor.strength(living);
                    abyssal = DarkArmor.anyAbyssal(living);
                }
                if (strength <= 0) continue;
                // Your own abyssal armor puts you in abyssal range (light 0) but doesn't black out your own view.
                boolean core = abyssal && e != mc.player;
                holding.add(e.getId());
                carried++;
                BlockPos at = BlockPos.containing(e.getX(), e.getY() + e.getBbHeight() * 0.5, e.getZ());
                // Someone who sees through the darkness gets a violet tint where it is, but not round their own
                // feet: their own armour's range is left out on their screen, so the tint shows only the world's darkness.
                boolean range = abyssal && !(e == mc.player && Abyss.seesThrough());
                field.carry(e.getId(), at.getX(), at.getY(), at.getZ(), strength, core, range);
            }
            boolean halo = darktorch.endgame.Worn.has(mc.player, darktorch.endgame.Endgame.ABYSSAL_HALO.get(), net.minecraft.world.entity.EquipmentSlot.HEAD);
            Abyss.setImmune(halo ? 2 : DarkArmor.setTier(mc.player) == DarkArmor.ABYSSAL ? 1 : 0);
            Vec3 eye = mc.player.getEyePosition();
            int ex = (int) Math.floor(eye.x), ey = (int) Math.floor(eye.y), ez = (int) Math.floor(eye.z);
            inAbyssRange = !halo && DarkArmor.setTier(mc.player) != DarkArmor.ABYSSAL
                    && field.inAbyssalRangeIgnoring(ex, ey, ez, mc.player.getId());
            rangeDark = inAbyssRange ? field.darknessIgnoring(ex, ey, ez, mc.player.getId()) : 0;
            shake(mc, level);
        }
        field.keepCarried(holding);
        abyssFog(mc, level, field);
        rimMotes(mc, level, field);
    }

    /**
     * Marks where abyssal range really ends. The rim is drawn as a short dusk (DarknessField.softEdge), so
     * violet motes drift along the outermost block of the range: inside that line no light counts, whatever
     * the dusk looks like. Sampled round the player, so it costs the same beside a torch or a singularity.
     */
    /** Spots tried for a rim mote each tick round the player. */
    private static final int RIM_SAMPLES = 96;

    private static void rimMotes(Minecraft mc, ClientLevel level, DarknessField field) {
        if (mc.player == null || field.isEmpty() || mc.isPaused()) return;
        Vec3 eye = mc.player.getEyePosition();
        var random = level.getRandom();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        java.util.List<darktorch.core.Zone> corrupted = new java.util.ArrayList<>();
        field.forEachZone(zn -> { if (zn.piercing) corrupted.add(zn); });
        for (int i = 0; i < RIM_SAMPLES; i++) {
            double x = eye.x + (random.nextDouble() - 0.5) * 28, y = eye.y + (random.nextDouble() - 0.5) * 10, z = eye.z + (random.nextDouble() - 0.5) * 28;
            pos.set((int) Math.floor(x), (int) Math.floor(y), (int) Math.floor(z));
            if (field.at(pos) != 1 || !field.inAbyssalRange(pos) || !level.getBlockState(pos).isAir()) continue;
            boolean crimson = false;
            for (darktorch.core.Zone zn : corrupted) if (zn.darkAt(pos.getX(), pos.getY(), pos.getZ()) > 0) crimson = true;
            VoidMoteParticle.rim(level, x, y, z, crimson);
            // A corrupted singularity's rim is twice as dense.
            if (crimson) VoidMoteParticle.rim(level, x + random.nextDouble() - 0.5, y + random.nextDouble() - 0.5, z + random.nextDouble() - 0.5, true);
        }
    }

    /**
     * Keeps each nearby abyssal core filled with black fog. Spawned from the darkness field rather than
     * from block display ticks so cores stay filled out to 64 blocks, and only where the core actually
     * reaches (it doesn't leak through walls).
     */
    private static void abyssFog(Minecraft mc, ClientLevel level, DarknessField field) {
        if (mc.player == null || field.isEmpty()) return;
        Vec3 eye = mc.player.getEyePosition();
        var random = level.getRandom();
        // No fog round a micro sun, so it can always be seen burning.
        java.util.List<Vec3> suns = new java.util.ArrayList<>();
        field.forEachSun(zn -> suns.add(new Vec3(zn.x + 0.5, zn.y + 0.5, zn.z + 0.5)));
        // A singularity's orb wears a smaller, denser cloud; its vast core is left to the blackout itself.
        field.forEachZone(zn -> {
            double dx = zn.x + 0.5 - eye.x, dy = zn.y + 0.5 - eye.y, dz = zn.z + 0.5 - eye.z;
            if (dx * dx + dy * dy + dz * dz > 96 * 96) return;
            for (int i = 0; i < 3; i++) {
                double r = 0.8 + random.nextDouble() * 3.5;
                double theta = random.nextDouble() * Math.PI * 2, phi = Math.acos(2 * random.nextDouble() - 1);
                double ox = r * Math.sin(phi) * Math.cos(theta), oy = r * Math.cos(phi), oz = r * Math.sin(phi) * Math.sin(theta);
                if (nearSun(suns, zn.x + 0.5 + ox, zn.y + 0.5 + oy, zn.z + 0.5 + oz)) continue;
                level.addParticle(ModParticles.VOID_FOG.get(), zn.x + 0.5 + ox, zn.y + 0.5 + oy, zn.z + 0.5 + oz, ox, oy, oz);
            }
        });
        field.forEachAbyssal(c -> {
            double dx = c.x + 0.5 - eye.x, dy = c.y + 0.5 - eye.y, dz = c.z + 0.5 - eye.z;
            if (dx * dx + dy * dy + dz * dz > 64 * 64) return;
            // About 1.3 a tick, each living ~4 seconds: some 100 billows to a core.
            int n = random.nextFloat() < 0.3f ? 2 : 1;
            for (int i = 0; i < n; i++) {
                double r = 0.9 + random.nextDouble() * 2.4;
                double theta = random.nextDouble() * Math.PI * 2, phi = Math.acos(2 * random.nextDouble() - 1);
                double ox = r * Math.sin(phi) * Math.cos(theta), oy = r * Math.cos(phi) * 0.8, oz = r * Math.sin(phi) * Math.sin(theta);
                double x = c.x + 0.5 + ox, y = c.y + 0.5 + oy, z = c.z + 0.5 + oz;
                if (Abyss.seen(field.abyssAt((int) Math.floor(x), (int) Math.floor(y), (int) Math.floor(z))) < 4 || nearSun(suns, x, y, z)) continue;
                level.addParticle(ModParticles.VOID_FOG.get(), x, y, z, ox, oy, oz);
            }
        });
    }

    /** Within a few blocks of a micro sun (its fog-free bubble). */
    private static boolean nearSun(java.util.List<Vec3> suns, double x, double y, double z) {
        for (Vec3 s : suns) if (s.distanceToSqr(x, y, z) < 3.5 * 3.5) return true;
        return false;
    }
}
