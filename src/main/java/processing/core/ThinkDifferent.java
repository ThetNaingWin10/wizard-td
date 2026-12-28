package processing.core;

/**
 * No-op replacement for Processing 3.3.7's built-in ThinkDifferent helper.
 *
 * The real implementation reflectively touches com.apple.eawt.* to wire up macOS's
 * native quit-menu handling. Modern JDKs (including the one this project builds
 * against) reserve the com.apple package prefix and refuse to load any
 * classpath-provided class under it, even an empty stub, so the real
 * ThinkDifferent.init() throws NoClassDefFoundError and crashes sketch startup
 * on macOS. PApplet.runSketch() and PApplet.dispose() load this class by name via
 * the classloader rather than referencing it directly, so this class (same
 * package, same class name, compiled into this project) shadows the broken one
 * bundled in the Processing jar and simply skips that integration.
 */
public class ThinkDifferent {
    public static void init(PApplet app) {
    }

    public static void cleanup() {
    }

    public static void setIconImage(java.awt.Image image) {
    }
}
