package darktorch.alchemy;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import darktorch.DarkTorchMod;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;

/**
 * Whose blood it is: a kind of creature, never one of them, so that phials stack (alchemy-spec.md section 6.1). A kind is an
 * entity type tag under darktorch:kin/, or a creature's own type if it's in none. A boss is its own kind, and its blood works
 * only for whoever drew it.
 */
public record Blood(Identifier kind, Optional<UUID> only) {
    public static final Codec<Blood> CODEC = RecordCodecBuilder.create(i -> i.group(Identifier.CODEC.fieldOf("kind").forGetter(Blood::kind), UUIDUtil.CODEC.optionalFieldOf("only").forGetter(Blood::only)).apply(i, Blood::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, Blood> STREAM = ByteBufCodecs.fromCodecWithRegistries(CODEC);

    private static final String KIN = "kin/";
    static final TagKey<EntityType<?>> BOSSES = TagKey.create(Registries.ENTITY_TYPE, DarkTorchMod.id("bosses"));

    /** What came out of it. Only a name and a colour. */
    public enum Of {
        BLOOD(0x9A1420), MARROW(0xE9DDB8), INK(0x22264A), SAP(0xB98A2E), FIRE(0xFF8A2A);

        public final int colour;

        Of(int colour) {
            this.colour = colour;
        }
    }

    /** The kind something is of. */
    public static Identifier kind(Entity e) {
        Identifier own = BuiltInRegistries.ENTITY_TYPE.getKey(e.getType());
        if (boss(e)) return own;
        return e.typeHolder().tags().map(TagKey::location).filter(t -> t.getNamespace().equals(DarkTorchMod.MODID) && t.getPath().startsWith(KIN)).sorted().findFirst().orElse(own);
    }

    static boolean boss(Entity e) {
        return e.typeHolder().is(BOSSES);
    }

    public static Blood drawn(LivingEntity from, UUID by) {
        return new Blood(kind(from), boss(from) ? Optional.of(by) : Optional.empty());
    }

    public boolean worksFor(Entity who) {
        return only.isEmpty() || only.get().equals(who.getUUID());
    }

    public Of substance() {
        return kind.getNamespace().equals(DarkTorchMod.MODID) ? switch (kind.getPath()) {
            case "kin/bones" -> Of.MARROW;
            case "kin/paper" -> Of.INK;
            case "kin/brambles" -> Of.SAP;
            case "kin/wheels", "kin/fires" -> Of.FIRE;
            default -> Of.BLOOD;
        } : Of.BLOOD;
    }

    /** "The Shambling Dead", or a creature's own name. */
    public MutableComponent title() {
        if (kind.getPath().startsWith(KIN)) return Component.translatable("kin." + kind.getNamespace() + "." + kind.getPath().substring(KIN.length()));
        return BuiltInRegistries.ENTITY_TYPE.getOptional(kind).map(t -> t.getDescription().copy()).orElseGet(() -> Component.literal(kind.toString()));
    }
}
