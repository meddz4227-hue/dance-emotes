package com.devnov.music;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Util;

import java.nio.file.Path;
import java.util.List;

public class MusicScreen extends Screen {
    private static boolean onlyFavorites;
    private int page;
    private SeekSlider seek;

    public MusicScreen() { super(Text.literal("DevNov Music")); }

    private void button(String label, int x, int y, int w, Runnable action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> action.run())
                .dimensions(x, y, w, 20).build());
    }

    @Override
    protected void init() {
        int w = Math.min(300, width - 20);
        int x = (width - w) / 2;
        List<Path> songs = Library.songs(onlyFavorites);
        int rows = Math.max(1, (height - 150) / 22);
        int pages = Math.max(1, (songs.size() + rows - 1) / rows);
        page = Math.max(0, Math.min(page, pages - 1));

        button(onlyFavorites ? "All songs" : "Favorites", x, 24, w / 2 - 2, () -> {
            onlyFavorites = !onlyFavorites;
            page = 0;
            clearAndInit();
        });
        button("Open folder", x + w / 2 + 2, 24, w / 2 - 2, () -> {
            Util.getOperatingSystem().open(Library.FOLDER.toFile());
        });

        for (int i = 0; i < rows && page * rows + i < songs.size(); i++) {
            Path song = songs.get(page * rows + i);
            int y = 48 + i * 22;
            String name = textRenderer.trimToWidth(Library.name(song), w - 40);
            button(name, x, y, w - 24, () -> Player.play(song));
            button(Library.isFavorite(song) ? "★" : "☆", x + w - 20, y, 20, () -> {
                Library.toggleFavorite(song);
                clearAndInit();
            });
        }

        int bottom = height - 96;
        button("<", x, bottom, 20, () -> { page--; clearAndInit(); });
        button(">", x + w - 20, bottom, 20, () -> { page++; clearAndInit(); });
        button("Refresh", x + 24, bottom, w - 48, this::clearAndInit);

        seek = new SeekSlider(x, height - 72, w);
        addDrawableChild(seek);

        int third = w / 3;
        button("⏮", x, height - 48, third - 2, () -> skip(-1));
        button("⏯", x + third, height - 48, third - 2, () -> Player.paused = !Player.paused);
        button("⏭", x + third * 2, height - 48, third - 2, () -> skip(1));

        addDrawableChild(new SliderWidget(x, height - 24, w - 74, 20, Text.empty(), Player.volume / 5.0) {
            { updateMessage(); }
            @Override protected void updateMessage() {
                setMessage(Text.literal("Volume " + Math.round(value * 500) + "%"));
            }
            @Override protected void applyValue() { Player.volume = (float) (value * 5); }
        });
        button(Player.muted ? "Unmute" : "Mute", x + w - 70, height - 24, 70, () -> {
            Player.muted = !Player.muted;
            clearAndInit();
        });
    }

    private void skip(int step) {
        List<Path> songs = Library.songs(onlyFavorites);
        if (songs.isEmpty()) return;
        int i = songs.indexOf(Player.current);
        Player.play(songs.get(i < 0 ? 0 : Math.floorMod(i + step, songs.size())));
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fillGradient(0, 0, width, height, 0xF01DB954, 0xF8071A0E);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        seek.sync();
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 8, 0xFFFFFFFF);
        context.drawTextWithShadow(textRenderer, "Dev Nov - Mehdi", 6, 8, 0xFFB3FFCC);
        if (Library.songs(onlyFavorites).isEmpty()) {
            context.drawCenteredTextWithShadow(textRenderer,
                    onlyFavorites ? "No favorites yet" : "Put MP3 files in the folder, then press Refresh",
                    width / 2, 54, 0xFFFFFFFF);
        }
    }

    @Override
    public boolean shouldPause() { return false; }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (MusicMod.openKey.matchesKey(input)) {
            close();
            return true;
        }
        return super.keyPressed(input);
    }

    private static final class SeekSlider extends SliderWidget {
        private boolean dragging;

        SeekSlider(int x, int y, int w) { super(x, y, w, 20, Text.empty(), Player.progress()); }

        void sync() {
            if (!dragging) value = Player.progress();
            updateMessage();
        }

        @Override protected void updateMessage() { setMessage(Text.literal(Player.time())); }
        @Override protected void applyValue() { Player.seek(value); }

        @Override public void onClick(Click click, boolean doubled) {
            dragging = true;
            super.onClick(click, doubled);
        }

        @Override public void onRelease(Click click) {
            dragging = false;
            super.onRelease(click);
        }
    }
}
