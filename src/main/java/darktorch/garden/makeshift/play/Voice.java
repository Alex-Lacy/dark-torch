package darktorch.garden.makeshift.play;

import darktorch.garden.makeshift.Family;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;

/** What a head sings with: what a note block over that block would play, or for a block of the Abyss that has nothing of its own, its family's. */
public final class Voice {
    private Voice() {}

    public static NoteBlockInstrument of(BlockState head) {
        NoteBlockInstrument own = head.instrument();
        if (own != NoteBlockInstrument.HARP) return own;
        return switch (Family.of(head)) {
            case ASH -> NoteBlockInstrument.SNARE;
            case STAR -> NoteBlockInstrument.CHIME;
            case NIGHT -> NoteBlockInstrument.DIDGERIDOO;
            case MERCY -> NoteBlockInstrument.FLUTE;
            case WRATH -> NoteBlockInstrument.BASEDRUM;
            case GILT -> NoteBlockInstrument.BELL;
            case LAUREL -> NoteBlockInstrument.GUITAR;
            case PAPER -> NoteBlockInstrument.HAT;
            case DREAM -> NoteBlockInstrument.PLING;
            case KINGDOM -> NoteBlockInstrument.BASS;
            default -> own;
        };
    }
}
