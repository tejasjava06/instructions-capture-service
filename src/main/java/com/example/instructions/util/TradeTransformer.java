package com.example.instructions.util;

import com.example.instructions.model.CanonicalTrade;
import com.example.instructions.model.PlatformTrade;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Component
public class TradeTransformer {

    public CanonicalTrade toCanonical(PlatformTrade p) {
        CanonicalTrade c = new CanonicalTrade();
        c.setTradeId(p.getTradeId());
        c.setAccountNumberMasked(maskAccount(p.getAccountNumber()));
        c.setSecurityId(sanitizeSecurity(p.getSecurityId()));
        c.setTradeType(normalizeType(p.getType()));
        c.setAmount(p.getAmount());
        c.setTimestamp(Instant.now());
        return c;
    }

    public String toPlatformJson(CanonicalTrade c) {
        try {
            Map<String, Object> root = new HashMap<>();
            root.put("platform_id", "ACCT123");
            Map<String, Object> trade = new HashMap<>();
            trade.put("account", c.getAccountNumberMasked());
            trade.put("security", c.getSecurityId());
            trade.put("type", c.getTradeType());
            trade.put("amount", c.getAmount());
            trade.put("timestamp", c.getTimestamp().toString());
            root.put("trade", trade);
            return new ObjectMapper().writeValueAsString(root);
        } catch (Exception e) {
            return "{}";
        }
    }

    public String maskAccount(String account) {
        if (account == null) return null;
        String digits = account.trim();
        int keep = Math.min(4, digits.length());
        String suffix = digits.substring(digits.length() - keep);
        String stars = "*".repeat(Math.max(0, digits.length() - keep));
        return stars + suffix;
    }

    public String sanitizeSecurity(String id) {
        return id == null ? null : id.trim().toUpperCase();
    }

    public String normalizeType(String t) {
        if (t == null) return null;
        String x = t.trim().toUpperCase();
        if (x.startsWith("B")) return "B";
        if (x.startsWith("S")) return "S";
        return x;
    }
}
