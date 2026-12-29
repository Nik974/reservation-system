# System rezerwacji sal spotkań

REST API do tworzenia, przeglądania i anulowania rezerwacji sal.

## Technologie
- Java 25
- Spring Boot 4.2.1
- Baza danych: H2 (domyślnie) / PostgreSQL (opcjonalnie)
- Lombok, Gradle
- Testy: JUnit 5, Mockito, Spring Boot Test

## Uruchomienie
1. Wymagane: JDK 25 (zewnętrzna baza danych nie jest wymagana bo aplikacja domyślnie korzysta z wbudowanej bazy H2).
2. Uruchomienie aplikacji: `./gradlew bootRun`
3. API działa pod adresem `http://localhost:8080`.
4. Uruchomienie testów: `./gradlew test`

### Opcjonalna konfiguracja PostgreSQL
Aby uruchomić aplikację na zewnętrznej bazie PostgreSQL zamiast H2, ustaw zmienne środowiskowe przed startem:
- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`

## Struktura
- `controller`: obsługa HTTP i walidacja wejścia
- `service`: reguły biznesowe
- `repository`: dostęp do bazy
- `entity`, `dto`, `exception`: model, obiekty API i wyjątki

## API
| Metoda | Adres | Opis |
|---|---|---|
| POST | `/api/halls` | dodanie sali |
| POST | `/api/reservations` | utworzenie rezerwacji |
| GET | `/api/reservations/{id}` | pobranie rezerwacji |
| GET | `/api/reservations?hallName=...` | lista rezerwacji, opcjonalny filtr po nazwie sali |
| PATCH | `/api/reservations/{id}/cancel` | anulowanie rezerwacji |

Przykładowe żądania i odpowiedzi znajdują się w pliku `requests.http`.

## Decyzje projektowe
- Sala jest osobną encją, co zapobiega rezerwacjom na błędnie wpisane nazwy sali.
- Przy tworzeniu rezerwacji wiersz sali jest blokowany (`PESSIMISTIC_WRITE`), aby równoczesne żądania nie zarezerwowały tego samego terminu.
- Spotkania stykające się (np. 10:00–11:00 i 11:00–12:00) nie są konfliktem.
- Anulowanie zmienia status na `CANCELLED`, rekord zostaje w bazie i zwalnia termin.
- Daty muszą być z przyszłości. Czas jest lokalny (jedna strefa czasowa).

## Co było najtrudniejsze
- Poprawne obsłużenie wszystkich przypadków brzegowych nakładania się przedziałów czasowych (częściowe nachodzenie, zawieranie się jednego terminu w drugim oraz brak kolizji na styku godzin i dla anulowanych rezerwacji).
- Zabezpieczenie procesu tworzenia rezerwacji przed *race condition* przy równoległych żądaniach za pomocą blokady sali.

## Co poprawiłbym przy większej ilości czasu
- Migracje bazy (Flyway)
- Testy warstwy HTTP (`MockMvc`)
- Stronicowanie listy rezerwacji

## Użycie AI
Korzystałem z Claude Code do przygotowania przykładowych żądań oraz dopracowania README.
