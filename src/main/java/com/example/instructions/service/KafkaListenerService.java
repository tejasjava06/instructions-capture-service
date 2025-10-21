package com.example.instructions.service;

import com.example.instructions.model.CanonicalTrade;
import com.example.instructions.model.PlatformTrade;
import com.example.instructions.util.TradeTransformer;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class KafkaListenerService {

    private final TradeTransformer transformer;
    private final KafkaPublisher publisher;

    public KafkaListenerService(TradeTransformer transformer, KafkaPublisher publisher) {
        this.transformer = transformer;
        this.publisher = publisher;
    }


    @KafkaListener(topics = "${app.topics.inbound:instructions.inbound}",
                   groupId = "${spring.kafka.consumer.group-id:instructions-consumer}")
    public void onMessage(String csv) {
        if (csv == null || csv.isBlank()) return;
        String[] p = csv.split(",");
        if (p.length < 5) return;

        PlatformTrade pt = new PlatformTrade();
        pt.setTradeId(p[0].trim());
        pt.setSecurityId(p[1].trim());
        pt.setAmount(Long.parseLong(p[2].trim()));
        pt.setType(p[3].trim());
        pt.setAccountNumber(p[4].trim());

        CanonicalTrade ct = transformer.toCanonical(pt);
        publisher.publish(ct);
    }
}
