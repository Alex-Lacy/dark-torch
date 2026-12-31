package darktorch.garden.makeshift.life;

import darktorch.garden.makeshift.Family;
import darktorch.garden.makeshift.Makeshift;
import darktorch.garden.makeshift.Mark;
import darktorch.garden.makeshift.game.Crew;
import darktorch.garden.makeshift.life.abyss.Where;
import darktorch.garden.makeshift.play.Move;
import java.util.stream.IntStream;
import net.minecraft.core.GlobalPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** The page as somebody would see it who had found a great deal, about whoever asks for it. All of it is made up and none of it is kept. */
final class PageSample {
    private PageSample() {}

    static CompoundTag of(ServerPlayer p) {
        CompoundTag t = new CompoundTag();
        ListTag all = new ListTag();
        var here = p.level().dimension();
        int floor = Where.floor(here, p.getX(), p.getZ());
        int[] holds = {-1, 0, 1, 0, 3, -1, 4, 5, 2, 6};
        for (int i = 0; i < 10; i++) {
            CompoundTag s = new CompoundTag();
            s.putInt("dots", i);
            s.putInt("habit", Arrivals.habit(p.getUUID(), i));
            s.putLong("learned", i % 3 == 0 ? 0 : 5L << i * 3 & (1L << Move.values().length) - 1);
            s.putInt("won", i);
            s.putInt("lost", i / 2);
            s.putInt("rally", i * 2);
            s.putInt("from", i);
            s.putBoolean("star", i < 6);
            s.putBoolean("star_last", i < 2);
            s.putBoolean("sits", i == 2);
            if (i == 0) s.putString("name", "Lintel");
            s.putIntArray("grips", holds[i] < 0 ? new int[0] : i == 4 ? new int[] {1, 3} : new int[] {holds[i]});
            // Some all round about, one carried, and one on a floor.
            Vec3 at = p.position().add(Vec3.directionFromRotation(0, i * 47).scale(8 + i * 12)).add(0, i == 3 ? 30 : 0, 0);
            s.put("where", i == 1 ? PageMessage.place(here, null, floor) : i > 6 ? PageMessage.place(darktorch.abyss.Abyss.LEVEL, at, i) : PageMessage.place(here, at, floor));
            all.add(s);
        }
        t.put("somebodies", all);
        t.putLongArray("worn", new long[] {(1L << Family.values().length) - 1, 0b10101101101101101101L, 0b11011011L});
        t.putLong("marks", (1L << Mark.values().length) - 1);
        t.putInt("met", 0x3FF);
        t.putInt("crews_beaten", 1);
        t.putInt("tallest", Makeshift.HABITS);
        t.putInt("stars", 6);
        ListTag crews = new ListTag();
        IntStream.rangeClosed(1, Crew.CREWS).forEach(k -> crews.add(PageMessage.crew(k, k == 1,
                k == 2 && here != Level.OVERWORLD ? null : GlobalPos.of(here, p.blockPosition().offset(k % 2 == 0 ? -20 * k : 90 * k, 0, 30 - 60 * k)), k < 6)));
        t.put("crews", crews);
        return t;
    }
}
