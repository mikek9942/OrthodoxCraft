package com.orthodoxcraft;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.orthodoxcraft.calendar.OrthodoxCalendar.Fast;
import com.orthodoxcraft.calendar.OrthodoxCalendar.Feast;
import com.orthodoxcraft.calendar.OrthodoxCalendar.Period;
import com.orthodoxcraft.virtue.Deed;
import com.orthodoxcraft.virtue.HudMode;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

/** Every message key built from an enum ({@code prefix + key()}) has text in the bundled messages.yml. */
class MessagesCoverageTest {

    @Test
    void everyEnumKeyedMessageExists() throws Exception {
        YamlConfiguration yaml;
        try (InputStream in = getClass().getClassLoader().getResourceAsStream("messages.yml")) {
            assertNotNull(in, "messages.yml not on the classpath");
            yaml = YamlConfiguration.loadConfiguration(new InputStreamReader(in, StandardCharsets.UTF_8));
        }
        List<String> missing = new ArrayList<>();
        check(yaml, missing, "reasons.", Deed.values(), Deed::key);
        check(yaml, missing, "fast.", Fast.values(), Fast::key);
        check(yaml, missing, "period.", Period.values(), Period::key);
        check(yaml, missing, "feast.", Feast.values(), Feast::key);
        check(yaml, missing, "virtue.hud-", HudMode.values(), HudMode::key);
        assertEquals(List.of(), missing);
    }

    private static <E> void check(
            YamlConfiguration yaml, List<String> missing, String prefix, E[] values, Function<E, String> key) {
        for (E e : values) {
            String k = prefix + key.apply(e);
            if (!yaml.isString(k)) missing.add(k);
        }
    }
}
