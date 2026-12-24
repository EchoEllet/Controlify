package dev.isxander.controlify.screenkeyboard;

import dev.isxander.controlify.api.ControlifyApi;
import dev.isxander.controlify.controller.ControllerEntity;
import dev.isxander.controlify.mixins.feature.screenop.ScreenAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;

import java.util.Optional;

public final class ScreenKeyboardManager {
    private static Screen activeScreen;
    private static ChatKeyboardWidget keyboard;
    private static EditBox target;

    private ScreenKeyboardManager() {
    }

    public static void onTextFieldFocusChanged(EditBox textField, boolean focused) {
        if (!focused) {
            if (target == textField) {
                hideKeyboard();
            }
            return;
        }

        Screen screen = Minecraft.getInstance().screen;
        Optional<ControllerEntity> controller = ControlifyApi.get().getCurrentController()
                .filter(ignored -> ControlifyApi.get().currentInputMode().isController())
                .filter(candidate -> candidate.genericConfig().config().showOnScreenKeyboard);

        if (screen == null || screen instanceof ChatScreen || controller.isEmpty()) {
            hideKeyboard();
            return;
        }

        if (activeScreen != screen) {
            hideKeyboard();
            activeScreen = screen;
            int height = Math.min(180, Math.max(1, screen.height / 2));
            keyboard = new ChatKeyboardWidget(screen, 0, screen.height - height, screen.width, height, KeyPressConsumer.of(
                    (keyCode, scanCode, modifiers) -> textFieldTarget().ifPresent(field -> field.keyPressed(keyCode, scanCode, modifiers)),
                    (codePoint, modifiers) -> textFieldTarget().ifPresent(field -> field.charTyped(codePoint, modifiers))
            ));
            ((ScreenAccessor) screen).invokeAddRenderableWidget(keyboard);
        }

        target = textField;
        keyboard.visible = true;
        keyboard.active = true;
    }

    public static void onScreenRemoved(Screen screen) {
        if (activeScreen == screen) {
            hideKeyboard();
            activeScreen = null;
            keyboard = null;
        }
    }

    private static Optional<EditBox> textFieldTarget() {
        return Optional.ofNullable(target);
    }

    private static void hideKeyboard() {
        if (keyboard != null) {
            keyboard.visible = false;
            keyboard.active = false;
        }
        target = null;
    }
}
