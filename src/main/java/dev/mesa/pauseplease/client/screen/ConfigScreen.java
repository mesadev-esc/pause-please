package dev.mesa.pauseplease.client.screen;

import dev.mesa.pauseplease.client.PausePleaseClient;
import dev.mesa.pauseplease.client.config.PausePleaseConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class ConfigScreen extends Screen {
    private final Screen parent;
    private final PausePleaseConfig config;

    private EditBox reminderMinutesBox;
    private EditBox hardLimitMinutesBox;
    private EditBox lockoutMinutesBox;

    private boolean remindersEnabled;
    private boolean hardLimitEnabled;

    private boolean cleaningTextBox;

    public ConfigScreen(Screen parent) {
        super(Component.literal("Pause Please Settings"));
        this.parent = parent;
        this.config = PausePleaseClient.CONFIG;

        this.remindersEnabled = config.remindersEnabled;
        this.hardLimitEnabled = config.hardLimitEnabled;
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int y = this.height / 2 - 75;

        reminderMinutesBox = new EditBox(
                this.font,
                centerX - 50,
                y,
                100,
                20,
                Component.literal("Reminder Interval")
        );
        reminderMinutesBox.setMaxLength(5);
        reminderMinutesBox.setValue(String.valueOf(config.reminderIntervalMinutes));
        makePositiveIntegerBox(reminderMinutesBox);
        this.addRenderableWidget(reminderMinutesBox);

        hardLimitMinutesBox = new EditBox(
                this.font,
                centerX - 50,
                y + 45,
                100,
                20,
                Component.literal("Hard Limit")
        );
        hardLimitMinutesBox.setMaxLength(5);
        hardLimitMinutesBox.setValue(String.valueOf(config.hardLimitMinutes));
        makePositiveIntegerBox(hardLimitMinutesBox);
        this.addRenderableWidget(hardLimitMinutesBox);

        lockoutMinutesBox = new EditBox(
                this.font,
                centerX - 50,
                y + 90,
                100,
                20,
                Component.literal("Lockout Duration")
        );
        lockoutMinutesBox.setMaxLength(5);
        lockoutMinutesBox.setValue(String.valueOf(config.lockoutMinutes));
        makePositiveIntegerBox(lockoutMinutesBox);
        this.addRenderableWidget(lockoutMinutesBox);

        this.addRenderableWidget(CycleButton.onOffBuilder(remindersEnabled)
                .create(
                        centerX - 155,
                        y + 125,
                        150,
                        20,
                        Component.literal("Reminders"),
                        (button, value) -> remindersEnabled = value
                ));

        this.addRenderableWidget(CycleButton.onOffBuilder(hardLimitEnabled)
                .create(
                        centerX + 5,
                        y + 125,
                        150,
                        20,
                        Component.literal("Hard Limit"),
                        (button, value) -> hardLimitEnabled = value
                ));

        this.addRenderableWidget(Button.builder(
                Component.literal("Save"),
                button -> {
                    saveSettings();
                    this.minecraft.gui.setScreen(parent);
                }
        ).bounds(centerX - 155, y + 155, 150, 20).build());

        this.addRenderableWidget(Button.builder(
                Component.literal("Cancel"),
                button -> this.minecraft.gui.setScreen(parent)
        ).bounds(centerX + 5, y + 155, 150, 20).build());
    }

    private void makePositiveIntegerBox(EditBox box) {
        box.setResponder(value -> {
            if (cleaningTextBox) {
                return;
            }

            String cleaned = keepOnlyDigits(value);

            if (!cleaned.equals(value)) {
                cleaningTextBox = true;
                box.setValue(cleaned);
                cleaningTextBox = false;
            }
        });
    }

    private String keepOnlyDigits(String value) {
        StringBuilder builder = new StringBuilder();

        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);

            if (Character.isDigit(c)) {
                builder.append(c);
            }
        }

        return builder.toString();
    }

    private void saveSettings() {
        config.reminderIntervalMinutes = parseOrDefault(reminderMinutesBox.getValue(), 120);
        config.hardLimitMinutes = parseOrDefault(hardLimitMinutesBox.getValue(), 240);
        config.lockoutMinutes = parseOrDefault(lockoutMinutesBox.getValue(), 15);

        if (config.hardLimitMinutes < config.reminderIntervalMinutes) {
            config.hardLimitMinutes = config.reminderIntervalMinutes;
            hardLimitMinutesBox.setValue(String.valueOf(config.hardLimitMinutes));
        }

        config.remindersEnabled = remindersEnabled;
        config.hardLimitEnabled = hardLimitEnabled;

        config.save();
    }

    private int parseOrDefault(String value, int fallback) {
        if (value == null || value.isBlank()) {
            return fallback;
        }

        try {
            return Math.max(1, Integer.parseInt(value));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);

        int centerX = this.width / 2;
        int y = this.height / 2 - 75;

        graphics.centeredText(
                this.font,
                this.title,
                centerX,
                y - 35,
                -1
        );

        graphics.text(
                this.font,
                Component.literal("Reminder interval, minutes"),
                centerX - 155,
                y - 12,
                -1,
                false
        );

        graphics.text(
                this.font,
                Component.literal("Hard limit, minutes"),
                centerX - 155,
                y + 33,
                -1,
                false
        );

        graphics.text(
                this.font,
                Component.literal("Break duration, minutes"),
                centerX - 155,
                y + 78,
                -1,
                false
        );
    }
}