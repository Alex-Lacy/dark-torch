package darktorch.garden.yard;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Children who have gone off with a school (The Yard, section 20). Their plinths and places are kept, and a tap on her plinth has any of them home. When her school comes she's one of those who do, but it's only somebody who looks like her: nothing done there is written down of her. */
final class Pupils {
    private Pupils() {}

    /** As many as one school takes. */
    static final int MOST = 3;

    static List<Life> at(ServerLevel level, UUID owner, School school) {
        return Lives.of(level.getServer()).ofOwner(owner).stream().filter(l -> l.where() == Life.Where.SCHOOL && l.raised.school() == school).limit(MOST).toList();
    }

    /** Somebody in her stone, with everything on that she was given. */
    static YardChild like(ServerLevel level, Life l) {
        YardChild c = Yard.CHILD.get().create(level, EntitySpawnReason.COMMAND);
        c.addTag(Tricks.PASSING);
        c.looksLike(l);
        return c;
    }

    /** What she's most practised at of all that goes with a part, which she teaches her school, or null if she knows nothing like that. */
    static @Nullable Part practised(Life l) {
        List<Part> all = new ArrayList<>(Floors.TRICKS.keySet());
        all.removeIf(p -> l.gifts(p) == 0 && !l.knows(Floors.TRICKS.get(p)));
        return all.stream().max(Comparator.<Part>comparingInt(l::gifts).thenComparing(p -> l.worn(p.place) == p).thenComparing(Comparator.<Part>naturalOrder().reversed())).orElse(null);
    }

    static int looks(Part of) {
        return Plays.LOOKS.getOrDefault(Floors.TRICKS.get(of), of == Part.HORNS ? Acts.BUTT : Acts.ROLL);
    }

    /** Her plinth's been tapped. If she's in the middle of a day here, she comes when that's over. */
    static void called(ServerPlayer p, Life l) {
        FieldDay d = FieldDay.of(p.getUUID());
        if (d != null && d.keeps(l.id)) Gifts.says(p, "school_playing");
        else home(p.level(), l, d == null ? null : d.leaves(l.id));
    }

    /** She's home, and knows what they know there. from: where she's to be seen first, or null to come in from the edge. */
    static void home(ServerLevel at, Life l, @Nullable Vec3 from) {
        School school = l.raised.school();
        Lives lives = Lives.of(at.getServer());
        if (school == null || !lives.goesHome(l)) return;
        ServerLevel level = l.home == null ? null : at.getServer().getLevel(l.home.dimension());
        if (level == null) return;
        if (from == null) from = OldFriends.edge(level, l.home.at(), l.home.at());
        YardChild c = lives.appears(level, l, from, l.faces.toYRot());
        c.wakes(level, true);
        Tricks.learnt(level, c, school.trick());
        Vec3 plinth = l.home.at();
        c.starts(List.of(Steps.doing(Acts.WAVE, 20, you(level, l.owner)), Floors.ifCan(plinth, 0.8, 2.5), Steps.doing(Acts.GLAD, YardChild.GLADDENS, null)), null);
    }

    private static @Nullable Vec3 you(ServerLevel level, UUID owner) {
        return level.getPlayerByUUID(owner) == null ? null : level.getPlayerByUUID(owner).position();
    }
}
