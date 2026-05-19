package project.kafka.producer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.apache.kafka.common.serialization.StringSerializer;
import project.kafka.config.KafkaSettings;
import project.kafka.dto.RentalEvent;

import java.util.Properties;

public final class KafkaRentalProducer implements AutoCloseable {

    private final KafkaProducer<String, String> producer;
    private final ObjectMapper mapper;
    private final String topic;

    public KafkaRentalProducer(KafkaSettings settings) {
        this.topic = settings.topicName();
        this.mapper = new ObjectMapper();

        Properties p = new Properties();
        p.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, settings.bootstrapServers());
        p.put(ProducerConfig.CLIENT_ID_CONFIG, settings.producerClientId());
        p.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        p.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        p.put(ProducerConfig.ACKS_CONFIG, settings.raw().getProperty("producer.acks", "all"));
        p.put(ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG, settings.raw().getProperty("producer.enable.idempotence", "true"));
        p.put(ProducerConfig.RETRIES_CONFIG, settings.raw().getProperty("producer.retries", "2147483647"));
        p.put(ProducerConfig.MAX_IN_FLIGHT_REQUESTS_PER_CONNECTION, settings.raw().getProperty("producer.max.in.flight.requests.per.connection", "5"));
        p.put(ProducerConfig.LINGER_MS_CONFIG, settings.raw().getProperty("producer.linger.ms", "5"));
        p.put(ProducerConfig.DELIVERY_TIMEOUT_MS_CONFIG, settings.raw().getProperty("producer.delivery.timeout.ms", "120000"));
        p.put(ProducerConfig.REQUEST_TIMEOUT_MS_CONFIG, settings.raw().getProperty("producer.request.timeout.ms", "30000"));

        this.producer = new KafkaProducer<>(p);
    }

    public RecordMetadata send(String key, RentalEvent event) {
        String json = toJson(event);
        try {
            return producer.send(new ProducerRecord<>(topic, key, json)).get();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private String toJson(RentalEvent event) {
        try {
            return mapper.writeValueAsString(event);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void close() {
        producer.flush();
        producer.close();
    }
}
