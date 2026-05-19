# Diagramy Chebotko 

## Use-case'y (zapytania)
1. Pobierz klienta po `client_id`
2. Pobierz usługę po `service_uuid`
3. Lista wszystkich usług
4. Lista usług klienta (historia, najnowsze pierwsze)
5. Lista usług wg typu (historia, najnowsze pierwsze)
6. Weryfikacja czy klient ma aktywną usługę (reguła biznesowa z projektu PO)

## Tabele (denormalizacja)
### 1) clients_by_id
- **PK:** `client_id`
- Przechowuje dane klienta.

### 2) services_by_id
- **PK:** `service_uuid`
- Przechowuje pełny rekord usługi + zdenormalizowane dane klienta (żeby uniknąć JOIN).

### 3) services_by_client
- **PK:** `(client_id)`
- **CK:** `(start_date DESC, service_uuid DESC)`
- Historia usług klienta.

### 4) services_by_type
- **PK:** `(service_type)`
- **CK:** `(start_date DESC, service_uuid DESC)`
- Historia usług wg typu.

### 5) active_service_by_client
- **PK:** `client_id`
- Jeden wiersz na klienta – używany z LWT (`IF NOT EXISTS`) do wymuszenia “max 1 aktywna usługa”.
