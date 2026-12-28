package frogyfyy;

import com.google.gson.Gson;
import java.nio.file.*;
import net.fabricmc.loader.api.FabricLoader;

public class Config {
    String channel = "", joinWord = "!join", prize = "100M";
    int countdown = 120, gameLength = 30, winners = 1, game = 0, hudX = 10, hudY = 10;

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
