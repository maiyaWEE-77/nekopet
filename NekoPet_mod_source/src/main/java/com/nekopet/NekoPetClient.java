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
    private static final int SIZE = 64;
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
    // 依照使用者提供的原始貓娘插圖，轉成 64x64 像素色盤圖；'.' 為透明。
    private static final int[] GIRL_PALETTE = {
        0xFFFCF6F8,
        0xFFFEEEEF,
        0xFFFDECEF,
        0xFFF4E6EE,
        0xFFE9D8E7,
        0xFFE0D0E0,
        0xFFDCCEDE,
        0xFFE0CCE0,
        0xFFDACBDF,
        0xFFD4C5DC,
        0xFFD1B4CB,
        0xFFB7A7C1,
        0xFFB197B5,
        0xFFA88CAD,
        0xFF8E7C9C,
        0xFF7B607E,
        0xFF614F6E,
        0xFF513F5C,
        0xFF42354D,
        0xFF34273E,
        0xFF21162A,
        0xFF04000B,
        0xFF000000
    };
    private static final String[] GIRL_ART = {
        "..................................IA............................",
        "................................JAADJ...........................",
        "..............................59AADBB...........................",
        "........................JH..JFAAADFBB...........................",
        "....................GGCC6AAAAAAAF4FDBJ..........................",
        "...................KAG877779AEAA444EBI..........................",
        ".................CECD7FGG977675H454BBB..........................",
        ".............IF9FHG6776E99G77997G44BBB6.........................",
        ".........JJ7A9999F6F5G77669I779E9F44G86.........................",
        ".........DFA9999F6A66B767C77G959IGE5BFH4LK......................",
        ".........BCDEEDD76E6676777B57G5LIIIFDDLJJH......................",
        ".........LBD14BC6566G76776A36779IILJLLLJII......................",
        "..........BB44665666H6B311C677A6IIIIK5IIIIL.....................",
        "..........DBD4F7B666H541CG99C779JIIIL1LLLIL.....................",
        "..........LB44F61317BF6E7D7A697HKJLLL1KLLLL.....................",
        "...........BB88661669677BA7H7G77ALJEF5BKH.......................",
        "...........JBE776767A7B7799HHCE6C7A7KCKIIK......................",
        "...........JHF66777789D7767G29D7H797IFGLIIIL....................",
        "...........A9F767777996A77A7335HD979II4KEIK4....................",
        "...........59G7C7777FE776777D3KKLICDLI5KKC.........G94444.......",
        "..........G19G7C666F836C7B6HILGHCI79BIMLI9H......499944444......",
        "..........F1999D6AG653EC56D8BJGE1G78FG9MIA7......9999444446.....",
        "..........11C7BD6GD6H2J6G86GH2BE5H88DJ9FIL66.....999E944449.....",
        "..........11G9AD66DBKJHKF3G3335588E8EHE7IJ6G1....69DDD5444AI....",
        "..........119HAE66KK9KGE3233335555D7FI961D7H.....EEDH.KAAAAI....",
        "...........IAGA8566K11BD333333448L76CI997I651.....II...AAAAI....",
        "...........F4E97F6661455433232324L76C96H79HA1H.........EAAAI....",
        "...........A1EGA9H6H9G85433BB332F5B6I7GFI67H1A.........AAAAI....",
        "...........C1FAIFG5GHH543223236DE597HK6FGH98AF.........AAAAI....",
        "............FH7GHEDHC5FG54345HDDJJ76H54DEE9A11I........AAAE.....",
        ".............7CJGHADF6BGGDKKJDDGK799I3325D9D1E........JAACD.....",
        "............FF1IHHFI3A7DECIJLCLLI6G733334C9AHF........JAADE.....",
        "............DC1J8FFD4G9AHDIIIMLIIJ5933333CEC9....D...1AAEEJ.....",
        "...........H1A1E9AF532C9DDJLL19KILB633333CE958I.1....KEEED......",
        "...........H111HB9FF2G8973JIKHEKIB6AE2333HE7JHGF....GEEEEJ......",
        "...........A11F999KC83CFFIIL2EDHII7H3323JLE6A411...JEEEED.......",
        "...........51G589E4CD459D3I23233II6JD223IHDF9E11..GEEEEE........",
        "...........CG1GCAIF414EA32333433L3A643354LLH6HEIFDEEEED.........",
        "............GF99DGIBLI8A222332322248BFDD1MKLLFHEEEEEGD..........",
        "............1999FFKLLIJG73333332223F6E554LKKKGKKFDHA............",
        "........6.HE99FE5IJLMLC5CCE33D2222GCIIJL4KKKGIKKKDFE............",
        ".........G6AB1AEAELKLK6I6C4DGHH4D6B55KLLLMKKDKKKIJK9F...........",
        "..........HH157EDEEKLJEJLF4C44F44E655KLLJKHEKIIIKIJK69C.........",
        "..........911G65GEMLKJEJHGGC4444HKK55ILLL1GIKIIIIKJJ99971.......",
        ".........C611H77GEK4JFC5LJJK4LLLHII6H6KLLLIIJIIJIKLKE99HF.......",
        "........CF71D97EEEG444C54LKKLKKLLK6JB5KCKHIKIFCEBKJLF68G9.......",
        ".......9GH7G999EEEK4DGBFGDLLLLKKL9FG44KKHJJCC44F4FJK99DDED......",
        "......GHC578ECEEEEHFIIE824KKILLKE6EEBCB6IG569FDF4FBDJLDCD.......",
        ".....5GD67696DEEHEEFKKB322GLGLKL7543DEKLBEGDDKDDD444HJED6.......",
        ".....D57675ED9CFEFHLLK83222CFLJ6GH2224KD5GB23I3235DAJH1EF4HC....",
        "....HDFF67FIE97EDIKKJKK2222FDLLED33233K5D423133234BIFB1GEH1I....",
        "....1E9H79IG979EHFKKKIF2222ECBCCD23233FD3322I22234DDDJ11GG......",
        ".......A799FHBB7DGAEDCCH222ICCFCD3322LFLKJHHL22225GD5BE1DI......",
        ".......HBB611FD69HFH1CFD2222KJDCH33224JGGGGGKJ4336KK55EI........",
        ".........EAFF...DEHBKHKK2222KKKCJ3225LHGGGGG2LJL5JKKKE..........",
        "..........77AGH..EDHHHIKI322FKKLF322LJGGGGGGGHK45KKKKC..........",
        "........H9DJ..F.IEMHHHHKKF44GKLL8235LJGGGFGGGHKDKKKKKJ..........",
        "................H1JIHHIK444444BGG846LHGGGGGGHIJKJJLLL...........",
        "..................JIIIIK4GEBGFIAD4C6LHHGGGGHIJLKIH..............",
        "..................MKIIKK32223EL35DB5LJHHHHHIJLJJ................",
        "...................KKKKI32232632223BLJIHHHIJLKK.................",
        ".......................B322324342323.KJJJJJKKK..................",
        "........................JKJGG4333383..KJJJLE....................",
        "..............................I4J5HE............................"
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

        if (girl) {
            // 貓娘使用由原圖轉換的 64x64 色盤像素圖。站立呼吸時上下輕微浮動。
            int bob = sleeping ? 0 : (second ? 1 : 0);
            for (int y = 0; y < 64; y++) {
                String row = GIRL_ART[y];
                for (int x = 0; x < 64; x++) {
                    char c = row.charAt(x);
                    if (c == '.') continue;
                    int index = Character.digit(c, 36) - 1;
                    if (index >= 0 && index < GIRL_PALETTE.length) {
                        rectAt(graphics, x, y + bob, 1, 1, GIRL_PALETTE[index]);
                    }
                }
            }
            drawGirlFace(graphics, time, chatting, sleeping, worried, mouseX, mouseY, bob);
            if (sleeping) {
                int rise = (int) (time / 400 % 4);
                drawZ(graphics, 55, 10 - rise);
                drawZ(graphics, 60, 3 - rise);
            }
        } else {
            // 原本的小貓仍沿用原有 32x32 圖案，放大兩倍以配合新的點擊區域。
            String[] art = second ? CAT_B : CAT_A;
            for (int y = 0; y < 32; y++) {
                for (int x = 0; x < 32; x++) {
                    int color = color(art[y].charAt(x));
                    if (color != 0) rectAt(graphics, x * 2, y * 2, 2, 2, color);
                }
            }

            int eyeY = 20;
            int mouthY = 36;
            if (sleeping) {
                rect(graphics, 16, eyeY + 6, 10, 2, DARK);
                rect(graphics, 38, eyeY + 6, 10, 2, DARK);
                rect(graphics, 30, mouthY, 4, 2, DARK);
                int rise = (int) (time / 400 % 4);
                drawZ(graphics, 54, 10 - rise);
                drawZ(graphics, 60, 3 - rise);
                return;
            }

            int lookX = chatting ? direction(mouseX - (left + 32)) * 2 : 0;
            int lookY = chatting ? direction(mouseY - (top + eyeY + 4)) * 2 : 0;
            boolean blink = !worried && time % 4000 < 200;
            drawEyeScaled(graphics, 16, eyeY, lookX, lookY, blink);
            drawEyeScaled(graphics, 38, eyeY, lookX, lookY, blink);
            if (time < meowUntil) {
                rect(graphics, 28, mouthY - 2, 8, 6, DARK);
                rect(graphics, 30, mouthY, 4, 2, 0xFFF0828C);
            } else if (worried) {
                rect(graphics, 28, mouthY, 8, 2, DARK);
                rect(graphics, 26, mouthY + 2, 2, 2, DARK);
                rect(graphics, 36, mouthY + 2, 2, 2, DARK);
                int drop = (int) (time / 200 % 4);
                rect(graphics, 54, 16 + drop, 2, 2, BLUE);
                rect(graphics, 52, 18 + drop, 6, 6, BLUE);
            }
        }
    }

    private static void drawGirlFace(GuiGraphicsExtractor graphics, long time, boolean chatting,
                                     boolean sleeping, boolean worried, double mouseX, double mouseY, int bob) {
        // 眼睛位置對應原圖縮放後的臉部；眨眼時以短線覆蓋眼睛。
        int eyeLeftX = 18;
        int eyeLeftY = 28 + bob;
        int eyeRightX = 34;
        int eyeRightY = 27 + bob;
        if (sleeping || (!worried && time % 4200 < 180)) {
            rectAt(graphics, eyeLeftX, eyeLeftY + 3, 7, 2, DARK);
            rectAt(graphics, eyeRightX, eyeRightY + 3, 7, 2, DARK);
        } else if (worried) {
            rectAt(graphics, eyeLeftX, eyeLeftY, 7, 2, DARK);
            rectAt(graphics, eyeRightX, eyeRightY, 7, 2, DARK);
            int drop = (int) (time / 220 % 4);
            rectAt(graphics, 44, 31 + drop + bob, 2, 3, BLUE);
        } else if (chatting) {
            int dx = direction(mouseX - (left + 32));
            int dy = direction(mouseY - (top + 30));
            rectAt(graphics, eyeLeftX + 2 + dx, eyeLeftY + 2 + dy, 2, 2, 0xFF30233B);
            rectAt(graphics, eyeRightX + 2 + dx, eyeRightY + 2 + dy, 2, 2, 0xFF30233B);
        }

        if (time < meowUntil) {
            rectAt(graphics, 28, 35 + bob, 5, 4, 0xFF493044);
            rectAt(graphics, 29, 37 + bob, 3, 1, 0xFFF0829C);
        } else if (worried) {
            rectAt(graphics, 29, 36 + bob, 4, 2, 0xFF493044);
        }
    }

    // 座標以角色左上角為原點
    private static void rect(GuiGraphicsExtractor graphics, int x, int y, int w, int h, int color) {
        graphics.fill(left + x, top + y, left + x + w, top + y + h, color);
    }

    private static void rectAt(GuiGraphicsExtractor graphics, int x, int y, int w, int h, int color) {
        graphics.fill(left + x, top + y, left + x + w, top + y + h, color);
    }

    private static void drawEyeScaled(GuiGraphicsExtractor graphics, int x, int y,
                                      int lookX, int lookY, boolean blink) {
        if (blink) {
            rect(graphics, x, y + 6, 10, 2, DARK);
            return;
        }
        rect(graphics, x, y, 10, 10, WHITE);
        rect(graphics, x + 2 + lookX, y + 2 + lookY, 6, 6, DARK);
        rect(graphics, x + 2 + lookX, y + 2 + lookY, 2, 2, WHITE);
    }

    private static void drawEye(GuiGraphicsExtractor graphics, int x, int y, int lookX, int lookY, boolean blink) {
        if (blink) {
            rect(graphics, x, y + 3, 5, 1, DARK);
            return;
        }
        rect(graphics, x, y, 5, 5, WHITE);
        rect(graphics, x + 1 + lookX, y + 1 + lookY, 3, 3, DARK);
        rect(graphics, x + 1 + lookX, y + 1 + lookY, 1, 1, WHITE);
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
            case 'H' -> 0xFF965A46;
            case 'L' -> 0xFFB9785A;
            case 'S' -> 0xFFFFDEC4;
            case 'B' -> 0xFF6E96E1;
            case 'C' -> 0xFF5073BE;
            default -> 0;
        };
    }
}
