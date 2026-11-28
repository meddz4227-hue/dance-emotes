package com.dance.emotes.client;

import com.dance.emotes.Dances;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

/** Essential-style emote wheel: buttons arranged in a circle. */
public class EmoteScreen extends Screen {
    public EmoteScreen() { super(Component.translatable("screen.danceemotes.title")); }

    @Override
    protected void init() {
        int cx = width / 2, cy = height / 2;
        int radius = Math.min(90, Math.min(width, height) / 2 - 30);
        int bw = 70, bh = 20;
        for (int i = 0; i < Dances.COUNT; i++) {
            final int id = i;
            float ang = (float) (i * 2 * Math.PI / Dances.COUNT - Math.PI / 2);
            int x = cx + (int) (Mth.cos(ang) * radius) - bw / 2;
            int y = cy + (int) (Mth.sin(ang) * radius) - bh / 2;
            addRenderableWidget(Button.builder(Component.literal(Dances.NAMES[i]), b -> {
                DanceEmotesClient.startDance(id);
                onClose();
            }).bounds(x, y, bw, bh).build());
        }
        addRenderableWidget(Button.builder(Component.literal("X"), b -> {
            DanceEmotesClient.stopDance();
            onClose();
        }).bounds(cx - 12, cy - 10, 24, 20).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        g.centeredText(font, title, width / 2, 12, 0xFFFFFFFF);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
