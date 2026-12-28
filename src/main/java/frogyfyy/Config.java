package frogyfyy;

import com.google.gson.Gson;
import java.nio.file.*;
import net.fabricmc.loader.api.FabricLoader;

public class Config {
    String channel = "", joinWord = "!join", prize = "100M";
    int countdown = 120, gameLength = 30, winners = 1, game = 0, hudX = 10, hudY = 10;
    String screenText = "", payLimit = "100M";
    int textColor = 1, animation = 0, menuColor = 0, background = 0, moneyColor = 2, textX = 10, textY = 90;
    static final String[] COLOR_NAMES = {"Blue", "White", "Green", "Yellow", "Red", "Purple", "Orange", "Pink"};
    static final int[] COLORS = {0xFF008CFF, 0xFFFFFFFF, 0xFF55FF55, 0xFFFFDD33, 0xFFFF4444, 0xFFAA55FF, 0xFFFF9900, 0xFFFF66CC};
    static final String[] BG_NAMES = {"Navy", "Black", "Dark green", "Dark red", "Dark purple"};
    static final int[] BGS = {0xF0020F26, 0xF0050505, 0xF0031F0C, 0xF0260404, 0xF0170426};
    static final String[] ANIMATIONS = {"None", "Blink", "Bounce", "Rainbow"};
    int accent() { return COLORS[menuColor]; }
    int bg() { return BGS[background]; }

    private static Config instance = new Config();
    static Config get() { return instance; }
    private static Path path() { return FabricLoader.getInstance().getConfigDir().resolve("frogify.json"); }

    static void load() {
        try {
            Config c = new Gson().fromJson(Files.readString(path()), Config.class);
            if (c != null) instance = c;
        } catch (Exception ignored) { }
    }

    static void save() {
        try { Files.writeString(path(), new Gson().toJson(instance)); } catch (Exception ignored) { }
    }
}
