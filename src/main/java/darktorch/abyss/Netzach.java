package darktorch.abyss;

import darktorch.DarkTorchMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Netzach, the Dead Garden. Nothing there stays dead: see {@link Bodies}. */
public final class Netzach {
    private Netzach() {}

    static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, DarkTorchMod.MODID);
    /** The pomegranate's price: for as long as it lasts, nothing takes you upward but your own feet. */
    public static final DeferredHolder<MobEffect, MobEffect> BOUND = EFFECTS.register("bound_below", () -> new Plain(MobEffectCategory.NEUTRAL, 0x8A1C22)
            .addAttributeModifier(Attributes.JUMP_STRENGTH, DarkTorchMod.id("bound_below"), -1, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));

    static final class Plain extends MobEffect {
        Plain(MobEffectCategory category, int colour) {
            super(category, colour);
        }
    }
}
