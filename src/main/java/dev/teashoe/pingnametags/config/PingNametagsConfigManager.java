package dev.teashoe.pingnametags.config;

import com.google.gson.*;
import dev.teashoe.pingnametags.PingNametagsClientMod;
import net.fabricmc.loader.api.FabricLoader;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class PingNametagsConfigManager {
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread thread = new Thread(r, "Ping Nametags Config Manager");
        thread.setDaemon(true);
        return thread;
    });
    private static final Gson GSON = new GsonBuilder().setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES).setPrettyPrinting().create();
    private static PingNametagsConfig config;
    private static Path configFile;

    public static PingNametagsConfig getConfig() {
        return config != null ? config : init();
    }

    public static PingNametagsConfig init() {
        configFile = FabricLoader.getInstance().getConfigDir().toAbsolutePath().resolve(PingNametagsClientMod.MOD_ID + ".json");
        config = load();
        if (!Files.exists(configFile)) {
            PingNametagsClientMod.LOGGER.info(String.format("creating %s config file ({})", PingNametagsClientMod.MOD_ID), configFile::getFileName);
            save();
        }
        return config;
    }

    private static PingNametagsConfig load() {
        if (!Files.exists(configFile)) {
            return new PingNametagsConfig();
        }
        try (BufferedReader reader = Files.newBufferedReader(configFile)) {
            return Objects.requireNonNullElseGet(GSON.fromJson(reader, PingNametagsConfig.class), PingNametagsConfig::new);
        } catch (IOException | JsonParseException e) {
            PingNametagsClientMod.LOGGER.error("unable to read config file, restoring defaults", e);
            config = new PingNametagsConfig();
            save();
            return config;
        }
    }

    public static CompletableFuture<Void> save() {
        PingNametagsClientMod.LOGGER.trace(String.format("saving %s config file to {}", PingNametagsClientMod.MOD_ID), configFile);
        String json = GSON.toJson(Optional.ofNullable(config).orElseGet(PingNametagsConfig::new));
        return CompletableFuture.runAsync(() -> write(json), EXECUTOR);
    }

    private static void write(String json) {
        Path tempFile = configFile.resolveSibling(configFile.getFileName() + ".tmp");
        try {
            Files.writeString(tempFile, json);
            try {
                Files.move(tempFile, configFile, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(tempFile, configFile, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            PingNametagsClientMod.LOGGER.error("unable to write config file", e);
        }
    }

    public static void shutdown() {
        EXECUTOR.shutdown();
        try {
            if (!EXECUTOR.awaitTermination(5, TimeUnit.SECONDS)) {
                PingNametagsClientMod.LOGGER.warn("config manager did not stop in time; cancelling pending tasks");
                EXECUTOR.shutdownNow();
            }
        } catch (InterruptedException e) {
            EXECUTOR.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
