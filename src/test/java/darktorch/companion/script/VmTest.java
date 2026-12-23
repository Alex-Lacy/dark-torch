package darktorch.companion.script;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** The small language the Eleventh's skills are written in. */
class VmTest {
    private final List<String> used = new ArrayList<>();

    private Vm vm(String source) {
        return new Vm(source, List.of("dig", "wait"), (what, args) -> {
            used.add(what + (args.length > 0 ? " " + Library.text(args[0]) : ""));
            int[] left = {what.equals("wait") ? 3 : 0};
            return () -> left[0]-- > 0 ? null : what.equals("dig") ? new Object[] {false, "too hard"} : new Object[] {true};
        }, Map.of("kind", "oak", "amount", 3.0), 100);
    }

    private String run(String body) {
        return finish(vm("function run(args)\n" + body + "\nend"));
    }

    private static String finish(Vm vm) {
        for (int i = 0; i < 2000; i++) if (vm.run(20_000) != Vm.State.GOING) break;
        return vm.state() == Vm.State.DONE ? vm.result() : vm.state() + " " + vm.error();
    }

    @Test
    void sums() {
        assertEquals("7", run("return 1 + 2 * 3"));
        assertEquals("-8", run("return -2 ^ 3"));
        assertEquals("512", run("return 2 ^ 3 ^ 2"));
        assertEquals("2", run("return 7 // 3"));
        assertEquals("2", run("return -1 % 3"));
        assertEquals("0.5", run("return 1 / 2"));
        assertEquals("a3b", run("return 'a' .. 1 + 2 .. \"b\""));
        assertEquals("true", run("return not (1 > 2) and 3 ~= 4 and 'a' < 'b'"));
        assertEquals("oak", run("return args.kind or 'any'"));
        assertEquals("24", run("return args.radius or 24"));
        assertEquals("nil", run("local t = {} return tostring(t.x and t.x.y)"));
    }

    @Test
    void loops() {
        assertEquals("15", run("local n = 0 for i = 1, 5 do n = n + i end return n"));
        assertEquals("5 3 1 ", run("local s = '' for i = 5, 1, -2 do s = s .. i .. ' ' end return s"));
        assertEquals("4", run("local i = 0 while true do i = i + 1 if i > 3 then break end end return i"));
        assertEquals("3", run("local i = 0 repeat local j = i + 1 i = j until j >= 3 return i"));
        assertEquals("a1b2", run("local s = '' for k, v in pairs({a = 1, b = 2}) do s = s .. k .. v end return s"));
        assertEquals("1x2y", run("local s = '' for i, v in ipairs({'x', 'y', nil, 'z'}) do s = s .. i .. v end return s"));
        assertEquals("2", run("local n = 0 for i = 1, 3 do if i == 2 then n = i break end end return n"));
    }

    @Test
    void functions() {
        assertEquals("120", finish(vm("local function f(n) if n < 2 then return 1 end return n * f(n - 1) end function run(args) return f(5) end")));
        assertEquals("3", run("local n = 0 local function up() n = n + 1 return n end up() up() return up()"));
        assertEquals("6", run("local fs = {} for i = 1, 3 do fs[i] = function() return i end end return fs[1]() + fs[2]() + fs[3]()"));
        assertEquals("2 1", run("local function two() return 1, 2 end local a, b = two() a, b = b, a return a .. ' ' .. b"));
        assertEquals("3", run("local function two() return 1, 2 end return #{two(), two()}"));
        assertEquals("3", run("local function two() return 1, 2 end return #{two(), two(), 9}"));
        assertEquals("1", run("local function two() return 1, 2 end return #{(two())}"));
        assertEquals("9 8", run("local t = {p = {x = 1}} local u = {} t.p.x, u[1] = 9, 8 return t.p.x .. ' ' .. u[1]"));
    }

    @Test
    void lists() {
        assertEquals("1,2,3,5,9", run("local t = {5, 2, 9, 1, 3} table.sort(t) return table.concat(t, ',')"));
        assertEquals("9,5,1", run("local t = {{n = 5}, {n = 9}, {n = 1}} table.sort(t, function(a, b) return a.n > b.n end) return t[1].n .. ',' .. t[2].n .. ',' .. t[3].n"));
        assertEquals("b2", run("local t = {'a', 'b'} table.insert(t, 'c') table.remove(t, 1) return t[1] .. #t"));
        assertEquals("{x=1, y=2}", run("return {x = 1, y = 2}"));
    }

    @Test
    void words() {
        assertEquals("true", run("return ends_with('acacia_log', '_log') and ('acacia_log'):sub(1, 6) == 'acacia'".replace("('acacia_log'):sub", "string.sub").replace("sub(1", "sub('acacia_log', 1")));
        assertEquals("OAK 3 1.50", run("local k = args.kind return string.format('%s %d %.2f', k:upper(), args.amount, 1.5)"));
        assertTrue(run("return string.match('a', 'b')").contains("there is no string.match here"));
    }

    @Test
    void abilities() {
        assertEquals("too hard", run("wait(1) local ok, why = dig(4) if not ok then return why end"));
        assertEquals(List.of("wait 1", "dig 4"), used);
        assertTrue(run("while true do dig(1) end").contains("more than 100 times"));
    }

    /** A tick's worth of it must stay far below what a tick has: this allows a slow machine many times over. */
    @Test
    void quickEnoughForATick() {
        Vm vm = vm("function run(args) local n = 0 for i = 1, 100000 do n = n + math.abs(i - 5) end return n end");
        long began = System.nanoTime();
        int ticks = 1;
        while (vm.run(20_000) == Vm.State.GOING) ticks++;
        double each = (System.nanoTime() - began) / 1e6 / ticks;
        assertEquals(Vm.State.DONE, vm.state());
        assertTrue(each < 20, each + " ms a tick");
    }

    @Test
    void mistakesAreExplained() {
        assertTrue(run("return os.time()").contains("line 2: there is nothing called 'os'"));
        assertTrue(run("local a = nil\nreturn a.x").contains("line 3: tried to read 'x' of nil"));
        assertTrue(run("while true do end").contains("looped too long"));
        assertTrue(run("local t = {} while true do t[#t + 1] = {{}, {}, {}, {}} end").contains("keeps too much"));
        assertTrue(run("local s = 'x' while true do s = s .. s end").contains("string longer"));
        assertTrue(run("local function f() return f() end return f()").contains("too deeply"));
        assertTrue(assertThrows(ScriptError.class, () -> vm("function run(args) if x then")).getMessage().contains("line 1"));
        assertTrue(assertThrows(ScriptError.class, () -> vm("x = 1")).getMessage().contains("no function run"));
        assertTrue(assertThrows(ScriptError.class, () -> vm("dig(1) function run() end")).getMessage().contains("outside run()"));
        assertThrows(ScriptError.class, () -> vm("string.sub = 1 function run() end"));
        assertThrows(ScriptError.class, () -> vm("(".repeat(500)));
    }
}
