# Scrum â€“ 1. sprint (vaja 10)

Skupina: Jovana Trajkova, Niki Polanec, AnÄ‘ela PavloviÄ‡
Domena: aplikacija z recepti
GitHub Project (tabla ToDo / Doing / Done): https://github.com/users/jtrajkova11/projects/1

<!-- STORY-START -->

## 1. Izbrana uporabniÅ¡ka zgodba

**Kot** uporabnik **Å¾elim** prilagoditi koliÄine sestavin glede na Å¡tevilo porcij, pri Äemer se vse koliÄine samodejno preraÄunajo, **da** lahko recept pripravim za razliÄno Å¡tevilo oseb.

- **Povezava do GitHub Issue:** https://github.com/jtrajkova11/AplikacijaRecepti/issues/39
- **Prioriteta:** Visoka (neposredno poveÄa uporabnost vsakega recepta)
- **Cilj sprinta:** Uporabnik na kartici recepta spremeni Å¡tevilo porcij in takoj vidi pravilno preraÄunane koliÄine sestavin.

## 2. Sprejemni kriteriji

**AC-1 â€“ PoveÄanje Å¡tevila porcij (uspeÅ¡en scenarij)**
- Given: recept je zapisan za 4 porcije s sestavinami "200 g moka", "2 jajci", "1/2 Å¾lice soli" in "250 ml mleka"
- When: uporabnik nastavi Å¡tevilo porcij na 8
- Then: sestavine so prikazane kot "400 g moka", "4 jajci", "1 Å¾lice soli" in "500 ml mleka", Å¡tevec pa kaÅ¾e 8.

**AC-2 â€“ ZmanjÅ¡anje Å¡tevila porcij**
- Given: isti recept za 4 porcije
- When: uporabnik nastavi Å¡tevilo porcij na 2
- Then: sestavine so prikazane kot "100 g moka", "1 jajci", "0,25 Å¾lice soli" in "125 ml mleka".

**AC-3 â€“ Gumba "+" in "âˆ’"**
- Given: Å¡tevec kaÅ¾e 4 porcije
- When: uporabnik enkrat klikne "+"
- Then: Å¡tevec kaÅ¾e 5 in koliÄina "200 g moka" je prikazana kot "250 g moka".
- Given: Å¡tevec kaÅ¾e 1 (ali 50)
- When: uporabnik pogleda gumb "âˆ’" (ali "+")
- Then: ustrezen gumb je onemogoÄen in Å¡tevila ni mogoÄe spustiti pod 1 oziroma dvigniti nad 50.

**AC-4 â€“ Sestavine brez koliÄine**
- Given: recept vsebuje sestavini "sol po okusu" in "peterÅ¡ilj"
- When: uporabnik spremeni Å¡tevilo porcij
- Then: ti dve sestavini ostaneta nespremenjeni, vse sestavine s koliÄino pa se preraÄunajo.

**AC-5 â€“ Neveljaven vnos Å¡tevila porcij (scenarij napake)**
- Given: recept je zapisan za 4 porcije in prikazane so izvirne koliÄine
- When: uporabnik v polje za porcije vpiÅ¡e 0, -3, 2.5, "abc", prazno vrednost ali 51
- Then: prikaÅ¾e se sporoÄilo "Å tevilo porcij mora biti celo Å¡tevilo med 1 in 50." in koliÄine ostanejo take kot pri zadnji veljavni vrednosti.

**AC-6 â€“ Ponastavitev**
- Given: uporabnik je nastavil 8 porcij
- When: klikne "Ponastavi (4)"
- Then: Å¡tevec kaÅ¾e 4 in prikazane so izvirne koliÄine.

**AC-7 â€“ PreraÄun ne spremeni shranjenega recepta**
- Given: uporabnik je pri receptu nastavil 8 porcij
- When: osveÅ¾i stran ali recept odpre drug uporabnik
- Then: recept je prikazan z izvirnim Å¡tevilom porcij in izvirnimi koliÄinami.

**AC-8 â€“ Neprijavljen uporabnik**
- Given: uporabnik ni prijavljen
- When: na kartici recepta spremeni Å¡tevilo porcij
- Then: koliÄine se preraÄunajo enako kot pri prijavljenem uporabniku.

