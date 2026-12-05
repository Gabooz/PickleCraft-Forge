package io.github.gabooz.picklecraft.client;

import io.github.gabooz.picklecraft.seasons.Seasons;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;

/** Server-synchronized calendar and subtle vanilla-palette vegetation colors. */
public final class SeasonClient {
    private static ClientPacketListener connection;
    private static volatile long offset;
    private static long overworldTime;
    private static Seasons.Season last;
    private SeasonClient() {}
    public static void receive(long days, long time) {
        var game = Minecraft.getInstance();
        connection = game.getConnection();
        offset = days;
        overworldTime = time;
        var current = date().season();
        if (current != last && game.level != null && game.player != null) {
            last = current;
            var chunk = game.player.chunkPosition();
            int radius = game.options.renderDistance().get() + 2;
            game.level.setSectionRangeDirty(chunk.x() - radius, game.level.getMinY() >> 4, chunk.z() - radius,
                chunk.x() + radius, game.level.getMaxY() >> 4, chunk.z() + radius);
        }
    }
    public static Seasons.Date date() {
        var game = Minecraft.getInstance();
        if (game.level == null) return Seasons.at(0, 0);
        boolean synced = connection != null && connection == game.getConnection();
        long time = synced && !game.level.dimension().equals(net.minecraft.world.level.Level.OVERWORLD)
            ? overworldTime : game.level.getDefaultClockTime();
        return Seasons.at(time, synced ? offset : 0);
    }
    public static int tint(int original) {
        var game = Minecraft.getInstance();
        if (game.level == null || !game.level.dimension().equals(net.minecraft.world.level.Level.OVERWORLD)) return original;
        int target = switch (date().season()) {
            case SPRING -> 0x65b94c;
            case SUMMER -> 0xb2b34e;
            case AUTUMN -> 0xcd7c38;
            case WINTER -> 0xadb39b;
        };
        float blend = switch (date().season()) { case SPRING -> 0.25F; case SUMMER -> 0.30F; case AUTUMN -> 0.78F; case WINTER -> 0.65F; };
        int result = original & 0xff000000;
        for (int shift : new int[] {16, 8, 0}) {
            int value = Math.round(((original >> shift) & 255) * (1 - blend) + ((target >> shift) & 255) * blend);
            result |= value << shift;
        }
        return result;
    }
}
