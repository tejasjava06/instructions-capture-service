package com.example.instructions.kafka;

import com.example.instructions.InstructionsCaptureApplication;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.kafka.test.utils.KafkaTestUtils;

import java.time.Duration;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(
        classes = InstructionsCaptureApplication.class,
        properties = {

                "spring.kafka.bootstrap-servers=${spring.embedded.kafka.brokers}",
                "app.topics.inbound=instructions.inbound",
                "app.topics.outbound=instructions.outbound"
        }
)
@EmbeddedKafka(partitions = 1, topics = {"instructions.inbound", "instructions.outbound"})
class TradeFlowIntegrationTest {

    private static final String INBOUND = "instructions.inbound";
    private static final String OUTBOUND = "instructions.outbound";

    @Autowired
    private EmbeddedKafkaBroker broker;

    private Consumer<String, String> consumer;

    @AfterEach
    void tearDown() {
        if (consumer != null) {
            consumer.close(Duration.ofSeconds(1));
        }
    }

    @Test
    void end_to_end_flow() {

        Map<String, Object> prodProps = KafkaTestUtils.producerProps(broker);
        DefaultKafkaProducerFactory<String, String> pf =
                new DefaultKafkaProducerFactory<>(prodProps, new StringSerializer(), new StringSerializer());
        KafkaTemplate<String, String> template = new KafkaTemplate<>(pf);
        template.setDefaultTopic(INBOUND);

        Map<String, Object> consProps = KafkaTestUtils.consumerProps("testGroup", "true", broker);
        DefaultKafkaConsumerFactory<String, String> cf =
                new DefaultKafkaConsumerFactory<>(consProps, new StringDeserializer(), new StringDeserializer());
        consumer = cf.createConsumer();
        broker.consumeFromAnEmbeddedTopic(consumer, OUTBOUND);


        template.sendDefault("T100,ABC123,100,BUY,1234567890");


        ConsumerRecord<String, String> rec =
                KafkaTestUtils.getSingleRecord(consumer, OUTBOUND, Duration.ofSeconds(10));

        assertThat(rec).as("[[Should receive transformed outbound JSON]]").isNotNull();
        assertThat(rec.value()).contains("\"platform_id\"");     // basic shape checks
        assertThat(rec.value()).contains("\"security\":\"ABC123\"");
        assertThat(rec.value()).contains("\"type\":\"B\"");
        assertThat(rec.value()).contains("\"account\":\"******7890\"");
    }
}