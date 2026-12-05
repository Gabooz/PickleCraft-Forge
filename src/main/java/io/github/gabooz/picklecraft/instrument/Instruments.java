package io.github.gabooz.picklecraft.instrument;

import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.InventoryMenu;

public interface Instruments {
    int COUNT = 6;
    int FIRST_SLOT = InventoryMenu.SHIELD_SLOT + 1;
    int SLOT_X = 183;
    int SLOT_Y = 28;
    int COLUMNS = 2;

    static int x(int index) { return SLOT_X + index % COLUMNS * 18; }
    static int y(int index) { return SLOT_Y + index / COLUMNS * 18; }

    static boolean contains(double x, double y) {
        return x >= SLOT_X - 1 && x < SLOT_X - 1 + COLUMNS * 18
            && y >= SLOT_Y - 1 && y < SLOT_Y - 1 + COUNT / COLUMNS * 18;
    }

    SimpleContainer picklecraft$instruments();

    static SimpleContainer of(Player player) {
        return ((Instruments) player).picklecraft$instruments();
    }
}
