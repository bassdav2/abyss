package ch.zhaw.abyss.application;

/**
 * Bildet die Übergänge des Profils, die der Controller auf Wunsch der Oberfläche auslöst.
 *
 * <p>Jeder Übergang öffnet einen {@link ProfileBuilder}, ändert nur seine Werte und baut das
 * nächste Profil; {@link ProfileBuilder#build()} deckelt dabei Raum, Kerne und Schwierigkeit.
 *
 * <p>Nicht zuständig für die Frage, ob ein Übergang erlaubt ist (Prüfung im {@link GameService} und
 * im {@link Profile}), für das Verbuchen eines Tauchgangs ({@link ProgressLedger}) und für das
 * Speichern.
 *
 * <p>Zustandslos.
 *
 * <p>Muster: Pure Fabrication (trennt die Änderungen des Profils vom Ablauf der Anwendungsfälle),
 * Mitspieler {@link ProfileBuilder}.
 */
final class ProfileTransitions {
    private ProfileTransitions() {}

    /**
     * Zählt einen begonnenen Tauchgang, merkt die Auswahl und übernimmt deren Entdeckermodus als
     * Vorgabe der Einstellungen.
     *
     * @param profile Profil vor dem Start
     * @param loadout gewählte Vorbereitung
     * @return nächstes Profil
     */
    static Profile startedRun(Profile profile, Loadout loadout) {
        var edit = profile.edit();
        edit.runs++;
        edit.loadout = loadout;
        edit.settings = profile.settings().withExplorer(loadout.explorer());
        return edit.build();
    }

    /**
     * Nimmt einen gekauften Knoten in die Talente auf.
     *
     * @param profile Profil vor dem Kauf
     * @param node gekaufter Knoten eines Skill-Baums
     * @return nächstes Profil
     */
    static Profile bought(Profile profile, SkillTree.SkillNode node) {
        var edit = profile.edit();
        edit.career = profile.career().with(node);
        return edit.build();
    }

    /**
     * Zieht den Preis einer Freischaltung von den Kernen ab und nimmt ihre Kennung auf.
     *
     * @param profile Profil vor dem Kauf
     * @param unlock gekaufte Freischaltung
     * @return nächstes Profil
     */
    static Profile bought(Profile profile, Unlock unlock) {
        var edit = profile.edit();
        edit.cores -= unlock.cost();
        edit.unlocks.add(unlock.id());
        return edit.build();
    }

    /**
     * Ersetzt das Aussehen.
     *
     * @param profile bisheriges Profil
     * @param cosmetics neues Aussehen
     * @return nächstes Profil
     */
    static Profile withCosmetics(Profile profile, Cosmetics cosmetics) {
        var edit = profile.edit();
        edit.cosmetics = cosmetics;
        return edit.build();
    }

    /**
     * Merkt die Auswahl der Vorbereitung, ohne einen Tauchgang zu zählen.
     *
     * @param profile bisheriges Profil
     * @param loadout gemerkte Vorbereitung
     * @return nächstes Profil
     */
    static Profile withLoadout(Profile profile, Loadout loadout) {
        var edit = profile.edit();
        edit.loadout = loadout;
        return edit.build();
    }
}
