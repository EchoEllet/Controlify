package dev.isxander.controlify.bindings.input;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.isxander.controlify.controller.input.ControllerStateView;
import net.minecraft.resources.ResourceLocation;

import java.util.List;
import java.util.TreeSet;

public record ButtonComboInput(List<ResourceLocation> buttons) implements Input {
    public static final String INPUT_ID = "button_combo";

    public static final MapCodec<ButtonComboInput> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            ResourceLocation.CODEC.listOf().fieldOf("buttons").forGetter(ButtonComboInput::buttons)
    ).apply(instance, ButtonComboInput::new));

    public ButtonComboInput {
        buttons = List.copyOf(new TreeSet<>(buttons));
        if (buttons.size() < 2) {
            throw new IllegalArgumentException("A button combination requires at least two buttons");
        }
    }

    @Override
    public float state(ControllerStateView state) {
        return buttons.stream().allMatch(state::isButtonDown) ? 1f : 0f;
    }

    @Override
    public List<ResourceLocation> getRelevantInputs() {
        return buttons;
    }

    @Override
    public InputType<?> type() {
        return InputType.BUTTON_COMBO;
    }
}
