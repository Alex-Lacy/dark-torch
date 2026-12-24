package darktorch.companion.script;

/** What was wrong with a script, in words its writer can act on. */
public final class ScriptError extends RuntimeException {
    public ScriptError(String what) {
        super(what, null, false, false);
    }
}
