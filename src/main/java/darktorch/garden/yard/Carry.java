package darktorch.garden.yard;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import darktorch.DarkTorchMod;
import darktorch.compat.Claims;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Util;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.jspecify.annotations.Nullable;

/** A child on her owner's back: one at a time, through death and doors. {@link Lives} is right about who's carried, and what's kept on the player is only for looking at. */
public final class Carry {
    private Carry() {}

    /**
     * How she looks from behind.
     * @param plinth  her empty block is carried too, for a new home
     * @param worn    for each {@link Part.Place} in order, the part's ordinal plus one with its size in the bits over the first eight, or 0
     * @param refused the game time she last wouldn't get down, or -1
     * @param smock   what she's dressed as and the trim she wears, as {@link YardChild#calling} has them
     * @param act     something she's doing there, from {@link Acts}, and since when; 0 for only riding
     */
    public record Carried(UUID id, boolean freed, boolean plinth, List<Integer> worn, int face, int lean, int notches, long refused, String stone, int act, long since, int smock) {
        static final Carried NOBODY = new Carried(Util.NIL_UUID, false, false, List.of(0, 0, 0), 0, 0, 0, -1, "", 0, 0, 0);
        static final Codec<Carried> CODEC = RecordCodecBuilder.create(i -> i.group(UUIDUtil.CODEC.fieldOf("id").forGetter(Carried::id), Codec.BOOL.fieldOf("freed").forGetter(Carried::freed), Codec.BOOL.fieldOf("plinth").forGetter(Carried::plinth),
                Codec.INT.listOf(3, 3).fieldOf("worn").forGetter(Carried::worn), Codec.INT.fieldOf("face").forGetter(Carried::face), Codec.INT.fieldOf("lean").forGetter(Carried::lean), Codec.INT.fieldOf("notches").forGetter(Carried::notches),
                Codec.LONG.fieldOf("refused").forGetter(Carried::refused), Codec.STRING.optionalFieldOf("stone", "").forGetter(Carried::stone),
                Codec.INT.optionalFieldOf("act", 0).forGetter(Carried::act), Codec.LONG.optionalFieldOf("since", 0L).forGetter(Carried::since), Codec.INT.optionalFieldOf("smock", 0).forGetter(Carried::smock)).apply(i, Carried::new));
        static final StreamCodec<RegistryFriendlyByteBuf, Carried> STREAM = StreamCodec.composite(UUIDUtil.STREAM_CODEC, Carried::id, ByteBufCodecs.BOOL, Carried::freed, ByteBufCodecs.BOOL, Carried::plinth,
                ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list(3)), Carried::worn, ByteBufCodecs.VAR_INT, Carried::face, ByteBufCodecs.INT, Carried::lean, ByteBufCodecs.VAR_INT, Carried::notches, ByteBufCodecs.LONG, Carried::refused, ByteBufCodecs.STRING_UTF8, Carried::stone, ByteBufCodecs.VAR_INT, Carried::act, ByteBufCodecs.LONG, Carried::since, ByteBufCodecs.VAR_INT, Carried::smock, Carried::new);

        static Carried of(Life l, long refused) {
            return new Carried(l.id, l.freed, l.freed && l.home == null, Stream.of(Part.Place.values()).map(p -> packed(l.worn(p), l.size(p))).toList(), l.face, l.lean, l.notches, refused, l.stone, 0, 0, YardChild.packed(l.raised));
        }

        Carried doing(int act, long since) {
            return new Carried(id, freed, plinth, worn, face, lean, notches, refused, stone, act, since, smock);
        }

        public @Nullable Part worn(Part.Place place) {
            return part(worn.get(place.ordinal()));
        }

