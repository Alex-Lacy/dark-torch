package darktorch.relic;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.loot.LootTable;
import org.jspecify.annotations.Nullable;

/**
 * A Child's Favor (relics/round-2026-12-31-b.md, sections 6 and 7): the one thing the Stone Child would give nobody else, 1 gift in
 * 500. Not unique. A folded crayon drawing of the player she gave it to, in the colours of their skin (client/relic/Crayons), kept as
 * a player head keeps its player. Held to a chest nobody has opened, that chest gives one certain relic of the highest grade its
 * floor can still give, never one you already hold and never one with its own chance. One drawing to a chest. It isn't spent on a
 * chest that can't hold a relic. The drawing unfolds, the lid lifts by itself, and the paper is gone.
 */
public final class ChildsFavor extends RelicItem {
    public ChildsFavor(Properties properties) {
        super(properties, Grade.ATZILUTH, false);
    }

    /** A drawing of them. */
    public static ItemStack of(ServerPlayer p) {
        ItemStack s = new ItemStack(Relics.CHILDS_FAVOR.get());
        s.set(DataComponents.PROFILE, ResolvableProfile.createResolved(p.getGameProfile()));
        return s;
    }

    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
        ResolvableProfile who = stack.get(DataComponents.PROFILE);
        return who == null ? Optional.empty() : Optional.of(new ChildsDrawing(who));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null) return InteractionResult.PASS;
        BlockEntity be = context.getLevel().getBlockEntity(context.getClickedPos());
        if (!(be instanceof RandomizableContainer chest) || chest.getLootTable() == null) return InteractionResult.PASS;
        if (!(context.getLevel() instanceof ServerLevel level) || !(player instanceof ServerPlayer p)) return InteractionResult.SUCCESS;
        ItemStack relic = wish(level, p, chest, level.getRandom());
        if (relic.isEmpty()) {
            p.sendOverlayMessage(Component.translatable("item.darktorch.childs_favor.no"));
            return InteractionResult.FAIL;
        }
        context.getItemInHand().consume(1, p);
        BlockPos at = context.getClickedPos();
        if (be.getBlockState().getBlock() instanceof ChestBlock) {
            level.blockEvent(at, be.getBlockState().getBlock(), 1, 1);
            level.scheduleTick(at, be.getBlockState().getBlock(), 50);
        }
        level.playSound(null, at, SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1, 1.1f);
        level.playSound(null, at, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1, 1.4f);
        level.sendParticles(ParticleTypes.END_ROD, at.getX() + 0.5, at.getY() + 1.1, at.getZ() + 0.5, 20, 0.3, 0.2, 0.3, 0.02);
        RelicShow.on(p, RelicShow.Kind.CHILDS_FAVOR, 40, 0);
        return InteractionResult.SUCCESS_SERVER;
    }

    /** What the drawing wishes into that chest, put in with what it already held; or empty, if it can't hold a relic. */
    public static ItemStack wish(ServerLevel level, ServerPlayer p, RandomizableContainer chest, RandomSource random) {
        RelicLoot.Floor floor = floor(level.getServer(), chest.getLootTable());
        if (floor == null) return ItemStack.EMPTY;
        ItemStack relic = RelicLoot.wish(floor, random, RelicRegister.of(level), i -> holds(p, i));
        if (relic.isEmpty()) return relic;
        chest.unpackLootTable(p);
        Container c = (Container) chest;
        List<Integer> free = new ArrayList<>();
        for (int i = 0; i < c.getContainerSize(); i++) if (c.getItem(i).isEmpty()) free.add(i);
        if (free.isEmpty()) {
            c.setItem(random.nextInt(c.getContainerSize()), relic);
        } else c.setItem(free.get(random.nextInt(free.size())), relic);
        c.setChanged();
        return relic;
    }

    static boolean holds(Player p, Item item) {
        for (ItemStack s : p.getInventory()) if (s.is(item)) return true;
        for (ItemStack s : Relics.places(p)) if (s.is(item)) return true;
        return false;
    }

    private static final Map<ResourceKey<LootTable>, Optional<RelicLoot.Floor>> FLOORS = new HashMap<>();
    private static final Pattern FLOOR = Pattern.compile("\"floor\"\\s*:\\s*\"([a-z]+)\"");

    /** Which floor's relics a chest's table rolls for, or null if it rolls for none. */
    public static synchronized RelicLoot.@Nullable Floor floor(MinecraftServer server, ResourceKey<LootTable> table) {
        return FLOORS.computeIfAbsent(table, t -> {
            Identifier id = t.identifier();
            var res = server.getResourceManager().getResource(Identifier.fromNamespaceAndPath(id.getNamespace(), "loot_table/" + id.getPath() + ".json"));
            if (res.isEmpty()) return Optional.empty();
            try (var in = res.get().open()) {
                Matcher m = FLOOR.matcher(new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8));
                return m.find() ? Optional.of(RelicLoot.Floor.valueOf(m.group(1).toUpperCase(Locale.ROOT))) : Optional.empty();
            } catch (Exception e) {
                return Optional.empty();
            }
        }).orElse(null);
    }
}
