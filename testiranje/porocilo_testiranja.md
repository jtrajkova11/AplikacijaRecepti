# Poročilo o testiranju – unit testi zaledja

**Projekt:** AplikacijaRecepti  
**Člani skupine:** Anđela Pavlović, Jovana Trajkova, Niki Polanec  
**Testirani del:** zaledje (backend) – Spring Boot, Java

## 1. Uvod

Za zaledje aplikacije smo napisali unit teste. Unit test preveri en majhen del kode (pri nas eno metodo kontrolerja ali storitve) neodvisno od preostalega sistema.

Naši testi **ne potrebujejo podatkovne baze** in ne zaženejo cele aplikacije. Repozitorije (`RecipeRepository`, `FavoriteRepository`, ...) in `AuthService` nadomestimo z lažnimi objekti (mocki), ki jih ustvari knjižnica Mockito. Tako test preveri samo logiko razreda, ki ga testiramo, in se izvede v nekaj milisekundah.

Uporabljena orodja:

- **JUnit 5** – ogrodje za pisanje in zagon testov.
- **Mockito** – ustvarjanje lažnih objektov in preverjanje njihove uporabe.
- **Spring Test (`ReflectionTestUtils`)** – nastavljanje ID-jev v entitetah, ki nimajo setterjev.
- **Maven Surefire** – zažene teste z ukazom `mvnw test`.

JUnit in Mockito sta že del Spring Boot testnih odvisnosti v `backend/pom.xml`, zato pri `pom.xml` ni bilo treba ničesar spreminjati.

## 2. Pristop in uporabljene anotacije

Vsak test sledi vzorcu **pripravi – izvedi – preveri**:

1. **Pripravi:** z `when(...).thenReturn(...)` povemo, kaj naj vrnejo lažni repozitoriji.
2. **Izvedi:** pokličemo pravo metodo kontrolerja ali storitve.
3. **Preveri:** z `assertEquals`, `assertSame`, `assertThrows` preverimo rezultat, z `verify(...)` pa, ali se je koda dotaknila pravih repozitorijev (ali pa se jih ni).

Imena testov so zapisana v obliki `metoda_scenarij_pričakovanRezultat`, na primer `addFavorite_alreadyFavorite_returns409AndDoesNotSave`. V izpisu testov se prikaže berljiv slovenski opis iz `@DisplayName`.

| Anotacija | Pomen | Kje je uporabljena |
|---|---|---|
| `@Test` | označi metodo kot test | vsi testi |
| `@DisplayName` | berljivo ime testa v izpisu | vsi testi |
| `@BeforeEach` | metoda, ki se izvede pred vsakim testom (priprava uporabnika, recepta) | `FavoriteControllerTest`, `RecipeControllerTest`, `AdminControllerTest` |
| `@ExtendWith(MockitoExtension.class)` | vklopi Mockito v JUnit 5 | vsi razredi |
| `@Mock` | ustvari lažni objekt (repozitorij, `AuthService`) | vsi razredi |
| `@InjectMocks` | ustvari pravi objekt (kontroler, storitev) in vanj vstavi lažne objekte | vsi razredi |

## 3. Struktura in zagon testov

Testi so v mapi `backend/src/test/java/si/um/feri/backend/`, v istih paketih kot testirani razredi:

```text
backend/src/test/java/si/um/feri/backend/
├── controller/
│   ├── AdminControllerTest.java
│   ├── FavoriteControllerTest.java
│   └── RecipeControllerTest.java
├── service/
│   └── AuthServiceTest.java
└── BackendApplicationTests.java
```

**Zagon v Eclipsu:** desni klik na testni razred (ali na mapo `src/test/java`) → **Run As → JUnit Test**.

**Zagon v terminalu** (v mapi `backend`):

```powershell
.\mvnw.cmd test "-Dtest=FavoriteControllerTest,RecipeControllerTest,AuthServiceTest,AdminControllerTest"
```

Brez parametra `-Dtest` se zažene tudi `BackendApplicationTests`, ki potrebuje delujočo podatkovno bazo PostgreSQL in spremenljivko `DB_PASSWORD`.

## 4. Odgovornosti članov skupine

| Član | Veja | Testni razred | Št. testov | Testirana funkcionalnost |
|---|---|---|---|---|
| Niki Polanec | `feature/niki` | `FavoriteControllerTest` | 4 | US-04 – shranjevanje priljubljenih receptov |
| Anđela Pavlović | `feature/andjela` | `RecipeControllerTest` | 4 | US-02 in US-03 – razvrščanje, objava in urejanje receptov |
| Jovana Trajkova | `feature/jovana` | `AuthServiceTest`, `AdminControllerTest` | 2 + 2 | US-01 – registracija, US-05 – skrbniško brisanje uporabnikov |

Test A-4 v razredu `RecipeControllerTest` namenoma pade, ker odkrije napako v kodi (poglavje 6.1). Vsak član je svoje teste dodal in shranil na svoji veji.

## 5. Opis testov

### 5.1 Niki Polanec – `FavoriteControllerTest` (US-04)

| ID | Test | Scenarij | Pričakovan rezultat | Vrsta |
|---|---|---|---|---|
| N-1 | `addFavorite_validToken_savesFavoriteAndReturns201` | prijavljen uporabnik doda recept, ki še ni med priljubljenimi | `201 Created`, shrani se `Favorite` s pravim uporabnikom in receptom | pozitiven |
| N-2 | `addFavorite_alreadyFavorite_returns409AndDoesNotSave` | recept je že med priljubljenimi | `409 Conflict`, `save` ni poklican | negativen |
| N-3 | `addFavorite_withoutToken_returns401` | zahtevek brez glave `Authorization` (gost) | `401 Unauthorized`, repozitoriji se ne uporabijo | negativen |
| N-4 | `removeFavorite_existingFavorite_deletesAndReturns204` | odstranitev obstoječega priljubljenega recepta | `204 No Content`, zapis je izbrisan | pozitiven |

