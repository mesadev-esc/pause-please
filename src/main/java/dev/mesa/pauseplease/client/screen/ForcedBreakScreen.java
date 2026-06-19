package dev.mesa.pauseplease.client.screen;

import dev.mesa.pauseplease.client.config.PausePleaseConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class ForcedBreakScreen extends Screen {
    private final PausePleaseConfig config;
    private boolean canCloseScreen = false;

    public ForcedBreakScreen(PausePleaseConfig config) {
        super(Component.literal("Pause Please"));
        this.config = config;
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int centerY = this.height / 2;

        this.addRenderableWidget(Button.builder(
                Component.literal("Quit Game"),
                button -> {
                    config.save();

                    Minecraft minecraft = Minecraft.getInstance();

                    minecraft.stop();
                }
        ).bounds(centerX - 105, centerY + 35, 100, 20).build());

        this.addRenderableWidget(Button.builder(
                Component.literal("Wait It Out"),
                button -> {
                    canCloseScreen = true;
                    Minecraft.getInstance().gui.setScreen(new WaitItOutScreen(config));
                }
        ).bounds(centerX + 5, centerY + 35, 100, 20).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);

        int centerX = this.width / 2;
        int centerY = this.height / 2;

        graphics.centeredText(
                this.font,
                Component.literal("Pause Please"),
                centerX,
                centerY - 55,
                -1
        );

        graphics.centeredText(
                this.font,
                Component.literal("You've been playing for too long."),
                centerX,
                centerY - 30,
                -1
        );

        graphics.centeredText(
                this.font,
                Component.literal("Take a break before continuing."),
                centerX,
                centerY - 15,
                0xFFAAAAAA
        );
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public void onClose() {
        if (canCloseScreen) {
            super.onClose();
        } else {
            // nope lol
        }
    }

    @Override
    public boolean isPauseScreen() {
        return true;
    }
}