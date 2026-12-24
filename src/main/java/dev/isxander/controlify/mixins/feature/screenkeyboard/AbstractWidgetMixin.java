package dev.isxander.controlify.mixins.feature.screenkeyboard;

import dev.isxander.controlify.screenkeyboard.ScreenKeyboardManager;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractWidget.class)
public abstract class AbstractWidgetMixin {
    @Inject(method = "setFocused", at = @At("RETURN"))
    private void onFocusChanged(boolean focused, CallbackInfo ci) {
        if ((Object) this instanceof EditBox editBox) {
            ScreenKeyboardManager.onTextFieldFocusChanged(editBox, focused);
        }
    }
}
