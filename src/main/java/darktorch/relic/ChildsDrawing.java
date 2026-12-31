package darktorch.relic;

import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.component.ResolvableProfile;

/** What a pack shows of A Child's Favor when it's pointed at: the drawing itself, of whoever it was drawn for. */
public record ChildsDrawing(ResolvableProfile who) implements TooltipComponent {}
