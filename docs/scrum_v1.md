# Scrum – 1. sprint (vaja 10)

Skupina: Jovana Trajkova, Niki Polanec, Anđela Pavlović
Domena: aplikacija z recepti
GitHub Project (tabla ToDo / Doing / Done): PROJECT_URL

<!-- STORY-START -->

## 1. Izbrana uporabniška zgodba

**Kot** uporabnik **želim** prilagoditi količine sestavin glede na število porcij, pri čemer se vse količine samodejno preračunajo, **da** lahko recept pripravim za različno število oseb.

- **Povezava do GitHub Issue:** ISSUE_URL_STORY
- **Prioriteta:** Visoka (neposredno poveča uporabnost vsakega recepta)
- **Cilj sprinta:** Uporabnik na kartici recepta spremeni število porcij in takoj vidi pravilno preračunane količine sestavin.

## 2. Sprejemni kriteriji

**AC-1 – Povečanje števila porcij (uspešen scenarij)**
- Given: recept je zapisan za 4 porcije s sestavinami "200 g moka", "2 jajci", "1/2 žlice soli" in "250 ml mleka"
- When: uporabnik nastavi število porcij na 8
- Then: sestavine so prikazane kot "400 g moka", "4 jajci", "1 žlice soli" in "500 ml mleka", števec pa kaže 8.

**AC-2 – Zmanjšanje števila porcij**
- Given: isti recept za 4 porcije
- When: uporabnik nastavi število porcij na 2
- Then: sestavine so prikazane kot "100 g moka", "1 jajci", "0,25 žlice soli" in "125 ml mleka".

**AC-3 – Gumba "+" in "−"**
- Given: števec kaže 4 porcije
- When: uporabnik enkrat klikne "+"
- Then: števec kaže 5 in količina "200 g moka" je prikazana kot "250 g moka".
- Given: števec kaže 1 (ali 50)
- When: uporabnik pogleda gumb "−" (ali "+")
- Then: ustrezen gumb je onemogočen in števila ni mogoče spustiti pod 1 oziroma dvigniti nad 50.

**AC-4 – Sestavine brez količine**
- Given: recept vsebuje sestavini "sol po okusu" in "peteršilj"
- When: uporabnik spremeni število porcij
- Then: ti dve sestavini ostaneta nespremenjeni, vse sestavine s količino pa se preračunajo.

**AC-5 – Neveljaven vnos števila porcij (scenarij napake)**
- Given: recept je zapisan za 4 porcije in prikazane so izvirne količine
- When: uporabnik v polje za porcije vpiše 0, -3, 2.5, "abc", prazno vrednost ali 51
- Then: prikaže se sporočilo "Število porcij mora biti celo število med 1 in 50." in količine ostanejo take kot pri zadnji veljavni vrednosti.

**AC-6 – Ponastavitev**
- Given: uporabnik je nastavil 8 porcij
- When: klikne "Ponastavi (4)"
- Then: števec kaže 4 in prikazane so izvirne količine.

**AC-7 – Preračun ne spremeni shranjenega recepta**
- Given: uporabnik je pri receptu nastavil 8 porcij
- When: osveži stran ali recept odpre drug uporabnik
- Then: recept je prikazan z izvirnim številom porcij in izvirnimi količinami.

**AC-8 – Neprijavljen uporabnik**
- Given: uporabnik ni prijavljen
- When: na kartici recepta spremeni število porcij
- Then: količine se preračunajo enako kot pri prijavljenem uporabniku.

**AC-9 – Osnovno število porcij pri objavi recepta (uspešen scenarij)**
- Given: prijavljen uporabnik izpolni obrazec za nov recept in vpiše 6 porcij
- When: potrdi obrazec
- Then: recept se shrani in je prikazan s 6 porcijami ter količinami, kot jih je vpisal.

**AC-10 – Neveljavno osnovno število porcij pri objavi (scenarij napake)**
- Given: prijavljen uporabnik izpolni obrazec za nov recept
- When: vpiše 0, 51, decimalno število ali pusti polje s porcijami prazno in potrdi
- Then: recept ni shranjen in uporabnik dobi sporočilo o napaki.

**AC-11 – Stari recepti**
- Given: v bazi je recept, ki je nastal, preden je imel podatek o številu porcij
- When: uporabnik pogleda ta recept
- Then: recept je prikazan s 4 porcijami in se preračunava kot ostali recepti.

## 3. Podrobnosti implementacije

**Backend (Spring Boot)**
- `model/Recipe.java`: novo polje `Integer porcije` (osnovno število porcij, za katero so zapisane količine). Pri starih receptih je `null`.
- `controller/RecipeController.java`:
  - `POST /api/recipes`: če `porcije` manjka, se nastavi privzeta vrednost 4; vrednost izven 1–50 vrne `400 Bad Request` in recept se ne shrani.
  - `PUT /api/recipes/{id}`: enaka validacija; če `porcije` manjka, se ohrani obstoječa vrednost.
- Preračun količin poteka samo na frontendu, zato nova končna točka ni potrebna.

**Frontend (React)**
- `scaleIngredients.js`: čiste funkcije `scaleIngredient`, `scaleIngredients`, `parseServings`, `parseAmount`, `formatAmount`. Prepoznajo količino na začetku sestavine: celo število, decimalno število s piko (`1.5`), ulomek (`1/2`), mešani ulomek (`1 1/2`), znak za ulomek (`½`) in razpon (`2-3`). Rezultat je zaokrožen na 2 decimalki in zapisan z decimalno vejico.
- `IngredientList.jsx`: komponenta s števcem porcij (gumba "+" in "−", polje za vnos, "Ponastavi") in preračunanim seznamom sestavin. Stanje je lokalno za posamezno kartico, shranjen recept se ne spreminja.
- `App.jsx`: polje "Število porcij" v obrazcu (privzeto 4), pošiljanje `porcije` na backend, `formatRecipe` bere `porcije` (privzeto 4), kartica uporablja `IngredientList`.
- `App.css`: slogi števca, vključno s temnim načinom.

