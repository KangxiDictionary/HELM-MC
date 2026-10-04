package dev.helm.command.popup;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import dev.helm.follow.subject.MobTypes;

public final class MobPicker {

    public static final int MOB_COLUMN = 0;

    private MobPicker() {
    }

    public static List<PopupRow> rows(String partial) {
        String wanted = partial == null ? "" : partial.trim().toLowerCase(Locale.ROOT);
        List<PopupRow> built = new ArrayList<>();
        for (MobTypes.Choice choice : MobTypes.matching(wanted)) {
            built.add(new PopupRow(choice.name(), choice.note(), MOB_COLUMN, choice.name()));
        }
        return built;
    }
}
