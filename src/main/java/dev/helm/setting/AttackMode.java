package dev.helm.setting;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public enum AttackMode {

    SPAM("spam"),
    CRIT("crit");

    private final String written;

    AttackMode(String written) {
        this.written = written;
    }

    public static AttackMode read(String text) {
        String wanted = text == null ? "" : text.trim().toLowerCase(Locale.ROOT);
        for (AttackMode mode : values()) {
            if (mode.written.equals(wanted)) {
                return mode;
            }
        }
        return SPAM;
    }

    public static List<String> words() {
        List<String> all = new ArrayList<>();
        for (AttackMode mode : values()) {
            all.add(mode.written);
        }
        return List.copyOf(all);
    }

    public String written() {
        return written;
    }
}
