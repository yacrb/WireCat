package com.wirecat.core_capture.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PacketModelTest {
    @Test
    void conversionPreservesThePacketNumberAndCaptureTime() {
        PacketModel model = new PacketModel(42, "12:00:00.000", "192.0.2.1", "192.0.2.2",
                "TCP", 1234, 80, 0, "", "", 0, null);
        CapturedPacket display = model.toPacket();
        assertEquals(42, model.getId());
        assertEquals(42, display.getNumber());
        assertEquals(model.getTimestampMs(), display.getTimestampMs());
        assertEquals("Not requested", model.getAiExplanation());
    }
}
