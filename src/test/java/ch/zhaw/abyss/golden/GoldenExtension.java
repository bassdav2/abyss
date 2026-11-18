package ch.zhaw.abyss.golden;

import ch.zhaw.abyss.qa.golden.GoldenEnvironment;
import ch.zhaw.abyss.qa.golden.GoldenFile;

import org.junit.jupiter.api.extension.AfterAllCallback;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.LifecycleMethodExecutionExceptionHandler;
import org.junit.jupiter.api.extension.TestExecutionExceptionHandler;
import org.opentest4j.TestAbortedException;

/**
 * Verbindet die Golden-Master-Tests mit JUnit. Jede Golden-Testklasse trägt
 * {@code @ExtendWith(GoldenExtension.class)}. Die Erweiterung legt für die Dauer der Klasse die
 * feste Umgebung an (Sprache de-CH, Testspieler wählt Levelaufstiege selbst) und stellt sie danach
 * wieder her. Fehlen die Referenz-Sollwerte dieser Plattform, wird der Test als abgebrochen
 * gemeldet statt als fehlgeschlagen.
 */
public final class GoldenExtension
        implements BeforeAllCallback,
                AfterAllCallback,
                TestExecutionExceptionHandler,
                LifecycleMethodExecutionExceptionHandler {
    private static final ExtensionContext.Namespace NAMESPACE =
            ExtensionContext.Namespace.create("ch.zhaw.abyss.golden");

    private static final String ENVIRONMENT = "environment";

    /** Erzeugt die Erweiterung; JUnit ruft den Konstruktor auf. */
    public GoldenExtension() {}

    /**
     * Legt die feste Umgebung an.
     *
     * @param context Kontext der Testklasse
     */
    @Override
    public void beforeAll(ExtensionContext context) {
        context.getStore(NAMESPACE).put(ENVIRONMENT, GoldenEnvironment.open());
    }

    /**
     * Stellt die Umgebung von vor der Testklasse wieder her.
     *
     * @param context Kontext der Testklasse
     */
    @Override
    public void afterAll(ExtensionContext context) {
        var environment = context.getStore(NAMESPACE).remove(ENVIRONMENT, GoldenEnvironment.class);
        if (environment != null) environment.close();
    }

    /**
     * Meldet fehlende Referenz-Sollwerte als abgebrochenen Test.
     *
     * @param context Kontext des Tests
     * @param throwable Ausnahme aus der Testmethode
     * @throws Throwable die übersetzte oder die ursprüngliche Ausnahme
     */
    @Override
    public void handleTestExecutionException(ExtensionContext context, Throwable throwable)
            throws Throwable {
        throw translate(throwable);
    }

    /**
     * Meldet fehlende Referenz-Sollwerte als abgebrochene Testklasse.
     *
     * @param context Kontext der Testklasse
     * @param throwable Ausnahme aus einer Methode mit {@code @BeforeAll}
     * @throws Throwable die übersetzte oder die ursprüngliche Ausnahme
     */
    @Override
    public void handleBeforeAllMethodExecutionException(
            ExtensionContext context, Throwable throwable) throws Throwable {
        throw translate(throwable);
    }

    /**
     * Meldet fehlende Referenz-Sollwerte als abgebrochenen Test.
     *
     * @param context Kontext des Tests
     * @param throwable Ausnahme aus einer Methode mit {@code @BeforeEach}
     * @throws Throwable die übersetzte oder die ursprüngliche Ausnahme
     */
    @Override
    public void handleBeforeEachMethodExecutionException(
            ExtensionContext context, Throwable throwable) throws Throwable {
        throw translate(throwable);
    }

    private static Throwable translate(Throwable throwable) {
        if (throwable instanceof GoldenFile.PlatformMissingException missing)
            return new TestAbortedException(missing.getMessage());
        return throwable;
    }
}
