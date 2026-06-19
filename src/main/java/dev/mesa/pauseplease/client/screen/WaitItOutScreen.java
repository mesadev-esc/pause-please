package dev.mesa.pauseplease.client.screen;

import dev.mesa.pauseplease.client.config.PausePleaseConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class WaitItOutScreen extends Screen {
    private final PausePleaseConfig config;
    private boolean canCloseScreen = false;

    public WaitItOutScreen(PausePleaseConfig config) {
        super(Component.literal("Wait It Out"));
        this.config = config;
    }

    @Override
    public void tick() {
        if (!config.isLockedOut()) {
            config.resetPlaytimeAfterBreak();
            this.canCloseScreen = true;
            Minecraft.getInstance().gui.setScreen(null);
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);

        long remainingMillis = config.getRemainingLockoutMillis();
        long totalSeconds = Math.max(0L, remainingMillis / 1000L);

        long minutes = totalSeconds / 60L;
        long seconds = totalSeconds % 60L;

        String countdown = String.format("%02d:%02d", minutes, seconds);

        int centerX = this.width / 2;
        int centerY = this.height / 2;

        graphics.centeredText(
                this.font,
                Component.literal("Break Time"),
                centerX,
                centerY - 45,
                -1
        );

        graphics.centeredText(
                this.font,
                Component.literal("You can play again in:"),
                centerX,
                centerY - 20,
                0xFFAAAAAA
        );

        graphics.centeredText(
                this.font,
                Component.literal(countdown),
                centerX,
                centerY + 5,
                -1
        );

        graphics.centeredText(
                this.font,
                Component.literal("Stretch. Hydrate. Touch grass."),
                centerX,
                centerY + 30,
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