package project.kafka.producer;

import project.kafka.config.KafkaSettings;
import project.kafka.decorators.KafkaPublishingServiceRepositoryDecorator;
import project.managers.ClientManager;
import project.managers.ServiceManager;
import project.model.*;
import project.mongo.repositories.MongoClientRepository;
import project.mongo.repositories.MongoServiceRepository;
import project.repositories.ClientRepository;
import project.repositories.ServiceRepository;
import project.redis.RedisClientRepositoryDecorator;
import project.redis.RedisConnectionProvider;
import project.redis.RedisServiceRepositoryDecorator;

import java.time.LocalDateTime;
import java.util.Scanner;
import java.util.UUID;

public class MainKafkaProducer {

    public static void main(String[] args) {
        KafkaSettings settings = KafkaSettings.load();
        String workshopName = args != null && args.length > 0 && args[0] != null && !args[0].isBlank()
                ? args[0]
                : settings.workshopName();

        try (MongoClientRepository mongoClientRepository = new MongoClientRepository();
             MongoServiceRepository mongoServiceRepository = new MongoServiceRepository(mongoClientRepository);
             RedisConnectionProvider redisConnectionProvider = new RedisConnectionProvider();
             KafkaRentalProducer kafkaProducer = new KafkaRentalProducer(settings)) {

            ClientRepository clientRepository =
                    new RedisClientRepositoryDecorator(mongoClientRepository, redisConnectionProvider.getJedis());

            ServiceRepository baseServiceRepository =
                    new RedisServiceRepositoryDecorator(mongoServiceRepository, clientRepository, redisConnectionProvider.getJedis());

            ServiceRepository serviceRepository =
                    new KafkaPublishingServiceRepositoryDecorator(baseServiceRepository, kafkaProducer, workshopName);

            ClientManager clientManager = new ClientManager(clientRepository);
            ServiceManager serviceManager = new ServiceManager(serviceRepository);

            runMenu(clientManager, serviceManager);
        }
    }

    private static void runMenu(ClientManager clientManager, ServiceManager serviceManager) {
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            System.out.println("=== Workshop Service ===");
            System.out.println("1. Dodaj klienta");
            System.out.println("2. Dodaj usługę ");
            System.out.println("3. Zakończ usługę");
            System.out.println("4. Znajdź klienta");
            System.out.println("5. Znajdź usługę");
            System.out.println("0. Wyjście");
            System.out.print("Wybór: ");

            int choice = readInt(scanner);

            switch (choice) {
                case 1 -> addClient(scanner, clientManager);
                case 2 -> addService(scanner, clientManager, serviceManager);
                case 3 -> endService(scanner, serviceManager);
                case 4 -> findClient(scanner, clientManager);
                case 5 -> findService(scanner, serviceManager);
                case 0 -> running = false;
                default -> System.out.println("Niepoprawna opcja, wybierz jeszcze raz (0-5)");
            }
        }
    }

    private static int readInt(Scanner scanner) {
        while (!scanner.hasNextInt()) {
            System.out.print("Podaj liczbę: ");
            scanner.next();
        }
        return scanner.nextInt();
    }

    private static void addClient(Scanner scanner, ClientManager clientManager) {
        System.out.print("Imię: ");
        String firstName = scanner.next();
        System.out.print("Nazwisko: ");
        String lastName = scanner.next();
        System.out.print("Email: ");
        String email = scanner.next();
        System.out.print("Telefon: ");
        int phone = readInt(scanner);

        UUID uuid = UUID.randomUUID();
        Client client = new Client(firstName, lastName, email, phone, uuid);
        clientManager.addClient(client);
        System.out.println("Dodano klienta: " + client.getInfo() + " UUID=" + uuid);
    }

    private static void addService(Scanner scanner, ClientManager clientManager, ServiceManager serviceManager) {
        System.out.print("UUID klienta: ");
        UUID clientUuid = UUID.fromString(scanner.next());

        Client client = clientManager.findClient(clientUuid);
        if (client == null) {
            System.out.println("Nie znaleziono klienta.");
            return;
        }

        System.out.print("serviceId (>=0): ");
        int serviceId = readInt(scanner);

        System.out.println("Typ usługi: 1=Detailing, 2=Mechanical, 3=Electronical");
        int typeChoice = readInt(scanner);
        ServiceType serviceType = switch (typeChoice) {
            case 2 -> new Mechanical();
            case 3 -> new Electronical();
            default -> new Detailing();
        };

        LocalDateTime now = LocalDateTime.now();
        UUID serviceUuid = UUID.randomUUID();
        Service service = new Service(serviceId, now, null, serviceType, client, serviceUuid);

        try {
            serviceManager.addService(service);
            System.out.println("Dodano usługę: " + service.getInfo() + " UUID=" + serviceUuid);
        } catch (IllegalStateException ex) {
            System.out.println("Klient ma już aktywną usługę.");
        }
    }

    private static void endService(Scanner scanner, ServiceManager serviceManager) {
        System.out.print("UUID usługi: ");
        UUID serviceUuid = UUID.fromString(scanner.next());

        LocalDateTime now = LocalDateTime.now();
        serviceManager.endService(serviceUuid, now);
        System.out.println("Zakończono usługę " + serviceUuid + " o dacie " + now);
    }

    private static void findClient(Scanner scanner, ClientManager clientManager) {
        System.out.print("UUID klienta: ");
        UUID clientUuid = UUID.fromString(scanner.next());

        Client client = clientManager.findClient(clientUuid);
        if (client == null) {
            System.out.println("Nie znaleziono klienta.");
        } else {
            System.out.println(client.getInfo() + " UUID=" + client.getUuid());
        }
    }

    private static void findService(Scanner scanner, ServiceManager serviceManager) {
        System.out.print("UUID usługi: ");
        UUID serviceUuid = UUID.fromString(scanner.next());

        Service service = serviceManager.findService(serviceUuid);
        if (service == null) {
            System.out.println("Nie znaleziono usługi.");
        } else {
            System.out.println(service.getClientInfo() + " UUID=" + service.getUuid());
        }
    }
}
