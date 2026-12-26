package darktorch.companion;

import static darktorch.companion.CompanionGameTests.add;
import static darktorch.companion.CompanionGameTests.check;
import static darktorch.companion.CompanionGameTests.done;
import static darktorch.companion.CompanionGameTests.logs;
import static darktorch.companion.CompanionGameTests.oak;
import static darktorch.companion.CompanionGameTests.out;
import static darktorch.companion.CompanionGameTests.player;
import static darktorch.companion.CompanionGameTests.say;
import static darktorch.companion.CompanionGameTests.soon;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.sun.net.httpserver.HttpServer;
import darktorch.DarkTorchMod;
import darktorch.claude.Account;
import darktorch.companion.Companion.Vessel;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/**
 * Game tests for the Eleventh's thinking and the skills it writes. Claude is played by a stand-in on this machine, so
 * nothing in a test ever leaves it. Those with a stand-in have a batch each, since it is the same Claude for everybody.
 */
final class CompanionMindGameTests {
    private CompanionMindGameTests() {}

    static void onRegister(RegisterGameTestsEvent event, Holder<TestEnvironmentDefinition<?>> env) {
        add(event, env, "dreams_the_example_skill", 2000, h -> dreams(h, new Learned("bring_logs", "", Study.EXAMPLE, Map.of("kind", "any", "amount", 4.0)), LOGS, ""));
        add(event, env, "dreams_lighting_a_place_up", 2000, h -> dreams(h, new Learned("light_place", "", LIGHTS, Map.of("reach", 8.0)), DARK, ""));
        add(event, env, "dreams_a_bridge", 2000, h -> dreams(h, new Learned("bridge_gap", "", BRIDGES, Map.of("block", "oak_planks")), GAP, ""));
        add(event, env, "dreams_a_fight", 2000, h -> dreams(h, new Learned("shoot_and_hide", "", SHOOTS, Map.of()), FOES, ""));
        add(event, env, "dreams_of_a_full_chest", 2000, h -> dreams(h, new Learned("put_away", "", STORES, Map.of("item", "cobblestone")), CHEST, ""));
        add(event, env, "dreams_of_planting", 2000, h -> dreams(h, new Learned("plant_saplings", "", PLANTS, Map.of("kind", "oak_sapling")), SAPLINGS, ""));
        add(event, env, "dreams_of_weighing_many_places", 2000, h -> dreams(h, new Learned("weigh", "", WEIGHS, Map.of()), DARK, ""));
        add(event, env, "keeps_no_skill_that_fails", 2000, h -> dreams(h, new Learned("bring_logs", "", Study.EXAMPLE, Map.of("amount", 4.0)), LOGS, "tried to join nil"));
        add(event, env, "keeps_no_skill_that_goes_on_for_ever", 2000, h -> dreams(h, new Learned("circle", "", "function run(args) while true do wait(5) end end", Map.of()), LOGS, "still going"));
        add(event, env, "knows_who_is_spoken_to", 200, CompanionMindGameTests::spokenTo);
        add(event, event.registerEnvironment(DarkTorchMod.id("eleventh_unique")), "is_the_only_one", 200, CompanionMindGameTests::onlyOne);
        add(event, event.registerEnvironment(DarkTorchMod.id("eleventh_field")), "sees_to_a_ripe_field", 1200, CompanionMindGameTests::field);
        add(event, event.registerEnvironment(DarkTorchMod.id("eleventh_unasked")), "learns_with_nobody_asking", 2400, CompanionMindGameTests::unasked);
        add(event, env, "own_skill_leaves_a_cabin_alone", 600, CompanionMindGameTests::cabin);
        add(event, env, "own_skill_puts_things_in_a_chest", 600, CompanionMindGameTests::putsAway);
        add(event, env, "own_skill_plants_saplings", 600, CompanionMindGameTests::plants);
        add(event, event.registerEnvironment(DarkTorchMod.id("eleventh_thinks")), "thinks_with_claude_only_when_told_to", 1200, CompanionMindGameTests::thinks);
        add(event, event.registerEnvironment(DarkTorchMod.id("eleventh_told")), "tells_its_owner_before_it_first_thinks", 600, CompanionMindGameTests::tells);
        add(event, event.registerEnvironment(DarkTorchMod.id("eleventh_two")), "two_ask_at_once", 1200, CompanionMindGameTests::twoAtOnce);
        add(event, event.registerEnvironment(DarkTorchMod.id("eleventh_busy")), "waits_when_claude_is_busy", 2400, CompanionMindGameTests::busy);
        add(event, event.registerEnvironment(DarkTorchMod.id("eleventh_slow")), "gives_up_when_its_minute_is_over", 9000, CompanionMindGameTests::outOfTime);
        add(event, event.registerEnvironment(DarkTorchMod.id("eleventh_learns")), "writes_itself_a_skill", 2400, CompanionMindGameTests::writes);
        add(event, event.registerEnvironment(DarkTorchMod.id("eleventh_spends")), "stops_at_what_it_may_spend", 400, CompanionMindGameTests::spends);
        add(event, event.registerEnvironment(DarkTorchMod.id("eleventh_tries_out")), "tries_the_real_claude_out", 4000, CompanionMindGameTests::triesOut);
    }

    // ---- practice grounds, as a writer would set them ----

    private static String thing(String what, String kind, int x, int y, int z, int x2, int y2, int z2, int amount) {
        return "{\"what\":\"" + what + "\",\"kind\":\"" + kind + "\",\"x\":" + x + ",\"y\":" + y + ",\"z\":" + z + ",\"x2\":" + x2 + ",\"y2\":" + y2 + ",\"z2\":" + z2 + ",\"amount\":" + amount + "}";
    }

