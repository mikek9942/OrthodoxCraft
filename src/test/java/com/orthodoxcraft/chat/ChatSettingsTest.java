package com.orthodoxcraft.chat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class ChatSettingsTest {

    @Test
    void profanityMatchesWholeWordsOnly() {
        var p = ChatSettings.compile(List.of("damn")).orElseThrow();
        assertTrue(p.matcher("well DAMN it").find());
        assertFalse(p.matcher("Amsterdamned").find());
        assertTrue(ChatSettings.compile(List.of()).isEmpty());
    }

    @Test
    void greekAndCyrillicWordsMatchAsWholeWords() {
        var p = ChatSettings.compile(List.of("блин", "γαμώτο")).orElseThrow();
        assertTrue(p.matcher("ну БЛИН же").find());
        assertTrue(p.matcher("Γαμώτο!").find());
        assertFalse(p.matcher("блинчики").find());
    }

    @Test
    void equalWordsMeanEqualSettings() {
        assertEquals(new ChatSettings(List.of("damn")), new ChatSettings(List.of("damn")));
    }
}
