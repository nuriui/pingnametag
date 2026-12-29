package dev.teashoe.pingnametags;

import dev.teashoe.pingnametags.colors.PingColors;
import dev.teashoe.pingnametags.config.PingNametagsConfig;
import dev.teashoe.pingnametags.config.PingTextPosition;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;

import java.util.Locale;
import java.util.Objects;

public class LatencyTextCache {
    private static final int MAX_CACHED_LATENCIES = 2048;

    private static final Int2ObjectMap<Component> TEXT_BY_LATENCY = new Int2ObjectOpenHashMap<>();
    private static String cachedFormatString;
    private static PingTextPosition cachedPosition;
    private static String safeFormatString;

    public static Component get(int latency, String formatString, PingTextPosition position) {
        if (!Objects.equals(formatString, cachedFormatString) || position != cachedPosition || TEXT_BY_LATENCY.size() > MAX_CACHED_LATENCIES) {
            TEXT_BY_LATENCY.clear();
            cachedFormatString = formatString;
            cachedPosition = position;
            safeFormatString = PingNametagsConfig.isValidFormatString(formatString) ? formatString : PingNametagsConfig.DEFAULT_PING_TEXT_FORMAT_STRING;
        }
        return TEXT_BY_LATENCY.computeIfAbsent(latency, LatencyTextCache::create);
    }

    private static Component create(int latency) {
        String text = String.format(Locale.ROOT, safeFormatString, latency);
        String padded = cachedPosition == PingTextPosition.Left ? text + " " : " " + text;
        return Component.literal(padded).setStyle(Style.EMPTY.withColor(PingColors.getColor(latency)));
    }
}
