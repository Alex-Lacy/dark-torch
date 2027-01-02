package darktorch.alchemy;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import darktorch.alchemy.Ripening.Stage;
import darktorch.alchemy.Ripening.Times;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

/** What's in a pot, and how far along it is. The server decides everything; a client keeps its own count of the cooking between what it's told, only for the look of it. */
public final class PotBlockEntity extends BlockEntity {
    public static final int HOLDS = 3;
    /** How long everybody's count can drift before the server says it again. */
    private static final int SAY = 100;

    /** One measure, or a thing of no virtue that a receipt asked for. */
    public record Measure(Optional<Virtue> virtue, Item item) {
        static final Codec<Measure> CODEC = RecordCodecBuilder.create(i -> i.group(Virtue.CODEC.optionalFieldOf("virtue").forGetter(Measure::virtue), BuiltInRegistries.ITEM.byNameCodec().fieldOf("item").forGetter(Measure::item)).apply(i, Measure::new));
    }

    private record Loose(Item item, int count) {
        static final Codec<Loose> CODEC = RecordCodecBuilder.create(i -> i.group(BuiltInRegistries.ITEM.byNameCodec().fieldOf("item").forGetter(Loose::item), Codec.INT.fieldOf("count").forGetter(Loose::count)).apply(i, Loose::new));
    }

    private final List<Measure> measures = new ArrayList<>();
    private final List<Loose> loose = new ArrayList<>();
    private Optional<Blood> blood = Optional.empty();
    private boolean gunpowder, drawn, extraGiven;
    /** A brew poured back in, and the draughts it was poured from. */
    private Optional<Brew> returned = Optional.empty();
    private final List<ItemStack> poured = new ArrayList<>();
    /** A great work with every step done. */
    private Optional<Identifier> work = Optional.empty();
    private double cook;
    private String tendedBy = "";
    /** Ticks over a fire since the brew last began, for the sounds. */
    private int clock;

    public PotBlockEntity(BlockPos pos, BlockState state) {
        super(Alchemy.POT_ENTITY.get(), pos, state);
    }

    // ---- What's in it ----

    public List<Virtue> virtues() {
        return measures.stream().flatMap(m -> m.virtue.stream()).toList();
    }

    public List<Measure> measures() {
        return List.copyOf(measures);
    }

    public Optional<Blood> blood() {
        return blood;
    }

    public Optional<Identifier> work() {
        return work;
    }

    public boolean gunpowder() {
        return gunpowder;
    }

    public boolean isReturned() {
        return returned.isPresent();
    }

    public int looseOf(Item item) {
        return loose.stream().filter(l -> l.item == item).mapToInt(Loose::count).sum();
    }

    /** Everything in it that's short of a measure, and waits for more. */
    public List<Item> waiting() {
        return loose.stream().map(Loose::item).toList();
    }

    public String tendedBy() {
        return tendedBy;
    }

    public Heat heat() {
        return level == null ? Heat.NONE : Heat.under(level, worldPosition);
    }

    public Times times() {
        return Ripening.times(measures.size(), returned.map(b -> b.returns() + 1).orElse(0));
    }

    public Stage stage() {
        return times().at(cook);
    }

    /** Whether there's a whole brew in it, that a fire would ripen. */
    public boolean brewing() {
        if (work.isPresent()) return true;
        if (measures.isEmpty() || measures.stream().anyMatch(m -> m.virtue.isEmpty())) return false;
        return returned.map(b -> Brew.parts(virtues()).equals(b.parts()) && blood.equals(b.blood())).orElse(true);
    }

    private boolean bare() {
        return measures.isEmpty() && loose.isEmpty() && blood.isEmpty() && !gunpowder && returned.isEmpty() && work.isEmpty();
    }

    /** For a test: how far along it is, in civil ticks. */
    public void cook(double ticks) {
        cook = ticks;
        said();
    }

