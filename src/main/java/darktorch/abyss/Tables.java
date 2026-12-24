package darktorch.abyss;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import darktorch.DarkTorchMod;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * The tables this world made, on any floor, on which something small might stand. Whatever builds one says so while the
 * chunk is made (AbyssGenerator.Builder.table), and its chunk remembers it. What a player puts down is never one.
 */
public final class Tables {
    private Tables() {}

    /** One free place on a table. {@code oneIn} is how rarely it holds the jar: one time in so many. */
    public record Place(BlockPos at, int oneIn) {
        public static final Codec<Place> CODEC = RecordCodecBuilder.create(i -> i.group(
                BlockPos.CODEC.fieldOf("at").forGetter(Place::at),
                Codec.INT.fieldOf("one_in").forGetter(Place::oneIn)).apply(i, Place::new));
    }

    /** A table few come across, one in every camp, and one of the many in a city or a library. */
    public static final int RARE_TABLE = 15, CAMP_TABLE = 30, COMMON_TABLE = 60;

    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, DarkTorchMod.MODID);
    private static final DeferredHolder<AttachmentType<?>, AttachmentType<List<Place>>> PLACES = ATTACHMENTS.register("abyss_tables",
            () -> AttachmentType.<List<Place>>builder(() -> List.of()).serialize(Place.CODEC.listOf().fieldOf("tables"), l -> !l.isEmpty()).build());

    static void register(IEventBus modBus) {
        ATTACHMENTS.register(modBus);
    }

    public static void add(ChunkAccess chunk, Place place) {
        List<Place> all = new ArrayList<>(chunk.getData(PLACES));
        all.removeIf(p -> p.at.equals(place.at));
        all.add(place);
        chunk.setData(PLACES, List.copyOf(all));
    }

    /** Takes out and returns every table within reach that will do. The caller has looked at them, so they don't come up again. */
    public static List<Place> take(ServerLevel level, Vec3 from, double reach, Predicate<Place> wanted) {
        List<Place> out = new ArrayList<>();
        for (int cx = SectionPos.blockToSectionCoord(from.x - reach); cx <= SectionPos.blockToSectionCoord(from.x + reach); cx++)
            for (int cz = SectionPos.blockToSectionCoord(from.z - reach); cz <= SectionPos.blockToSectionCoord(from.z + reach); cz++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(cx, cz);
                if (chunk == null || !chunk.hasData(PLACES)) continue;
                List<Place> left = new ArrayList<>(chunk.getData(PLACES));
                if (left.removeIf(p -> Vec3.atCenterOf(p.at).distanceToSqr(from) < reach * reach && wanted.test(p) && out.add(p))) chunk.setData(PLACES, List.copyOf(left));
            }
        return out;
    }
}
