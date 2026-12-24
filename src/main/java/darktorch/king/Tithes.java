package darktorch.king;

import darktorch.DarkTorchMod;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/** Offering at the Coffer (abyss-chesed-spec.md 10.3), the King's smiting, and his hoard (10.4). */
public final class Tithes {
    private Tithes() {}

    /** One offering per player, per palace, every 3 real days. */
    static final long WAIT = 3L * 24 * 60 * 60 * 1000;
    public static final ResourceKey<LootTable> HOARD = ResourceKey.create(Registries.LOOT_TABLE, DarkTorchMod.id("chests/king_hoard"));

    /** Presses Offer: everything in the Coffer's screen goes, and the King answers by its worth. */
    public static void offer(ServerPlayer p, BlockPos pos, Container offering) {
        ServerLevel level = p.level();
        if (!(level.getBlockEntity(pos) instanceof TitheCofferBlock.Coffer coffer) || coffer.dead || KingFight.at(level, pos) != null) {
            p.sendOverlayMessage(Component.translatable("message.darktorch.king.dead"));
            return;
        }
        long now = System.currentTimeMillis();
        Long last = coffer.offered.get(p.getUUID());
        if (last != null && now - last < WAIT && !p.isCreative()) {
            long hours = (WAIT - (now - last) + 3_599_999) / 3_600_000;
            p.sendOverlayMessage(Component.translatable("message.darktorch.king.wait", hours));
            return;
        }
        int worth = Worth.of(offering);
        Worth.Word word = Worth.word(worth);
        List<ItemStack> given = new ArrayList<>();
        for (int i = 0; i < offering.getContainerSize(); i++) {
            ItemStack s = offering.removeItemNoUpdate(i);
            if (s.isEmpty()) continue;
            // The Ring of Polycrates always comes back to its owner.
            if (s.is(darktorch.relic.Relics.RING_OF_POLYCRATES.get())) give(p, s);
            else given.add(s);
        }
        offering.setChanged();
        coffer.offered.put(p.getUUID(), now);
        coffer.setChanged();
        p.closeContainer();
        Vec3 at = Vec3.atCenterOf(pos);
        switch (word) {
            case INSULT -> {
                Tribute.of(level).add(given);
                smite(p);
            }
            case PALTRY -> {
                // He spits a paltry offering back across the floor, and comes.
                spit(level, pos, given);
                KingFight.summon(level, ThroneHall.of(pos, level.getBlockState(pos).getValue(TitheCofferBlock.FACING)), pos, p, true);
            }
            default -> {
                Tribute.of(level).add(given);
                KingsDue.lift(p);
                int favour = Worth.favour(worth);
                if (favour > 0) {
                    KingsDue.favour(p, favour);
                    p.sendSystemMessage(Component.translatable("message.darktorch.king.favour." + favour), true);
                }
                if (favour >= 3) for (ItemStack s : hoard(level, at, 1)) give(p, s);
                level.playSound(null, pos, SoundEvents.BELL_BLOCK, SoundSource.BLOCKS, 1.2f, 1.2f);
                level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.5f, 0.9f);
                level.sendParticles(net.minecraft.core.particles.ParticleTypes.END_ROD, at.x, at.y + 0.6, at.z, 20, 0.3, 0.4, 0.3, 0.05);
            }
        }
        p.sendSystemMessage(Component.translatable("message.darktorch.king.offered", word.title()), true);
    }

    static void give(ServerPlayer p, ItemStack s) {
        if (!p.getInventory().add(s)) p.drop(s, false, net.minecraft.util.Prediction.SERVER_ONLY);
    }

    /** Thrown back out of the Coffer, scattering toward the gate. */
    static void spit(ServerLevel level, BlockPos coffer, List<ItemStack> stacks) {
        var toward = level.getBlockState(coffer).getValue(TitheCofferBlock.FACING);
        for (ItemStack s : stacks) {
            ItemEntity e = new ItemEntity(level, coffer.getX() + 0.5, coffer.getY() + 1.1, coffer.getZ() + 0.5, s);
            e.setDeltaMovement(toward.getStepX() * 0.35 + (level.getRandom().nextDouble() - 0.5) * 0.3, 0.35, toward.getStepZ() * 0.35 + (level.getRandom().nextDouble() - 0.5) * 0.3);
            e.setDefaultPickUpDelay();
            level.addFreshEntity(e);
        }
        level.playSound(null, coffer, SoundEvents.ARMOR_EQUIP_CHAIN.value(), SoundSource.BLOCKS, 1.2f, 0.7f);
    }

    // ---- The insult ----

    private static final Set<UUID> SMITING = new HashSet<>();

    /** While the King is smiting someone, so that Chesed's mercy doesn't answer it. A totem still does. */
    public static boolean smiting(ServerPlayer p) {
        return SMITING.contains(p.getUUID());
    }

    /** One great bolt, fatal. */
    static void smite(ServerPlayer p) {
        ServerLevel level = p.level();
        darktorch.abyss.AbyssNet.bolt(level, p.position().add(0, 40, 0), p.getY(), p.position());
        level.playSound(null, p.blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.WEATHER, 3f, 0.5f);
        level.playSound(null, p.blockPosition(), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.WEATHER, 2f, 0.6f);
        SMITING.add(p.getUUID());
        try {
            p.setInvulnerableTime(0);
            p.hurtServer(level, level.damageSources().lightningBolt(), 10_000f);
        } finally {
            SMITING.remove(p.getUUID());
        }
    }

    // ---- The hoard ----

    /** Rolls on the King's hoard: one loot table, the same at every palace. */
    static List<ItemStack> hoard(ServerLevel level, Vec3 at, int rolls) {
        LootTable table = level.getServer().reloadableRegistries().getLootTable(HOARD);
        List<ItemStack> out = new ArrayList<>();
        for (int k = 0; k < rolls; k++)
            out.addAll(table.getRandomItems(new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, at).create(LootContextParamSets.CHEST)));
        return out;
    }

    // ---- For testing ----

    /** /darktorch king hall [rotation]: builds a throne hall with its gate where you stand, turned the way you face. */
    static void commands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("darktorch").then(Commands.literal("king").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.literal("hall").executes(c -> {
                    ServerPlayer p = c.getSource().getPlayerOrException();
                    Rotation r = switch (p.getDirection()) {
                        case WEST -> Rotation.CLOCKWISE_90;
                        case NORTH -> Rotation.CLOCKWISE_180;
                        case EAST -> Rotation.COUNTERCLOCKWISE_90;
                        default -> Rotation.NONE;
                    };
                    // Facing into the hall: the gate is behind the corner, so start from the gate's middle.
                    BlockPos gate = p.blockPosition().below();
                    BlockPos corner = gate.subtract(new BlockPos(ThroneHall.GATE.getX(), 0, 0).rotate(r));
                    var box = ThroneHall.place(p.level(), corner, r);
                    c.getSource().sendSuccess(() -> Component.literal("Throne hall built, " + box), true);
                    return 1;
                }))));
    }
}
