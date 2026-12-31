package darktorch.garden.makeshift.walk;

/** Too heavy to jump: it goes up only by stairs and slabs, sinks, and walks along the bottom. */
final class MetalStomp extends Walk {
    MetalStomp() {
        super(24, 7, 0.65f);
        climbs = 0.6f;
    }
}