    // ---- Putting things in ----

    /** Offers it something. Returns how many of the stack went in: none, if it's spat out. */
    int offer(ServerPlayer who, ItemStack stack) {
        Heat heat = heat();
        if (heat == Heat.NONE || drawn || stack.isEmpty() || !(level instanceof ServerLevel server)) return 0;
        int took = take(who, stack, heat, server);
        if (took > 0) {
            tendedBy = who.getGameProfile().name();
            said();
        }
        return took;
    }

    /** Why it was spat out: it's nothing for a pot, or not for this one; or there's no room for it; or it comes too late. */
    enum Refusal { USELESS, FULL, PAST }

    Refusal refusal(ItemStack stack) {
        Ingredients.Line line = Ingredients.of(stack);
        if (line == null && !stack.is(Items.GUNPOWDER) && !stack.is(Alchemy.PHIAL.get())) return Refusal.USELESS;
        if (drawn || work.isPresent() || measures.stream().anyMatch(m -> m.virtue.isEmpty())) return Refusal.PAST;
        return line != null && !line.ash() && (measures.size() >= HOLDS || returned.isPresent() && brewing()) ? Refusal.FULL : Refusal.USELESS;
    }

    private int take(ServerPlayer who, ItemStack stack, Heat heat, ServerLevel server) {
        int asked = Receipts.takes(who, this, stack, heat);
        if (asked > 0) {
            measures.add(new Measure(Optional.empty(), stack.getItem()));
            work = Receipts.finished(who, this, heat);
            again();
            sound(PotSounds.PAGE.get(), 1f, 0.9f);
            sound(PotSounds.SWIRL.get(), 0.6f, 0.8f);
            steam(server, null, 10);
            return asked;
        }
        Ingredients.Line line = Ingredients.of(stack);
        if (line != null && line.ash()) return measures.isEmpty() ? 0 : add(stack, line, server);
        // Once a receipt's own thing is in, only its next step or ash will do.
        if (work.isPresent() || measures.stream().anyMatch(m -> m.virtue.isEmpty())) return 0;
        if (stack.is(Items.GUNPOWDER)) return powder(server);
        Blood phial = stack.get(Alchemy.BLOOD);
        if (phial != null) return stack.is(Alchemy.PHIAL.get()) ? blood(who, phial, server) : 0;
        if (line == null || measures.size() >= HOLDS || !wanted(line.virtue())) return 0;
        return add(stack, line, server);
    }

    /** A returned brew takes only its own charge again. With blood in, something to see by has to come first. */
    private boolean wanted(Virtue v) {
        List<Virtue> in = virtues();
        if (returned.isPresent()) return in.stream().filter(v::equals).count() < returned.get().strength(v);
        return blood.isEmpty() || v == Virtue.SIGHT || in.contains(Virtue.SIGHT);
    }

    /** A whole measure at once if there is one; otherwise what there is goes in loose, and adds up. */
    private int add(ItemStack stack, Ingredients.Line line, ServerLevel server) {
        Item item = stack.getItem();
        if (stack.getCount() >= line.count()) {
            whole(item, line, server);
            return line.count();
        }
        int had = looseOf(item), now = had + stack.getCount();
        loose.removeIf(l -> l.item == item);
        if (now >= line.count()) {
            if (now > line.count()) loose.add(new Loose(item, now - line.count()));
            whole(item, line, server);
        } else {
            loose.add(new Loose(item, now));
            sound(PotSounds.WAITS.get(), 0.2f, 1.9f);
            steam(server, line.virtue(), 2);
        }
        return stack.getCount();
    }

