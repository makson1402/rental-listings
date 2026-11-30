# System zarządzania ogłoszeniami wynajmu mieszkań

Aplikacja klient–serwer do publikowania i przeglądania ogłoszeń wynajmu mieszkań.
Backend: **Spring Boot 4** (REST API, JWT, MySQL). Frontend: **HTML, CSS, JavaScript**.

**Autor:** Maksym Shylepnytskyi

---

## Funkcjonalności

System rozróżnia dwie role zalogowanych użytkowników — **USER** i **LANDLORD** — oraz gości.

| Możliwość | Gość | USER | LANDLORD |
|---|:---:|:---:|:---:|
| Przeglądanie ogłoszeń | ✅ | ✅ | ✅ |
| Filtrowanie po miejscowości | ✅ | ✅ | ✅ |
| Filtry: cena, liczba pokoi, powierzchnia, parking | ❌ | ✅ | ✅ |
| Zdjęcia ogłoszenia | pierwsze 3 | wszystkie | wszystkie |
| Dane kontaktowe właściciela | ❌ | ✅ | tylko własne ogłoszenia |
| Dodawanie, edycja i usuwanie ogłoszeń i zdjęć | ❌ | ❌ | ✅ (tylko własne) |
| Import / eksport ogłoszeń w formacie JSON | ❌ | ❌ | ✅ |

Ogłoszenie zawiera: miejscowość, adres, liczbę pokoi, powierzchnię, cenę, informację o miejscu parkingowym, opis oraz zdjęcia.
Dane kontaktowe pochodzą z profilu właściciela (LANDLORD).

## Technologie

| Warstwa | Technologie |
|---|---|
| Backend | Java 17, Spring Boot 4.1 (Web MVC, Data JPA, Validation, Security), Lombok |
| Bezpieczeństwo | JWT (biblioteka jjwt), hasła hashowane BCrypt, role USER / LANDLORD |
| Baza danych | MySQL 8 uruchamiany w Dockerze (docker-compose) |
| Serializacja | JSON (Jackson) — import i eksport ogłoszeń, dane startowe |
| Testy | JUnit 5, Mockito, Spring MockMvc, baza H2 w pamięci |
| Frontend | HTML, CSS, JavaScript (bez frameworków), serwowany przez Spring Boot |

## Architektura

```
src/main/java/pl/pollub/rental_listings
├── config        – dane startowe (DataSeeder)
├── controller    – kontrolery REST (warstwa API)
├── dto           – obiekty przesyłane w żądaniach i odpowiedziach
├── model         – encje JPA: User, Role, Listing, Photo
├── repository    – repozytoria Spring Data JPA
├── security      – JWT, filtr uwierzytelniania, reguły dostępu
└── service       – logika biznesowa (widoczność danych, import/eksport, logowanie)

src/main/resources
├── static        – frontend (HTML, CSS, JS)
└── seed          – przykładowe ogłoszenia w formacie JSON
```

Model danych: `User` (1) — (N) `Listing` (1) — (N) `Photo`.
Usunięcie użytkownika usuwa jego ogłoszenia, a usunięcie ogłoszenia — jego zdjęcia.

## Uruchomienie

**Wymagania:** JDK 17, Docker Desktop.

1. Uruchom bazę danych:
   ```bash
   docker compose up -d
   ```
2. Uruchom aplikację (klasa `RentalListingsApplication` w IntelliJ IDEA lub):
   ```bash
   ./gradlew bootRun
   ```
3. Otwórz w przeglądarce: http://localhost:8080

Przy pierwszym uruchomieniu pusta baza jest automatycznie wypełniana danymi przykładowymi
z pliku `src/main/resources/seed/listings.json` (5 ogłoszeń).

### Konta demonstracyjne

| Rola | E-mail | Hasło |
|---|---|---|
| LANDLORD | landlord@example.com | password123 |
| USER | user@example.com | password123 |

## REST API

Wszystkie endpointy przyjmują i zwracają dane w formacie JSON. Endpointy chronione wymagają nagłówka
`Authorization: Bearer <token>`, gdzie token zwracają `/api/auth/register` i `/api/auth/login`.
Przykładowe żądania znajdują się w katalogu `http/` (klient HTTP IntelliJ IDEA).

| Metoda | Endpoint | Dostęp | Opis |
|---|---|---|---|
| POST | `/api/auth/register` | wszyscy | rejestracja, zwraca token JWT |
| POST | `/api/auth/login` | wszyscy | logowanie, zwraca token JWT |
| GET | `/api/users/me` | zalogowani | dane własnego konta |
| DELETE | `/api/users/me` | zalogowani | usunięcie własnego konta |
| GET | `/api/listings` | wszyscy | lista ogłoszeń z filtrami (gość: tylko `city`) |
| GET | `/api/listings/{id}` | wszyscy | szczegóły ogłoszenia (kontakt tylko dla USER i właściciela) |
| POST | `/api/listings` | LANDLORD | dodanie ogłoszenia |
| PUT | `/api/listings/{id}` | właściciel | edycja ogłoszenia |
| DELETE | `/api/listings/{id}` | właściciel | usunięcie ogłoszenia |
| GET | `/api/listings/{id}/photos` | wszyscy | zdjęcia (gość: pierwsze 3) |
| POST | `/api/listings/{id}/photos` | właściciel | dodanie zdjęcia (link URL) |
| DELETE | `/api/listings/{id}/photos/{photoId}` | właściciel | usunięcie zdjęcia |
| GET | `/api/listings/export` | LANDLORD | eksport własnych ogłoszeń do pliku JSON |
| POST | `/api/listings/import` | LANDLORD | import ogłoszeń z pliku JSON |

Parametry filtrowania `GET /api/listings`: `city`, `minPrice`, `maxPrice`, `minRooms`, `maxRooms`,
`minArea`, `maxArea`, `parking`, `ownerId`.

Odpowiedzi błędów: `400` (niepoprawne dane), `401` (brak lub nieważny token),
`403` (brak uprawnień), `404` (nie znaleziono), `409` (e-mail zajęty).

## Import i eksport JSON

Landlord może pobrać swoje ogłoszenia (strona **My listings → Export to JSON**) i zaimportować
ogłoszenia z pliku w tym samym formacie (**Import from JSON**). Import jest walidowany i wykonywany
w jednej transakcji — jeśli choć jedno ogłoszenie jest niepoprawne, nic nie zostaje zapisane.

```json
{
  "exportedAt": "2026-11-29T12:00:00Z",
  "listings": [
    {
      "city": "Lublin",
      "address": "ul. Nadbystrzycka 38",
      "rooms": 2,
      "area": 48.5,
      "price": 2400,
      "parking": true,
      "description": "Bright two-room apartment.",
      "photoUrls": ["https://picsum.photos/id/1018/800/600"]
    }
  ]
}
```

## Testy

```bash
./gradlew test
```

Testy używają bazy H2 w pamięci (profil `test`), więc nie wymagają Dockera.

| Rodzaj | Klasa | Co sprawdza |
|---|---|---|
| jednostkowe | `ListingServiceTest` | gość widzi tylko 3 pierwsze zdjęcia; gość nie widzi danych kontaktowych |
| integracyjne | `ListingIntegrationTest` | USER nie może dodać ogłoszenia (403); dane kontaktowe ukryte przed gościem i widoczne dla USER |

## Praca z repozytorium Git

- `main` — wersja stabilna (wydanie `v1.0`),
- `develop` — gałąź rozwojowa,
- `feature/*`, `docs/*` — osobna gałąź dla każdej funkcjonalności, łączona z `develop` przez Pull Request.

