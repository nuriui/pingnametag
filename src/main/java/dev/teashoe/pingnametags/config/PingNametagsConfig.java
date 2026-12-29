package dev.teashoe.pingnametags.config;

import com.mojang.blaze3d.platform.InputConstants;
import dev.teashoe.pingnametags.PingNametagsClientMod;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.IllegalFormatException;
import java.util.Locale;
import java.util.Optional;

public class PingNametagsConfig {
    private static final boolean DEFAULT_ENABLED = true;

    private static final PingTextPosition DEFAULT_PING_TEXT_POSITION = PingTextPosition.Right;

    public static final String DEFAULT_PING_TEXT_FORMAT_STRING = "(%dms)";

    private static final String DEFAULT_TOGGLE_KEY_NAME = "key.keyboard.g";

    private boolean enabled = DEFAULT_ENABLED;

    private PingTextPosition pingTextPosition = DEFAULT_PING_TEXT_POSITION;

    private String pingTextFormatString = DEFAULT_PING_TEXT_FORMAT_STRING;

    private String toggleKey = DEFAULT_TOGGLE_KEY_NAME;

    static Screen createConfigScreen(Screen parent) {
        ConfigBuilder builder = ConfigBuilder.create()
                .setParentScreen(parent)
                .setTitle(translatable("title"));

        PingNametagsConfig config = PingNametagsConfigManager.getConfig();
        ConfigEntryBuilder entryBuilder = builder.entryBuilder();

        builder.getOrCreateCategory(translatable("category.general"))
                .addEntry(entryBuilder
                        .startBooleanToggle(translatable("enabled"), config.getEnabled())
                        .setDefaultValue(DEFAULT_ENABLED)
                        .setTooltip(translatable("enabled.description"))
                        .setSaveConsumer(b -> config.enabled = b)
                        .build())
                .addEntry(entryBuilder
                        .startKeyCodeField(translatable("toggleEnabledKey"), PingNametagsClientMod.getBoundToggleKey())
                        .setDefaultValue(InputConstants.getKey(DEFAULT_TOGGLE_KEY_NAME))
                        .setTooltip(translatable("toggleEnabledKey.description"))
                        .setKeySaveConsumer(key -> {
                            config.toggleKey = key.getName();
                            PingNametagsClientMod.setToggleKey(key);
                        })
                        .build())
                .addEntry(entryBuilder
                        .startEnumSelector(translatable("pingTextPosition"), PingTextPosition.class, config.getPingTextPosition())
                        .setDefaultValue(DEFAULT_PING_TEXT_POSITION)
                        .setTooltip(translatable("pingTextPosition.description"))
                        .setSaveConsumer(p -> config.pingTextPosition = p)
                        .build())
                .addEntry(entryBuilder
                        .startStrField(translatable("pingTextFormatString"), config.getPingTextFormatString())
                        .setDefaultValue(DEFAULT_PING_TEXT_FORMAT_STRING)
                        .setTooltip(translatable("pingTextFormatString.description"))
                        .setErrorSupplier(s -> isValidFormatString(s)
                                ? Optional.empty()
                                : Optional.of(translatable("pingTextFormatString.error")))
                        .setSaveConsumer(s -> config.pingTextFormatString = s)
                        .build());

        builder.setSavingRunnable(PingNametagsConfigManager::save);

        return builder.build();
    }

    private static Component translatable(String key) {
        return Component.translatable("config." + PingNametagsClientMod.MOD_ID + "." + key);
    }

    public boolean getEnabled() {
        return enabled;
    }

    public PingTextPosition getPingTextPosition() {
        return pingTextPosition != null ? pingTextPosition : DEFAULT_PING_TEXT_POSITION;
    }

    public String getPingTextFormatString() {
        return pingTextFormatString != null ? pingTextFormatString : DEFAULT_PING_TEXT_FORMAT_STRING;
    }

    public static boolean isValidFormatString(String formatString) {
        if (formatString == null) {
            return false;
        }
        try {
            return !String.format(Locale.ROOT, formatString, 0).equals(String.format(Locale.ROOT, formatString, 1));
        } catch (IllegalFormatException e) {
            return false;
        }
    }

    public InputConstants.Key getToggleKey() {
        if (toggleKey != null) {
            try {
                return InputConstants.getKey(toggleKey);
            } catch (IllegalArgumentException e) {
                PingNametagsClientMod.LOGGER.warn("unknown toggle key '{}' in config, falling back to {}", toggleKey, DEFAULT_TOGGLE_KEY_NAME);
            }
        }
        toggleKey = DEFAULT_TOGGLE_KEY_NAME;
        return InputConstants.getKey(DEFAULT_TOGGLE_KEY_NAME);
    }

    public void toggleEnabled() {
        enabled = !enabled;
    }
}
