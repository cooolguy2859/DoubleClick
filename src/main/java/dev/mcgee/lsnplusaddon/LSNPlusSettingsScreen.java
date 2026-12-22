package dev.mcgee.lsnplusaddon;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class LSNPlusSettingsScreen extends Screen {
    private final Screen parent;

    public LSNPlusSettingsScreen(Screen parent) {
        super(Component.literal("LSN+ Addon Settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int top = this.height / 2 - 44;

        this.addRenderableWidget(Button.builder(debugLabel(), button -> {
            LSNPlusConfig.get().debugMessages = !LSNPlusConfig.get().debugMessages;
            LSNPlusConfig.save();
            button.setMessage(debugLabel());
        }).bounds(centerX - 110, top, 220, 20).build());

        this.addRenderableWidget(Button.builder(actionBarLabel(), button -> {
            LSNPlusConfig.get().actionBarFeedback = !LSNPlusConfig.get().actionBarFeedback;
            LSNPlusConfig.save();
            button.setMessage(actionBarLabel());
        }).bounds(centerX - 110, top + 26, 220, 20).build());

        this.addRenderableWidget(Button.builder(
                Component.literal("Visual delay: 2 client ticks"),
                button -> {}
        ).bounds(centerX - 110, top + 52, 220, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Done"), button -> this.onClose())
                .bounds(centerX - 110, top + 82, 220, 20)
                .build());
    }

    private static Component debugLabel() {
        return Component.literal("Debug messages: " +
                (LSNPlusConfig.get().debugMessages ? "ON" : "OFF"));
    }

    private static Component actionBarLabel() {
        return Component.literal("Action-bar feedback: " +
                (LSNPlusConfig.get().actionBarFeedback ? "ON" : "OFF"));
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            this.minecraft.setScreen(parent);
        }
    }
}
