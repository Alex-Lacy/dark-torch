package darktorch.gametest;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import darktorch.DarkTorchMod;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Rotation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/**
 * Our loot tables are written as 26.3 reads them. It skips "functions" and "conditions", the names before it, without a word: a table
 * written that way gives a count of one and ignores every condition, as the grey owl's Owl's Eye did, dropping from every owl.
 */
@EventBusSubscriber(modid = DarkTorchMod.MODID)
final class LootFormatTests {
    private LootFormatTests() {}

    @SubscribeEvent
    static void onRegister(RegisterGameTestsEvent event) {
        if (!DarkTorchGameTests.wanted()) return;
        Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(DarkTorchMod.id("loot_format"));
        String id = "loot_tables_use_the_26_3_names";
        event.registerTest(DarkTorchMod.id(id), new DarkTorchGameTests.Instance(new TestData<>(env, Level.OVERWORLD, DarkTorchMod.id("empty3x3x3"), 100, 0, true, Rotation.NONE, false, 1, 1, false, 0), id, LootFormatTests::names));
    }

    private static void names(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        var resources = helper.getLevel().getServer().getResourceManager().listResources("loot_table", p -> p.getNamespace().equals(DarkTorchMod.MODID) && p.getPath().endsWith(".json"));
        for (var e : resources.entrySet()) {
            try (var in = new InputStreamReader(e.getValue().open(), StandardCharsets.UTF_8)) {
                if (old(JsonParser.parseReader(in))) wrong.add(e.getKey().getPath());
            } catch (Exception ex) {
                wrong.add(e.getKey().getPath() + " can't be read");
            }
        }
        if (resources.size() < 100) wrong.add("only " + resources.size() + " tables were found");
        if (!wrong.isEmpty()) throw helper.assertionException(Component.literal(wrong.size() + " written the old way: " + String.join(", ", wrong.subList(0, Math.min(8, wrong.size())))));
        helper.succeed();
    }

    private static boolean old(JsonElement e) {
        if (e.isJsonArray()) {
            for (JsonElement v : e.getAsJsonArray()) if (old(v)) return true;
        } else if (e.isJsonObject()) {
            var o = e.getAsJsonObject();
            if (o.has("functions") || o.has("conditions") || o.has("function")) return true;
            // The old name for a condition's kind; 26.3 calls it "type". A bare string under "condition" is fine: it names a predicate file.
            if (o.has("condition") && o.get("condition").isJsonPrimitive() && !o.has("type") && o.size() > 1) return true;
            for (var v : o.entrySet()) if (old(v.getValue())) return true;
        }
        return false;
    }
}
