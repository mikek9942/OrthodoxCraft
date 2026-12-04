package com.orthodoxcraft.virtue;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.logging.Logger;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class YamlScoreIndexTest {

    private static final Clock CLOCK = Clock.fixed(Instant.ofEpochSecond(1_800_000_000L), ZoneOffset.UTC);
    private static final UUID A = UUID.nameUUIDFromBytes("a".getBytes(StandardCharsets.UTF_8));
    private static final UUID B = UUID.nameUUIDFromBytes("b".getBytes(StandardCharsets.UTF_8));

    @TempDir
    Path dir;

    private YamlScoreIndex index() {
        return new YamlScoreIndex(file().toFile(), Logger.getLogger("test"), CLOCK);
    }

    private Path file() {
        return dir.resolve("scores.yml");
    }

    @Test
    void aCorruptFileIsKeptAndNeverOverwritten() throws IOException {
        String broken = "{{{ not yaml\n";
        Files.writeString(file(), broken);
        var index = index();
        index.put(new IndexEntry(A, "alice", 40));
        index.flush();
        assertEquals(broken, Files.readString(file()));
        assertEquals(broken, Files.readString(dir.resolve("scores.yml.broken-1800000000")));
        assertTrue(index.pendingWrite().isEmpty());
    }

    @Test
    void aFlushLeavesNoTemporaryFile() throws IOException {
        var index = index();
        index.put(new IndexEntry(A, "alice", 40));
        index.flush();
        assertTrue(Files.exists(file()));
        assertFalse(Files.exists(dir.resolve("scores.yml.tmp")));
        assertEquals(40, index().byId(A).orElseThrow().score());
    }

    @Test
    void aWriteCapturedEarlierNeverReplacesANewerOne() {
        var index = index();
        index.put(new IndexEntry(A, "alice", 40));
        Runnable older = index.pendingWrite().orElseThrow();
        index.put(new IndexEntry(A, "alice", 50));
        index.flush();
        older.run();
        assertEquals(50, index().byId(A).orElseThrow().score());
        assertTrue(index.pendingWrite().isEmpty());
    }

    @Test
    void theNewestHolderOfANameWins() {
        var index = index();
        index.put(new IndexEntry(A, "Steve", 40));
        index.put(new IndexEntry(B, "steve", 10));
        assertEquals(B, index.byName("STEVE").orElseThrow().id());
        assertEquals(
                List.of("steve"), index.top(10).stream().map(IndexEntry::name).toList());
        assertEquals(Optional.empty(), index.byId(A));
    }

    @Test
    void theNewestHolderStillWinsAfterARestart() {
        var index = index();
        index.put(new IndexEntry(A, "Steve", 40));
        index.put(new IndexEntry(B, "steve", 10));
        index.flush();
        assertEquals(B, index().byName("steve").orElseThrow().id());
        assertEquals(1, index().all().size());
    }

    @Test
    void readingOnlyKeepsTheFileUnchanged() throws IOException {
        var index = index();
        index.put(new IndexEntry(A, "alice", 40));
        index.flush();
        File f = file().toFile();
        long modified = f.lastModified();
        index().flush();
        assertEquals(modified, f.lastModified());
    }
}
