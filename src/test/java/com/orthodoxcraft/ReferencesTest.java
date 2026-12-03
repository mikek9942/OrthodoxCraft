package com.orthodoxcraft;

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

/** Every {@code // src: <id>} citation in the plugin source must name a source listed in docs/REFERENCES.md. */
class ReferencesTest {

    private static final Pattern CITATION = Pattern.compile("//\\s*src:\\s*([a-z0-9-]+(?:\\s*,\\s*[a-z0-9-]+)*)");

    @Test
    void citationsResolve() throws IOException {
        String references = Files.readString(Path.of("docs/REFERENCES.md"));
        List<String> missing = new ArrayList<>();
        try (Stream<Path> files = Files.walk(Path.of("src/main/java"))) {
            for (Path file : files.filter(p -> p.toString().endsWith(".java")).toList()) {
                Matcher m = CITATION.matcher(Files.readString(file));
                while (m.find()) {
                    for (String id : m.group(1).split("\\s*,\\s*")) {
                        if (!references.contains("`" + id + "`")) missing.add(file.getFileName() + ": " + id);
                    }
                }
            }
        }
        assertTrue(missing.isEmpty(), "Citations not in docs/REFERENCES.md: " + missing);
    }
}
