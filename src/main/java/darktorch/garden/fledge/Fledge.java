package darktorch.garden.fledge;

import com.mojang.serialization.MapCodec;
import darktorch.DarkTorchMod;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestInstance;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** The loft and its birds: everything they register, and when they are thought about. A second entry point of the mod, so that nothing outside this package names it. */
@Mod(DarkTorchMod.MODID)
public final class Fledge {
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, DarkTorchMod.MODID);
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, DarkTorchMod.MODID);
    private static final DeferredRegister<MapCodec<? extends GameTestInstance>> TESTS = DeferredRegister.create(Registries.TEST_INSTANCE_TYPE, DarkTorchMod.MODID);

    /** Moves every tick, along a curve, so it's sent every tick; and it's seen from further off than it first appears. */
    public static final DeferredHolder<EntityType<?>, EntityType<FledgeBird>> BIRD = TYPES.register("garden_fledge_bird",
            key -> EntityType.Builder.<FledgeBird>of(FledgeBird::new, MobCategory.MISC).sized(0.5f, 0.6f).eyeHeight(0.45f).clientTrackingRange(8).updateInterval(1)
                    .noSave().noSummon().noLootTable().fireImmune().build(ResourceKey.create(Registries.ENTITY_TYPE, key)));

    /** What's drawn on a player's back. It's worked out again from {@link Lofts} each second, and kept through death so it doesn't blink out. */
    public static final Supplier<AttachmentType<Sling>> SLING = ATTACHMENTS.register("garden_fledge_sling", () -> AttachmentType.builder(() -> Sling.EMPTY)
            .serialize(Sling.CODEC, s -> !s.empty()).copyOnDeath().sync(Sling.STREAM.cast()).build());

    static {
        TESTS.register("garden_fledge_test", () -> FledgeTests.Instance.CODEC);
    }

    public Fledge(IEventBus modBus) {
        TYPES.register(modBus);
        ATTACHMENTS.register(modBus);
        TESTS.register(modBus);
        modBus.addListener((EntityAttributeCreationEvent e) -> e.put(BIRD.get(), Mob.createMobAttributes().build()));
        modBus.addListener(FledgeTests::register);
        IEventBus gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(FledgeCommand::register);
        gameBus.addListener((ServerTickEvent.Post e) -> Lofts.tick(e.getServer()));
        gameBus.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> {
            if (e.getEntity() instanceof ServerPlayer p) Lofts.discard(p.getUUID());
        });
        gameBus.addListener((ServerStoppedEvent e) -> Lofts.forget());
    }
}
