package dev.helm.attack.mob;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.Identifier;

import dev.helm.command.CommandException;
import dev.helm.command.chat.LineTokenizer;
import dev.helm.follow.subject.EntityTypeNames;
import dev.helm.follow.subject.MobTypes;
import dev.helm.follow.subject.PlayerRoster;

public final class MobReader {

    private static final String NOT_A_MOB = "Not a mob: ";
    private static final String NOTHING_HERE = "Nothing here called ";
    private static final String PLAYERS_REFUSED = "Attacking is only for mobs, and that is a player: ";

    private MobReader() {
    }

    public static MobSubject read(String written, ClientLevel level) {
        List<String> tokens = LineTokenizer.tokenize(written == null ? "" : written);
        if (tokens.isEmpty()) {
            throw new CommandException("Expected at least one mob name.");
        }
        List<Identifier> mobs = new ArrayList<>();
        for (String token : tokens) {
            add(token, level, mobs);
        }
        return new MobSubject(mobs);
    }

    private static void add(String token, ClientLevel level, List<Identifier> mobs) {
        Identifier mob = MobTypes.identifying(token);
        if (mob != null) {
            mobs.add(mob);
            return;
        }
        if (PlayerRoster.holds(level, token)) {
            throw new CommandException(PLAYERS_REFUSED + token + ".");
        }
        if (EntityTypeNames.identifierOf(token) != null) {
            throw new CommandException(NOT_A_MOB + token + ".");
        }
        throw new CommandException(NOTHING_HERE + token + ".");
    }
}
