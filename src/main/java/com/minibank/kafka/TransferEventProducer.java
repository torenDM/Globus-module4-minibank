package com.minibank.kafka;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.apache.kafka.clients.producer.Producer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import tools.jackson.databind.json.JsonMapper;

@Component
public class TransferEventProducer {

    private final Producer<String, String> producer;
    private final JsonMapper json = JsonMapper.builder().build();
    private static final Logger LOG = LoggerFactory.getLogger(TransferEventProducer.class);

    public TransferEventProducer(Producer<String, String> producer) {
        this.producer = producer;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void publish(TransferEvent event) {
        try {
            String message = json.writeValueAsString(event);

            producer.send(
                    new ProducerRecord<>(
                            KafkaClients.EVENTS,
                            event.eventId(),
                            message
                    ),
                    (metadata, error) -> {
                        if (error != null) {
                            LOG.error("Kafka send failed: eventId={}",
                                    event.eventId(), error);
                        } else {
                            LOG.info("Kafka event sent: eventId={}, topic={}, partition={}, offset={}",
                                    event.eventId(),
                                    metadata.topic(),
                                    metadata.partition(),
                                    metadata.offset());
                        }
                    }
            );
        } catch (RuntimeException e) {
            LOG.error("Kafka publish failed: eventId={}",
                    event.eventId(), e);
        }
    }
}