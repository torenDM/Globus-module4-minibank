package com.minibank.kafka;

import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.KafkaException;
import org.apache.kafka.common.TopicPartition;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

import java.time.Duration;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutionException;

public class NotificationConsumer {

    private static final Logger LOG =
            LoggerFactory.getLogger(NotificationConsumer.class);

    public static void main(String[] args) throws InterruptedException {
        var json = JsonMapper.builder().build();
        Set<String> processedEventIds = new HashSet<>();

        try (var consumer = KafkaClients.notificationConsumer();
             var dlqProducer = KafkaClients.kafkaProducer()) {

            consumer.subscribe(List.of(KafkaClients.EVENTS));

            LOG.info("Consumer запущен");

            while (true) {
                var records = consumer.poll(Duration.ofMillis(500));

                for (var record : records) {
                    try {
                        TransferEvent event = json.readValue(
                                record.value(), TransferEvent.class
                        );

                        if (event == null || event.eventId() == null
                                || event.eventId().isBlank()) {
                            throw new IllegalArgumentException(
                                    "Отсутствует eventId"
                            );
                        }

                        if (processedEventIds.add(event.eventId())) {
                            LOG.info("Уведомление отправлено: eventId={}, offset={}",
                                    event.eventId(), record.offset());
                        } else {
                            LOG.info("Дубликат пропущен: eventId={}, offset={}",
                                    event.eventId(), record.offset());
                        }

                    } catch (JacksonException | IllegalArgumentException e) {
                        try {
                            dlqProducer.send(new ProducerRecord<>(
                                    KafkaClients.DLQ,
                                    record.key(),
                                    record.value()
                            )).get();

                            LOG.warn("Сообщение отправлено в DLQ: offset={}, value={}",
                                    record.offset(), record.value());

                        } catch (ExecutionException | KafkaException dlqError) {
                            LOG.error("Не удалось отправить сообщение в DLQ",
                                    dlqError);

                            consumer.seek(
                                    new TopicPartition(
                                            record.topic(),
                                            record.partition()
                                    ),
                                    record.offset()
                            );

                            Thread.sleep(1000);
                            continue;
                        }
                    }

                    consumer.commitSync();
                }
            }
        }
    }
}