    private void whole(Item item, Ingredients.Line line, ServerLevel server) {
        again();
        if (line.ash()) {
            measures.removeLast();
            work = Optional.empty();
            fizz(server, PotSounds.ASH.get());
        } else {
            int against = -1;
            for (int i = 0; i < measures.size(); i++) if (measures.get(i).virtue.equals(Optional.ofNullable(line.virtue().opposite()))) against = i;
            if (against >= 0) {
                measures.remove(against);
                fizz(server, PotSounds.CANCELS.get());
            } else {
                measures.add(new Measure(Optional.of(line.virtue()), item));
                sound(PotSounds.GULPS.get(), 1f, 0.5f);
                sound(PotSounds.SWIRL.get(), 0.7f, 0.6f);
                steam(server, line.virtue(), 14);
            }
        }
        // Blood with nothing left to see by, and something else beside it, has no use: it comes back.
        if (blood.isPresent() && returned.isEmpty() && !measures.isEmpty() && !virtues().contains(Virtue.SIGHT)) {
            pop(PhialItem.of(blood.get()));
            blood = Optional.empty();
        }
    }

    private int powder(ServerLevel server) {
        if (gunpowder || blood.isPresent() || returned.flatMap(Brew::blood).isPresent()) return 0;
        gunpowder = true;
        again();
        sound(PotSounds.POWDER.get(), 0.5f, 0.7f);
        server.sendParticles(ParticleTypes.SMOKE, worldPosition.getX() + 0.5, worldPosition.getY() + 1, worldPosition.getZ() + 0.5, 10, 0.2, 0.05, 0.2, 0.01);
        return 1;
    }

    private int blood(ServerPlayer who, Blood phial, ServerLevel server) {
        if (blood.isPresent() || gunpowder || !phial.worksFor(who)) return 0;
        if (returned.isPresent() ? !returned.get().blood().equals(Optional.of(phial)) : !measures.isEmpty() && !virtues().contains(Virtue.SIGHT)) return 0;
        blood = Optional.of(phial);
        again();
        sound(PotSounds.BLOOD.get(), 1.2f, 0.9f);
        server.sendParticles(new net.minecraft.core.particles.DustParticleOptions(phial.substance().colour, 1f), worldPosition.getX() + 0.5, worldPosition.getY() + 1, worldPosition.getZ() + 0.5, 12, 0.2, 0.05, 0.2, 0);
        return 1;
    }

    private void again() {
        cook = 0;
        clock = 0;
    }

    // ---- Pouring back ----

    /** A finished draught into an empty cauldron, which is a pot at one level from then on (fresh), or beside another of the same, a level each. Into anything else, never: it would come out as more than went in. */
    boolean pour(ServerPlayer who, ItemStack draught, boolean fresh) {
        Brew brew = draught.get(Alchemy.BREW);
        if (!returnable(draught) || drawn || heat() == Heat.NONE) return false;
        boolean first = returned.isEmpty();
        if (first && !fresh) return false;
        if (!first && (!returned.get().same(brew) || getBlockState().getValue(LayeredCauldronBlock.LEVEL) >= HOLDS || !measures.isEmpty() || !loose.isEmpty() || blood.isPresent())) return false;
        returned = Optional.of(brew);
        poured.add(draught.copyWithCount(1));
        tendedBy = who.getGameProfile().name();
        if (!first) level.setBlockAndUpdate(worldPosition, getBlockState().cycle(LayeredCauldronBlock.LEVEL));
        sound(SoundEvents.BOTTLE_EMPTY, 1f, 1f);
        said();
        return true;
    }

    static boolean returnable(ItemStack draught) {
        Brew brew = draught.get(Alchemy.BREW);
        return draught.is(Items.POTION) && brew != null && brew.quality() != Brew.Quality.DROSS && brew.returns() < Brew.MOST_RETURNS;
    }

    // ---- Taking it out ----

