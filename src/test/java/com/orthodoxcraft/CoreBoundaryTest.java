package com.orthodoxcraft;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/**
 * {@code core} is shared plumbing: it never refers to another {@code com.orthodoxcraft} package, including the root
 * one ({@code OrthodoxCraft}, {@code Settings}). Features plug in through core's interfaces instead.
 */
class CoreBoundaryTest {

    private static final Path CORE = Path.of("src/main/java/com/orthodoxcraft/core");
    /** An import or fully qualified name: {@code com.orthodoxcraft.<next>}. */
    private static final Pattern REFERENCE = Pattern.compile("\\bcom\\.orthodoxcraft\\.(\\w+)");

    @Test
    void coreReferencesOnlyCore() throws IOException {
        List<String> found = new ArrayList<>();
        int files = 0;
        try (Stream<Path> paths = Files.list(CORE)) {
            for (Path file : paths.filter(p -> p.toString().endsWith(".java")).toList()) {
                files++;
                Matcher m = REFERENCE.matcher(Files.readString(file));
                while (m.find()) {
                    if (!m.group(1).equals("core")) found.add(file.getFileName() + ": " + m.group());
                }
            }
        }
        assertTrue(files > 0, "no sources in " + CORE);
        assertEquals(List.of(), found);
    }
}
