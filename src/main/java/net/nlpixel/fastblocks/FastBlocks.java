package net.nlpixel.fastblocks;

import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.TreeSet;

public class FastBlocks {
    public static final String MOD_ID = "fastblocks";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static boolean isEnabled = false;
    public static int placeDelay = 0;
    /** Item ids, like "minecraft:end_crystal", that get the fast delay. */
    public static final Set<String> fastItems = new TreeSet<>();

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("fastblocks.txt");
    }

    // First line is the delay, then one item id per line.
    public static void load() {
        try {
            if (!Files.exists(file())) return;
            var lines = Files.readAllLines(file());
            if (lines.isEmpty()) return;
            placeDelay = Math.max(0, Math.min(4, Integer.parseInt(lines.get(0).trim())));
            fastItems.clear();
            fastItems.addAll(lines.subList(1, lines.size()));
        } catch (IOException | NumberFormatException e) {
            LOGGER.warn("Could not load FastBlocks settings", e);
        }
    }

    public static void save() {
        try {
            var lines = new java.util.ArrayList<String>();
            lines.add(Integer.toString(placeDelay));
            lines.addAll(fastItems);
            Files.write(file(), lines);
        } catch (IOException e) {
            LOGGER.warn("Could not save FastBlocks settings", e);
        }
    }
}