**AC-9 â€“ Osnovno Å¡tevilo porcij pri objavi recepta (uspeÅ¡en scenarij)**
- Given: prijavljen uporabnik izpolni obrazec za nov recept in vpiÅ¡e 6 porcij
- When: potrdi obrazec
- Then: recept se shrani in je prikazan s 6 porcijami ter koliÄinami, kot jih je vpisal.

**AC-10 â€“ Neveljavno osnovno Å¡tevilo porcij pri objavi (scenarij napake)**
- Given: prijavljen uporabnik izpolni obrazec za nov recept
- When: vpiÅ¡e 0, 51, decimalno Å¡tevilo ali pusti polje s porcijami prazno in potrdi
- Then: recept ni shranjen in uporabnik dobi sporoÄilo o napaki.

**AC-11 â€“ Stari recepti**
- Given: v bazi je recept, ki je nastal, preden je imel podatek o Å¡tevilu porcij
- When: uporabnik pogleda ta recept
- Then: recept je prikazan s 4 porcijami in se preraÄunava kot ostali recepti.

## 3. Podrobnosti implementacije

**Backend (Spring Boot)**
- `model/Recipe.java`: novo polje `Integer porcije` (osnovno Å¡tevilo porcij, za katero so zapisane koliÄine). Pri starih receptih je `null`.
- `controller/RecipeController.java`:
  - `POST /api/recipes`: Äe `porcije` manjka, se nastavi privzeta vrednost 4; vrednost izven 1â€“50 vrne `400 Bad Request` in recept se ne shrani.
  - `PUT /api/recipes/{id}`: enaka validacija; Äe `porcije` manjka, se ohrani obstojeÄa vrednost.
- PreraÄun koliÄin poteka samo na frontendu, zato nova konÄna toÄka ni potrebna.

**Frontend (React)**
- `scaleIngredients.js`: Äiste funkcije `scaleIngredient`, `scaleIngredients`, `parseServings`, `parseAmount`, `formatAmount`. Prepoznajo koliÄino na zaÄetku sestavine: celo Å¡tevilo, decimalno Å¡tevilo s piko (`1.5`), ulomek (`1/2`), meÅ¡ani ulomek (`1 1/2`), znak za ulomek (`Â½`) in razpon (`2-3`). Rezultat je zaokroÅ¾en na 2 decimalki in zapisan z decimalno vejico.
- `IngredientList.jsx`: komponenta s Å¡tevcem porcij (gumba "+" in "âˆ’", polje za vnos, "Ponastavi") in preraÄunanim seznamom sestavin. Stanje je lokalno za posamezno kartico, shranjen recept se ne spreminja.
- `App.jsx`: polje "Å tevilo porcij" v obrazcu (privzeto 4), poÅ¡iljanje `porcije` na backend, `formatRecipe` bere `porcije` (privzeto 4), kartica uporablja `IngredientList`.
- `App.css`: slogi Å¡tevca, vkljuÄno s temnim naÄinom.

**Znane omejitve**
- KoliÄina mora biti na zaÄetku sestavine (npr. "200 g moka"). Sestavine so loÄene z vejicami, zato se decimalni zapis piÅ¡e s piko (`1.5`) ali ulomkom (`1/2`).
- Enote se ne pretvarjajo (npr. 1000 g ostane "1000 g", ne "1 kg").

**Testi**
- Backend: `RecipePortionsTest` (JUnit 5 + Mockito), zagon: `.\mvnw.cmd test -Dtest=RecipePortionsTest`.
- Frontend: `scaleIngredients.test.js`, zagon: `npm test` v mapi `frontend`.

<!-- STORY-END -->

## 4. Ocena kakovosti specifikacije po modelu EPIC

> Ta del izpolni skupina roÄno (ocene 1â€“5: 1 = sploh se ne strinjam, 2 = ne strinjam se, 3 = niti se strinjam niti se ne strinjam, 4 = strinjam se, 5 = popolnoma se strinjam). Iz slike iz navodil prepiÅ¡ite kriterije izbranih dveh dimenzij in jim dodajte ocene z utemeljitvijo, ki se nanaÅ¡a na zgornjo zgodbo in kriterije.

Izbrani dimenziji: **[IZBERITE DVE: Expressive / Precise / Interpretable / Compartmentalized]**

### Dimenzija 1: [ime dimenzije]

| Kriterij (s slike) | Ocena (1â€“5) | Utemeljitev |
|--------------------|-------------|-------------|
| [kriterij 1] | [ ] | [ ] |
| [kriterij 2] | [ ] | [ ] |
| [kriterij 3] | [ ] | [ ] |

