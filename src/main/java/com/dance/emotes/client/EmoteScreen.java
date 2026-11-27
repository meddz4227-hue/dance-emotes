package com.dance.emotes.client;

import com.dance.emotes.Dances;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

/** Simple Essential-style emote wheel: buttons arranged in a circle. */
public class EmoteScreen extends Screen {
    public EmoteScreen() { super(Text.translatable("screen.danceemotes.title")); }

    @Override
    protected void init() {
        int cx = width / 2, cy = height / 2;
        int radius = Math.min(90, Math.min(width, height) / 2 - 30);
        int bw = 70, bh = 20;
        for (int i = 0; i < Dances.COUNT; i++) {
            final int id = i;
            float ang = (float) (i * 2 * Math.PI / Dances.COUNT - Math.PI / 2);
            int x = cx + (int) (MathHelper.cos(ang) * radius) - bw / 2;
            int y = cy + (int) (MathHelper.sin(ang) * radius) - bh / 2;
            addDrawableChild(ButtonWidget.builder(Text.literal(Dances.NAMES[i]), b -> {
                DanceEmotesClient.startDance(id);
                close();
            }).dimensions(x, y, bw, bh).build());
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("X"), b -> {
            DanceEmotesClient.stopDance();
            close();
        }).dimensions(cx - 12, cy - 10, 24, 20).build());
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, title, width / 2, 12, 0xFFFFFFFF);
    }

    @Override
    public boolean shouldPause() { return false; }
}
