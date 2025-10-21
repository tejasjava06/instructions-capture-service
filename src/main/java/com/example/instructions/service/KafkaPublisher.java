package com.example.instructions.service;

import com.example.instructions.model.CanonicalTrade;
import com.example.instructions.util.TradeTransformer;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class KafkaPublisher {

    private final KafkaTemplate<String, String> template;
    private final TradeTransformer transformer;

    @Value("${app.topics.outbound:instructions.outbound}")
    private String outboundTopic;

    public KafkaPublisher(KafkaTemplate<String, String> template, TradeTransformer transformer) {
        this.template = template;
        this.transformer = transformer;
    }

    public void publish(CanonicalTrade canonical) {
        try {
            String json = transformer.toPlatformJson(canonical);
            template.send(outboundTopic, canonical.getTradeId(), json).get(5, TimeUnit.SECONDS);
            template.flush();
        } catch (Exception ignored) { }
    }
}