### Dimenzija 2: [ime dimenzije]

| Kriterij (s slike) | Ocena (1â€“5) | Utemeljitev |
|--------------------|-------------|-------------|
| [kriterij 1] | [ ] | [ ] |
| [kriterij 2] | [ ] | [ ] |
| [kriterij 3] | [ ] | [ ] |

**Sklep:** [kaj bi pri specifikaciji izboljÅ¡ali in zakaj]

## 5. Naloge, ocene zahtevnosti in odgovorni Älani

Ocene so doloÄene z metodo planning poker (enota: story points, Fibonaccijeva lestvica).

| ID | Naloga | Odgovorni Älan | Ocena (SP) | GitHub Issue |
|----|--------|----------------|-----------|--------------|
| T1 | Backend: polje `porcije`, privzeta vrednost in validacija | AnÄ‘ela PavloviÄ‡ | 2 SP | https://github.com/jtrajkova11/AplikacijaRecepti/issues/40 |
| T2 | Backend: unit testi za Å¡tevilo porcij (`RecipePortionsTest`) | AnÄ‘ela PavloviÄ‡ | 3 SP | https://github.com/jtrajkova11/AplikacijaRecepti/issues/41 |
| T3 | Frontend: funkcije za preraÄun koliÄin (`scaleIngredients.js`) | Jovana Trajkova | 5 SP | https://github.com/jtrajkova11/AplikacijaRecepti/issues/42 |
| T4 | Frontend: unit testi preraÄuna (`npm test`) | Jovana Trajkova | 2 SP | https://github.com/jtrajkova11/AplikacijaRecepti/issues/43 |
| T5 | Frontend: komponenta `IngredientList` s Å¡tevcem porcij | Niki Polanec | 3 SP | https://github.com/jtrajkova11/AplikacijaRecepti/issues/44 |
| T6 | Frontend: polje "Å tevilo porcij" v obrazcu za recept | Niki Polanec | 2 SP | https://github.com/jtrajkova11/AplikacijaRecepti/issues/45 |
| T7 | Frontend: slogi (tudi temni naÄin) in roÄno preverjanje AC-1 do AC-11 | Jovana Trajkova | 3 SP | https://github.com/jtrajkova11/AplikacijaRecepti/issues/46 |
| T8 | Dokumentacija: `docs/scrum_v1.md`, EPIC ocena, README | AnÄ‘ela PavloviÄ‡ | 3 SP | https://github.com/jtrajkova11/AplikacijaRecepti/issues/47 |

### Planning poker (glasovi Älanov)

| ID | Jovana | Niki | AnÄ‘ela | Dogovorjena ocena |
|----|--------|------|--------|-------------------|
| T1 | [ ] | [ ] | [ ] | 2 SP |
| T2 | [ ] | [ ] | [ ] | 3 SP |
| T3 | [ ] | [ ] | [ ] | 5 SP |
| T4 | [ ] | [ ] | [ ] | 2 SP |
| T5 | [ ] | [ ] | [ ] | 3 SP |
| T6 | [ ] | [ ] | [ ] | 2 SP |
| T7 | [ ] | [ ] | [ ] | 3 SP |
| T8 | [ ] | [ ] | [ ] | 3 SP |

## 6. Potek dela po Scrumu

- **Product Owner / Scrum Master:** [vpiÅ¡ite]
- **Tabla:** GitHub Project z stolpci Todo, In Progress (Doing) in Done; naloge se premikajo ob zaÄetku dela in po zakljuÄku.
- **Definition of Done:** koda je v veji `feature/...`, unit testi uspeÅ¡no teÄejo, roÄno so preverjeni ustrezni sprejemni kriteriji, Pull Request je pregledan in zdruÅ¾en v `main`, issue je zaprt.
- **Povezava commitov z issue-ji:** sporoÄila commitov vsebujejo Å¡tevilko issue-ja, npr. `Add porcije field to Recipe (#21)`.
- **Dnevni sestanki (kratek zapis):** [datum â€“ kaj smo naredili, kaj bomo, ovire]
- **Sprint review:** [kaj je bilo dokonÄano, ugotovitve]
- **Sprint retrospektiva:** [kaj je Å¡lo dobro, kaj izboljÅ¡ati]

