# IT Szervizpult – Vállalati Hibajegy- és Szervizkezelő

Spring Boot, Thymeleaf, Spring Security (RBAC), Spring Data JPA és egyedi CSS alapú vállalati IT hibajegykezelő rendszer.

## Technológiák
- Java 25, Spring Boot 4.1.1
- Spring MVC + Thymeleaf (szerveroldali nézetek)
- Spring Security (bejelentkezés, regisztráció, szerepkör-alapú hozzáférés-vezérlés)
- Spring Data JPA + H2 adatbázis (induláskor automatikus mintaadatokkal)
- Egyedi CSS (`src/main/resources/static/css/stilus.css`)

## Adatbázis-modell (8 tábla)
1. `szerepkorok` – jogosultsági szerepkörök (`ADMIN`, `TECHNIKUS`, `DOLGOZO`)
2. `reszlegek` – vállalati részlegek
3. `felhasznalok` – munkavállalók, technikusok és adminisztrátorok
4. `kategoriak` – hibajegy-kategóriák SLA határidővel
5. `hibajegyek` – bejelentett hibajegyek prioritással és állapottal
6. `hozzaszolasok` – nyilvános válaszok és belső IT munkanapló-jegyzetek
7. `allapot_naplo` – automatikus napló minden állapotváltozásról
8. `meghivo_kodok` – adminisztrátor által generált, egyszer használatos regisztrációs kódok

## Munkafolyamat és szerepkörök
- **Állapotok:** `Új` → `Folyamatban` ↔ `Várakozik` → `Megoldva` → `Lezárva`
- **DOLGOZO:** saját hibajegyek létrehozása, szerkesztése/törlése (`Új` állapotban), hozzászólás, megoldott jegy lezárása vagy újranyitása.
- **TECHNIKUS:** összes hibajegy megtekintése, átvétele, állapotváltoztatás, belső IT jegyzet írása.
- **ADMIN:** teljes körű kezelés (felhasználók szerepkörei, kategóriák, részlegek, jegyek kiosztása).

## Indítás
Windows alatt (Java 25 szükséges):

```powershell
.\mvnw.cmd spring-boot:run
```

Ezután az alkalmazás elérhető a `http://localhost:8080` címen.  
H2 konzol: `http://localhost:8080/h2` (`jdbc:h2:mem:hibajegydb`, felhasználó: `sa`, üres jelszó).

## Tesztfiókok
- **Admin:** `admin` / `admin123`
- **Technikus:** `technikus` / `tech123`
- **Dolgozó:** `dolgozo` / `dolgozo123`

## Tesztek futtatása

```powershell
.\mvnw.cmd test
```