**Znane omejitve**
- Količina mora biti na začetku sestavine (npr. "200 g moka"). Sestavine so ločene z vejicami, zato se decimalni zapis piše s piko (`1.5`) ali ulomkom (`1/2`).
- Enote se ne pretvarjajo (npr. 1000 g ostane "1000 g", ne "1 kg").

**Testi**
- Backend: `RecipePortionsTest` (JUnit 5 + Mockito), zagon: `.\mvnw.cmd test -Dtest=RecipePortionsTest`.
- Frontend: `scaleIngredients.test.js`, zagon: `npm test` v mapi `frontend`.

<!-- STORY-END -->

## 4. Ocena kakovosti specifikacije po modelu EPIC

> Ta del izpolni skupina ročno (ocene 1–5: 1 = sploh se ne strinjam, 2 = ne strinjam se, 3 = niti se strinjam niti se ne strinjam, 4 = strinjam se, 5 = popolnoma se strinjam). Iz slike iz navodil prepišite kriterije izbranih dveh dimenzij in jim dodajte ocene z utemeljitvijo, ki se nanaša na zgornjo zgodbo in kriterije.

Izbrani dimenziji: **[IZBERITE DVE: Expressive / Precise / Interpretable / Compartmentalized]**

### Dimenzija 1: [ime dimenzije]

| Kriterij (s slike) | Ocena (1–5) | Utemeljitev |
|--------------------|-------------|-------------|
| [kriterij 1] | [ ] | [ ] |
| [kriterij 2] | [ ] | [ ] |
| [kriterij 3] | [ ] | [ ] |

### Dimenzija 2: [ime dimenzije]

| Kriterij (s slike) | Ocena (1–5) | Utemeljitev |
|--------------------|-------------|-------------|
| [kriterij 1] | [ ] | [ ] |
| [kriterij 2] | [ ] | [ ] |
| [kriterij 3] | [ ] | [ ] |

**Sklep:** [kaj bi pri specifikaciji izboljšali in zakaj]

## 5. Naloge, ocene zahtevnosti in odgovorni člani

Ocene so določene z metodo planning poker (enota: story points, Fibonaccijeva lestvica).

| ID | Naloga | Odgovorni član | Ocena (SP) | GitHub Issue |
|----|--------|----------------|-----------|--------------|
| T1 | Backend: polje `porcije`, privzeta vrednost in validacija | Anđela Pavlović | EST_T1 | ISSUE_URL_T1 |
| T2 | Backend: unit testi za število porcij (`RecipePortionsTest`) | Anđela Pavlović | EST_T2 | ISSUE_URL_T2 |
| T3 | Frontend: funkcije za preračun količin (`scaleIngredients.js`) | Jovana Trajkova | EST_T3 | ISSUE_URL_T3 |
| T4 | Frontend: unit testi preračuna (`npm test`) | Jovana Trajkova | EST_T4 | ISSUE_URL_T4 |
| T5 | Frontend: komponenta `IngredientList` s števcem porcij | Niki Polanec | EST_T5 | ISSUE_URL_T5 |
| T6 | Frontend: polje "Število porcij" v obrazcu za recept | Niki Polanec | EST_T6 | ISSUE_URL_T6 |
| T7 | Frontend: slogi (tudi temni način) in ročno preverjanje AC-1 do AC-11 | Jovana Trajkova | EST_T7 | ISSUE_URL_T7 |
| T8 | Dokumentacija: `docs/scrum_v1.md`, EPIC ocena, README | Anđela Pavlović | EST_T8 | ISSUE_URL_T8 |

### Planning poker (glasovi članov)

| ID | Jovana | Niki | Anđela | Dogovorjena ocena |
|----|--------|------|--------|-------------------|
| T1 | [ ] | [ ] | [ ] | EST_T1 |
| T2 | [ ] | [ ] | [ ] | EST_T2 |
| T3 | [ ] | [ ] | [ ] | EST_T3 |
| T4 | [ ] | [ ] | [ ] | EST_T4 |
| T5 | [ ] | [ ] | [ ] | EST_T5 |
| T6 | [ ] | [ ] | [ ] | EST_T6 |
| T7 | [ ] | [ ] | [ ] | EST_T7 |
| T8 | [ ] | [ ] | [ ] | EST_T8 |

## 6. Potek dela po Scrumu

- **Product Owner / Scrum Master:** [vpišite]
- **Tabla:** GitHub Project z stolpci Todo, In Progress (Doing) in Done; naloge se premikajo ob začetku dela in po zaključku.
- **Definition of Done:** koda je v veji `feature/...`, unit testi uspešno tečejo, ročno so preverjeni ustrezni sprejemni kriteriji, Pull Request je pregledan in združen v `main`, issue je zaprt.
- **Povezava commitov z issue-ji:** sporočila commitov vsebujejo številko issue-ja, npr. `Add porcije field to Recipe (#21)`.
- **Dnevni sestanki (kratek zapis):** [datum – kaj smo naredili, kaj bomo, ovire]
- **Sprint review:** [kaj je bilo dokončano, ugotovitve]
- **Sprint retrospektiva:** [kaj je šlo dobro, kaj izboljšati]
