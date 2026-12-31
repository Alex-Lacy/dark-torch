package darktorch.garden.makeshift;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import darktorch.DarkTorchMod;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.storage.SavedDataStorage;
import org.jspecify.annotations.Nullable;

/** Every somebody the world has, and what each owner has found, kept with the world. Everyone reads and writes them through here. */
public final class Records {
    private Records() {}

    /** What one player has found, for the page. */
    public static final class Finds {
        /** Bits: crews beaten, stamps carved (by mark number), kinds of country and floor whose somebody they have met. */
        public int crews, stamps, met;
        public int tallestStack;
        transient Runnable changed = () -> {};

        public void changed() {
            changed.run();
        }

        private static final Codec<Finds> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.INT.optionalFieldOf("crews", 0).forGetter(f -> f.crews), Codec.INT.optionalFieldOf("stamps", 0).forGetter(f -> f.stamps),
                Codec.INT.optionalFieldOf("met", 0).forGetter(f -> f.met), Codec.INT.optionalFieldOf("tallest_stack", 0).forGetter(f -> f.tallestStack)).apply(i, (crews, stamps, met, tallest) -> {
                    Finds f = new Finds();
                    f.crews = crews;
                    f.stamps = stamps;
                    f.met = met;
                    f.tallestStack = tallest;
                    return f;
                }));
    }

    /** The book itself. */
    public static final class Book extends SavedData {
        private final Map<UUID, Record> all = new HashMap<>();
        private final Map<UUID, Finds> finds = new HashMap<>();

        public static final Codec<Book> CODEC = RecordCodecBuilder.create(i -> i.group(CompoundTag.CODEC.listOf().fieldOf("records").forGetter(Book::written),
                Codec.unboundedMap(UUIDUtil.STRING_CODEC, Finds.CODEC).optionalFieldOf("finds", Map.of()).forGetter(b -> Map.copyOf(b.finds))).apply(i, Book::read));

        /** One that nobody has and that came for nobody isn't anybody yet, and goes with its body. */
        private List<CompoundTag> written() {
            return all.values().stream().filter(r -> r.owner != null || r.meant != null).map(Record::save).toList();
        }

        private static Book read(List<CompoundTag> records, Map<UUID, Finds> finds) {
            Book b = new Book();
            for (CompoundTag t : records) b.add(Record.load(t));
            finds.forEach((id, f) -> {
                f.changed = b::setDirty;
                b.finds.put(id, f);
            });
            return b;
        }

        private Record add(Record r) {
            r.changed = this::setDirty;
            all.put(r.id, r);
            setDirty();
            return r;
        }

        /** Everybody, in no order. */
        public Collection<Record> everybody() {
            return all.values();
        }
    }

    private static final SavedDataType<Book> TYPE = new SavedDataType<>(DarkTorchMod.id("garden_makeshift_records"), Book::new, Book.CODEC);

    public static Book book(MinecraftServer server) {
        return server.getDataStorage().computeIfAbsent(TYPE);
    }

    /** Writes the book to the disk and reads it back into a new one, as stopping the server and starting it again does. False if nothing could be read. */
    public static boolean reopen(MinecraftServer server) {
        server.getDataStorage().saveAndJoin();
        Book again = new SavedDataStorage(server.getWorldPath(LevelResource.DATA), server.getFixerUpper(), server.registryAccess()).get(TYPE);
        if (again == null) return false;
        server.getDataStorage().set(TYPE, again);
        return true;
    }

    /** The record a body is the view of. A body without one is given one of its own, wild. Server only. */
    public static Record of(Makeshift m) {
        Book book = book(((ServerLevel) m.level()).getServer());
        Record r = m.record == null ? null : book.all.get(m.record);
        if (r != null) return r;
        r = new Record();
        if (m.record != null) r.id = m.record;
        r.dots = m.dots();
        r.habit = m.habit();
        r.learned = m.learned();
        r.mark = m.mark().ordinal();
        r.star = m.star();
        r.starLast = m.starLast();
        r.sits = m.sits();
        for (int i = 0; i < 3; i++) r.wear(i, m.block(i));
        m.record = r.id;
        return book.add(r);
    }

    public static @Nullable Record get(ServerLevel level, UUID id) {
        return book(level.getServer()).all.get(id);
    }

    /** Somebody new. */
    public static Record add(MinecraftServer server, Record r) {
        return book(server).add(r);
    }

    /** Only for a wild one that somebody new takes the place of. */
    public static void forget(MinecraftServer server, Record r) {
        if (r.owner != null) return;
        book(server).all.remove(r.id);
        book(server).setDirty();
    }

    public static Finds finds(ServerLevel level, UUID player) {
        Book book = book(level.getServer());
        return book.finds.computeIfAbsent(player, p -> {
            Finds f = new Finds();
            f.changed = book::setDirty;
            return f;
        });
    }

    /** Two makeshifts have shared something: a knock passed on, a climb, a duet, a nap side by side, a game. Only two that are somebody's can. */
    public static void shared(Makeshift a, Makeshift b) {
        if (!owned(a, b)) return;
        Record ra = of(a), rb = of(b);
        ra.friends.merge(rb.id, 1, Integer::sum);
        rb.friends.merge(ra.id, 1, Integer::sum);
        ra.changed();
        rb.changed();
    }

    /** How many climbs and knocks two must share before one will hold on to the other. */
    public static final int GRIPS = 5;

    /** Two have shared a climb or a knock, which counts for this besides. True when that makes them, just now, two who hold on to each other. */
    public static boolean gripped(Makeshift a, Makeshift b) {
        if (!owned(a, b)) return false;
        Record ra = of(a), rb = of(b);
        int now = ra.grips.merge(rb.id, 1, Integer::sum);
        rb.grips.put(ra.id, now);
        ra.changed();
        rb.changed();
        return now == GRIPS;
    }

    /** Whether the two would hold on to each other. */
    public static boolean grips(Makeshift a, Makeshift b) {
        return a != b && !a.level().isClientSide() && of(a).grips.getOrDefault(of(b).id, 0) >= GRIPS;
    }

    private static boolean owned(Makeshift a, Makeshift b) {
        return a != b && !a.level().isClientSide() && of(a).owner != null && of(b).owner != null;
    }
}
