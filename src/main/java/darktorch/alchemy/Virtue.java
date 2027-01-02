package darktorch.alchemy;

import com.mojang.serialization.Codec;
import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.StringRepresentable;
import org.jspecify.annotations.Nullable;

/** What a thing is, and so what it does in the pot (alchemy-spec.md section 3). Seven of the twelve are built. */
public enum Virtue implements StringRepresentable {
    LIGHTNESS(0xCDB7F5), LIGHT(0xFFD24A), DARK(0x1D1629), FIRE(0xEE5A1C), MERCY(0xF598B4), HARDNESS(0xD8C79A), SIGHT(0x2FB79A);

    public static final Codec<Virtue> CODEC = StringRepresentable.fromEnum(Virtue::values);

    /** The colour it gives the water. */
    public final int colour;

    Virtue(int colour) {
        this.colour = colour;
    }

    /** What it cancels with, both being lost, or null. The other pairs wait for virtues that aren't built: Fire and Cold, Lightness and Binding, Mercy and Rot. */
    public @Nullable Virtue opposite() {
        return switch (this) {
            case LIGHT -> DARK;
            case DARK -> LIGHT;
            default -> null;
        };
    }

    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }

    public MutableComponent title() {
        return Component.translatable("virtue.darktorch." + getSerializedName());
    }

    public static @Nullable Virtue named(String name) {
        for (Virtue v : values()) if (v.getSerializedName().equals(name)) return v;
        return null;
    }
}
