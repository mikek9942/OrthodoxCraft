package com.orthodoxcraft;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/**
 * Every {@code src: <id>} citation ({@code // src:} in Java and TypeScript, {@code # src:} in YAML) must name a source
 * listed in docs/REFERENCES.md, and the source must have been read. Per REFERENCES.md, an {@code unverified} source
 * must be opened in a browser and marked {@code read} before it is relied on. goarch.org blocks automated fetches, so
 * cited {@code unverified} goarch.org sources are listed as a warning instead of failing; any other one fails.
 */
class ReferencesTest {

    private static final Pattern CITATION = Pattern.compile("(?://|#)\\s*src:\\s*([a-z0-9-]+(?:\\s*,\\s*[a-z0-9-]+)*)");
    /** A REFERENCES.md table row: | `id` | source | publisher | tier | status | */
    private static final Pattern ROW = Pattern.compile("^\\|\\s*`([a-z0-9-]+)`\\s*\\|(.*)\\|\\s*(\\w+)\\s*\\|\\s*$");

    private static final List<Scan> SCANS = List.of(
            new Scan("src/main/java", ".java"),
            new Scan("src/main/resources", ".yml"),
            new Scan("wiki/src/data", ".ts"),
            new Scan("wiki/src/data", ".tsx"));

    private record Scan(String dir, String suffix) {}

    private record Source(String status, String row) {}

    @Test
    void citationsResolveAndAreRead() throws IOException {
        Map<String, Source> sources = new HashMap<>();
        for (String line : Files.readAllLines(Path.of("docs/REFERENCES.md"))) {
            Matcher m = ROW.matcher(line);
            if (m.matches()) sources.put(m.group(1), new Source(m.group(3), m.group(2)));
        }

        List<String> missing = new ArrayList<>();
        TreeSet<String> unread = new TreeSet<>();
        TreeSet<String> blocked = new TreeSet<>();
        for (Scan scan : SCANS) {
            Path dir = Path.of(scan.dir);
            if (!Files.isDirectory(dir)) continue;
            try (Stream<Path> files = Files.walk(dir)) {
                for (Path file :
                        files.filter(p -> p.toString().endsWith(scan.suffix)).toList()) {
                    Matcher m = CITATION.matcher(Files.readString(file));
                    while (m.find()) {
                        for (String id : m.group(1).split("\\s*,\\s*")) {
                            Source source = sources.get(id);
                            String where = file.getFileName() + ": " + id;
                            if (source == null) missing.add(where);
                            else if (source.status.equals("unverified")) {
                                (source.row.contains("goarch.org/") ? blocked : unread).add(id);
                            }
                        }
                    }
                }
            }
        }
        assertTrue(missing.isEmpty(), "Citations not in docs/REFERENCES.md: " + missing);
        if (!blocked.isEmpty()) {
            // One println, so build.gradle.kts can surface it whole.
            System.err.println("WARNING: cited sources still 'unverified' in docs/REFERENCES.md (goarch.org blocks"
                    + " automated fetches; open each in a browser, check the wording, mark it 'read'): "
                    + String.join(", ", blocked));
        }
        assertTrue(
                unread.isEmpty(),
                "Cited sources marked 'unverified' in docs/REFERENCES.md; read them and mark them 'read': " + unread);
    }
}
