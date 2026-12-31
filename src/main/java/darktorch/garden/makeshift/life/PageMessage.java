package darktorch.garden.makeshift.life;

import darktorch.DarkTorchMod;
import darktorch.garden.makeshift.Record;
import darktorch.garden.makeshift.Records;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;

/** All that a player has found of the makeshifts, sent to them when they open the page. */
public record PageMessage(CompoundTag found) implements CustomPacketPayload {
    public static final Type<PageMessage> TYPE = new Type<>(DarkTorchMod.id("garden_makeshift_page"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PageMessage> CODEC = StreamCodec.composite(ByteBufCodecs.TRUSTED_COMPOUND_TAG, PageMessage::found, PageMessage::new);

    /** Set by the client. */
    public static Consumer<CompoundTag> opens = t -> {};

    @Override
    public Type<PageMessage> type() {
        return TYPE;
    }

    public static void open(ServerPlayer p) {
        if (p.connection.hasChannel(TYPE)) PacketDistributor.sendToPlayer(p, new PageMessage(found(p)));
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
        for (Record r : mine) {
            CompoundTag s = new CompoundTag();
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
        t.putInt("crews", finds.crews);
        t.putInt("tallest", Math.max(tallest, finds.tallestStack));
        t.putInt("stars", stars);
        return t;
    }
}
