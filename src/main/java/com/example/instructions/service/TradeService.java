package com.example.instructions.service;

import com.example.instructions.model.CanonicalTrade;
import com.example.instructions.model.PlatformTrade;
import com.example.instructions.util.TradeTransformer;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class TradeService {

    private final TradeTransformer transformer;
    private final KafkaPublisher publisher;
    private final Map<String, CanonicalTrade> store = new ConcurrentHashMap<>();

    public TradeService(TradeTransformer transformer, KafkaPublisher publisher) {
        this.transformer = transformer;
        this.publisher = publisher;
    }

    public List<CanonicalTrade> processFile(MultipartFile file) {
        List<CanonicalTrade> out = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {

                if (line.toLowerCase().startsWith("trade_id")) continue;
                CanonicalTrade c = handleCsvLine(line);
                if (c != null) {
                    out.add(c);
                }
            }
        } catch (Exception ignored) {}
        return out;
    }

    public CanonicalTrade handleCsvLine(String csvLine) {
        String[] p = csvLine.split(",");
        if (p.length < 5) return null;
        PlatformTrade pt = new PlatformTrade();
        pt.setTradeId(p[0].trim());
        pt.setSecurityId(p[1].trim());
        pt.setAmount(Long.parseLong(p[2].trim()));
        pt.setType(p[3].trim());
        pt.setAccountNumber(p[4].trim());
        CanonicalTrade ct = transformer.toCanonical(pt);
        store.put(ct.getTradeId(), ct);
        publisher.publish(ct);
        return ct;
    }

    public Map<String, CanonicalTrade> getStoreSnapshot() {
        return Map.copyOf(store);
    }
}
