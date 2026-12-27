package com.example.auratrainer;

import net.minecraft.util.EnumChatFormatting;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ConcurrentSkipListSet;

public final class FriendManager {
    private static final Logger LOGGER = LogManager.getLogger("AuraTrainer");
    private static final Set<String> FRIENDS = new ConcurrentSkipListSet<String>();

    private static Path file;

    private FriendManager() {
    }

    public static void load(Path configDir) {
        file = configDir.resolve("killaura_friends.txt");
        FRIENDS.clear();
        if (!Files.exists(file)) {
            return;
        }
        try {
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                // убираем BOM, который добавляет Блокнот
                String name = normalize(line.replace("\uFEFF", ""));
                if (!name.isEmpty()) {
                    FRIENDS.add(name);
                }
            }
        } catch (IOException e) {
            LOGGER.warn("Cannot read friends", e);
        }
    }

    public static void save() {
        if (file == null) {
            return;
        }
        try {
            Files.createDirectories(file.getParent());
            Files.write(file, FRIENDS, StandardCharsets.UTF_8);
        } catch (IOException e) {
            LOGGER.warn("Cannot save friends", e);
        }
    }

    public static boolean add(String name) {
        String normalized = normalize(name);
        if (normalized.isEmpty() || !FRIENDS.add(normalized)) {
            return false;
        }
        save();
        return true;
    }

    public static boolean remove(String name) {
        if (!FRIENDS.remove(normalize(name))) {
            return false;
        }
        save();
        return true;
    }

    public static void clear() {
        FRIENDS.clear();
        save();
    }

    public static boolean contains(String name) {
        return FRIENDS.contains(normalize(name));
    }

    public static Set<String> getFriends() {
        return Collections.unmodifiableSet(FRIENDS);
    }

    private static String normalize(String name) {
        if (name == null) {
            return "";
        }
        return EnumChatFormatting.getTextWithoutFormattingCodes(name).trim().toLowerCase(Locale.ROOT);
    }
}