    private static String test(String settings, String expect, String... things) {
        return "{\"settings\":[" + settings + "],\"expect\":[" + expect + "],\"scene\":[" + String.join(",", things) + "]}";
    }

    private static String expect(String what, String kind, int least, int most) {
        return "{\"what\":\"" + what + "\",\"kind\":\"" + kind + "\",\"at_least\":" + least + ",\"at_most\":" + most + "}";
    }

    private static final String LOGS = test("{\"name\":\"kind\",\"value\":\"acacia\"},{\"name\":\"amount\",\"value\":\"6\"}", expect("gave", "acacia_log", 6, 6) + "," + expect("gave", "oak_log", 0, 0),
            thing("tree", "oak", 4, 0, 3, 0, 0, 0, 0), thing("tree", "acacia", 9, 0, -6, 0, 0, 0, 0), thing("tree", "acacia", -12, 0, 5, 0, 0, 0, 0));
    private static final String DARK = test("", expect("placed", "torch", 4, 12), thing("owner_has", "torch", 0, 0, 0, 0, 0, 0, 24), thing("box", "stone", 4, 0, -4, 4, 2, 4, 0));
    private static final String GAP = test("", expect("placed", "oak_planks", 5, 8), thing("box", "air", 4, -1, -12, 8, -4, 12, 0), thing("owner_has", "oak_planks", 0, 0, 0, 0, 0, 0, 40));
    private static final String FOES = test("", expect("killed", "any", 3, -1), thing("monster", "zombie", 9, 0, 4, 0, 0, 0, 0), thing("monster", "zombie", -10, 0, 2, 0, 0, 0, 0), thing("monster", "skeleton", 3, 0, 12, 0, 0, 0, 0), thing("box", "stone", -4, 0, -6, 4, 3, -6, 0));
    private static final String CHEST = test("", expect("stored", "any", 64, 64), thing("chest", "dirt", 5, 0, 5, 0, 0, 0, 26 * 64), thing("owner_has", "cobblestone", 0, 0, 0, 0, 0, 0, 128));
    private static final String SAPLINGS = test("", expect("placed", "oak_sapling", 4, 4), thing("owner_has", "oak_sapling", 0, 0, 0, 0, 0, 0, 4));

    // ---- skills of the kinds that were wished for ----

    private static final String PLANTS = """
            function run(args)
              local o = owner()
              local n, why = 0, "no saplings"
              for i = 1, borrow(args.kind, 4) do
                local x, z = math.floor(o.x) + (i % 2) * 8 - 4, math.floor(o.z) + (i // 3) * 8 - 4
                local y = ground(x, z)
                if y and fly_to(x + 0.5, y + 1.5, z + 0.5, 2) then
                  local ok, no = place(args.kind, x, y, z)
                  if ok then n = n + 1 else why = no end
                end
              end
              if n < 4 then return n .. " planted, then: " .. why end
              return "planted " .. n
            end
            """;
    /** As Claude likes to write it: many a dark place against every other. */
    private static final String WEIGHS = """
            function run(args)
              local o, dark = owner(), {}
              for dx = -10, 10 do
                for dz = -10, 10 do
                  local x, z = math.floor(o.x) + dx, math.floor(o.z) + dz
                  local y = ground(x, z)
                  if y and light_at(x, y, z) < 4 then dark[#dark + 1] = {x = x, y = y, z = z} end
                end
              end
              borrow("torch", 12)
              for turn = 1, 5 do
                local best, most = nil, -1
                for i = 1, #dark, 6 do
                  local a, n = dark[i], 0
                  for _, b in ipairs(dark) do
                    if math.abs(a.x - b.x) + math.abs(a.y - b.y) + math.abs(a.z - b.z) <= 10 then n = n + 1 end
                  end
                  if n > most and not a.done then best, most = a, n end
                end
                if not best then break end
                best.done = true
                fly_to(best.x + 0.5, best.y + 1.5, best.z + 0.5, 2)
                place("torch", best.x, best.y, best.z)
              end
              return "done"
            end
            """;

    private static final String LIGHTS = """
            function run(args)
              local o = owner()
              if borrow("torch", 16) == 0 then return "no torches" end
              local n = 0
              for dx = -args.reach, args.reach, args.reach do
                for dz = -args.reach, args.reach, args.reach do
                  local x, z = math.floor(o.x) + dx, math.floor(o.z) + dz
                  local y = ground(x, z)
                  if y and light_at(x, y, z) < 6 and fly_to(x + 0.5, y + 1.5, z + 0.5, 2) and place("torch", x, y, z) then n = n + 1 end
                end
              end
              local left = count("torch")
              if left > 0 then fly_to(o.x, o.y + 1, o.z, 3) give_owner("torch", left) end
              return "put up " .. n .. " torches"
            end
            """;
    /** Any way the gap may run: it looks along all four. */
    private static final String BRIDGES = """
            local function gap(x, y, z, dx, dz)
              local first
              for i = 1, 16 do
                local open = block_at(x + dx * i, y - 1, z + dz * i) == "air"
                if open and not first then first = i end
                if first and not open then return first, i - 1 end
              end
            end
            function run(args)
              local o = owner()
              local x, y, z = math.floor(o.x), math.floor(o.y), math.floor(o.z)
              for _, d in ipairs({{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) do
                local a, b = gap(x, y, z, d[1], d[2])
                if a then
                  if borrow(args.block, b - a + 1) < b - a + 1 then return "not enough " .. args.block end
                  for i = a, b do
                    local px, pz = x + d[1] * i, z + d[2] * i
                    fly_to(px + 0.5, y + 1, pz + 0.5, 2)
                    local ok, why = place(args.block, px, y - 1, pz)
                    if not ok then return "stuck: " .. why end
                  end
                  return "laid " .. (b - a + 1)
                end
              end
              return "no gap"
            end
            """;
    private static final String SHOOTS = """
            function run(args)
              for turn = 1, 200 do
                local all, o = monsters(24), owner()
                if #all == 0 then return "all gone" end
                local target
                for _, m in ipairs(all) do if m.can_see_me and m.distance < 14 then target = target or m end end
                if me().health < 9 then
                  local h = hide_spot(12)
                  if h then fly_to(h.x, h.y, h.z, 1) wait(20) end
                elseif not target then
                  fly_to((all[1].x + o.x) / 2, o.y + 6, (all[1].z + o.z) / 2, 1)
                  wait(0.5)
                elseif target.distance < 4 then
                  fly_to(o.x, o.y + 6, o.z, 1)
                  shoot(target.id)
                else shoot(target.id) end
              end
              return "gave up"
            end
            """;
    private static final String STORES = """
            function run(args)
              borrow(args.item, 64) borrow(args.item, 64)
              local put = 0
              for _, c in ipairs(find_blocks({"chest", "barrel"}, 16, 8)) do
                fly_to(c.x + 0.5, c.y + 1, c.z + 0.5, 3)
                local n, why = store(c.x, c.y, c.z, args.item)
                put = put + n
                if count(args.item) == 0 then break end
                if why == "it is full" then show("chest") end
              end
              return "put away " .. put
            end
            """;

