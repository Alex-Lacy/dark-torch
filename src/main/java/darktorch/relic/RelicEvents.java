package darktorch.relic;

import darktorch.DarkTorchMod;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.item.ItemArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.item.ItemExpireEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** What worn and carried relics do, tick by tick and blow by blow. */
final class RelicEvents {
    private RelicEvents() {}

    private static final Identifier SCARAB = DarkTorchMod.id("heart_scarab");
    private static final double CHEST_SIGHT = 24;
    private static final String STILL = "darktorch_still", STILL_X = "darktorch_still_x", STILL_Y = "darktorch_still_y", STILL_Z = "darktorch_still_z";

    static void register(IEventBus bus) {
        bus.addListener(RelicEvents::wings);
        bus.addListener(HermitCrab::offered);
        bus.addListener(UnicornsBridle::struck);
        bus.addListener(CrownOfTheWood::hurt);
        bus.addListener(net.neoforged.bus.api.EventPriority.LOWEST, CrownOfTheWood::dies);
        bus.addListener(CrownOfTheWood::joins);
        bus.addListener(ClearMarble::broke);
        bus.addListener(BeltOfTruth::enchantments);
        bus.addListener(BeltOfTruth::halves);
        bus.addListener(BeltOfTruth::digs);
        bus.addListener(Devourer::leaves);
        bus.addListener(net.neoforged.bus.api.EventPriority.LOW, Grim::drops);
        bus.addListener(Grim::joins);
        bus.addListener(Wick::tick);
        bus.addListener(net.neoforged.bus.api.EventPriority.LOWEST, Wick::broke);
        bus.addListener(Wick::taken);
        bus.addListener(Wick::spawns);
        bus.addListener(HindSight::note);
        bus.addListener(HindSight::shield);
        bus.addListener(RingingShard::struck);
        bus.addListener(QueequegsCoffin::where);
        bus.addListener(QueequegsCoffin::woke);
        bus.addListener(PickpocketsGloves::clicked);
        bus.addListener(StoneChild::blows);
        bus.addListener(GevurahRelics::blast);
        bus.addListener(CrownOfTithes::noticed);
        bus.addListener(Wings::tick);
        bus.addListener(Divider::laid);
        bus.addListener(Divider::held);
        bus.addListener(Divider::twinDrops);
        bus.addListener(Divider::halfExperience);
        bus.addListener(Divider::split);
        bus.addListener(Divider::turned);
        bus.addListener(CrownOfTithes::drops);
        bus.addListener(GevurahRelics::digs);
        bus.addListener(GevurahRelics::harvests);
        bus.addListener(GevurahRelics::broke);
        bus.addListener(GevurahRelics::strikes);
        Recall.register(bus);
        bus.addListener(RelicEvents::tick);
        bus.addListener(RelicEvents::hurt);
        bus.addListener(Rings::hurt);
        bus.addListener(Rings::healed);
        bus.addListener(RelicEvents::talion);
        bus.addListener(ThunderBand::hit);
        bus.addListener(AlicornItem::hit);
        bus.addListener(PolycratesRing::kill);
        bus.addListener(ThunderBand::chashmal);
        bus.addListener(PolycratesRing::caught);
        bus.addListener(PolycratesRing::mined);
        bus.addListener(KeptHeartBlock::died);
        bus.addListener(KeptHeartBlock::pay);
        bus.addListener(SootJarItem::hurt);
        bus.addListener(net.neoforged.bus.api.EventPriority.HIGH, BreastplateItem::cap);
        bus.addListener(RedDeath::hit);
        bus.addListener(RedDeath::heal);
        bus.addListener(RedDeath::tick);
        bus.addListener(PareidoliaItem::killed);
        bus.addListener(PareidoliaItem::mined);
        bus.addListener(PareidoliaItem::hurt);
        bus.addListener(PareidoliaItem::tossed);
        bus.addListener(PareidoliaItem::died);
        bus.addListener(PareidoliaItem::cloned);
        bus.addListener(SpearItem::cloned);
        bus.addListener(ClarentItem::killed);
        bus.addListener(ClarentItem::hit);
        bus.addListener(ClarentItem::dropped);
        bus.addListener(GauntletItem::tick);
        bus.addListener(GauntletItem::broke);
        bus.addListener(GauntletItem::placed);
        bus.addListener(GauntletItem::blown);
        bus.addListener(GauntletItem::drops);
        bus.addListener(GauntletItem::teleport);
        bus.addListener(RelicEvents::noticed);
        bus.addListener(Ouroboros::hurt);
        bus.addListener(ShoesOfPeace::step);
        bus.addListener(ShieldOfFaith::impact);
        bus.addListener(Burner::hit);
        bus.addListener(net.neoforged.bus.api.EventPriority.HIGHEST, Burner::healed);
        bus.addListener(Burner::killed);
        bus.addListener(Feathers::hunted);
        bus.addListener(Feathers::shed);
        bus.addListener(FullQuiver::drops);
        bus.addListener(Wedjat::drops);
        bus.addListener(TiferetRelics::disputersDrop);
        bus.addListener(TiferetRelics::holes);
        bus.addListener(MileAMinute::tick);
        bus.addListener(DropOfGall::incoming);
        bus.addListener(YesodRelics::coat);
        bus.addListener(YesodNight::maskBlows);
        bus.addListener(MalkuthRelics::offTheGround);
        bus.addListener(MalkuthRelics::riverHarm);
        bus.addListener(MalkuthRelics::riverHeal);
        Captives.register(bus);
        bus.addListener(ClerksCrown::noShooting);
        bus.addListener(Beak::clean);
        bus.addListener(SecondHand::struck);
        bus.addListener(Sleepwalker::unnoticed);
        bus.addListener(Sleepwalker::struck);
        bus.addListener(SecondHand::tick);
        bus.addListener(Beak::cleanAir);
        bus.addListener(net.neoforged.bus.api.EventPriority.HIGH, ClerksCrown::noHealing);
        bus.addListener(net.neoforged.bus.api.EventPriority.LOWEST, HodArms::healingHurts);
        bus.addListener(YesodNight::maskDied);
        bus.addListener(YesodNight::staysAsleep);
        bus.addListener(YesodRelics::moonKnock);
        bus.addListener(YesodRelics::moonLands);
        bus.addListener(YesodRelics::swarmWakes);
        bus.addListener(YesodRelics::righteous);
        bus.addListener(YesodRelics::forgotten);
        bus.addListener(YesodRelics::staysBought);
        bus.addListener(HodRelics::headStaysClear);
        bus.addListener(HodRelics::landed);
        bus.addListener(HodRelics::layRail);
        bus.addListener(HodRelics::gas);
        bus.addListener(HodRelics::noExperience);
        bus.addListener(HodRelics::unnoticed);
        bus.addListener(HodRelics::struckPutsOut);
        bus.addListener(WholeArmour::struck);
        bus.addListener(WholeArmour::protected_);
        bus.addListener(WholeArmour::swing);
        bus.addListener(WholeArmour::ash);
        bus.addListener(WholeArmour::stand);
        bus.addListener(WholeArmour::unmoved);
        bus.addListener(WholeArmour::died);
        bus.addListener(WholeArmour::tooltip);
        bus.addListener(HodRelics::tiedCantStrike);
        bus.addListener(HodRelics::tolls);
        bus.addListener(OffendingEye::struck);
        bus.addListener(net.neoforged.bus.api.EventPriority.LOW, Feathers::died);
        bus.addListener((net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerRespawnEvent e) -> {
            if (e.getEntity() instanceof ServerPlayer p) Ouroboros.forget(p);
        });
        bus.addListener(net.neoforged.bus.api.EventPriority.LOW, Ouroboros::healed);
        // Early, so that whatever looks over a player's drops (a neutron star's pull, say) sees the relics they wore among them.
        bus.addListener(net.neoforged.bus.api.EventPriority.HIGH, RelicEvents::drops);
        bus.addListener(RelicEvents::expired);
        bus.addListener(LampRoom::tick);
        bus.addListener(LampRoom::stopped);
        bus.addListener(BrassChoir::stopped);
        bus.addListener(Battery::stopped);
        bus.addListener(MustardSeed::knocked);
        bus.addListener(OgsMeasure::struck);
        bus.addListener(OgsMeasure::tick);
        bus.addListener(HinderingStep::stopped);
        bus.addListener(OgsMeasure::stopped);
        bus.addListener(Scrip::hurtEvent);
        bus.addListener(net.neoforged.bus.api.EventPriority.LOWEST, Scrip::diedEvent);
        bus.addListener(Scrip::cloned);
        bus.addListener(Scrip::stopped);
        bus.addListener(UnspentCharge::detonate);
        bus.addListener(UnspentCharge::left);
        bus.addListener(UnspentCharge::hurt);
        bus.addListener(UnspentCharge::tick);
        bus.addListener(UnspentCharge::stopping);
        bus.addListener(MoonFragment::tick);
        bus.addListener(ReadingGlass::killed);
        bus.addListener(ReadingGlass::hurt);
        bus.addListener(GauntletItem::stopping);
        bus.addListener((net.neoforged.neoforge.event.server.ServerStoppingEvent e) -> MileAMinute.clear());
        bus.addListener(RelicEvents::stopped);
        bus.addListener(RelicEvents::joined);
        bus.addListener(RelicEvents::commands);
    }

