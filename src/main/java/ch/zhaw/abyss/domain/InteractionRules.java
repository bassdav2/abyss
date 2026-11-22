package ch.zhaw.abyss.domain;

/**
 * Entscheidet, was die Interaktionstaste an der aktuellen Position der Figur auslösen würde.
 *
 * <p>Nicht zuständig für das Auslösen selbst; das übernehmen die Kommandos von {@link GameRun}.
 *
 * <p>Muster: Pure Fabrication (aus {@link GameRun} gelöst), Mitspieler {@link Interaction}, {@link
 * Machinery}, {@link Rewards}.
 */
final class InteractionRules {
    /** Abstand vor dem Ausgang in Welteinheiten, ab dem die Interaktionstaste den Ausgang meint. */
    private static final int EXIT_REACH = 150;

    /** Grösster Abstand zur Belohnung in Welteinheiten, in dem die Interaktionstaste sie meint. */
    private static final int REWARD_REACH = 150;

    /** Laufender Tauchgang; Phase, Figur, Raum und Belohnungen werden je Abfrage neu gelesen. */
    private final GameRun run;

    /**
     * Merkt sich den Tauchgang; liest beim Aufbau nichts aus ihm.
     *
     * @param run laufender Tauchgang
     */
    InteractionRules(GameRun run) {
        this.run = run;
    }

    /**
     * Entscheidet, was die Interaktionstaste an der aktuellen Position der Figur auslösen würde. In
     * dieser Rangfolge: nichts nach Niederlage oder Sieg; der bereite Notschalter in Reichweite,
     * solange der Raum läuft; der Ausgang (verriegelt, solange der Raum läuft); im gesicherten Raum
     * in Reichweite der Belohnung je Raumart die Werkstatt, der Schwarzmarkt, der Schrein (solange
     * dort nicht gehandelt wurde) oder die Beute (solange sie offen ist). Gerufen von {@link
     * RunView#interaction()}.
     *
     * @return Interaktion, nie {@code null}
     */
    Interaction current() {
        if (run.view().phase() != GameRun.Phase.ROOM_CLEARED
                && run.view().phase() != GameRun.Phase.RUNNING) return Interaction.NONE;
        double x = run.player.x;
        if (run.view().phase() == GameRun.Phase.RUNNING) {
            var console = run.machinery.console();
            if (console != null && console.active()) return Interaction.CONSOLE;
        }
        if (x > run.view().layout().exitX() - EXIT_REACH)
            return run.view().phase() == GameRun.Phase.ROOM_CLEARED
                    ? Interaction.EXIT
                    : Interaction.LOCKED;
        if (run.view().phase() != GameRun.Phase.ROOM_CLEARED
                || Math.abs(x - run.view().layout().rewardX()) > REWARD_REACH)
            return Interaction.NONE;
        return rewardInteraction();
    }

    /**
     * Ordnet der Raumart des gesicherten Raums ihre Interaktion an der Belohnung zu: Werkstatt,
     * Schwarzmarkt, Schrein (solange dort nicht gehandelt wurde), sonst die Beute (solange sie
     * offen ist).
     *
     * @return Interaktion an der Belohnung, {@code NONE}, wenn sie verbraucht ist
     */
    private Interaction rewardInteraction() {
        return switch (run.view().room().kind()) {
            case WORKSHOP -> Interaction.WORKSHOP;
            case MERCHANT -> Interaction.MERCHANT;
            case SHRINE -> run.rewards.dealTaken ? Interaction.NONE : Interaction.SHRINE;
            default -> run.rewards.available ? Interaction.REWARD : Interaction.NONE;
        };
    }
}