    // ---- tests ----

    /** Has it practise a skill it is handed, and checks that it comes through, or why it doesn't. */
    private static void dreams(GameTestHelper h, Learned skill, String test, String wrong) {
        Study s = new Study("a test", List.of(), null);
        s.practise(skill, JsonParser.parseString(test).getAsJsonObject());
        soon(h, 1990, () -> s.step(h.getLevel(), null, h.absoluteVec(net.minecraft.world.phys.Vec3.ZERO)) != Study.Stage.DREAMING, () -> {
            if (wrong.isEmpty()) check(h, s.stage() == Study.Stage.DONE, s.stage() + ": " + s.wrong + " " + s.report);
            else check(h, s.stage() == Study.Stage.GAVE_UP && s.wrong.contains(wrong), "it should have been turned down for '" + wrong + "', not " + s.stage() + ": " + s.wrong + " " + s.report);
            h.succeed();
        });
    }

    private static void cabin(GameTestHelper h) {
        ServerPlayer p = player(h);
        Eleventh pet = out(h, p);
        // A log cabin's corner, and a tree that grew.
        for (int y = 1; y <= 3; y++) {
            h.setBlock(new BlockPos(3, y, 4), Blocks.OAK_LOG);
            h.setBlock(new BlockPos(4, y, 4), Blocks.OAK_PLANKS);
        }
        oak(h, -2, 8);
        Learned strip = new Learned("strip", "", """
                function run(args)
                  local said = {}
                  for _, b in ipairs(find_blocks({"oak_log", "oak_planks"}, 14, 64)) do
                    fly_to(b.x + 0.5, b.y + 1, b.z + 0.5, 3)
                    local ok, why = mine(b.x, b.y, b.z)
                    if not ok then said[#said + 1] = b.block .. ": " .. why end
                  end
                  return table.concat(said, "; ")
                end
                """, Map.of());
        pet.uses(strip, Map.of(), true);
        soon(h, 590, () -> logs(h, -2, 8) == 0, () -> {
            check(h, logs(h, -2, 8) == 0, "a wild tree is there to be cut: " + strip.last + ", " + pet.doingNow());
            for (int y = 1; y <= 3; y++) check(h, h.getBlockState(new BlockPos(3, y, 4)).is(Blocks.OAK_LOG) && h.getBlockState(new BlockPos(4, y, 4)).is(Blocks.OAK_PLANKS), "a cabin isn't, whatever a skill says");
            done(h, p);
        });
    }

    private static void putsAway(GameTestHelper h) {
        ServerPlayer p = player(h);
        Eleventh pet = out(h, p);
        BlockPos at = new BlockPos(5, 1, 6);
        h.setBlock(at, Blocks.CHEST);
        p.getInventory().add(new net.minecraft.world.item.ItemStack(Items.COBBLESTONE, 64));
        Learned away = new Learned("put_away", "", STORES, Map.of("item", "cobblestone"));
        pet.uses(away, away.settings, true);
        soon(h, 590, () -> away.used > 0, () -> {
            var chest = (net.minecraft.world.Container) h.getLevel().getBlockEntity(h.absolutePos(at));
            check(h, chest.countItem(Items.COBBLESTONE) == 64 && p.getInventory().countItem(Items.COBBLESTONE) == 0, "all of it goes in the chest: " + away.last);
            check(h, pet.carried().isEmpty() && pet.carrying().isEmpty(), "and none stays in its hands");
            done(h, p);
        });
    }

