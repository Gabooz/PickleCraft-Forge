package io.github.gabooz.picklecraft.client;

import io.github.gabooz.picklecraft.trade.TradeReputation.Specialty;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.BookViewScreen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.Music;
import net.minecraft.sounds.SoundEvents;

public final class TradeReputationClient {
    private static final Identifier MINE_MENU = Identifier.fromNamespaceAndPath("picklecraft", "textures/gui/mine_menu.png");
    public static final Music MINING_MUSIC = new Music(SoundEvents.MUSIC_BIOME_DRIPSTONE_CAVES, 20, 200, true);
    private static Specialty last = Specialty.NONE;
    private static ClientPacketListener connection;

    private TradeReputationClient() {}

    public static void receive(Specialty specialty) {
        var game = Minecraft.getInstance();
        if (connection == game.getConnection() && last == Specialty.MINING && specialty != last) {
            game.getMusicManager().stopPlaying(MINING_MUSIC);
        }
        connection = game.getConnection();
        last = specialty;
    }

    public static boolean miningInWorld() {
        var game = Minecraft.getInstance();
        return game.player != null && connection != null && connection == game.getConnection()
            && last == Specialty.MINING;
    }

    public static boolean miningMenu() {
        return Minecraft.getInstance().level == null && last == Specialty.MINING;
    }

    public static void drawMiningMenu(GuiGraphicsExtractor graphics) {
        int width = graphics.guiWidth();
        int height = graphics.guiHeight();
        int drawnWidth = Math.max(width, (height * 16 + 8) / 9);
        int drawnHeight = Math.max(height, (width * 9 + 15) / 16);
        graphics.blit(RenderPipelines.GUI_TEXTURED, MINE_MENU,
            (width - drawnWidth) / 2, (height - drawnHeight) / 2, 0, 0,
            drawnWidth, drawnHeight, 160, 90, 160, 90);
    }

    public static void openNews(List<Component> pages) {
        Minecraft.getInstance().gui.setScreen(new BookViewScreen(new BookViewScreen.BookAccess(pages)));
    }
}
