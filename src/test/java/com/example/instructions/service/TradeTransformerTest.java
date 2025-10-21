package com.example.instructions.service;

import com.example.instructions.model.CanonicalTrade;
import com.example.instructions.model.PlatformTrade;
import com.example.instructions.util.TradeTransformer;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class TradeTransformerTest {

    @Test
    void masks_and_normalizes() {
        TradeTransformer t = new TradeTransformer();
        PlatformTrade p = new PlatformTrade();
        p.setTradeId("T1");
        p.setAccountNumber("1234567890");
        p.setSecurityId("abc123");
        p.setType("Buy");
        p.setAmount(1000);

        CanonicalTrade c = t.toCanonical(p);

        assertEquals("******7890", c.getAccountNumberMasked());
        assertEquals("ABC123", c.getSecurityId());
        assertEquals("B", c.getTradeType());
        assertEquals(1000, c.getAmount());
        assertNotNull(c.getTimestamp());
    }
}
