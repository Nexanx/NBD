package project.kafka.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class KafkaSettings {

    private final Properties props;

    private KafkaSettings(Properties props) {
        this.props = props;
    }

    public static KafkaSettings load() {
        Properties p = new Properties();
        try (InputStream in = KafkaSettings.class.getClassLoader().getResourceAsStream("kafka.properties")) {
            if (in != null) {
                p.load(in);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        Properties sys = System.getProperties();
        for (String name : sys.stringPropertyNames()) {
            p.setProperty(name, sys.getProperty(name));
        }
        return new KafkaSettings(p);
    }

    public String bootstrapServers() {
        return required("bootstrap.servers");
    }

    public String topicName() {
        return required("topic.name");
    }

    public String producerClientId() {
        return props.getProperty("client.id", "workshop-service-producer");
    }

    public String groupId() {
        return props.getProperty("group.id", "serwisy-consumers");
    }

    public String workshopName() {
        return props.getProperty("workshop.name", "Workshop-Service");
    }
    public Properties raw() {
        Properties copy = new Properties();
        copy.putAll(props);
        return copy;
    }

    private String required(String key) {
        String v = props.getProperty(key);
        if (v == null || v.isBlank()) {
            throw new IllegalStateException("Missing property: " + key);
        }
        return v;
    }
}
