package com.wirecat.core_capture.service;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GeminiClientTest {
    @Test
    void defaultConfigurationRefusesExternalAnalysisBeforeMakingARequest() {
        assertFalse(GeminiClient.isEnabled());
        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> GeminiClient.analyzePacket("test packet"));
        assertEquals("External analysis is disabled.", error.getMessage());
    }
}