    private static void onlyOne(GameTestHelper h) {
        ServerPlayer p = player(h);
        var level = h.getLevel();
        var register = darktorch.relic.RelicRegister.of(level);
        Knocking k = new Knocking();
        var tables = new darktorch.abyss.Tables.Place[3];
        for (int i = 0; i < 3; i++) {
            h.setBlock(new BlockPos(4 + i, 1, 6), Blocks.OAK_SLAB);
            tables[i] = new darktorch.abyss.Tables.Place(h.absolutePos(new BlockPos(4 + i, 2, 6)), 1);
        }
        register.lost(Companion.ITEM.get());
        check(h, k.serve(level, tables[0]) && level.getBlockState(tables[0].at()).is(Companion.BLOCK.get()), "the first table has it");
        check(h, register.isOut(Companion.ITEM.get()) && !k.serve(level, tables[1]), "and no other");
        // Everybody went past it, so it is somewhere else the next time.
        k.goesAgain(level);
        check(h, level.getBlockState(tables[0].at()).isAir() && !register.isOut(Companion.ITEM.get()), "left behind, it goes again");
        k.comesBy(level, net.minecraft.world.phys.Vec3.atCenterOf(tables[0].at()));
        check(h, level.getBlockState(tables[0].at()).is(Companion.BLOCK.get()), "and its table can have it again");
        k.taken();
        level.removeBlock(tables[0].at(), false);
        var never = new darktorch.abyss.Tables.Place(tables[2].at(), Integer.MAX_VALUE);
        darktorch.abyss.Tables.add(level.getChunkAt(never.at()), never);
        k.comesBy(level, net.minecraft.world.phys.Vec3.atCenterOf(never.at()));
        check(h, darktorch.abyss.Tables.take(level, net.minecraft.world.phys.Vec3.atCenterOf(never.at()), 1, t -> true).size() == 1, "while it is out, no table is used up");
        check(h, !k.serve(level, tables[1]) && level.getBlockState(tables[1].at()).isAir(), "nor is there one once it's taken");
        // Worn, and then lost with its relic.
        Eleventh pet = out(h, p);
        ItemStack relic = p.getOffhandItem();
        Vessel who = relic.get(Companion.VESSEL.get());
        pet.mind().note("likes snow");
        pet.mind().name = "Pip";
        pet.mind().learns(new Learned("bring_sand", "brings sand", "", Map.of()));
        var item = new net.minecraft.world.entity.item.ItemEntity(level, p.getX(), p.getY(), p.getZ(), relic.copy());
        Companion.ITEM.get().onDestroyed(item, level.damageSources().fellOutOfWorld());
        p.setItemInHand(net.minecraft.world.InteractionHand.OFF_HAND, ItemStack.EMPTY);
        check(h, !register.isOut(Companion.ITEM.get()), "destroyed, it can be found again");
        k.loses(who);
        Knocking saved = Knocking.CODEC.parse(net.minecraft.nbt.NbtOps.INSTANCE, Knocking.CODEC.encodeStart(net.minecraft.nbt.NbtOps.INSTANCE, k).getOrThrow()).getOrThrow();
        check(h, saved.returns().equals(who) && saved.returns() == null, "and it is known who was in it");
        check(h, k.serve(level, tables[2]), "at another table");
        ItemStack found = new ItemStack(Companion.ITEM.get());
        Vessel next = EleventhItem.hatch(p, found);
        Mind mind = Minds.of(level.getServer()).get(next.id(), Nature.byId(next.nature()));
        check(h, !next.id().equals(who.id()) && next.nature() != who.nature() && mind.nature.ordinal() == next.nature(), "whoever comes out of it is somebody else");
        check(h, mind.name.isEmpty() && !mind.notes.contains("likes snow"), "who remembers nothing");
        check(h, mind.skill("bring_sand") != null, "and can still do what the last one could");
        Vessel other = EleventhItem.hatch(p, new ItemStack(Companion.ITEM.get()));
        check(h, Minds.of(level.getServer()).get(other.id(), Nature.KIND).skill("bring_sand") == null, "once");
        // Handed on, it is still itself, and knows whom its memories are of.
        mind.meets(p.getUUID());
        mind.note("likes snow");
        Mind kept = Mind.load(mind.save());
        kept.meets(p.getUUID());
        check(h, kept.notes.equals(List.of("likes snow")), "with the same owner nothing changes");
        kept.meets(java.util.UUID.randomUUID());
        check(h, kept.notes.equals(List.of("of an earlier owner: likes snow")) && kept.skill("bring_sand") != null, "with another it remembers: " + kept.notes);
        done(h, p);
    }

    /** Its owner says nothing at all, and does the same thing over and over. */
    private static void unasked(GameTestHelper h) {
        ServerPlayer p = player(h);
        Eleventh pet = out(h, p);
        StandIn claude = new StandIn(h, body -> writer(body) ? written(Study.EXAMPLE)
                : body.getAsJsonArray("messages").toString().contains("does_over_and_over") && body.getAsJsonArray("messages").toString().contains("breaking sugar_cane=30") && pet.mind().learned.isEmpty() ? (body.getAsJsonArray("messages").toString().contains("harvest can't do sugar cane") ? thought("learn", "", "", "bring sugar cane", "") : thought("use_skill", "harvest", "{\"name\":\"kind\",\"value\":\"sugar_cane\"}", "", "")) : thought("carry_on", "", "", "", ""));
        Claude.ENABLED.set(true);
        for (int i = 0; i < 30; i++) pet.notices("breaking ", Items.SUGAR_CANE, pet.position());
        pet.thinking().soon(0);
        claude.when(h, 2000, () -> {
            pet.thinking().soon(20);
            return !pet.mind().learned.isEmpty();
        }, () -> {
            check(h, pet.mind().skill("bring_logs") != null, "it should have made up its own mind to learn: " + claude.asked.size() + " questions, " + pet.doingNow());
            check(h, claude.asked.getFirst().toString().contains("\\\"overheard\\\":[]"), "with nobody having said a word");
            claude.stop();
            done(h, p);
        });
    }