### 5.2 Anđela Pavlović – `RecipeControllerTest` (US-02, US-03)

| ID | Test | Scenarij | Pričakovan rezultat | Vrsta |
|---|---|---|---|---|
| A-1 | `createRecipe_validToken_setsOwnerAndReturns201` | prijavljen uporabnik objavi nov recept | `201 Created`, avtor recepta je prijavljeni uporabnik, recept je shranjen | pozitiven |
| A-2 | `getAllRecipes_sortByPrepTimeDescending_returnsLongestFirst` | recepti s časi priprave 10, 90 in 30 min, razvrščanje po času padajoče | vrstni red 90, 30, 10 | pozitiven |
| A-3 | `updateRecipe_notOwner_returns403AndDoesNotSave` | uporabnik poskuša urediti tuj recept | `403 Forbidden`, recept ostane nespremenjen, `save` ni poklican | negativen |
| A-4 | `createRecipe_blankName_returns400AndDoesNotSave` | objava recepta s praznim imenom (samo presledki) | `400 Bad Request`, recept se ne shrani | negativen (pade, odkrije napako) |

### 5.3 Jovana Trajkova – `AuthServiceTest` (US-01) in `AdminControllerTest` (US-05)

| ID | Test | Scenarij | Pričakovan rezultat | Vrsta |
|---|---|---|---|---|
| J-1 | `register_newUser_savesUserWithHashedPassword` | registracija novega uporabnika | uporabnik z vlogo `USER`, geslo ni shranjeno kot navadno besedilo, ampak kot BCrypt zgoščena vrednost, ki ustreza vnesenemu geslu | pozitiven |
| J-2 | `register_existingUsername_throwsAndDoesNotSave` | registracija z že zasedenim uporabniškim imenom | napaka `Username already exists`, `save` ni poklican | negativen |
| J-3 | `deleteUser_adminDeletesOtherUser_removesUserAndRelatedData` | administrator izbriše drugega uporabnika | `204 No Content`, po vrsti se izbrišejo priljubljeni, žetoni, recepti se odklopijo od uporabnika, nato se izbriše uporabnik | pozitiven |
| J-4 | `deleteUser_adminDeletesOwnAccount_returns400AndDeletesNothing` | administrator poskuša izbrisati lasten račun | `400 Bad Request`, nič ni izbrisano | negativen |

Skupaj je **12 testov**: 6 pozitivnih in 6 negativnih scenarijev.

## 6. Rezultati in analiza

### 6.1 Rezultat zagona in odkrita napaka

Teste smo zagnali na trenutni kodi veje `main`:

| Testni razred | Št. testov | Uspešni | Padli |
|---|---|---|---|
| `FavoriteControllerTest` | 4 | 4 | 0 |
| `RecipeControllerTest` | 4 | 3 | **1** |
| `AuthServiceTest` | 2 | 2 | 0 |
| `AdminControllerTest` | 2 | 2 | 0 |
| **Skupaj** | **12** | **11** | **1** |

Padel je test A-4 (`createRecipe_blankName_returns400AndDoesNotSave`):

```text
expected: <400 BAD_REQUEST> but was: <201 CREATED>
```

**Napaka:** metoda `createRecipe` v `RecipeController` sprejme in shrani recept s praznim imenom ali imenom iz samih presledkov. Ime recepta je obvezen podatek (glej besednjak v `README.md`), recept brez imena pa je na seznamu neuporaben. Poleg tega metoda za razvrščanje po imenu kliče `r1.getIme().compareToIgnoreCase(...)`, zato bi recept brez imena (`null`) povzročil `NullPointerException` in pokvaril celoten seznam receptov.

**Stanje:** napake v tej nalogi nismo popravili. Test A-4 ostaja rdeč in služi kot dokaz, da napaka obstaja. Ko jo bomo popravili, bo test samodejno uspel.

**Predlagan popravek:** v `createRecipe` za preverjanjem prijave dodati preverjanje imena:

```java
if (recipe.getIme() == null || recipe.getIme().isBlank()) {
    return ResponseEntity.badRequest().build();
}
```

Ta popravek smo preizkusili na kopiji projekta. Z njim vseh 12 testov uspe, v kodo `main` pa ga nismo vnesli.

### 6.2 Ugotovitve med testiranjem

- **Neenotno vračanje kode ob manjkajoči prijavi (ni popravljeno).** Metode v `RecipeController` zahtevajo glavo `Authorization`. Če je ni, Spring vrne `400 Bad Request`, medtem ko `FavoriteController` v tem primeru vrne `401 Unauthorized`. Za prihodnje delo predlagamo enotno vračanje `401`.

### 6.3 Omejitve testov

- Mocki ne preverijo pravega delovanja baze (JPA, SQL poizvedbe) in ne HTTP plasti (usmerjanje, serializacija JSON). Za to bi bili potrebni integracijski testi.
- Pokriti so izbrani kontrolerji in storitev za registracijo. Testov še nimajo `AuthController`, `FeedbackController` (ocene in komentarji) ter prijava in odjava v `AuthService`.

## 7. Zaključek

Napisali smo 12 unit testov (vsak član 4), ki pokrivajo pozitivne in negativne scenarije za priljubljene recepte, upravljanje receptov, registracijo in skrbniško brisanje uporabnikov. Enajst testov uspe. Eden pade in pokaže pravo napako pri objavi recepta s praznim imenom. Napaka je dokumentirana, predlagan popravek je naveden in preizkušen, v kodo pa ga zaenkrat nismo vnesli.