    /** When the server stops: whatever a relic keeps in memory belongs to that world, and none of it reaches the next one opened. */
    static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent event) {
        WorldState.forget();
    }

    /** The relics a player's three keys work, in the order they're worn. */
    static List<ItemStack> powers(List<ItemStack> worn) {
        return worn.stream().filter(s -> s.getItem() instanceof RelicItem.Power).limit(3).toList();
    }

    static void use(ServerPlayer p, int key) {
        if (!p.isAlive() || p.isSpectator()) return;
        if (key == HodArms.AIR_STEP) {
            HodArms.airStep(p);
            return;
        }
        boolean held = key >= 3;
        if (held) key -= 3;
        List<ItemStack> powers = powers(Relics.worn(p));
        if (key < 0 || key >= powers.size()) return;
        ItemStack was = powers.get(key);
        java.util.function.BiPredicate<RelicItem.Power, ItemStack> act = held ? (power, s) -> power.hold(p, s) : (power, s) -> power.power(p, s);
        if (!Relics.ours()) {
            act.test((RelicItem.Power) was.getItem(), was);
            return;
        }
        // What's worn is never changed in place, so everyone hears of it.
        List<ItemStack> places = Relics.places(p);
        for (int i = 0; i < places.size(); i++)
            if (places.get(i) == was) {
                ItemStack now = was.copy();
                if (act.test((RelicItem.Power) now.getItem(), now) && !ItemStack.matches(now, was)) Relics.put(p, i, now);
                return;
            }
    }

    /** Divine Wings used over armour go on the back, where they belong, and leave the armour on. */
    private static void wings(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickItem event) {
        if (!event.getItemStack().is(darktorch.endgame.Endgame.DIVINE_WINGS.get()) || !Relics.ours() || event.getEntity().getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST).isEmpty()) return;
        event.setCanceled(true);
        var result = RelicItem.putOn(event.getLevel(), event.getEntity(), event.getItemStack());
        if (event.getEntity() instanceof ServerPlayer p && result instanceof net.minecraft.world.InteractionResult.Success done && done.heldItemTransformedTo() != null) p.setItemInHand(event.getHand(), done.heldItemTransformedTo());
        event.setCancellationResult(result);
    }

    private static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || !p.isAlive()) return;
        // Fire goes out twice as fast: this takes the second tick.
        if (p.getRemainingFireTicks() > 1 && Relics.isWorn(p, Relics.EMPEDOCLES_SANDAL.get())) p.setRemainingFireTicks(p.getRemainingFireTicks() - 1);
        tear(p);
        Ouroboros.tick(p);
        Burner.tick(p);
        // The Albatross: your air never runs down, in any liquid.
        if (p.getAirSupply() < p.getMaxAirSupply() && Relics.isWorn(p, Relics.ALBATROSS.get())) p.setAirSupply(p.getMaxAirSupply());
        BalmItem.tick(p);
        ThreadItem.ride(p);
        KeraunosItem.tick(p);
        SootJarItem.tick(p);
        LampRoom.step(p);
        PareidoliaItem.tick(p);
        YesodRelics.moon(p);
        YesodNight.araphel(p);
        MalkuthRelics.bareFeet(p);
        HodArms.sandals(p);
        ClerksCrown.binds(p);
        BrassChoir.tick(p);
        Battery.tick(p);
        MustardSeed.tick(p);
        HinderingStep.tick(p);
        Scrip.tick(p);
        CarpsTail.tick(p);
        WholeArmour.tick(p);
        HindSight.tick(p);
        RingingShard.tick(p);
        StoneChild.tick(p);
        GoldenChain.tick(p);
        if (p.tickCount % 10 != 0) return;
        Recall.sweep(p);
        scarab(p);
        Rings.tick(p);
        PolycratesRing.tick(p);
        YesodNight.gaze(p);
        Beak.breathes(p);
        MalkuthRelics.figLeaf(p);
        MalkuthRelics.rivers(p);
        WheelMite.mines(p);
        GevurahRelics.alukah(p);
        CrownOfTithes.owed(p);
        LittleArk.heavy(p);
        CrownOfTheWood.tick(p);
        Devourer.tick(p);
        if (p.tickCount % 20 != 0) return;
        carried(p);
        PilgrimsBadge.tick(p);
        TheLot.tick(p);
        WidowsCruse.tick(p);
        Wedjat.tick(p);
        YesodRelics.swarm(p);
        YesodNight.mask(p);
        YesodNight.breeds(p);
        GevurahRelics.canary(p);
        if (Relics.isWorn(p, Relics.GRAEAES_EYE.get())) RelicNet.send(p, new RelicNet.Chests(chests(p)));
    }

    private static void scarab(ServerPlayer p) {
        var health = p.getAttribute(Attributes.MAX_HEALTH);
        if (health == null) return;
        double add = 2 * Math.min(2, Relics.count(p, Relics.HEART_SCARAB.get()));
        AttributeModifier now = health.getModifier(SCARAB);
        if ((now == null ? 0 : now.amount()) == add) return;
        health.removeModifier(SCARAB);
        if (add > 0) health.addPermanentModifier(new AttributeModifier(SCARAB, add, AttributeModifier.Operation.ADD_VALUE));
        if (p.getHealth() > p.getMaxHealth()) p.setHealth(p.getMaxHealth());
    }

    /** The Mother's Tear: five seconds still and unhurt, then half a heart every two seconds. */
    private static void tear(ServerPlayer p) {
        if (!Relics.isWorn(p, Relics.MOTHERS_TEAR.get())) return;
        var data = p.getPersistentData();
        Vec3 was = new Vec3(data.getDoubleOr(STILL_X, 0), data.getDoubleOr(STILL_Y, 0), data.getDoubleOr(STILL_Z, 0));
        int still = data.getIntOr(STILL, 0);
        if (was.distanceToSqr(p.position()) > 1e-4 || p.hurtTime > 0) {
            still = 0;
            data.putDouble(STILL_X, p.getX());
            data.putDouble(STILL_Y, p.getY());
            data.putDouble(STILL_Z, p.getZ());
        }
        data.putInt(STILL, ++still);
        if (still < 100 || still % 40 != 0 || p.getHealth() >= p.getMaxHealth()) return;
        p.heal(1);
        p.level().sendParticles(net.minecraft.core.particles.ParticleTypes.FALLING_WATER, p.getX(), p.getY() + 1.4, p.getZ(), 6, 0.3, 0.2, 0.3, 0);
    }

    /** Tells the server the first time a one-of-a-kind relic is found. */
    private static void carried(ServerPlayer p) {
        for (ItemStack s : p.getInventory()) {
            if (s.getItem() instanceof RelicItem r && r.unique && !p.isCreative() && RelicRegister.of(p.level()).tell(r))
                p.level().getServer().getPlayerList().broadcastSystemMessage(Component.translatable("message.darktorch.relic.found", p.getDisplayName(), s.getHoverName()), false);
        }
    }

    /** Containers near a player whose loot nobody has rolled yet. */
    private static List<BlockPos> chests(ServerPlayer p) {
        ServerLevel level = p.level();
        List<BlockPos> out = new ArrayList<>();
        Vec3 eye = p.getEyePosition();
        int reach = (int) CHEST_SIGHT;
        for (int cx = SectionPos.blockToSectionCoord(p.getBlockX() - reach); cx <= SectionPos.blockToSectionCoord(p.getBlockX() + reach); cx++)
            for (int cz = SectionPos.blockToSectionCoord(p.getBlockZ() - reach); cz <= SectionPos.blockToSectionCoord(p.getBlockZ() + reach); cz++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(cx, cz);
                if (chunk == null) continue;
                for (BlockEntity b : chunk.getBlockEntities().values())
                    if (b instanceof RandomizableContainerBlockEntity c && c.getLootTable() != null && b.getBlockPos().closerToCenterThan(eye, CHEST_SIGHT) && out.size() < 256) out.add(b.getBlockPos());
            }
        return out;
    }

    private static void hurt(LivingIncomingDamageEvent event) {
        if (event.getSource().is(DamageTypeTags.BURN_FROM_STEPPING) && Relics.isWorn(event.getEntity(), Relics.EMPEDOCLES_SANDAL.get())) event.setCanceled(true);
    }

    private static void noticed(LivingEvent.LivingVisibilityEvent event) {
        if (event.getLookingEntity() instanceof LivingEntity by && by.is(EntityTypeTags.UNDEAD) && Relics.isWorn(event.getEntity(), Relics.MOURNERS_VEIL.get())) event.modifyVisibility(0.5);
        double lot = TheLot.seen(event.getEntity());
        if (lot != 1) event.modifyVisibility(lot);
        double moon = Rings.seen(event.getEntity());
        if (moon != 1) event.modifyVisibility(moon);
        double night = YesodNight.maskSeen(event.getEntity()) * YesodNight.araphelSeen(event.getEntity()) * Sleepwalker.seen(event.getEntity());
        if (night != 1) event.modifyVisibility(night);
        double ring = PolycratesRing.seen(event.getEntity());
        if (ring != 1) event.modifyVisibility(ring);
    }

    /** The Talion: a mob that hurts you hand to hand takes a heart back. */
    private static void talion(net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || event.getInflictedDamage() <= 0 || !Relics.isWorn(p, Relics.TALION.get())) return;
        var source = event.getSource();
        if (source.getDirectEntity() instanceof net.minecraft.world.entity.Mob mob && source.getEntity() == mob && mob.isAlive())
            mob.hurtServer(p.level(), p.damageSources().thorns(p), 2f);
    }

    private static void drops(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || !Relics.ours() || p.level().getGameRules().get(GameRules.KEEP_INVENTORY)) return;
        List<ItemStack> places = Relics.places(p);
        for (int i = 0; i < places.size(); i++) {
            ItemStack s = places.get(i);
            // The Scrip stays on its wearer.
            if (s.isEmpty() || s.is(Relics.SCRIP.get())) continue;
            ItemEntity drop = new ItemEntity(p.level(), p.getX(), p.getY() + 0.5, p.getZ(), s.copy());
            drop.setDefaultPickUpDelay();
            event.getDrops().add(drop);
            Relics.put(p, i, ItemStack.EMPTY);
        }
    }

    /** Curios added to a world that had none: what was worn in the mod's own places goes into the inventory. */
    private static void joined(PlayerEvent.PlayerLoggedInEvent event) {
        if (Relics.ours() || !(event.getEntity() instanceof ServerPlayer p)) return;
        List<ItemStack> places = Relics.places(p);
        if (places.stream().allMatch(ItemStack::isEmpty)) return;
        Relics.clear(p);
        for (ItemStack s : places) if (!s.isEmpty()) p.getInventory().placeItemBackInInventory(s.copy(), net.minecraft.util.Prediction.SERVER_ONLY);
    }

    /** For a unique relic lost in a way the mod can't see, such as a mod being removed with the relic in its slots. */
    private static void commands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("darktorch").then(Commands.literal("relic").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                // A coffin nothing else can lift, whose owner has gone.
                .then(Commands.literal("lift_coffin").then(Commands.argument("at", net.minecraft.commands.arguments.coordinates.BlockPosArgument.blockPos()).executes(c -> {
                    var at = net.minecraft.commands.arguments.coordinates.BlockPosArgument.getLoadedBlockPos(c, "at");
                    if (!QueequegsCoffin.isCoffin(c.getSource().getLevel().getBlockState(at))) {
                        c.getSource().sendFailure(Component.translatable("message.darktorch.relic.no_coffin"));
                        return 0;
                    }
                    QueequegsCoffin.lift(c.getSource().getLevel(), at);
                    c.getSource().sendSuccess(() -> Component.translatable("message.darktorch.relic.coffin_lifted"), true);
                    return 1;
                })))
                .then(Commands.literal("release").then(Commands.argument("relic", ItemArgument.item(event.getBuildContext())).executes(c -> {
                    var item = ItemArgument.getItem(c, "relic").item().value();
                    RelicRegister.of(c.getSource().getLevel()).lost(item);
                    c.getSource().sendSuccess(() -> Component.translatable("message.darktorch.relic.released", item.getDefaultInstance().getHoverName()), true);
                    return 1;
                })))
                // Strips it from wherever it is as well. Only relics there's one of can be named.
                .then(Commands.literal("recall").then(Commands.argument("relic", ItemArgument.item(event.getBuildContext())).suggests((c, b) -> net.minecraft.commands.SharedSuggestionProvider.suggestResource(
                        net.minecraft.core.registries.BuiltInRegistries.ITEM.stream().filter(i -> i instanceof RelicItem r && r.unique).map(net.minecraft.core.registries.BuiltInRegistries.ITEM::getKey), b)).executes(c -> {
                    var item = ItemArgument.getItem(c, "relic").item().value();
                    Component name = item.getDefaultInstance().getHoverName();
                    if (!Recall.recall(c.getSource().getServer(), item)) {
                        c.getSource().sendFailure(Component.translatable("message.darktorch.relic.not_unique", name));
                        return 0;
                    }
                    c.getSource().sendSuccess(() -> Component.translatable("message.darktorch.relic.recalled", name), true);
                    return 1;
                })))));
    }

    private static void expired(ItemExpireEvent event) {
        // A dead player's own, kept for their grave or the Lost: that copy is the one there is.
        if (event.getEntity().getItem().getItem() instanceof RelicItem r && r.unique && event.getEntity().level() instanceof ServerLevel level && !darktorch.abyss.TheLost.keepsForDeath(event.getEntity())) RelicRegister.of(level).lost(r);
    }
}