    /** A ripe field is put before it in so many words, with the skill for it, and only for as long as it is ripe. */
    private static void field(GameTestHelper h) {
        ServerPlayer p = player(h);
        Eleventh pet = out(h, p);
        CropBlock wheat = (CropBlock) Blocks.WHEAT;
        for (int x = 0; x < 3; x++) {
            h.setBlock(new BlockPos(x, 0, 6), Blocks.FARMLAND);
            h.setBlock(new BlockPos(x, 1, 6), wheat.getStateForAge(7));
        }
        java.util.function.Supplier<String> told = () -> pet.thinking().situation(h.getLevel(), p).toString();
        check(h, told.get().contains("\"needs_seeing_to\":[\"3 ripe wheat close by, ready to be picked. Its skill for that: harvest\"]"), "it should be told of the field: " + told.get());
        pet.mind().liking[Skill.HARVEST.ordinal()] = -1;
        check(h, !told.get().contains("needs_seeing_to"), "but not if its owner minds");
        pet.mind().liking[Skill.HARVEST.ordinal()] = 0;
        StandIn claude = new StandIn(h, body -> body.getAsJsonArray("messages").toString().contains("needs_seeing_to") ? thought("use_skill", "harvest", "", "", "") : thought("carry_on", "", "", "", ""));
        Claude.ENABLED.set(true);
        pet.thinking().soon(0);
        claude.when(h, 1000, () -> pet.mind().jobs[Skill.HARVEST.ordinal()] == 1, () -> {
            check(h, pet.mind().jobs[Skill.HARVEST.ordinal()] == 1, "it should have seen to the field; it is at " + pet.doingNow());
            check(h, !told.get().contains("needs_seeing_to"), "and then there's nothing left to see to");
            claude.stop();
            done(h, p);
        });
    }

    private static void spokenTo(GameTestHelper h) {
        ServerPlayer a = player(h), b = player(h), c = player(h);
        Eleventh first = out(h, a), second = out(h, b);
        second.mind().name = "Pip";
        java.util.function.BiFunction<ServerPlayer, String, List<Eleventh>> hear = (p, line) -> CompanionEvents.hearing(p, Hearing.split(line)).stream().filter(e -> e == first || e == second).toList();
        check(h, hear.apply(a, "get me some wood").equals(List.of(first)), "what somebody says is for their own");
        check(h, hear.apply(a, "little one, get me some wood").equals(List.of(first)), "the more so by name");
        check(h, hear.apply(a, "Pip, get me some wood").equals(List.of(second)), "unless they call another's");
        check(h, hear.apply(c, "hello there").size() == 2, "and both hear somebody who has none");
        h.getLevel().getServer().getPlayerList().remove(b);
        h.getLevel().getServer().getPlayerList().remove(c);
        done(h, a);
    }

    private static void plants(GameTestHelper h) {
        ServerPlayer p = player(h);
        Eleventh pet = out(h, p);
        p.getInventory().add(new net.minecraft.world.item.ItemStack(Items.OAK_SAPLING, 4));
        Learned plant = new Learned("plant_saplings", "", PLANTS, Map.of("kind", "oak_sapling"));
        pet.uses(plant, plant.settings, true);
        soon(h, 590, () -> plant.used > 0, () -> {
            check(h, plant.last.contains("planted 4"), "all four go in the grass: " + plant.last);
            check(h, p.getInventory().countItem(Items.OAK_SAPLING) == 0, "and they were its owner's");
            done(h, p);
        });
    }

    /** Somebody who answers as Claude would. */
    private static final class StandIn {
        final List<JsonObject> asked = new CopyOnWriteArrayList<>();
        private final HttpServer server;
        private final java.util.concurrent.ExecutorService threads = java.util.concurrent.Executors.newCachedThreadPool();
        private final Account account, real;
        private final double share = Claude.SHARE.getAsDouble();
        /** What each has been set to, to put back. */
        private final boolean enabled = Claude.ENABLED.getAsBoolean();

        StandIn(GameTestHelper h, Function<JsonObject, String> answer) {
            try {
                server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
                account = new Account(Files.createTempDirectory("eleventh"));
            } catch (IOException e) {
                throw h.assertionException(Component.literal("no local server: " + e));
            }
            server.createContext("/", x -> {
                JsonObject body = JsonParser.parseString(new String(x.getRequestBody().readAllBytes(), StandardCharsets.UTF_8)).getAsJsonObject();
                asked.add(body);
                JsonObject text = new JsonObject();
                text.addProperty("type", "text");
                String said = answer.apply(body);
                if (said.equals("429")) {
                    x.getResponseHeaders().add("retry-after", "1");
                    x.sendResponseHeaders(429, -1);
                    x.close();
                    return;
                }
                text.addProperty("text", said);
                byte[] out = ("{\"stop_reason\":\"end_turn\",\"usage\":{\"input_tokens\":1000,\"output_tokens\":200},\"content\":[{\"type\":\"thinking\",\"thinking\":\"\",\"signature\":\"x\"}," + text + "]}").getBytes(StandardCharsets.UTF_8);
                x.sendResponseHeaders(200, out.length);
                x.getResponseBody().write(out);
                x.close();
            });
            server.setExecutor(threads);
            server.start();
            account.use(URI.create("http://127.0.0.1:" + server.getAddress().getPort()), "test");
            Claude.ENABLED.set(false);
            real = Account.swap(account);
        }

        void stop() {
            Claude.ENABLED.set(enabled);
            Claude.SHARE.set(share);
            Account.swap(real);
            server.stop(0);
            threads.shutdownNow();
        }

        /** Waits for something, and carries on with the test. Ticks here go by faster than real time and answers don't, so each is held up a little. */
        void when(GameTestHelper h, int ticks, java.util.function.BooleanSupplier happened, Runnable then) {
            h.runAfterDelay(1, () -> {
                if (ticks > 0 && !happened.getAsBoolean()) {
                    try {
                        Thread.sleep(4);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                    when(h, ticks - 1, happened, then);
                    return;
                }
                try {
                    then.run();
                } catch (RuntimeException e) {
                    stop();
                    throw e;
                }
            });
        }
    }

