package project.mongo.model;

import org.bson.codecs.pojo.annotations.BsonCreator;
import org.bson.codecs.pojo.annotations.BsonId;
import org.bson.codecs.pojo.annotations.BsonProperty;

import java.util.UUID;

public class ServiceDocument {

    @BsonId
    private UUID id;

    @BsonProperty("serviceId")
    private int serviceId;

    @BsonProperty("startDate")
    private String startDateIso;

    @BsonProperty("endDate")
    private String endDateIso;

    @BsonProperty("clientId")
    private UUID clientId;

    @BsonProperty("serviceType")
    private ServiceTypeName serviceType;

    public ServiceDocument() {
    }

    @BsonCreator
    public ServiceDocument(@BsonId UUID id,
                           @BsonProperty("serviceId") int serviceId,
                           @BsonProperty("startDate") String startDateIso,
                           @BsonProperty("endDate") String endDateIso,
                           @BsonProperty("clientId") UUID clientId,
                           @BsonProperty("serviceType") ServiceTypeName serviceType) {
        this.id = id;
        this.serviceId = serviceId;
        this.startDateIso = startDateIso;
        this.endDateIso = endDateIso;
        this.clientId = clientId;
        this.serviceType = serviceType;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public int getServiceId() {
        return serviceId;
    }

    public void setServiceId(int serviceId) {
        this.serviceId = serviceId;
    }

    public String getStartDateIso() {
        return startDateIso;
    }

    public void setStartDateIso(String startDateIso) {
        this.startDateIso = startDateIso;
    }

    public String getEndDateIso() {
        return endDateIso;
    }

    public void setEndDateIso(String endDateIso) {
        this.endDateIso = endDateIso;
    }

    public UUID getClientId() {
        return clientId;
    }

    public void setClientId(UUID clientId) {
        this.clientId = clientId;
    }

    public ServiceTypeName getServiceType() {
        return serviceType;
    }

    public void setServiceType(ServiceTypeName serviceType) {
        this.serviceType = serviceType;
    }
}
