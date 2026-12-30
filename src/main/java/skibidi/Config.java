package skibidi;

import java.io.*;
import java.nio.file.*;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

public final class Config {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("skibidi.properties");
    public static int hudX = 8, hudY = 8, accent = 0;
    public static final int[] ACCENTS = {0x7DD3FC, 0xC4B5FD, 0xF9A8D4, 0x86EFAC};

    public static void load() {
        if (!Files.exists(FILE)) return;
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(FILE)) {
            p.load(r);
            hudX = Integer.parseInt(p.getProperty("hudX", "8"));
            hudY = Integer.parseInt(p.getProperty("hudY", "8"));
            accent = Math.floorMod(Integer.parseInt(p.getProperty("accent", "0")), ACCENTS.length);
            for (Module m : Module.values()) m.on = Boolean.parseBoolean(p.getProperty(m.name(), "true"));
        } catch (IOException | NumberFormatException e) {
            System.err.println("Skibidi config not loaded: " + e);
        }
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("hudX", "" + hudX);
        p.setProperty("hudY", "" + hudY);
        p.setProperty("accent", "" + accent);
        for (Module m : Module.values()) p.setProperty(m.name(), "" + m.on);
        try (Writer w = Files.newBufferedWriter(FILE)) {
            p.store(w, "Skibidi Client");
        } catch (IOException e) {
            System.err.println("Skibidi config not saved: " + e);
        }
    }
}