    private static String thought(String act, String skill, String settings, String learn, String remember) {
        return "{\"why\":\"because\",\"do\":\"" + act + "\",\"skill\":\"" + skill + "\",\"settings\":[" + settings + "],\"learn\":\"" + learn + "\",\"remember\":\"" + remember + "\",\"face\":\"HAPPY\",\"picture\":\"NOTE\",\"word\":\"\"}";
    }

    /** On from the start: nobody has to click anything, but nothing leaves before its owner has been told. */
    private static void tells(GameTestHelper h) {
        ServerPlayer p = player(h), friend = player(h);
        Eleventh pet = out(h, p);
        StandIn claude = new StandIn(h, body -> thought("carry_on", "", "", "", ""));
        // As it is with somebody it has never been out with.
        pet.mind().answer(friend.getUUID(), true);
        Claude.ENABLED.set(true);
        say(pet, p, "what a lovely morning");
        check(h, !pet.thinking().leads() && claude.asked.isEmpty(), "they haven't been told yet");
        claude.when(h, 400, () -> pet.mind().agreed(p.getUUID()), () -> {
            check(h, pet.mind().agreed(p.getUUID()) && pet.thinking().leads(), "told, and thinking for itself, with nobody having had to say yes");
            say(pet, p, "what a lovely evening");
            claude.when(h, 400, () -> !claude.asked.isEmpty() && !pet.thinking().waiting(), () -> {
                check(h, !claude.asked.isEmpty() && !claude.asked.getFirst().toString().contains("morning"), "and nothing from before they were told is passed on");
                claude.stop();
                h.getLevel().getServer().getPlayerList().remove(friend);
                done(h, p);
            });
        });
    }

    private static void thinks(GameTestHelper h) {
        ServerPlayer p = player(h), friend = player(h);
        Eleventh pet = out(h, p);
        String[] answer = {thought("use_skill", "bring_wood", "{\"name\":\"kind\",\"value\":\"oak\"},{\"name\":\"amount\",\"value\":\"2\"}", "", "likes oak")};
        StandIn claude = new StandIn(h, body -> answer[0]);
        oak(h, 5, 8);
        say(pet, p, "I do wish somebody would deal with that brown stuff");
        check(h, claude.asked.isEmpty() && !pet.thinking().waiting(), "it must ask nobody until it is told to");
        Claude.ENABLED.set(true);
        for (String said : new String[] {"", "eleventh simple"}) {
            if (said.isEmpty()) pet.mind().answer(friend.getUUID(), true);
            else h.getLevel().getServer().getCommands().performPrefixedCommand(p.createCommandSourceStack(), said);
            say(pet, p, "I do wish somebody would deal with that brown stuff");
            for (int i = 0; i < 40; i++) pet.thinking().tick(h.getLevel(), p);
            check(h, claude.asked.isEmpty() && !pet.thinking().waiting() && !pet.thinking().leads(), "nor before its owner has agreed, whoever else has: " + said);
        }
        check(h, Mind.load(pet.mind().save()).answered(p.getUUID()) && !Mind.load(pet.mind().save()).agreed(p.getUUID()), "a no is kept");
        h.getLevel().getServer().getCommands().performPrefixedCommand(p.createCommandSourceStack(), "eleventh think");
        check(h, Mind.load(pet.mind().save()).agreed(p.getUUID()), "and so is a yes");
        say(pet, friend, "little one my grandmother went away");
        say(pet, p, "I do wish somebody would deal with that brown stuff");
        claude.when(h, 400, () -> !claude.asked.isEmpty() && !pet.thinking().waiting(), () -> {
            check(h, !claude.asked.isEmpty(), "now it should ask");
            JsonObject body = claude.asked.getFirst();
            String sent = body.toString();
            check(h, "claude-haiku-5-5".equals(body.get("model").getAsString()), "the model comes from the settings");
            check(h, sent.contains("brown stuff") && sent.contains("oak_log"), "it should be told what was said and what is about");
            check(h, !sent.contains("Bartholomew") && !sent.contains(p.getUUID().toString()) && !sent.contains("grandmother"), "but not who is there, or what anybody but its owner says");
            check(h, pet.mind().notes.contains("likes oak"), "it should remember what it found out");
            claude.when(h, 600, () -> p.getInventory().countItem(Items.OAK_LOG) + h.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, p.getBoundingBox().inflate(6)).size() > 0, () -> {
                check(h, logs(h, 5, 8) < 5, "and do what it decided on: " + pet.doingNow());
                // Nonsense for an answer: it goes back to its own simple rules.
                answer[0] = "not what was agreed";
                int before = claude.asked.size();
                pet.settle();
                say(pet, p, "little one blah wibble");
                claude.when(h, 400, () -> claude.asked.size() > before && !pet.thinking().waiting(), () -> {
                    check(h, !pet.thinking().leads(), "it should leave Claude alone for a while");
                    check(h, Thinking.word("obey me now").isEmpty() && Thinking.word("Moon!").equals("Moon"), "one word at most");
                    claude.stop();
                    h.getLevel().getServer().getPlayerList().remove(friend);
                    done(h, p);
                });
            });
        });
    }

