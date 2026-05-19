package project.kafka.decorators;

import org.apache.kafka.clients.producer.RecordMetadata;
import project.kafka.dto.RentalEvent;
import project.kafka.dto.RentalEventMapper;
import project.kafka.producer.KafkaRentalProducer;
import project.model.Service;
import project.repositories.ServiceRepository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.UUID;

public class KafkaPublishingServiceRepositoryDecorator implements ServiceRepository {

    private final ServiceRepository delegate;
    private final KafkaRentalProducer producer;
    private final String workshopName;

    public KafkaPublishingServiceRepositoryDecorator(ServiceRepository delegate, KafkaRentalProducer producer, String workshopName) {
        this.delegate = delegate;
        this.producer = producer;
        this.workshopName = workshopName;
    }

    @Override
    public void addService(Service service) {
        delegate.addService(service);
        RentalEvent event = RentalEventMapper.from(service, workshopName);
        RecordMetadata md = producer.send(service.getClient().getUuid().toString(), event);
        System.out.println("Kafka sent: eventId=" + event.eventId + " topic=" + md.topic() + " partition=" + md.partition() + " offset=" + md.offset());
    }

    @Override
    public void endService(UUID uuid, LocalDateTime endDate) {
        delegate.endService(uuid, endDate);
    }

    @Override
    public Service findService(UUID uuid) {
        return delegate.findService(uuid);
    }

    @Override
    public Collection<Service> getAllServices() {
        return delegate.getAllServices();
    }
}
