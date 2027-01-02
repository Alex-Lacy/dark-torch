package darktorch.garden.makeshift.life;

import darktorch.DarkTorchMod;
import darktorch.garden.makeshift.Record;
import darktorch.garden.makeshift.Records;
import darktorch.garden.makeshift.game.Crew;
import darktorch.garden.makeshift.game.Places;
import darktorch.garden.makeshift.life.abyss.Where;
import com.mojang.serialization.Codec;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.stream.IntStream;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jspecify.annotations.Nullable;

/** All that a player has found of the makeshifts, sent to them when they open the page. */
public record PageMessage(CompoundTag found) implements CustomPacketPayload {
    public static final Type<PageMessage> TYPE = new Type<>(DarkTorchMod.id("garden_makeshift_page"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PageMessage> CODEC = StreamCodec.composite(ByteBufCodecs.TRUSTED_COMPOUND_TAG, PageMessage::found, PageMessage::new);

    public static final Codec<List<Block>> BLOCKS = BuiltInRegistries.BLOCK.byNameCodec().listOf();

    /** Set by the client. */
    public static Consumer<CompoundTag> opens = t -> {};

    @Override
    public Type<PageMessage> type() {
        return TYPE;
    }

    public static void open(ServerPlayer p) {
        open(p, found(p));
    }

    static void open(ServerPlayer p, CompoundTag found) {
        if (p.connection.hasChannel(TYPE)) PacketDistributor.sendToPlayer(p, new PageMessage(found));
    }

    public static CompoundTag found(ServerPlayer p) {
        UUID me = p.getUUID();
        List<Record> mine = new ArrayList<>();
        for (Record r : Records.book(p.level().getServer()).everybody()) if (me.equals(r.owner) || r.owner == null && me.equals(r.meant) && r.woken) mine.add(r);
        mine.sort(Comparator.comparingInt((Record r) -> r.from < 0 ? Integer.MAX_VALUE : r.from).thenComparing(r -> r.id));
        CompoundTag t = new CompoundTag();
        ListTag all = new ListTag();
        long[] worn = new long[3];
        long marks = 0;
        int stars = 0, tallest = 0;
        Map<UUID, Where.Place> places = new HashMap<>();
        for (Where.Place at : Where.where(p)) places.put(at.record(), at);
        for (Record r : mine) {
            CompoundTag s = new CompoundTag();
            // Those before it that it would hold on to, and that would hold on to it, by their places on this list.
            s.putIntArray("grips", IntStream.range(0, all.size()).filter(i -> r.grips.getOrDefault(mine.get(i).id, 0) >= Records.GRIPS).toArray());
            if (places.get(r.id) instanceof Where.Place at) s.put("where", place(at.dimension(), at.at(), at.floor()));
            s.putBoolean("sits", r.sits);
            s.putBoolean("star_last", r.starLast);
            s.putInt("dots", r.dots);
            s.putInt("habit", r.habit);
            s.putLong("learned", r.learned);
            s.putInt("won", r.headsWon);
            s.putInt("lost", r.headsLost);
            s.putInt("rally", r.longestRally);
            s.putInt("from", r.from);
            s.putBoolean("star", r.star);
            if (r.name != null) s.putString("name", r.name);
            Record friend = r.bestFriend() == null ? null : Records.get(p.level(), r.bestFriend());
            if (friend != null) {
                s.putInt("friend", friend.dots);
                if (friend.name != null) s.putString("friend_name", friend.name);
            }
            all.add(s);
            for (int i = 0; i < 3; i++) worn[i] |= r.worn[i];
            marks |= r.marksWorn | 1L << r.mark;
            if (r.star) stars++;
            tallest = Math.max(tallest, r.tallestStack);
        }
        var finds = Records.finds(p.level(), me);
        t.put("somebodies", all);
        t.putLongArray("worn", worn);
        t.putLong("marks", marks);
        t.putInt("met", finds.met);
        t.putInt("stamps", finds.stamps);
        t.putInt("crews_beaten", finds.crews);
        t.putInt("tallest", Math.max(tallest, finds.tallestStack));
        t.putInt("stars", stars);
        t.put("crews", crews(p, finds.crews));
        return t;
    }

    /** Somewhere, for the page to point at: no place at all is in their own pack. */
    static CompoundTag place(ResourceKey<Level> dimension, @Nullable Vec3 at, int floor) {
        CompoundTag t = new CompoundTag();
        t.putString("in", dimension.identifier().toString());
        t.putInt("floor", floor);
        if (at != null) t.store("at", Vec3.CODEC, at);
        return t;
    }

    /** Every crew there is, each with what its members wear, whether it is beaten, and where it is if they may be shown. */
    private static ListTag crews(ServerPlayer p, int beaten) {
        ListTag all = new ListTag();
        for (int which = 1; which <= Crew.CREWS; which++)
            all.add(crew(which, (beaten >> which - 1 & 1) != 0, Places.crew(p.level().getServer(), which), Places.found(p, which)));
        return all;
    }

    /** One crew. Those of the overworld are pointed to as soon as they are anywhere, and those of a floor only once this player has found them. */
    static CompoundTag crew(int which, boolean beaten, @Nullable GlobalPos at, boolean found) {
        CompoundTag t = new CompoundTag();
        t.store("wears", BLOCKS, Totems.of(which));
        t.putBoolean("beaten", beaten);
        int home = Totems.floor(which);
        t.putInt("home", home);
        if (at != null && (home < 0 || found)) t.put("where", place(at.dimension(), Vec3.atBottomCenterOf(at.pos()), Where.floor(at.dimension(), at.pos().getX(), at.pos().getZ())));
        return t;
    }
}
