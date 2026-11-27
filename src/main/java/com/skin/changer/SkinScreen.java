package com.skin.changer;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public class SkinScreen extends Screen {
    /** Hand-picked famous skins (premium accounts, same skins you see on NameMC). */
    public static final String[] PRESETS = {
        "Technoblade", "Dream", "Notch", "jeb_",
        "Dinnerbone", "Grian", "Ph1LzA", "TommyInnit",
        "CaptainSparklez", "Skeppy", "GeorgeNotFound", "Sapnap"
    };

    private final Screen parent;
    private TextFieldWidget nameField;
    private String status = "";

    public SkinScreen(Screen parent) {
        super(Text.translatable("screen.skinchanger.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int cx = width / 2;
        int bw = 98, bh = 20, gap = 4, cols = 4;
        int gridW = cols * bw + (cols - 1) * gap;
        int top = 40;

        for (int i = 0; i < PRESETS.length; i++) {
            final String n = PRESETS[i];
            int x = cx - gridW / 2 + (i % cols) * (bw + gap);
            int y = top + (i / cols) * (bh + gap);
            addDrawableChild(ButtonWidget.builder(Text.literal(n), b -> SkinManager.apply(n, s -> status = s))
                .dimensions(x, y, bw, bh).build());
        }

        int rowY = top + ((PRESETS.length + cols - 1) / cols) * (bh + gap) + 20;
        nameField = new TextFieldWidget(textRenderer, cx - gridW / 2, rowY, gridW - 2 * (bw + gap), bh, Text.literal("Name"));
        nameField.setMaxLength(16);
        nameField.setPlaceholder(Text.literal("Any NameMC / premium name..."));
        addDrawableChild(nameField);
        setInitialFocus(nameField);

        addDrawableChild(ButtonWidget.builder(Text.literal("Apply"), b -> SkinManager.apply(nameField.getText(), s -> status = s))
            .dimensions(cx + gridW / 2 - 2 * bw - gap, rowY, bw, bh).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Reset"), b -> { SkinManager.reset(); status = "§7Default skin"; })
            .dimensions(cx + gridW / 2 - bw, rowY, bw, bh).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close())
            .dimensions(cx - 50, height - 30, 100, bh).build());
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, title, width / 2, 14, 0xFFFFFFFF);
        String cur = SkinManager.getCurrentName();
        ctx.drawCenteredTextWithShadow(textRenderer, Text.literal("Current: " + (cur == null ? "default" : cur)), width / 2, 26, 0xFFAAAAAA);
        ctx.drawCenteredTextWithShadow(textRenderer, Text.literal(status), width / 2, height - 48, 0xFFFFFFFF);
    }

    @Override
    public void close() { client.setScreen(parent); }

    @Override
    public boolean shouldPause() { return false; }
}
