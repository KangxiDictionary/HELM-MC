package dev.helm.command.popup;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.input.KeyEvent;

public final class PopupKeys {

    private PopupKeys() {
    }

    public static boolean isUp(KeyEvent event) {
        return matches(event, InputConstants.KEY_UP);
    }

    public static boolean isDown(KeyEvent event) {
        return matches(event, InputConstants.KEY_DOWN);
    }

    public static boolean isLeft(KeyEvent event) {
        return matches(event, InputConstants.KEY_LEFT);
    }

    public static boolean isRight(KeyEvent event) {
        return matches(event, InputConstants.KEY_RIGHT);
    }

    public static boolean isTab(KeyEvent event) {
        return matches(event, InputConstants.KEY_TAB);
    }

    private static boolean matches(KeyEvent event, int... keys) {
        if (event == null) {
            return false;
        }
        int key = event.key();
        for (int candidate : keys) {
            if (key == candidate) {
                return true;
            }
        }
        return false;
    }
}
