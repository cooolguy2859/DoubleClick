package dev.mcgee.lsnplusaddon;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public final class LSNPlusConfig {
    static final Logger LOGGER = LoggerFactory.getLogger("LSN+ Addon");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH =
            FabricLoader.getInstance().getConfigDir().resolve("lsn-plus-addon.json");

    public int configVersion = 1;
    public boolean debugMessages = true;
    public boolean actionBarFeedback = true;

    private static LSNPlusConfig instance = new LSNPlusConfig();

    private LSNPlusConfig() {
    }

    public static LSNPlusConfig get() {
        return instance;
    }

    public static void load() {
        if (Files.notExists(CONFIG_PATH)) {
            save();
            return;
        }

        try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
            LSNPlusConfig loaded = GSON.fromJson(reader, LSNPlusConfig.class);
            instance = loaded != null ? loaded : new LSNPlusConfig();
        } catch (IOException | JsonParseException exception) {
            LOGGER.error("Could not read config {}; using defaults.", CONFIG_PATH, exception);
            instance = new LSNPlusConfig();
        }
    }

    public static void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            Path temporaryFile = CONFIG_PATH.resolveSibling(CONFIG_PATH.getFileName() + ".tmp");

            try (Writer writer = Files.newBufferedWriter(temporaryFile)) {
                GSON.toJson(instance, writer);
            }

            try {
                Files.move(temporaryFile, CONFIG_PATH,
                        StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (java.nio.file.AtomicMoveNotSupportedException exception) {
                Files.move(temporaryFile, CONFIG_PATH, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException exception) {
            LOGGER.error("Could not save config {}.", CONFIG_PATH, exception);
        }
    }
}
