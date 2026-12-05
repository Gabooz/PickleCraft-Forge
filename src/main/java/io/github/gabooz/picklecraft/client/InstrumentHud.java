package io.github.gabooz.picklecraft.client;

import io.github.gabooz.picklecraft.ground.GroundContent;
import io.github.gabooz.picklecraft.instrument.Instruments;
import io.github.gabooz.picklecraft.seasons.Seasons;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;

public final class InstrumentHud {
    private static final int GOLD = 0xfff6c763;
    private static final int BRONZE = 0xff82502c;
    private static final int SHADOW = 0xff432c25;
    private static final int LEAF = 0xff6ba34c;
    private static final int SNOW = 0xffedf7ff;
    private static final int LARGE = 48;
    private static final int SMALL = 24;
    private static final int MARGIN = 6;

    private InstrumentHud() {}

    private record Position(int x, int y, int size, boolean right, boolean bottom) {
        static Position at(int index, int width, int height) {
            int right = width - MARGIN - LARGE;
            int bottom = height - MARGIN - LARGE;
            return switch (index) {
                case 0 -> new Position(MARGIN, MARGIN, LARGE, false, false);
                case 1 -> new Position(right, MARGIN, LARGE, true, false);
                case 2 -> new Position(MARGIN, bottom, LARGE, false, true);
                case 3 -> new Position(right, bottom, LARGE, true, true);
                case 4 -> new Position(right - SMALL - 2, MARGIN, SMALL, true, false);
                case 5 -> new Position(width - MARGIN - SMALL, MARGIN + LARGE + 2, SMALL, true, false);
                default -> throw new IllegalArgumentException("Unknown instrument slot " + index);
            };
        }

        boolean compact() { return size == SMALL; }
    }

    public static void extract(GuiGraphicsExtractor graphics) {
        var game = Minecraft.getInstance();
        if (game.player == null || game.gui.screen() != null || game.gui.overlay() != null
                || game.getDebugOverlay().showDebugScreen()) return;
        var instruments = Instruments.of(game.player);
        for (int i = 0; i < Instruments.COUNT; i++) {
            var stack = instruments.getItem(i);
            if (!stack.isEmpty()) {
                draw(graphics, stack, Position.at(i, graphics.guiWidth(), graphics.guiHeight()));
            }
        }
    }

    private static void draw(GuiGraphicsExtractor g, ItemStack stack, Position position) {
        if (!stack.is(GroundContent.CALENDAR.get())) {
            int inset = (position.size() - 16) / 2;
            g.item(stack, position.x() + inset, position.y() + inset);
            return;
        }
        var date = SeasonClient.date();
        int x = position.x() + (position.compact() ? 12 : position.right() ? 31 : 17);
        int y = position.y() + (position.compact() ? 12 : 24);
        int radius = position.compact() ? 10 : 14;
        disc(g, x, y, radius + 1, SHADOW);
        disc(g, x, y, radius, BRONZE);
        ring(g, x, y - 1, radius - 1, GOLD);
        disc(g, x, y, radius - 3, 0xff293133);
        icon(g, date.season(), 1, x, y, position.right() ? -1 : 1);
        if (position.compact()) return;

        int inward = position.right() ? -1 : 1;
        int current = Math.min(2, (date.day() - 1) * 3 / Seasons.DAYS_PER_SEASON);
        for (int i = 0; i < 3; i++) {
            int arcX = x + inward * (i == 1 ? 24 : 20);
            int arcY = y + (position.bottom() ? 1 - i : i - 1) * 15;
            disc(g, arcX, arcY, 7, SHADOW);
            icon(g, date.season(), i, arcX, arcY, inward);
            if (i == current) {
                int jointX = arcX - inward * 8;
                g.fill(jointX - 2, arcY - 1, jointX + 3, arcY + 2, BRONZE);
                ring(g, arcX, arcY, 7, GOLD);
            }
        }
    }

    private static void icon(GuiGraphicsExtractor g, Seasons.Season season, int phase, int x, int y, int direction) {
        int tilt = (phase - 1) * direction;
        switch (season) {
            case SPRING -> {
                int flower = switch (phase) {
                    case 0 -> 0xffe75d5f;
                    case 1 -> 0xffffda53;
                    default -> 0xff75baff;
                };
                g.fill(x, y, x + 1, y + 5, LEAF);
                g.fill(x - 2, y + 2, x + 3, y + 3, LEAF);
                disc(g, x + tilt * 2, y - 2, 3, flower);
                pixel(g, x + tilt * 2, y - 2, 0xffffefaa);
            }
            case SUMMER -> {
                int sunX = x + tilt * 2;
                int sunY = y - (phase == 1 ? 2 : 0);
                disc(g, sunX, sunY, 2, 0xffffdd63);
                pixel(g, sunX - 4, sunY, GOLD);
                pixel(g, sunX + 4, sunY, GOLD);
                pixel(g, sunX, sunY - 4, GOLD);
                g.fill(x - 5, y + 4, x + 6, y + 5, 0xffd58c4d);
            }
            case AUTUMN -> {
                int bark = 0xffaa7751;
                g.fill(x - 1, y - 4, x + 1, y + 5, bark);
                pixel(g, x - 2, y - 2, bark);
                pixel(g, x + 1, y - 3, bark);
                if (phase < 2) {
                    disc(g, x, y - 2, phase == 0 ? 4 : 3, 0xffdc7939);
                    pixel(g, x - 1, y - 3, 0xffffa54d);
                    if (phase == 1) {
                        pixel(g, x + 4 * direction, y + 1, 0xffffa54d);
                        pixel(g, x - 3 * direction, y + 3, 0xffdc7939);
                    }
                }
            }
            case WINTER -> {
                x += tilt;
                disc(g, x, y + 2, 3, SNOW);
                disc(g, x, y - 2, 2, SNOW);
                pixel(g, x + direction, y - 2, 0xffe39457);
                for (int side : new int[] {-1, 1}) {
                    pixel(g, x + side * 3, y, BRONZE);
                    pixel(g, x + side * 4, y + side * tilt, BRONZE);
                }
            }
        }
    }

    private static void pixel(GuiGraphicsExtractor g, int x, int y, int color) {
        g.fill(x, y, x + 1, y + 1, color);
    }

    private static void disc(GuiGraphicsExtractor g, int x, int y, int radius, int color) {
        for (int row = -radius; row <= radius; row++) {
            int half = (int) Math.sqrt(radius * radius - row * row);
            g.fill(x - half, y + row, x + half + 1, y + row + 1, color);
        }
    }

    private static void ring(GuiGraphicsExtractor g, int x, int y, int radius, int color) {
        int inner = (radius - 1) * (radius - 1);
        int outer = radius * radius;
        for (int row = -radius; row <= radius; row++) {
            for (int col = -radius; col <= radius; col++) {
                int squared = row * row + col * col;
                if (squared <= outer && squared >= inner) pixel(g, x + col, y + row, color);
            }
        }
    }
}
