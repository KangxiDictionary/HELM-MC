package dev.helm.attack;

import dev.helm.attack.mob.MobReader;
import dev.helm.attack.mob.MobSubject;
import dev.helm.command.ArgumentDefinition;
import dev.helm.command.Command;
import dev.helm.command.CommandCall;
import dev.helm.command.CommandResult;
import dev.helm.navigate.NavigatorAgent;
import dev.helm.setting.AttackMode;
import dev.helm.setting.ClientNotice;
import dev.helm.setting.Settings;
import net.minecraft.client.Minecraft;

public final class AttackCommand {

    private static final String SUBJECT = "subject";

    private AttackCommand() {
    }

    public static Command build() {
        return Command.leaf("attack", AttackCommand::run)
                .also("fight", "hit")
                .describedAs("Walks to mobs and hits them.")
                .taking(ArgumentDefinition.rest(SUBJECT, "mob names"));
    }

    private static CommandResult run(CommandCall call) {
        var client = Minecraft.getInstance();
        if (client.player == null || !NavigatorAgent.instance().navigator().ready()) {
            ClientNotice.warn("Not in a world yet.");
            return CommandResult.FAILURE;
        }
        MobSubject subject = MobReader.read(call.arguments().requireString(SUBJECT), client.level);
        AttackTask.instance().start(subject);
        AttackMode mode = Settings.holder().attack().mode();
        ClientNotice.warn(subject.announce() + " " + mode.written() + " mode.");
        return CommandResult.SUCCESS;
    }
}
