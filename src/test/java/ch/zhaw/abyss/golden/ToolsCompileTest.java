package ch.zhaw.abyss.golden;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

import javax.tools.Diagnostic;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaFileObject;
import javax.tools.ToolProvider;

/**
 * Übersetzt die Java-Werkzeuge unter {@code tools/} gegen die Produktionsklassen. Kein Build
 * übersetzt diesen Ordner; ohne diesen Test fiele eine Umbenennung in den dort benutzten Klassen
 * erst beim Paketieren der Anwendung auf.
 */
@Tag("golden")
class ToolsCompileTest {
    /** Werkzeug, das beim Paketieren das Programmsymbol aus der Taucherfigur erzeugt. */
    private static final Path ICON_TOOL = Path.of("tools", "MakeIcon.java");

    @Test
    void theIconToolCompilesAgainstTheProductionClasses(@TempDir Path output) throws IOException {
        var compiler = ToolProvider.getSystemJavaCompiler();
        assertNotNull(compiler, "Der Test braucht ein JDK mit Compiler");
        var diagnostics = new DiagnosticCollector<JavaFileObject>();
        var options =
                List.of(
                        "-d",
                        output.toString(),
                        "-classpath",
                        System.getProperty("java.class.path"),
                        "-encoding",
                        "UTF-8",
                        "-proc:none");
        try (var files =
                compiler.getStandardFileManager(diagnostics, Locale.ROOT, StandardCharsets.UTF_8)) {
            var sources = files.getJavaFileObjects(ICON_TOOL);
            boolean compiled =
                    compiler.getTask(null, files, diagnostics, options, null, sources).call();
            assertTrue(
                    compiled, () -> ICON_TOOL + " übersetzt nicht mehr:\n" + errors(diagnostics));
        }
    }

    private static String errors(DiagnosticCollector<JavaFileObject> diagnostics) {
        return diagnostics.getDiagnostics().stream()
                .filter(diagnostic -> diagnostic.getKind() == Diagnostic.Kind.ERROR)
                .map(diagnostic -> diagnostic.toString())
                .collect(Collectors.joining("\n"));
    }
}
