package project.cassandra.app;

import project.cassandra.CassandraConnectionProvider;
import project.cassandra.repositories.CassandraClientRepository;
import project.cassandra.repositories.CassandraServiceRepository;
import project.managers.ClientManager;
import project.managers.ServiceManager;
import project.model.*;
import project.repositories.ClientRepository;
import project.repositories.ServiceRepository;

import java.time.LocalDateTime;
import java.util.Scanner;
import java.util.UUID;


public class MainCassandra {

    public static void main(String[] args) {
        try (CassandraConnectionProvider provider = new CassandraConnectionProvider()) {
            ClientRepository clientRepository = new CassandraClientRepository(provider);
            ServiceRepository serviceRepository = new CassandraServiceRepository(provider);

            ClientManager clientManager = new ClientManager(clientRepository);
            ServiceManager serviceManager = new ServiceManager(serviceRepository);

            runMenu(clientManager, serviceManager);
        }
    }

    private static void runMenu(ClientManager clientManager, ServiceManager serviceManager) {
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            System.out.println("=== Workshop Service (Cassandra) ===");
            System.out.println("1. Dodaj klienta");
            System.out.println("2. Dodaj usługę");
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
                default -> System.out.println("Nieprawidłowy wybór.");
            }
        }
    }

    private static void addClient(Scanner scanner, ClientManager clientManager) {
        System.out.print("Imię: ");
        String firstName = scanner.next();
        System.out.print("Nazwisko: ");
        String lastName = scanner.next();
        System.out.print("Email: ");
        String email = scanner.next();
        System.out.print("Telefon (int): ");
        int phone = readInt(scanner);

        UUID uuid = UUID.randomUUID();
        Client client = new Client(firstName, lastName, email, phone, uuid);
        clientManager.addClient(client);
        System.out.println("Dodano klienta UUID=" + uuid);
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
        UUID uuid = UUID.fromString(scanner.next());
        LocalDateTime end = LocalDateTime.now();
        serviceManager.endService(uuid, end);
        System.out.println("Zakończono usługę.");
    }

    private static void findClient(Scanner scanner, ClientManager clientManager) {
        System.out.print("UUID klienta: ");
        UUID uuid = UUID.fromString(scanner.next());
        Client client = clientManager.findClient(uuid);
        System.out.println(client != null ? client.getInfo() : "Nie znaleziono klienta.");
    }

    private static void findService(Scanner scanner, ServiceManager serviceManager) {
        System.out.print("UUID usługi: ");
        UUID uuid = UUID.fromString(scanner.next());
        Service service = serviceManager.findService(uuid);
        System.out.println(service != null ? service.getInfo() : "Nie znaleziono usługi.");
    }

    private static int readInt(Scanner scanner) {
        while (!scanner.hasNextInt()) {
            System.out.print("Podaj liczbę: ");
            scanner.next();
        }
        return scanner.nextInt();
    }
}