    /** How good a dose would be if it were drawn now, or null if there's nothing to draw. */
    private Brew.@Nullable Quality now() {
        if (!brewing()) return null;
        Stage stage = stage();
        Heat heat = heat();
        return switch (stage) {
            case STEEPING -> null;
            case DROSS -> blood.isPresent() ? Brew.Quality.SCORCHED : Brew.Quality.DROSS;
            case TURNING -> Brew.Quality.SCORCHED;
            case THIN -> Brew.Quality.THIN;
            case RIPE -> heat == Heat.NONE ? Brew.Quality.COLD : Brew.Quality.RIPE;
            case BRIGHT -> heat == Heat.NONE ? Brew.Quality.COLD : heat == Heat.MARTIAL ? Brew.Quality.FIERCE : Brew.Quality.BRIGHT;
        };
    }

    /** A dose into a bottle. Empty if there was none to be had. */
    ItemStack bottle(ServerPlayer who) {
        Brew.Quality quality = now();
        if (quality == null) {
            // Poured in and then thought better of: until something has gone in with it, it comes back as it was.
            if (poured.isEmpty() || !measures.isEmpty() || blood.isPresent() || gunpowder || !loose.isEmpty()) return ItemStack.EMPTY;
            ItemStack back = poured.removeLast();
            sound(SoundEvents.BOTTLE_FILL, 1f, 1f);
            lower();
            return back;
        }
        if (work.isPresent()) return great(quality, who);
        ItemStack out = Brewing.make(gunpowder ? Brewing.Form.FLASK : Brewing.Form.DRAUGHT, brew(quality, who), 1);
        dose(SoundEvents.BOTTLE_FILL);
        return out;
    }

    /** A great work is drawn when it's ripe or after, never thin. Drawn bright it gives something over, once. */
    private ItemStack great(Brew.Quality quality, ServerPlayer who) {
        Receipts.Receipt r = Receipts.get(work.orElseThrow());
        if (r == null || quality == Brew.Quality.THIN || quality == Brew.Quality.COLD) return ItemStack.EMPTY;
        ItemStack out;
        if (quality == Brew.Quality.DROSS) out = Brewing.make(Brewing.Form.DRAUGHT, new Brew(List.of(), Optional.empty(), 0, quality, who.getGameProfile().name()), 1);
        else {
            boolean more = !extraGiven && (quality == Brew.Quality.BRIGHT || quality == Brew.Quality.FIERCE);
            out = new ItemStack(r.makes(), more ? 1 + r.brightExtra() : 1);
            extraGiven |= more;
        }
        dose(SoundEvents.BOTTLE_FILL);
        return out;
    }

    /** A great work isn't for arrows, nor is a brew with blood in it, however ripe. */
    boolean takesArrows() {
        return work.isEmpty() && blood.isEmpty();
    }

    /** Arrows dipped in it: so many of them, for one dose. */
    ItemStack dip(ServerPlayer who, int arrows) {
        Brew.Quality quality = now();
        if (quality == null || !takesArrows()) return ItemStack.EMPTY;
        ItemStack out = Brewing.make(Brewing.Form.ARROW, brew(quality, who), arrows);
        dose(PotSounds.DIPS.get());
        return out;
    }

    private Brew brew(Brew.Quality quality, ServerPlayer who) {
        return new Brew(Brew.parts(virtues()), blood, returned.map(b -> b.returns() + 1).orElse(0), quality, who.getGameProfile().name());
    }

    private void dose(SoundEvent heard) {
        sound(heard, 1f, 1f);
        if (!drawn) for (Loose l : loose) for (int left = l.count; left > 0; left -= l.item.getDefaultMaxStackSize()) pop(new ItemStack(l.item, Math.min(left, l.item.getDefaultMaxStackSize())));
        loose.clear();
        drawn = true;
        poured.clear();
        lower();
    }

    /** One level less, and the cauldron back when that was the last. */
    private void lower() {
        int left = getBlockState().getValue(LayeredCauldronBlock.LEVEL) - 1;
        if (left <= 0) level.setBlockAndUpdate(worldPosition, Blocks.CAULDRON.defaultBlockState());
        else {
            level.setBlockAndUpdate(worldPosition, getBlockState().setValue(LayeredCauldronBlock.LEVEL, left));
            said();
        }
    }