    /** Two players, each with their own, asking in the same moment. Neither is answered until both have asked. */
    private static void twoAtOnce(GameTestHelper h) {
        ServerPlayer a = player(h), b = player(h);
        Eleventh first = out(h, a), second = out(h, b);
        var both = new java.util.concurrent.CountDownLatch(2);
        String[] secondSays = {thought("carry_on", "", "", "", "likes sand")};
        StandIn claude = new StandIn(h, body -> {
            both.countDown();
            try {
                both.await(5, java.util.concurrent.TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            return body.toString().contains("sandcastle") ? secondSays[0] : thought("carry_on", "", "", "", "likes snow");
        });
        Claude.ENABLED.set(true);
        Claude.HOURLY.set(2);
        // Each hears only its own owner's wish. They stand apart, so that neither is spoken to by both.
        say(first, a, "I dream of a snowman");
        say(second, b, "I dream of a sandcastle");
        claude.when(h, 400, () -> claude.asked.size() == 2 && !first.thinking().waiting() && !second.thinking().waiting(), () -> {
            check(h, both.getCount() == 0 && claude.asked.size() == 2, "both should have been asking at once: " + claude.asked.size());
            check(h, first.mind().notes.equals(List.of("likes snow")) && second.mind().notes.equals(List.of("likes sand")), "each gets its own answer: " + first.mind().notes + " " + second.mind().notes);
            for (JsonObject o : claude.asked) check(h, o.toString().contains("snowman") != o.toString().contains("sandcastle"), "and is told only its own owner's words");
            check(h, Math.abs(Claude.spent() - 2 * (1000 * 0.1 + 200 * 0.5) / 1e6) < 1e-12, "both are counted: " + Claude.spent());
            secondSays[0] = "nonsense";
            say(second, b, "another sandcastle please");
            claude.when(h, 400, () -> claude.asked.size() == 3 && !second.thinking().waiting(), () -> {
                check(h, !second.thinking().leads() && first.thinking().leads(), "one that got nonsense leaves the other alone");
                say(first, a, "another snowman please");
                claude.when(h, 400, () -> claude.asked.size() == 4 && !first.thinking().waiting(), () -> {
                    check(h, claude.asked.size() == 4 && first.thinking().leads(), "nor does it use up the other's share of thoughts");
                    Claude.HOURLY.set(120);
                    claude.stop();
                    h.getLevel().getServer().getPlayerList().remove(b);
                    done(h, a);
                });
            });
        });
    }

    /** Too many questions in one minute, whoever asked them: it waits as long as it's told, and loses nothing by it. */
    private static void busy(GameTestHelper h) {
        ServerPlayer p = player(h);
        Eleventh pet = out(h, p);
        int[] thoughts = {0}, writes = {0};
        StandIn claude = new StandIn(h, body -> {
            if (writer(body)) return ++writes[0] <= 2 ? "429" : written(Study.EXAMPLE);
            return ++thoughts[0] == 1 ? "429" : thoughts[0] == 2 ? thought("learn", "", "", "fetch logs of just one kind of tree", "") : thought("carry_on", "", "", "", "");
        });
        Claude.ENABLED.set(true);
        say(pet, p, "I need logs, but only ever the one kind, you know?");
        claude.when(h, 400, () -> thoughts[0] == 1 && !pet.thinking().waiting(), () -> {
            check(h, !pet.thinking().leads(), "it goes by its simple rules meanwhile");
            claude.when(h, 700, () -> pet.thinking().leads(), () -> {
                check(h, pet.thinking().leads(), "and only for as long as it was told");
                pet.settle();
                say(pet, p, "I need logs, but only ever the one kind, you know?");
                claude.when(h, 1500, () -> pet.mind().skill("bring_logs") != null, () -> {
                    check(h, pet.mind().skill("bring_logs") != null && writes[0] == 3, "it still learns it, on the third asking: " + writes[0] + " " + pet.doingNow());
                    check(h, pet.mind().stumped.isEmpty(), "and wasn't stumped by it");
                    claude.stop();
                    done(h, p);
                });
            });
        });
    }

    private static boolean writer(JsonObject body) {
        return body.get("system").getAsString().startsWith("You write skills");
    }

    /** However slow Claude is, it gives up when its time is over. */
    private static void outOfTime(GameTestHelper h) {
        ServerPlayer p = player(h);
        Eleventh pet = out(h, p);
        int[] writes = {0};
        // From when it begins to work it out: how soon it gets round to that is another matter.
        long[] began = {0};
        StandIn claude = new StandIn(h, body -> {
            if (!writer(body)) return writes[0] == 0 ? thought("learn", "", "", "fetch logs of just one kind of tree", "") : thought("carry_on", "", "", "", "");
            if (writes[0] == 0) began[0] = System.nanoTime();
            writes[0]++;
            try {
                Thread.sleep(20000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            return written(Study.EXAMPLE);
        });
        Claude.ENABLED.set(true);
        Study.seconds = 10;
        say(pet, p, "I need logs, but only ever the one kind, you know?");
        claude.when(h, 1500, () -> writes[0] > 0, () -> claude.when(h, 6000, () -> pet.mind().study == null, () -> {
            Study.seconds = Study.SECONDS;
            check(h, writes[0] == 1 && pet.mind().study == null && System.nanoTime() - began[0] < 14e9, "it should have given up in time: asked " + writes[0] + " times, " + (System.nanoTime() - began[0]) / 1_000_000_000L + " s, " + (pet.mind().study == null ? "no study" : pet.mind().study.stage()) + ", " + pet.doingNow() + (pet.isRemoved() ? ", gone in: " + pet.getRemovalReason() : "") + ", health " + pet.getHealth() + (p.isAlive() ? "" : ", its owner is dead") + ", knocked out " + pet.mind().knockouts
                    + ", last ticked " + (h.getLevel().getServer().getTickCount() - pet.livedAt()) + " ticks ago at " + pet.blockPosition().toShortString()
                    + (h.getLevel().isPositionEntityTicking(pet.blockPosition()) ? "" : " (where nothing ticks)") + ", players in the level " + h.getLevel().players().size());
            check(h, pet.mind().skill("bring_logs") == null && pet.mind().stumped.size() == 1, "and be stumped, or it would only ask again");
            check(h, Claude.spent() > 0.001, "and count the most it may have cost, since nobody can tell: " + Claude.spent());
            claude.stop();
            done(h, p);
        }));
    }

    private static String written(String code) {
        JsonObject o = new JsonObject();
        o.addProperty("name", "Bring Logs!");
        o.addProperty("does", "brings logs of one kind");
        o.add("settings", JsonParser.parseString("[{\"name\":\"kind\",\"value\":\"any\"},{\"name\":\"amount\",\"value\":\"4\"}]"));
        o.addProperty("code", code);
        o.add("test", JsonParser.parseString(LOGS));
        o.add("use_now", JsonParser.parseString("[{\"name\":\"kind\",\"value\":\"oak\"},{\"name\":\"amount\",\"value\":\"3\"}]"));
        return o.toString();
    }

    /** The whole of it: a wish that fits nothing, a first try that fails in the dream, a second that doesn't, and then the real thing. */
    private static void writes(GameTestHelper h) {
        ServerPlayer p = player(h);
        Eleventh pet = out(h, p);
        oak(h, 5, 8);
        int[] tries = {0};
        StandIn claude = new StandIn(h, body -> {
            if (!writer(body)) return tries[0] == 0 ? thought("learn", "", "", "fetch logs of just one kind of tree", "") : thought("carry_on", "", "", "", "");
            return written(++tries[0] <= 2 ? Study.EXAMPLE.replace("mine(b.x, b.y, b.z)", "mine_it(b.x, b.y, b.z)") : Study.EXAMPLE);
        });
        Claude.ENABLED.set(true);
        say(pet, p, "I need logs, but only ever the one kind, you know?");
        claude.when(h, 1200, () -> pet.mind().skill("bring_logs") != null, () -> {
            check(h, pet.mind().skill("bring_logs") != null, "it should have worked it out by now: " + tries[0] + " tries, " + pet.doingNow());
            List<JsonObject> written = claude.asked.stream().filter(CompanionMindGameTests::writer).toList();
            check(h, written.size() == 3, "at the third try, not " + written.size());
            JsonArray talk = written.getLast().getAsJsonArray("messages");
            check(h, talk.size() == 1 && talk.get(0).toString().contains("there is nothing called 'mine_it' here"), "having been told what was wrong with the first");
            check(h, talk.get(0).toString().contains("mine_it(b.x"), "and shown it");
            check(h, written.stream().map(b -> b.get("model").getAsString()).toList().equals(List.of("claude-haiku-5-5", "claude-haiku-5-5", "claude-sonnet-5-6")), "the quick one twice, and then the larger one");
            for (JsonObject b : written) check(h, b.get("max_tokens").getAsInt() <= (b.get("model").getAsString().contains("haiku") ? 6000 : 4000), "none may go on for long");
            claude.when(h, 900, () -> pet.mind().skill("bring_logs").used > 0, () -> {
                Learned l = pet.mind().skill("bring_logs");
                check(h, l.used == 1 && l.last.equals("brought 3 logs"), "and done it for real: " + l.last + ", " + pet.doingNow());
                check(h, logs(h, 5, 8) == 2, "three logs, and no more");
                check(h, Claude.spent() > 0, "and counted what it cost");
                claude.stop();
                done(h, p);
            });
        });
    }

    /** The command that tries the real Claude out: all of it is asked and practised, nothing in the world is touched, and it stops at the limit. */
    private static void triesOut(GameTestHelper h) {
        oak(h, 5, 8);
        StandIn claude = new StandIn(h, body -> !writer(body) ? thought("use_skill", "bring_wood", "{\"name\":\"kind\",\"value\":\"acacia\"}", "", "") : written(Study.EXAMPLE));
        var source = h.getLevel().getServer().createCommandSourceStack().withSuppressedOutput();
        Claude.ENABLED.set(true);
        List<Component> told = new java.util.ArrayList<>();
        check(h, Claude.RELIC.test(source, 0.5, told::add) && !Claude.RELIC.test(source, 0.5, told::add), "it should have begun, and once only");
        claude.when(h, 3000, () -> !Tryout.going(), () -> {
            String all = report(h);
            check(h, all.contains("ok   a wish for acacia wood") && all.contains("BAD  talk of old times"), "it should tell good from bad: " + all);
            check(h, all.contains("Skills learned: 5 of 5") && all.contains("function run(args)"), "and show what was learned: " + all);
            check(h, logs(h, 5, 8) == 5, "nothing in the world is touched");
            check(h, all.contains("of 14."), "every moment is asked about");
            int before = claude.asked.size();
            check(h, told.size() == 1, "whoever asked is told once: " + told);
            Claude.RELIC.test(source, 0.01, told::add);
            claude.when(h, 1500, () -> !Tryout.going(), () -> {
                check(h, report(h).contains("the limit kept it from asking more"), "it should stop short of the limit: " + report(h));
                check(h, claude.asked.size() < before + 14 && Claude.spent() < 0.02, "and ask no more: " + claude.asked.size());
                claude.stop();
                h.succeed();
            });
        });
    }

    private static String report(GameTestHelper h) {
        try {
            return Files.readString(Account.current().folder().resolve("eleventh-test.txt"));
        } catch (IOException e) {
            throw h.assertionException(Component.literal("no report: " + e));
        }
    }

    private static void spends(GameTestHelper h) {
        ServerPlayer p = player(h);
        Eleventh pet = out(h, p);
        StandIn claude = new StandIn(h, body -> thought("carry_on", "", "", "", ""));
        Claude.ENABLED.set(true);
        Claude.SHARE.set(0.00001);
        say(pet, p, "little one tell me of the sea");
        claude.when(h, 200, () -> pet.bubble() == Bubble.WHAT, () -> {
            check(h, claude.asked.isEmpty(), "nothing may be asked that could cost more than is left");
            check(h, pet.bubble() == Bubble.WHAT, "and it makes do with its own wits");
            claude.stop();
            done(h, p);
        });
    }
}
