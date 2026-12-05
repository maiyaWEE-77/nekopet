package com.nekopet;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.fabricmc.loader.api.FabricLoader;

public class NekoPetClient implements ClientModInitializer {
    private static final int SIZE = 32;
    private static final int DARK = 0xFF3C261E;
    private static final int WHITE = 0xFFFFFFFF;
    private static final int BLUE = 0xFF7FC8FF;
    private static final float LOW_HEALTH = 6.0F;      // 3 顆心以下會擔心
    private static final long IDLE_MILLIS = 60_000;    // 閒置 60 秒睡覺
    private static final long WAKE_MILLIS = 8_000;     // 摸她之後清醒 8 秒

    private static final String[] CAT_A = {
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
        ".....KKKOOWWWWWWWWWWWWOOKKKOOK..",
        "..KKK..KOOWWWWWWWWWWWWOOK.KKKK..",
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
    private static final String[] CAT_B = {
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
        ".....KKKOOWWWWWWWWWWWWOOKKK.....",
        "..KKK..KOOWWWWWWWWWWWWOOK..KKKOO",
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
    private static final String[] GIRL_A = {
        "................................",
        "......K...................K.....",
        ".....KKL.................KKL....",
        "....KLLLL...............KKKLK...",
        "....KLPPLLKK.........KKKKKPLK...",
        "....KLPKKKKLKKKKKKKKKLKKKPPLK...",
        "....KLPKKLHLLKLLLLLLLKHKKPPLK...",
        "....KLLLLKKKKLKKKKKVKKKHKKKLK...",
        "....KKKHKKVVLLLLVVLLVVVKKKKKK...",
        "....KKKHKLLLLLLLVVVVVVVKKBBKKK..",
        "......KKLLLLLLLLVVVVVVVKKBWKK...",
        "......HKLLLLLLLLVVVVVVVKKBBKLK..",
        ".....KHHKLLHLLLLSVVVSHVKKKKKKK..",
        ".....KHHKLHHSLSSSSVSSHHHHKKKKKK.",
        ".....KHHHHHHSSSSSSSSSHHHHHWKLLK.",
        ".....HHHHHHSSSSSSSSSSSHHHWWWLLK.",
        ".....HHHHHHSSSSSSSSSSSHHHHWKLLK.",
        ".....HHHHHSSSSSSSSSSSSSHHHWKLK..",
        "....KHHHPPSSSSSSPSSSSSPPHHHKLK..",
        "....KHHHHHSSSSSSSSSSSSSHHHHKLK..",
        "....KKHHHHSSSSSSSSSSSSSHHHHKLK..",
        "....KKHHHSKSSKKKKKKKSSKSHHHKK...",
        ".....KHHHLKKKKKCCCKKKKKLHHKKK...",
        ".....KKHHKKKKKKCCCKKKKKLHHKK....",
        "......KKKWKKKKKCCCKKKKKKKKK.....",
        "......KKWWWKKWWWWWWWKKWWWKK.....",
        ".......KKWWWBWWWWWWWBWWWKK......",
        ".......KKKWKWWWWWWWWLKKWKK......",
        "........KKKBVLLLLLLLVBKK........",
        "........KKKWWWWWWWWWWWKK........",
        ".........KKKKKKKKKKKKKKK........",
        "............KKKKKKKKK..........."
    };
    private static final String[] GIRL_B = {
        "................................",
        "......K...................K.....",
        ".....KKL.................KKL....",
        "....KLLLL...............KKKLK...",
        "....KLPPLLKK.........KKKKKPLK...",
        "....KLPKKKKLKKKKKKKKKLKKKPPLK...",
        "....KLPKKLHLLKLLLLLLLKHKKPPLK...",
        "....KLLLLKKKKLKKKKKVKKKHKKKLK...",
        "....KKKHKKVVLLLLVVLLVVVKKKKKK...",
        "....KKKHKLLLLLLLVVVVVVVKKBBKKK..",
        "......KKLLLLLLLLVVVVVVVKKBWKK...",
        "......HKLLLLLLLLVVVVVVVKKBBK....",
        ".....KHHKLLHLLLLSVVVSHVKKKKKKK..",
        ".....KHHKLHHSLSSSSVSSHHHHKKKKKK.",
        ".....KHHHHHHSSSSSSSSSHHHHHWKLLK.",
        ".....HHHHHHSSSSSSSSSSSHHHWWWLLKK",
        ".....HHHHHHSSSSSSSSSSSHHHHWKKLLK",
        ".....HHHHHSSSSSSSSSSSSSHHHWKLLL.",
        "....KHHHPPSSSSSSPSSSSSPPHHHKKLLK",
        "....KHHHHHSSSSSSSSSSSSSHHHHKLLKK",
        "....KKHHHHSSSSSSSSSSSSSHHHHKLLK.",
        "....KKHHHSKSSKKKKKKKSSKSHHHKLLK.",
        ".....KHHHLKKKKKCCCKKKKKLHHKKKKK.",
        ".....KKHHKKKKKKCCCKKKKKLHHKKK...",
        "......KKKWKKKKKCCCKKKKKKKKKK....",
        "......KKWWWKKWWWWWWWKKWWWKK.....",
        ".......KKWWWBWWWWWWWBWWWKK......",
        ".......KKKWKWWWWWWWWLKKWKK......",
        "........KKKBVLLLLLLLVBKK........",
        "........KKKWWWWWWWWWWWKK........",
        ".........KKKKKKKKKKKKKKK........",
        "............KKKKKKKKK..........."
    };

    private static boolean girl = true;
    private static double posX = -1;   // 0~1，-1 代表預設位置
    private static double posY = -1;

    private static int left;
    private static int top;
    private static boolean dragging;
    private static boolean moved;
    private static double grabX, grabY, startX, startY;

    private static long lastActive = System.currentTimeMillis();
    private static long awakeUntil;
    private static long meowUntil;
    private static double lastPlayerState;

    @Override
    public void onInitializeClient() {
        load();
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("nekopet", "cat"), NekoPetClient::draw);

        // 打開聊天欄時才能拖曳和點擊
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (!(screen instanceof ChatScreen)) return;

            ScreenMouseEvents.allowMouseClick(screen).register((current, event) -> {
                if (client.gui.hud.isHidden() || !inside(event.x(), event.y())) return true;
                if (event.button() == 1) {          // 右鍵：切換貓娘 / 小貓
                    girl = !girl;
                    save();
                    return false;
                }
                if (event.button() != 0) return true;
                dragging = true;
                moved = false;
                startX = event.x();
                startY = event.y();
                grabX = event.x() - left;
                grabY = event.y() - top;
                return false;
            });

            ScreenMouseEvents.allowMouseRelease(screen).register((current, event) -> {
                if (!dragging || event.button() != 0) return true;
                dragging = false;
                if (moved) save();
                else meow(client);
                return false;
            });
        });
    }

    private static boolean inside(double x, double y) {
        return x >= left && x < left + SIZE && y >= top && y < top + SIZE;
    }

    private static void meow(Minecraft client) {
        SoundEvent sound = SoundEvent.createVariableRangeEvent(
                Identifier.fromNamespaceAndPath("minecraft", "entity.cat.ambient"));
        float pitch = girl ? 1.3F : 1.0F;
        client.getSoundManager().play(SimpleSoundInstance.forUI(sound, pitch, 1.0F));
        long now = System.currentTimeMillis();
        meowUntil = now + 800;
        awakeUntil = now + WAKE_MILLIS;
        lastActive = now;
    }

    private static void draw(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        Minecraft client = Minecraft.getInstance();
        if (client.gui.hud.isHidden() || client.player == null || client.level == null) return;

        long time = System.currentTimeMillis();
        boolean chatting = client.gui.screen() instanceof ChatScreen;
        double mouseX = client.mouseHandler.getScaledXPos(client.getWindow());
        double mouseY = client.mouseHandler.getScaledYPos(client.getWindow());

        int maxX = Math.max(1, graphics.guiWidth() - SIZE);
        int maxY = Math.max(1, graphics.guiHeight() - SIZE);
        if (!chatting) dragging = false;
        if (dragging) {
            if (Math.abs(mouseX - startX) + Math.abs(mouseY - startY) > 3) moved = true;
            if (moved) {
                posX = clamp((mouseX - grabX) / maxX);
                posY = clamp((mouseY - grabY) / maxY);
            }
        }
        if (posX < 0 || posY < 0) {
            left = Math.min(graphics.guiWidth() / 2 + 134, graphics.guiWidth() - SIZE - 2);
            top = graphics.guiHeight() - SIZE - 16;
        } else {
            left = (int) Math.round(posX * maxX);
            top = (int) Math.round(posY * maxY);
        }

        // 偵測閒置：位置、視角、滑鼠左右鍵都沒變化
        double state = client.player.getX() * 31 + client.player.getY() * 17 + client.player.getZ() * 13
                + client.player.getYRot() * 7 + client.player.getXRot();
        if (state != lastPlayerState || chatting
                || client.options.keyAttack.isDown() || client.options.keyUse.isDown()) {
            lastPlayerState = state;
            lastActive = time;
        }

        boolean worried = client.player.getHealth() <= LOW_HEALTH;
        boolean sleeping = !worried && !chatting && time > awakeUntil
                && (client.level.isDarkOutside() || time - lastActive > IDLE_MILLIS);

        boolean second = (time / (sleeping ? 1500 : 500)) % 2 != 0;
        String[] art = girl ? (second ? GIRL_B : GIRL_A) : (second ? CAT_B : CAT_A);
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                int color = color(art[y].charAt(x));
                if (color != 0) rect(graphics, x, y, 1, 1, color);
            }
        }

        // 貓娘專屬裝飾：右側黑紫蝴蝶結、十字飾品與髮絲亮點。
        if (girl) {
            rect(graphics, 24, 7, 3, 1, 0xFF30283D);
            rect(graphics, 23, 8, 5, 3, 0xFF30283D);
            rect(graphics, 24, 9, 3, 1, 0xFF51445F);
            rect(graphics, 25, 11, 1, 3, 0xFF30283D);
            rect(graphics, 24, 13, 3, 1, 0xFFE9E1F2);
            rect(graphics, 25, 12, 1, 3, 0xFFE9E1F2);
            rect(graphics, 6, 8, 2, 1, 0xFFF5EDFF);
            rect(graphics, 10, 6, 2, 1, 0xFFF5EDFF);
        }

        int eyeY = girl ? 12 : 10;
        int mouthY = girl ? 19 : 18;

        if (sleeping) {
            rect(graphics, 8, eyeY + 3, 5, 1, DARK);
            rect(graphics, 19, eyeY + 3, 5, 1, DARK);
            rect(graphics, 15, mouthY, 2, 1, DARK);
            int rise = (int) (time / 400 % 4);
            drawZ(graphics, 27, 6 - rise);
            drawZ(graphics, 31, -1 - rise);
            return;
        }

        int lookX = 0;
        int lookY = 0;
        if (chatting) {
            lookX = direction(mouseX - (left + 16));
            lookY = direction(mouseY - (top + eyeY + 2));
        }
        boolean blink = !worried && time % 4000 < 200;
        drawEye(graphics, 8, eyeY, lookX, lookY, blink);
        drawEye(graphics, 19, eyeY, lookX, lookY, blink);

        if (time < meowUntil) {                 // 張嘴喵
            rect(graphics, 14, mouthY - 1, 4, 3, DARK);
            rect(graphics, 15, mouthY, 2, 1, 0xFFF0828C);
        } else if (worried) {                   // 八字眉、下彎嘴、冒汗
            for (int i = 0; i < 5; i++) {
                rect(graphics, 8 + i, eyeY - 1 - i / 2, 1, 1, DARK);
                rect(graphics, 23 - i, eyeY - 1 - i / 2, 1, 1, DARK);
            }
            rect(graphics, 14, mouthY, 4, 1, DARK);
            rect(graphics, 13, mouthY + 1, 1, 1, DARK);
            rect(graphics, 18, mouthY + 1, 1, 1, DARK);
            int drop = (int) (time / 200 % 4);
            rect(graphics, 28, 8 + drop, 1, 1, BLUE);
            rect(graphics, 27, 9 + drop, 3, 3, BLUE);
        } else {
            rect(graphics, 14, mouthY, 1, 1, DARK);
            rect(graphics, 15, mouthY + 1, 2, 1, DARK);
            rect(graphics, 17, mouthY, 1, 1, DARK);
        }
    }

    // 座標以角色左上角為原點
    private static void rect(GuiGraphicsExtractor graphics, int x, int y, int w, int h, int color) {
        graphics.fill(left + x, top + y, left + x + w, top + y + h, color);
    }

    private static void drawEye(GuiGraphicsExtractor graphics, int x, int y, int lookX, int lookY, boolean blink) {
        if (blink) {
            rect(graphics, x, y + 3, 5, 1, DARK);
            return;
        }
        rect(graphics, x, y, 5, 5, WHITE);
        if (girl) {
            rect(graphics, x + 1 + lookX, y + 1 + lookY, 3, 3, 0xFF9B4E91);
            rect(graphics, x + 2 + lookX, y + 2 + lookY, 2, 2, 0xFF542B67);
            rect(graphics, x + 1 + lookX, y + 1 + lookY, 1, 1, WHITE);
        } else {
            rect(graphics, x + 1 + lookX, y + 1 + lookY, 3, 3, DARK);
            rect(graphics, x + 1 + lookX, y + 1 + lookY, 1, 1, WHITE);
        }
    }

    private static void drawZ(GuiGraphicsExtractor graphics, int x, int y) {
        rect(graphics, x, y, 4, 1, WHITE);
        rect(graphics, x + 2, y + 1, 1, 1, WHITE);
        rect(graphics, x + 1, y + 2, 1, 1, WHITE);
        rect(graphics, x, y + 3, 4, 1, WHITE);
    }

    private static int direction(double distance) {
        if (distance > 8) return 1;
        if (distance < -8) return -1;
        return 0;
    }

    private static double clamp(double value) {
        return Math.max(0, Math.min(1, value));
    }

    private static Path configFile() {
        return FabricLoader.getInstance().getConfigDir().resolve("nekopet.properties");
    }

    private static void load() {
        if (!Files.exists(configFile())) return;
        Properties p = new Properties();
        try (Reader reader = Files.newBufferedReader(configFile())) {
            p.load(reader);
            girl = Boolean.parseBoolean(p.getProperty("girl", "true"));
            posX = Double.parseDouble(p.getProperty("x", "-1"));
            posY = Double.parseDouble(p.getProperty("y", "-1"));
        } catch (IOException | IllegalArgumentException e) {
            posX = posY = -1;
        }
    }

    private static void save() {
        Properties p = new Properties();
        p.setProperty("girl", Boolean.toString(girl));
        p.setProperty("x", Double.toString(posX));
        p.setProperty("y", Double.toString(posY));
        try (Writer writer = Files.newBufferedWriter(configFile())) {
            p.store(writer, "NekoPet");
        } catch (IOException e) {
            System.err.println("[NekoPet] 無法儲存設定: " + e.getMessage());
        }
    }

    private static int color(char c) {
        return switch (c) {
            case 'K' -> DARK;
            case 'O' -> 0xFFF2A046;
            case 'D' -> 0xFFCD7028;
            case 'W' -> 0xFFFFF4E1;
            case 'P' -> 0xFFF0828C;
            case 'H' -> 0xFF776391; // 銀紫髮陰影
            case 'L' -> 0xFFAE9BC6; // 銀紫髮中間色
            case 'V' -> 0xFFE0D5EF; // 銀紫髮亮部
            case 'S' -> 0xFFFFE0D3; // 膚色
            case 'B' -> 0xFF30273D; // 哥德風深紫黑服裝
            case 'C' -> 0xFF8570A9; // 深紫裝飾
            default -> 0;
        };
    }
}
