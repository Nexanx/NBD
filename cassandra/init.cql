CREATE KEYSPACE IF NOT EXISTS workshop_service
WITH REPLICATION = {'class': 'NetworkTopologyStrategy', 'datacenter1': 2};

USE workshop_service;

CREATE TABLE IF NOT EXISTS clients_by_id (
    client_id uuid PRIMARY KEY,
    first_name text,
    last_name text,
    email text,
    phone_number int
);

CREATE TABLE IF NOT EXISTS active_service_by_client (
    client_id uuid PRIMARY KEY,
    service_uuid uuid,
    service_id int,
    start_date timestamp,
    service_type text
);

CREATE TABLE IF NOT EXISTS services_by_id (
    service_uuid uuid PRIMARY KEY,
    service_id int,
    start_date timestamp,
    end_date timestamp,
    service_type text,
    client_id uuid,
    client_first_name text,
    client_last_name text,
    client_email text,
    client_phone_number int
);

CREATE TABLE IF NOT EXISTS services_by_client (
    client_id uuid,
    start_date timestamp,
    service_uuid uuid,
    service_id int,
    end_date timestamp,
    service_type text,
    PRIMARY KEY (client_id, start_date, service_uuid)
) WITH CLUSTERING ORDER BY (start_date DESC, service_uuid DESC);

CREATE TABLE IF NOT EXISTS services_by_type (
    service_type text,
    start_date timestamp,
    service_uuid uuid,
    service_id int,
    end_date timestamp,
    client_id uuid,
    PRIMARY KEY (service_type, start_date, service_uuid)
) WITH CLUSTERING ORDER BY (start_date DESC, service_uuid DESC);
