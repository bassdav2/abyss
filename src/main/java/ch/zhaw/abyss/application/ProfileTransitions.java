package ch.zhaw.abyss.application;

/** Bildet die Übergänge des Profils, die der Controller auf Wunsch der Oberfläche auslöst. */
final class ProfileTransitions {
    private ProfileTransitions() {}

    static Profile startedRun(Profile profile, Loadout loadout) {
        var edit = profile.edit();
        edit.runs++;
        edit.loadout = loadout;
        edit.settings = profile.settings().withExplorer(loadout.explorer());
        return edit.build();
    }

    static Profile bought(Profile profile, SkillTree.SkillNode node) {
        var edit = profile.edit();
        edit.career = profile.career().with(node);
        return edit.build();
    }

    static Profile bought(Profile profile, Unlock unlock) {
        var edit = profile.edit();
        edit.cores -= unlock.cost();
        edit.unlocks.add(unlock.id());
        return edit.build();
    }

    static Profile withCosmetics(Profile profile, Cosmetics cosmetics) {
        var edit = profile.edit();
        edit.cosmetics = cosmetics;
        return edit.build();
    }

    static Profile withLoadout(Profile profile, Loadout loadout) {
        var edit = profile.edit();
        edit.loadout = loadout;
        return edit.build();
    }
}