        public int size(Part.Place place) {
            return worn.get(place.ordinal()) >> 8;
        }
    }

    static int packed(@Nullable Part part, int size) {
        return part == null ? 0 : part.ordinal() + 1 | Math.clamp(size, 1, Part.LARGEST) << 8;
    }

    static @Nullable Part part(int packed) {
        int n = (packed & 255) - 1;
        return n < 0 || n >= Part.values().length ? null : Part.values()[n];
    }

    static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, DarkTorchMod.MODID);
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Carried>> CARRIED = ATTACHMENTS.register("garden_yard_carried",
            () -> AttachmentType.builder(() -> Carried.NOBODY).serialize(Carried.CODEC.fieldOf("carried"), c -> !c.id().equals(Util.NIL_UUID)).copyOnDeath().sync(Carried.STREAM).build());

    /** Who's on a player's back, on either side, or null for nobody. */
    public static @Nullable Carried looks(Player player) {
        Carried c = player.getExistingDataOrNull(CARRIED);
        return c == null || c.id().equals(Util.NIL_UUID) ? null : c;
    }

    /** She does something where she is, once. */
    static void shows(ServerPlayer owner, @Nullable Life l, int act) {
        if (l != null && l.where == Life.Where.CARRIED) owner.setData(CARRIED, Carried.of(l, -1).doing(act, owner.level().getGameTime()));
    }

    /** Puts what the player has right, whatever happened while either wasn't there. */
    static void matches(Lives lives, ServerPlayer owner, Life l) {
        Carried has = looks(owner);
        if (has != null && !has.id().equals(l.id)) {
            Life other = lives.get(has.id());
            // Two at once can't be. Whoever's shown stays, and this one goes home if she has one.
            if (other != null && other.where == Life.Where.CARRIED && other.owner.equals(owner.getUUID())) {
                lives.goesHome(l);
                return;
            }
        }
        Carried is = Carried.of(l, has == null ? -1 : has.refused());
        if (has != null) is = is.doing(has.act(), has.since());
        if (!is.equals(has)) owner.setData(CARRIED, is);
    }

    /** At login: what the world remembers wins. */
    static void joined(ServerPlayer player) {
        Carried has = looks(player);
        Lives lives = Lives.of(player.level().getServer());
        if (has != null) {
            Life l = lives.get(has.id());
            if (l == null || l.where != Life.Where.CARRIED || !l.owner.equals(player.getUUID())) player.setData(CARRIED, Carried.NOBODY);
        }
        for (Life l : lives.ofOwner(player.getUUID())) lives.putBack(player.level().getServer(), l);
        for (Life l : lives.ofOwner(player.getUUID())) if (l.where == Life.Where.CARRIED) matches(lives, player, l);
    }

    /** Dead or gone, they aren't carrying a plinth any more. A child by herself stays with them. */
    static void dropped(ServerPlayer player) {
        Lives lives = Lives.of(player.level().getServer());
        for (Life l : lives.ofOwner(player.getUUID())) lives.putBack(player.level().getServer(), l);
    }

    /** Onto her owner's back. A child in her block brings it along, and one whose plinth is lifted brings that. */
    static boolean lift(Lives lives, ServerPlayer owner, Life l, boolean plinth) {
        if (!l.owner.equals(owner.getUUID())) {
            Gifts.says(owner, "not_yours");
            return false;
        }
        if (looks(owner) != null || l.where == Life.Where.CARRIED) {
            Gifts.says(owner, "one_at_a_time");
            return false;
        }
        if (l.asleep > 0 || l.where == Life.Where.SCHOOL) return false;
        YardChild body = lives.body(l);
        if (body != null) lives.leaves(owner.level(), l, body.position());
        lives.gone(l);
        if (plinth && l.freed && l.home != null) {
            ServerLevel at = owner.level().getServer().getLevel(l.home.dimension());
            if (at != null && at.getBlockState(l.home.pos()).is(Yard.PLINTH.get())) at.setBlock(l.home.pos(), Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        }
        l.was = plinth && l.freed ? l.home : null;
        if (plinth || !l.freed) l.home = null;
        l.where = Life.Where.CARRIED;
        l.visit = null;
        lives.setDirty();
        owner.setData(CARRIED, Carried.of(l, -1));
        return true;
    }

    /** Down where she's put. False if she'd rather hold on, which {@link Carried#refused} tells everyone who can see her. */
    static boolean down(ServerPlayer owner, Vec3 at) {
        Lives lives = Lives.of(owner.level().getServer());
        Carried c = looks(owner);
        Life l = c == null ? null : lives.get(c.id());
        if (l == null) return false;
        ServerLevel level = owner.level();
        boolean plinth = l.freed && l.home == null;
        Vec3 to = Hops.nearest(level, at, 1, v -> !plinth || v.y == Math.floor(v.y) && level.getBlockState(BlockPos.containing(v)).canBeReplaced() && level.getFluidState(BlockPos.containing(v)).isEmpty());
        if (to == null || !suits(lives, level, l, to) || !Claims.mayTake(level, BlockPos.containing(to), owner.getUUID())) {
            owner.setData(CARRIED, Carried.of(l, level.getGameTime()));
            Gifts.says(owner, "holds_on");
            return false;
        }
        l.where = Life.Where.HOME;
        boolean camp = l.home == null && l.camp != null && Camps.near(level, BlockPos.containing(to)) != null;
        if (camp) {
            l.where = Life.Where.GUEST;
            l.visit = new Life.Spot(level.dimension(), to);
        } else if (plinth) {
            l.faces = owner.getDirection().getOpposite();
            lives.homeAt(level, l, BlockPos.containing(to));
            lives.plinth(level, l);
            if (l.was != null) lives.follow(level, l, l.was);
            l.was = null;
            to = null;
        } else if (!l.freed) {
            l.home = new Life.Spot(level.dimension(), to);
            l.camp = null;
        }
        else if (!lives.inYard(l.owner, level, BlockPos.containing(to))) {
            l.where = Life.Where.GUEST;
            l.visit = new Life.Spot(level.dimension(), to);
        }
        // Somewhere else than home: a camp, a fire or a friend's yard, and you took her there.
        if (l.where == Life.Where.GUEST) {
            Camps.Camp by = Camps.near(level, BlockPos.containing(to));
            l.raised.does(Raising.Tally.AWAY, "to_" + (by == null ? "a_yard" : by.trick() + "_" + by.light().asLong()), true);
        }
        lives.setDirty();
        owner.setData(CARRIED, Carried.NOBODY);
        lives.appears(level, l, to, owner.getYRot() + 180);
        return true;
    }

    /** Whether she'll get down there: at home, in anybody's yard, or by a camp. A new home has to be in the overworld, and any but the first in her owner's yard. */
    private static boolean suits(Lives lives, ServerLevel level, Life l, Vec3 at) {
        BlockPos pos = BlockPos.containing(at);
        if (l.home == null && l.camp != null && level.dimension() != Level.OVERWORLD) return Camps.near(level, pos) != null;
        if (l.home == null) return level.dimension() == Level.OVERWORLD && (lives.first(l.owner) == l || lives.first(l.owner) == null || lives.inYard(l.owner, level, pos));
        return lives.inAnyYard(level, pos) || Camps.near(level, pos) != null;
    }

    /** Sneaking with an empty hand on the ground sets her down there. */
    static void used(PlayerInteractEvent.RightClickBlock event) {
        Player p = event.getEntity();
        if (event.getHand() != InteractionHand.MAIN_HAND || !p.isSecondaryUseActive() || !event.getItemStack().isEmpty() || looks(p) == null) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        if (!(p instanceof ServerPlayer owner)) return;
        BlockPos on = event.getPos();
        Direction face = event.getFace();
        Vec3 at = face == null || face == Direction.UP ? new Vec3(on.getX() + 0.5, event.getHitVec().getLocation().y, on.getZ() + 0.5) : Vec3.atBottomCenterOf(on.relative(face));
        down(owner, at);
    }

    /** A tuft of grass is bigger than she is, so whatever's done to one that she's standing in or behind is done to her. */
    static void through(PlayerInteractEvent.RightClickBlock event) {
        Player p = event.getEntity();
        if (p.isSpectator() || looks(p) != null) return;
        YardChild c = behind(p, event.getPos());
        if (c == null) return;
        InteractionResult did = p.interactOn(c, event.getHand(), Vec3.ZERO);
        if (!did.consumesAction()) return;
        event.setCanceled(true);
        event.setCancellationResult(did);
    }

    /** The child they'd be looking at but for the plant at that place. */
    static @Nullable YardChild behind(Player p, BlockPos plant) {
        Level level = p.level();
        if (!level.getBlockState(plant).getCollisionShape(level, plant).isEmpty()) return null;
        Vec3 eye = p.getEyePosition(), to = eye.add(p.getLookAngle().scale(p.entityInteractionRange()));
        to = level.clip(new ClipContext(eye, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p)).getLocation();
        YardChild found = null;
        for (YardChild c : level.getEntitiesOfClass(YardChild.class, new AABB(eye, to).inflate(1), YardChild::isPickable)) {
            Vec3 hit = c.getBoundingBox().clip(eye, to).orElse(null);
            if (hit == null) continue;
            to = hit;
            found = c;
        }
        return found;
    }
}
