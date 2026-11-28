package com.skin.changer;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class SkinScreen extends Screen {
    /** Hand-picked famous skins (premium accounts, same skins you see on NameMC). */
    public static final String[] PRESETS = {
        "Technoblade", "Dream", "Notch", "jeb_",
        "Dinnerbone", "Grian", "Ph1LzA", "TommyInnit",
        "CaptainSparklez", "Skeppy", "GeorgeNotFound", "Sapnap"
    };

    private final Screen parent;
    private EditBox nameField;
    private String status = "";

    public SkinScreen(Screen parent) {
        super(Component.translatable("screen.skinchanger.title"));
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
            addRenderableWidget(Button.builder(Component.literal(n), b -> SkinManager.apply(n, s -> status = s))
                .bounds(x, y, bw, bh).build());
        }

        int rowY = top + ((PRESETS.length + cols - 1) / cols) * (bh + gap) + 20;
        nameField = new EditBox(font, cx - gridW / 2, rowY, gridW - 2 * (bw + gap), bh, Component.literal("Name"));
        nameField.setMaxLength(16);
        nameField.setHint(Component.literal("Any NameMC / premium name..."));
        addRenderableWidget(nameField);
        setInitialFocus(nameField);

        addRenderableWidget(Button.builder(Component.literal("Apply"), b -> SkinManager.apply(nameField.getValue(), s -> status = s))
            .bounds(cx + gridW / 2 - 2 * bw - gap, rowY, bw, bh).build());
        addRenderableWidget(Button.builder(Component.literal("Reset"), b -> { SkinManager.reset(); status = "§7Default skin"; })
            .bounds(cx + gridW / 2 - bw, rowY, bw, bh).build());
        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
            .bounds(cx - 50, height - 30, 100, bh).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        g.centeredText(font, title, width / 2, 14, 0xFFFFFFFF);
        String cur = SkinManager.getCurrentName();
        g.centeredText(font, Component.literal("Current: " + (cur == null ? "default" : cur)), width / 2, 26, 0xFFAAAAAA);
        g.centeredText(font, Component.literal(status), width / 2, height - 48, 0xFFFFFFFF);
    }

    @Override
    public void onClose() { minecraft.setScreen(parent); }

    @Override
    public boolean isPauseScreen() { return false; }
}
