package project.kafka.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRebalanceListener;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.bson.Document;
import project.kafka.config.KafkaSettings;
import project.kafka.db.MongoRentalEventStore;
import project.kafka.dto.RentalEvent;

import java.time.Duration;
import java.util.Collection;
import java.util.Properties;
import java.util.Set;

public class MainKafkaConsumer {

    public static void main(String[] args) {
        KafkaSettings settings = KafkaSettings.load();
        String groupId = args != null && args.length > 0 && args[0] != null && !args[0].isBlank()
                ? args[0]
                : settings.groupId();

        Properties p = new Properties();
        p.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, settings.bootstrapServers());
        p.put(ConsumerConfig.GROUP_ID_CONFIG, groupId);
        p.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        p.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        p.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, "false");
        p.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, settings.raw().getProperty("consumer.auto.offset.reset", "earliest"));
        p.put(ConsumerConfig.MAX_POLL_RECORDS_CONFIG, settings.raw().getProperty("consumer.max.poll.records", "200"));
        p.put(ConsumerConfig.ISOLATION_LEVEL_CONFIG, "read_committed");

        ObjectMapper mapper = new ObjectMapper();

        try (KafkaConsumer<String, String> consumer = new KafkaConsumer<>(p);
             MongoRentalEventStore store = new MongoRentalEventStore()) {

            consumer.subscribe(Set.of(settings.topicName()), new ConsumerRebalanceListener() {
                @Override
                public void onPartitionsRevoked(Collection<TopicPartition> partitions) {
                    System.out.println("REVOKED: " + partitions);
                }

                @Override
                public void onPartitionsAssigned(Collection<TopicPartition> partitions) {
                    System.out.println("ASSIGNED: " + partitions);
                }
            });

            System.out.println("Consumer started groupId=" + groupId + " topic=" + settings.topicName() + " mongoCollection=rental_events");

            while (true) {
                ConsumerRecords<String, String> records = consumer.poll(Duration.ofMillis(1000));
                if (records.isEmpty()) {
                    continue;
                }

                for (ConsumerRecord<String, String> r : records) {
                    RentalEvent event = parse(mapper, r.value());
                    Document doc = MongoRentalEventStore.toDocument(r.value(), event, r.partition(), r.offset());
                    boolean inserted = store.upsert(event.eventId, doc);
                    System.out.println("MONGO " + (inserted ? "INSERT" : "SKIP") + " eventId=" + event.eventId + " partition=" + r.partition() + " offset=" + r.offset());
                }

                consumer.commitSync();
            }
        }
    }

    private static RentalEvent parse(ObjectMapper mapper, String json) {
        try {
            return mapper.readValue(json, RentalEvent.class);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