    /** With nothing in it but water it's only a cauldron again. */
    void settle() {
        if (!bare() || isRemoved() || level == null) return;
        level.setBlockAndUpdate(worldPosition, Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, getBlockState().getValue(LayeredCauldronBlock.LEVEL)));
    }

    // ---- Cooking ----

    static void serverTick(Level level, BlockPos pos, BlockState state, PotBlockEntity pot) {
        Heat heat = pot.heat();
        boolean brews = pot.brewing();
        Times times = pot.times();
        if (brews && heat != Heat.NONE) {
            Stage was = times.at(pot.cook);
            pot.cook += times.speed(heat, pot.cook);
            Stage is = times.at(pot.cook);
            if (was != is) {
                pot.clock = 0;
                pot.said();
                if (is == Stage.DROSS) {
                    pot.sound(PotSounds.SPOILS.get(), 1f, 0.5f);
                    pot.sound(PotSounds.QUENCH.get(), 0.3f, 0.6f);
                }
            } else if (pot.clock % SAY == SAY - 1) pot.said();
            pot.sounds(times, is);
            pot.clock++;
        }
        boolean bright = brews && heat != Heat.NONE && times.at(pot.cook) == Stage.BRIGHT;
        if (state.getValue(PotBlock.BRIGHT) != bright) level.setBlockAndUpdate(pos, state.setValue(PotBlock.BRIGHT, bright));
    }

    /** What's heard, for everybody near: a note that climbs, or a heart with blood in it, and a chime once a second while it's bright. */
    private void sounds(Times times, Stage stage) {
        int every = switch (stage) {
            case STEEPING -> 0;
            case THIN -> 40;
            case RIPE, BRIGHT -> 20;
            case TURNING -> 30;
            case DROSS -> 80;
        };
        if (every == 0) return;
        float note = Ripening.note(times, cook);
        int at = clock % every;
        if (stage == Stage.DROSS) {
            if (at == every - 1) sound(PotSounds.PLOPS.get(), 0.5f, 0.5f);
        } else if (blood.isPresent()) {
            boolean beats = switch (stage) {
                case RIPE -> at % 10 == 0;
                case BRIGHT -> at == 0 || at == 5;
                default -> at == 0;
            };
            if (beats) sound(PotSounds.BEATS.get(), stage == Stage.BRIGHT ? 2f : 1.4f, stage == Stage.BRIGHT ? 1.3f : stage == Stage.TURNING ? 0.7f : 1f);
            if (stage == Stage.BRIGHT && at == 0) sound(PotSounds.RINGS.get(), 0.5f, note);
        } else if (at == 0) {
            if (stage == Stage.BRIGHT) {
                sound(PotSounds.RINGS.get(), 1f, note);
                sound(PotSounds.GLINT.get(), 1f, 1.4f);
            } else {
                SoundEvent hum = (stage == Stage.TURNING ? PotSounds.SOURS : PotSounds.HUMS).get();
                sound(hum, 0.6f, note);
                // Sour: the same note again, not quite true.
                if (stage == Stage.TURNING) sound(hum, 0.5f, note * 1.05f);
            }
        }
    }

    private int shown;

    static void clientTick(Level level, BlockPos pos, BlockState state, PotBlockEntity pot) {
        Heat heat = pot.heat();
        boolean brews = pot.brewing();
        if (brews) pot.cook += pot.times().speed(heat, pot.cook);
        // The water is part of the ground's own mesh, so a new colour only shows once that's built again.
        if (level.getGameTime() % 5 == 0) {
            int now = pot.colour(0x3F76E4);
            if (far(now, pot.shown)) {
                pot.shown = now;
                level.sendBlockUpdated(pos, state, state, Block.UPDATE_IMMEDIATE);
            }
        }
        if (level.getGameTime() % 20 == 0) pot.crumbs(level, pos, state);
        if (heat != Heat.NONE) pot.bubbles(level, pos, state, brews ? pot.stage() : null);
    }

    private static boolean far(int a, int b) {
        return Math.abs((a >> 16 & 255) - (b >> 16 & 255)) + Math.abs((a >> 8 & 255) - (b >> 8 & 255)) + Math.abs((a & 255) - (b & 255)) > 8;
    }

    /** What lies loose bobs up now and then, over the rim where it can be seen: the pot hasn't eaten it. */
    private void crumbs(Level level, BlockPos pos, BlockState state) {
        RandomSource r = level.getRandom();
        double top = surface(state) + 0.03, up = Math.sqrt(0.08 * (1.2 - top)) + 0.02;
        for (Item item : waiting()) for (int i = 0; i < 3; i++)
            level.addParticle(new ItemParticleOption(ParticleTypes.ITEM, item), in(pos.getX(), r), pos.getY() + top, in(pos.getZ(), r), 0, up + r.nextDouble() * 0.03, 0);
    }

    private void bubbles(Level level, BlockPos pos, BlockState state, @Nullable Stage stage) {
        RandomSource r = level.getRandom();
        double top = surface(state);
        float bubbles = stage == null ? 0.15f : switch (stage) {
            case STEEPING -> 0.1f;
            case THIN -> 0.25f;
            case RIPE -> 0.7f;
            case BRIGHT -> 1f;
            case TURNING -> 0.3f;
            case DROSS -> 0f;
        };
        List<Virtue> in = virtues();
        if (r.nextFloat() < bubbles) {
            level.addParticle(bubble(in.isEmpty() ? 0xFFFFFF : hue()), in(pos.getX(), r), pos.getY() + top + 0.03, in(pos.getZ(), r), 0, 0.01, 0);
            if (r.nextInt(6) == 0) level.playLocalSound(pos, SoundEvents.BUBBLE_COLUMN_BUBBLE_POP, SoundSource.BLOCKS, 0.5f, 0.6f + r.nextFloat() * 0.5f, false);
        }
        Steam steam = stage == null ? null : steam(stage);
        if (steam != null) {
            if (r.nextFloat() < steam.often) level.addParticle(ColorParticleOption.create(Alchemy.COLUMN.get(), steam.argb), in(pos.getX(), r), pos.getY() + 0.95, in(pos.getZ(), r), 0, 0, 0);
            for (int i = 0; i < steam.sparks; i++) level.addParticle(ColorParticleOption.create(Alchemy.SPARK.get(), 0xFF000000 | blend(vivid(hue()), 0xFFFFFF, 0.2)), in(pos.getX(), r), pos.getY() + 1, in(pos.getZ(), r), 0, 0, 0);
        }
        if (stage == Stage.TURNING || stage == Stage.DROSS || r.nextFloat() >= (stage == Stage.BRIGHT ? 0.3f : 0.15f)) return;
        if (in.isEmpty() && r.nextInt(3) > 0) return;
        level.addParticle(in.isEmpty() ? Alchemy.STEAM.get() : Alchemy.steam(in.get(r.nextInt(in.size()))), in(pos.getX(), r), pos.getY() + top + 0.05, in(pos.getZ(), r), 0, 0, 0);
    }

    /** A bubble in this colour, or nearly. */
    public static ColorParticleOption bubble(int colour) {
        return ColorParticleOption.create(Alchemy.BUBBLE.get(), 0xFF000000 | blend(colour, 0xFFFFFF, 0.45));
    }

    /** The column over the rim: how often a puff of it, its colour and how thick, and how many sparks a tick. */
    public record Steam(float often, int argb, int sparks) {}

    /**
     * A pot over a fire is two blocks tall, so most who tend one never see the water. The steam says what the water does:
     * none while it steeps, sparse and pale while thin, thick and its own colour when ripe, sparks at the bright moment,
     * brown as it turns, and a grey wisp of dross.
     */
    public @Nullable Steam steam(Stage stage) {
        int hue = hue();
        return switch (stage) {
            case STEEPING -> null;
            case THIN -> new Steam(0.14f, 0x66000000 | blend(hue, 0xFFFFFF, 0.55), 0);
            case RIPE -> new Steam(0.9f, 0xD0000000 | hue, 0);
            case BRIGHT -> new Steam(0.9f, 0xD0000000 | blend(hue, 0xFFFFFF, 0.35), 2);
            case TURNING -> new Steam(0.6f, 0xC0000000 | 0x4E3319, 0);
            case DROSS -> new Steam(0.15f, 0xD0000000 | 0xA3A19C, 0);
        };
    }

    /** The brew's own colour with no water in it, and never so dark that it's lost against the night. */
    private int hue() {
        int c = Brewing.colour(new Brew(Brew.parts(virtues()), blood, 0, Brew.Quality.RIPE, ""));
        return Math.max(Math.max(c >> 16 & 255, c >> 8 & 255), c & 255) < 90 ? blend(c, vivid(c), 0.3) : c;
    }

    /** The same colour as bright as it goes. */
    private static int vivid(int c) {
        double k = 255.0 / Math.max(1, Math.max(Math.max(c >> 16 & 255, c >> 8 & 255), c & 255));
        return (int) ((c >> 16 & 255) * k) << 16 | (int) ((c >> 8 & 255) * k) << 8 | (int) ((c & 255) * k);
    }

    private static double in(int at, RandomSource r) {
        return at + 0.22 + r.nextDouble() * 0.56;
    }

    public static double surface(BlockState state) {
        return (6 + state.getValue(LayeredCauldronBlock.LEVEL) * 3) / 16.0;
    }

    // ---- Its colour ----

    public static int blend(int a, int b, double k) {
        k = Mth.clamp(k, 0, 1);
        int r = (int) Mth.lerp(k, a >> 16 & 255, b >> 16 & 255), g = (int) Mth.lerp(k, a >> 8 & 255, b >> 8 & 255), bl = (int) Mth.lerp(k, a & 255, b & 255);
        return r << 16 | g << 8 | bl;
    }

    /** The water's colour now: a clear step toward its virtues for each measure, pale till it's ripe, lit up while it's bright, then brown, then grey. */
    public int colour(int water) {
        Times times = times();
        Stage stage = times.at(cook);
        double k = times.through(cook);
        List<Brew.Part> parts = returned.isPresent() && !brewing() ? returned.get().parts() : Brew.parts(virtues());
        int full = !parts.isEmpty() ? tinted(water, parts, blood) : blood.isPresent() ? blend(water, blood.get().substance().colour, 0.5) : water;
        if (!brewing()) return full;
        int pale = blend(full, 0xFFFFFF, 0.3);
        return switch (stage) {
            // From what it was before the last measure, so that each one is a step on and never a step back to plain water.
            case STEEPING -> blend(before(water), pale, 0.35 + 0.65 * k);
            case THIN -> blend(pale, full, k * 0.7);
            case RIPE -> full;
            case BRIGHT -> blend(full, 0xFFFBE8, 0.45);
            case TURNING -> blend(full, 0x4A3520, 0.3 + 0.7 * k);
            case DROSS -> 0x6B6964;
        };
    }

    /** The pale colour it had before the last thing went in: a measure, or the blood. A brew poured back in keeps its own. */
    private int before(int water) {
        if (returned.isPresent()) return tinted(water, returned.get().parts(), returned.get().blood());
        List<Virtue> in = virtues();
        List<Brew.Part> parts = Brew.parts(blood.isPresent() || in.isEmpty() ? in : in.subList(0, in.size() - 1));
        return parts.isEmpty() ? water : blend(tinted(water, parts, Optional.empty()), 0xFFFFFF, 0.3);
    }

    private static int tinted(int water, List<Brew.Part> parts, Optional<Blood> blood) {
        return blend(water, Brewing.colour(new Brew(parts, blood, 0, Brew.Quality.RIPE, "")), blood.isPresent() ? 0.95 : 0.8 + 0.07 * Math.min(3, parts.stream().mapToInt(Brew.Part::strength).sum()));
    }

    // ---- Being seen and heard ----

    private void sound(SoundEvent sound, float volume, float pitch) {
        level.playSound(null, worldPosition, sound, SoundSource.BLOCKS, volume, pitch);
    }

    private void fizz(ServerLevel server, SoundEvent heard) {
        sound(heard, 0.5f, 1.3f);
        server.sendParticles(ParticleTypes.WHITE_ASH, worldPosition.getX() + 0.5, worldPosition.getY() + 1, worldPosition.getZ() + 0.5, 30, 0.25, 0.1, 0.25, 0.02);
        server.sendParticles(ParticleTypes.SMOKE, worldPosition.getX() + 0.5, worldPosition.getY() + 1, worldPosition.getZ() + 0.5, 12, 0.2, 0.05, 0.2, 0.01);
    }

    private void steam(ServerLevel server, @Nullable Virtue v, int n) {
        server.sendParticles(v == null ? Alchemy.STEAM.get() : Alchemy.steam(v), worldPosition.getX() + 0.5, worldPosition.getY() + surface(getBlockState()) + 0.1, worldPosition.getZ() + 0.5, n, 0.2, 0.03, 0.2, 0);
    }

    /** Something comes back up out of it, and lands beside it. */
    private void pop(ItemStack stack) {
        ItemEntity e = new ItemEntity(level, worldPosition.getX() + 0.5, worldPosition.getY() + 1.1, worldPosition.getZ() + 0.5, stack);
        Pots.fling(e, worldPosition);
        level.addFreshEntity(e);
    }

    /** Keeps it, and tells everybody near. */
    private void said() {
        setChanged();
        if (level != null && !level.isClientSide()) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveCustomOnly(registries);
    }

    @Override
    protected void saveAdditional(ValueOutput out) {
        super.saveAdditional(out);
        out.store("measures", Measure.CODEC.listOf(), List.copyOf(measures));
        out.store("loose", Loose.CODEC.listOf(), List.copyOf(loose));
        blood.ifPresent(b -> out.store("blood", Blood.CODEC, b));
        returned.ifPresent(b -> out.store("returned", Brew.CODEC, b));
        out.store("poured", ItemStack.CODEC.listOf(), List.copyOf(poured));
        work.ifPresent(w -> out.store("work", Identifier.CODEC, w));
        out.putBoolean("gunpowder", gunpowder);
        out.putBoolean("drawn", drawn);
        out.putBoolean("extra_given", extraGiven);
        out.putDouble("cook", cook);
        out.putString("tended_by", tendedBy);
    }

    @Override
    protected void loadAdditional(ValueInput in) {
        super.loadAdditional(in);
        measures.clear();
        measures.addAll(in.read("measures", Measure.CODEC.listOf()).orElse(List.of()));
        loose.clear();
        loose.addAll(in.read("loose", Loose.CODEC.listOf()).orElse(List.of()));
        blood = in.read("blood", Blood.CODEC);
        returned = in.read("returned", Brew.CODEC);
        poured.clear();
        poured.addAll(in.read("poured", ItemStack.CODEC.listOf()).orElse(List.of()));
        work = in.read("work", Identifier.CODEC);
        gunpowder = in.getBooleanOr("gunpowder", false);
        drawn = in.getBooleanOr("drawn", false);
        extraGiven = in.getBooleanOr("extra_given", false);
        cook = in.getDoubleOr("cook", 0);
        tendedBy = in.getStringOr("tended_by", "");
    }
}
