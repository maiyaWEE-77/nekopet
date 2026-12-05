package com.nekopet;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.resources.Identifier;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;

public class NekoPetClient implements ClientModInitializer {
    private static final int SIZE = 32;
    private static final int DARK = 0xFF3C261E;
    private static final int WHITE = 0xFFFFFFFF;

    private static final String[] TAIL_A = {
        "................................",
        "......K..................K......",
        "......KKK..............KKK......",
        "......KOOK............KOOK......",
        "......KPOOK.KKKKKKKK.KOOPK......",
        "......KPPOKKODODODOOKKOPPK......",
        "......KPKKOOODODODOOOOKKPK......",
        ".....KOKOOOOODODODOOOOOOKOK.....",
        ".....KKOOOOOOOODOOOOOOOOOKK.....",
        ".....KOOOOOOOOOOOOOOOOOOOOK.....",
        ".....KOOOOOOOOOOOOOOOOOOOOK.....",
        "....KOOOOOOOOOOOOOOOOOOOOOOK....",
        "....KOOOOOOOOOOOOOOOOOOOOOOK....",
        "....KOOOOOOOOOOOOOOOOOOOOOOK....",
        "....KOOOOOOOOOOOOOOOOOOOOOOK....",
        "..KKKOOOOOOOOWWWWWWOOOOOOOOKKK..",
        ".....KKKOOOWWWWPPWWWWOOOKKK.....",
        ".....KOOOOWWWWWWWWWWWWOOOOKOOK..",
        ".....KKKOOWWWKWKKWKWWWOOKKKOOK..",
        "..KKK..KOOWWWWKWWKWWWWOOK.KKKK..",
        "........KKOWWWWWWWWWWOKK..KOOOK.",
        "........KOKKOWWWWWWOKKOK..KOOOK.",
        ".......KOOOOKKKKKKKKOOOOK.KOOOK.",
        ".......KOOOOWWWWWWWWOOOOK.KOOOK.",
        ".......KOOOWWWWWWWWWWOOOKKOOOK..",
        ".......KOOOWWWWWWWWWWOOOKKOOOK..",
        ".......KOOOWWWWWWWWWWOOOKOOOOK..",
        "........KOKKKKWWWWKKKKOKOOOO....",
        ".........KWWWWKWWKWWWWKOOKKKK...",
        ".........KWWWWKWWKWWWWKKKK......",
        ".........KWWWWKWWKWWWWKK........",
        "..........KKKKKKKKKKKK.........."
    };
    private static final String[] TAIL_B = {
        "................................",
        "......K..................K......",
        "......KKK..............KKK......",
        "......KOOK............KOOK......",
        "......KPOOK.KKKKKKKK.KOOPK......",
        "......KPPOKKODODODOOKKOPPK......",
        "......KPKKOOODODODOOOOKKPK......",
        ".....KOKOOOOODODODOOOOOOKOK.....",
        ".....KKOOOOOOOODOOOOOOOOOKK.....",
        ".....KOOOOOOOOOOOOOOOOOOOOK.....",
        ".....KOOOOOOOOOOOOOOOOOOOOK.....",
        "....KOOOOOOOOOOOOOOOOOOOOOOK....",
        "....KOOOOOOOOOOOOOOOOOOOOOOK....",
        "....KOOOOOOOOOOOOOOOOOOOOOOK....",
        "....KOOOOOOOOOOOOOOOOOOOOOOK....",
        "..KKKOOOOOOOOWWWWWWOOOOOOOOKKK..",
        ".....KKKOOOWWWWPPWWWWOOOKKK.....",
        ".....KOOOOWWWWWWWWWWWWOOOOK.....",
        ".....KKKOOWWWKWKKWKWWWOOKKK.....",
        "..KKK..KOOWWWWKWWKWWWWOOK..KKKOO",
        "........KKOWWWWWWWWWWOKK....KOOO",
        "........KOKKOWWWWWWOKKOK....KOOO",
        ".......KOOOOKKKKKKKKOOOOK...KOOO",
        ".......KOOOOWWWWWWWWOOOOK...KOOO",
        ".......KOOOWWWWWWWWWWOOOK..KKOOK",
        ".......KOOOWWWWWWWWWWOOOK..KOOOK",
        ".......KOOOWWWWWWWWWWOOOKKKKOOKK",
        "........KOKKKKWWWWKKKKOKOOOOOOK.",
        ".........KWWWWKWWKWWWWKOOOOOO.K.",
        ".........KWWWWKWWKWWWWKKKKKKK...",
        ".........KWWWWKWWKWWWWK.........",
        "..........KKKKKKKKKKKK.........."
    };

    @Override
    public void onInitializeClient() {
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("nekopet", "cat"), NekoPetClient::draw);
    }

    private static void draw(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        Minecraft client = Minecraft.getInstance();
        if (client.gui.hud.isHidden()) return; // F1

        // 位置：快捷列右邊。想移動小貓就改這兩行。
        int left = Math.min(graphics.guiWidth() / 2 + 134, graphics.guiWidth() - SIZE - 2);
        int top = graphics.guiHeight() - SIZE - 16;

        long time = System.currentTimeMillis();
        String[] art = (time / 500) % 2 == 0 ? TAIL_A : TAIL_B;
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                int color = color(art[y].charAt(x));
                if (color != 0) graphics.fill(left + x, top + y, left + x + 1, top + y + 1, color);
            }
        }

        // 只有打開聊天欄時，眼睛才跟著滑鼠
        int lookX = 0;
        int lookY = 0;
        if (client.gui.screen() instanceof ChatScreen) {
            double mouseX = client.mouseHandler.getScaledXPos(client.getWindow());
            double mouseY = client.mouseHandler.getScaledYPos(client.getWindow());
            lookX = direction(mouseX - (left + 16));
            lookY = direction(mouseY - (top + 13));
        }

        boolean blink = time % 4000 < 200;
        drawEye(graphics, left + 8, top + 10, lookX, lookY, blink);
        drawEye(graphics, left + 19, top + 10, lookX, lookY, blink);
    }

    private static void drawEye(GuiGraphicsExtractor graphics, int x, int y, int lookX, int lookY, boolean blink) {
        if (blink) {
            graphics.fill(x, y + 3, x + 5, y + 4, DARK);
            return;
        }
        graphics.fill(x, y, x + 5, y + 5, WHITE);
        int px = x + 1 + lookX;
        int py = y + 1 + lookY;
        graphics.fill(px, py, px + 3, py + 3, DARK);
        graphics.fill(px, py, px + 1, py + 1, WHITE);
    }

    private static int direction(double distance) {
        if (distance > 8) return 1;
        if (distance < -8) return -1;
        return 0;
    }

    private static int color(char c) {
        return switch (c) {
            case 'K' -> DARK;
            case 'O' -> 0xFFF2A046;
            case 'D' -> 0xFFCD7028;
            case 'W' -> 0xFFFFF4E1;
            case 'P' -> 0xFFF0828C;
            default -> 0;
        };
    }
}
