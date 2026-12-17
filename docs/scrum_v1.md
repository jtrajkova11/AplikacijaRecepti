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

Izbrani dimenziji: **Expressive in Interpretable**

## 4. Ocena kakovosti specifikacije po modelu EPIC

Ocene so na lestvici od 1 do 5 (1 = sploh se ne strinjam, 2 = ne strinjam se, 3 = niti se strinjam niti se ne strinjam, 4 = strinjam se, 5 = popolnoma se strinjam). Izbrani dimenziji: **Expressive (E)** in **Interpretable (I)**.

Ocenjujemo izvirno uporabniško zgodbo, kot je navedena v navodilih (en stavek, brez dodatnih pojasnil). Sprejemne kriterije, razdelitev na naloge in GitHub Issues smo pripravili po tej oceni; opisani so v razdelkih 2, 3 in 5.

### Dimenzija 1: Expressive (E)

#### E1 – Nedvoumnost (Unambiguous)

| Kriterij (s slike) | Ocena (1–5) | Utemeljitev                                                                                                     |
|--------------------|-------------|-----------------------------------------------------------------------------------------------------------------|
| E1.1 Explicit Clarification-Seeking | 4           | Osnovna funkcionalnost je jasna, vendar bi bilo treba dodatno pojasniti način preračunavanja količin sestavin.  |
| E1.2 Quantified / Measurable Requirements | 2           | Specifikacija ne vsebuje konkretnih številskih primerov ali merljivih omejitev pri spreminjanju števila porcij. |
| E1.3 Bounded Vocabulary & Enumerated Definitions | 4           | Uporabljeni izrazi so razumljivi.                                                                               |
| E1.4 Normative & Structural Consistency | 5           | Uporabniška zgodba sledi standardni strukturi in je napisana na razumljiv način.                                |
| E1.5 Explicit Scope & Verification Boundaries | 3           | Ni natančno določeno, katere vrste sestavin in merskih enot so podprte ter kakšne so omejitve funkcionalnosti.  |

#### E2 – Enovitost (Singular)

| Kriterij (s slike) | Ocena (1–5) | Utemeljitev |
|--------------------|-------------|-------------|
| E2.1 Atomic Functional & Behavioral Statements | 5           | Uporabniška zgodba se osredotoča na eno glavno funkcionalnost – samodejno prilagajanje količin sestavin glede na število porcij. |
| E2.2 Singular Architecture & Design Facts | 4           | Želeno vedenje je opisano,  arhitekturne in tehnične podrobnosti implementacije so določene. |
| E2.3 Isolated Risk, Assumption, Edge-Case & Constraint Entries | 2           | Možni robni primeri, kot so neveljavno število porcij in decimalne količine sestavin, niso posebej opredeljeni. |
| E2.4 Singular Definitional, Scenario & Relational Statements | 5           | Povezava med številom porcij in količinami sestavin je jasno izražena. |
| E2.5 Singular Security & Privacy Properties | 3           | Funkcionalnost ne vključuje občutljivih podatkov, vendar varnostni in zasebnostni vidiki niso izrecno opredeljeni. |

#### E3 – Preverljivost (Verifiable)

| Kriterij (s slike) | Ocena (1–5) | Utemeljitev                                                                                                                  |
|--------------------|-------------|------------------------------------------------------------------------------------------------------------------------------|
| E3.1 Verification Criteria & Measurable Outcomes | 4           | Pričakovani rezultat je razumljiv.                                                                                           |
| E3.2 Verification Scenarios & Validation Methods | 5           | Funkcionalnost je mogoče preveriti s spreminjanjem števila porcij in preverjanjem pravilnosti preračunanih količin sestavin. |
| E3.3 Comprehensive Verification Coverage | 5           | Specifikacija vključuje vseh možnih scenarijev, kot so povečanje ali zmanjšanje števila porcij in decimalne količine.        |
| E3.4 Verification Completion & Readiness | 5           | Osnovno funkcionalnost je mogoče testirati, kot tudi popolno preverjanje.                                                    |

### Dimenzija 2: Interpretable (I)

#### I1 – Skladnost (Conforming)

| Kriterij (s slike) | Ocena (1–5) | Utemeljitev                                                                                                                 |
|--------------------|-------------|-----------------------------------------------------------------------------------------------------------------------------|
| I1.1 Standardized Document Structure | 4           | Uporabniška zgodba sledi standardni strukturi, ki vključuje uporabniško vlogo, želeno funkcionalnost in pričakovano korist. |
| I1.2 Stable, Unique Requirement Identifiers | 2           | Uporabniška zgodba v opisu nima posebej določenega enoličnega identifikatorja zahteve.                                      |
| I1.3 Explicit Template Declaration & Enforcement | 5           | Uporabljen je standardni vzorec uporabniške zgodbe.                                                                         |

#### I2 – Doslednost (Consistent)

| Kriterij (s slike) | Ocena (1–5) | Utemeljitev                                                                                                 |
|--------------------|-------------|-------------------------------------------------------------------------------------------------------------|
| I2.1 Standardized Terminology & Concept Definitions | 4           | Izrazi, povezani z recepti, sestavinami in številom porcij, so uporabljeni dosledno in so razumljivi.       |
| I2.2 Uniform Identifiers & Notation | 2           | Specifikacija ne določa enotnega načina označevanja zahtev in zapisa količin sestavin.                      |
| I2.3 Cross-Artifactual Alignment & Traceability | 5           | Uporabniška zgodba je jasno povezana s sprejemnimi kriteriji, implementacijskimi nalogami in GitHub Issues. |
| I2.4 Consistent Organizational Structure | 4           | Uporabniška zgodba ima jasno strukturo |

#### I3 – Razumljivost (Comprehensible)

| Kriterij (s slike) | Ocena (1–5) | Utemeljitev                                                                                   |
|--------------------|-------------|-----------------------------------------------------------------------------------------------|
| I3.1 Structured Document Organization | 4           | Uporabniška zgodba je kratka, logično oblikovana in enostavna za razumevanje.                 |
| I3.2 Cross-Document Context & Navigation | 4           | Specifikacija  vsebuje izrecnih povezav do povezanih dokumentov ali drugih projektnih zahtev. |
| I3.3 Comprehension Support | 5           | Osnovna funkcionalnost je razumljiva.                                                         |

### Zaključek

Na podlagi ocene po modelu EPIC ugotavljamo, da je naša uporabniška zgodba razmeroma jasna in razumljiva, predvsem glede osnovne funkcionalnosti in povezave med številom porcij ter količinami sestavin.

Najmočnejše področje predstavlja enovitost uporabniške zgodbe, saj se osredotoča na eno glavno funkcionalnost. Prav tako je uporabljena razumljiva terminologija in standardna struktura uporabniške zgodbe.

Kljub temu obstajajo možnosti za izboljšave, predvsem pri določanju merljivih sprejemnih kriterijev, opredelitvi podprtih merskih enot.

Na splošno uporabniška zgodba predstavlja dobro osnovo za implementacijo, vendar so potrebne dodatne podrobnosti, da bo specifikacija bolj natančna, dosledna in v celoti preverljiva.

Večino ugotovljenih pomanjkljivosti smo odpravili v nadaljevanju: merljive primere in robne primere smo zapisali v sprejemnih kriterijih AC-1 do AC-11 (npr. 200 g postane 400 g pri 8 porcijah, število porcij je omejeno na 1–50), omejitve (količina mora stati na začetku sestavine, enote se ne pretvarjajo) smo zapisali med znane omejitve, zahteve pa smo povezali z nalogami T1–T8 in GitHub Issues.
## 5. Naloge, ocene zahtevnosti in odgovorni Älani

Ocene so doloÄene z metodo planning poker (enota: story points, Fibonaccijeva lestvica).

| ID | Naloga | Odgovorni Älan | Ocena (SP) | GitHub Issue |
|----|--------|----------------|------------|--------------|
| T1 | Backend: polje `porcije`, privzeta vrednost in validacija | AnÄ‘ela PavloviÄ‡ | 2 SP       | https://github.com/jtrajkova11/AplikacijaRecepti/issues/40 |
| T2 | Backend: unit testi za Å¡tevilo porcij (`RecipePortionsTest`) | AnÄ‘ela PavloviÄ‡ | 3 SP       | https://github.com/jtrajkova11/AplikacijaRecepti/issues/41 |
| T3 | Frontend: funkcije za preraÄun koliÄin (`scaleIngredients.js`) | Jovana Trajkova | 3 SP       | https://github.com/jtrajkova11/AplikacijaRecepti/issues/42 |
| T4 | Frontend: unit testi preraÄuna (`npm test`) | Jovana Trajkova | 2 SP       | https://github.com/jtrajkova11/AplikacijaRecepti/issues/43 |
| T5 | Frontend: komponenta `IngredientList` s Å¡tevcem porcij | Niki Polanec | 3 SP       | https://github.com/jtrajkova11/AplikacijaRecepti/issues/44 |
| T6 | Frontend: polje "Å tevilo porcij" v obrazcu za recept | Niki Polanec | 2 SP       | https://github.com/jtrajkova11/AplikacijaRecepti/issues/45 |
| T7 | Frontend: slogi (tudi temni naÄin) in roÄno preverjanje AC-1 do AC-11 | Jovana Trajkova | 3 SP       | https://github.com/jtrajkova11/AplikacijaRecepti/issues/46 |
| T8 | Dokumentacija: `docs/scrum_v1.md`, EPIC ocena, README | AnÄ‘ela PavloviÄ‡ | 3 SP       | https://github.com/jtrajkova11/AplikacijaRecepti/issues/47 |

### Planning poker (glasovi Älanov)

| ID | Jovana | Niki | AnÄ‘ela | Dogovorjena ocena |
|----|--------|------|---------|-------------------|
| T1 | 4      | 3    | 4       | 4 SP              |
| T2 | 3      | 4    | 3       | 3 SP              |
| T3 | 3      | 3    | 3       | 3 SP              |
| T4 | 2      | 2    | 3       | 2 SP              |
| T5 | 2      | 3    | 3       | 3 SP              |
| T6 | 2      | 3    | 1       | 2 SP              |
| T7 | 4      | 3    | 3       | 3 SP              |
| T8 | 3      | 2    | 4       | 3 SP              |

## 6. Potek dela po Scrumu

- **Product Owner / Scrum Master: Jovana Trajkova** 
- **Tabla:** GitHub Project z stolpci Todo, In Progress (Doing) in Done; naloge se premikajo ob zaÄetku dela in po zakljuÄku.
- **Definition of Done:** koda je v veji `feature/...`, unit testi uspeÅ¡no teÄejo, roÄno so preverjeni ustrezni sprejemni kriteriji, Pull Request je pregledan in zdruÅ¾en v `main`, issue je zaprt.
- **Povezava commitov z issue-ji:** sporoÄila commitov vsebujejo Å¡tevilko issue-ja, npr. `Add porcije field to Recipe (#21)`.
## Dnevni sestanki (kratek zapis)

**Nedelja, 13. 12. 2026**
- **Kaj smo naredili:** Pregledali smo izbrano uporabniško zgodbo in določili glavne funkcionalnosti. Uporabniško zgodbo smo razdelili na manjše naloge in se dogovorili o prioritetah.
- **Kaj bomo:** Začeli bomo z implementacijo funkcionalnosti za spreminjanje števila porcij in preračunavanje količin sestavin.
- **Ovire:** Potrebno je bilo natančneje določiti način preračunavanja količin sestavin.

**Ponedeljek, 14. 12. 2026**
- **Kaj smo naredili:** Pregledali smo načrtovane naloge in začeli z implementacijo funkcionalnosti za prilagajanje količin sestavin glede na izbrano število porcij.
- **Kaj bomo:** Nadaljevali bomo z implementacijo in preverili pravilnost izračunov.
- **Ovire:** Pojavila so se vprašanja glede pravilnega prikaza količin pri različnih številih porcij.

**Torek, 15. 12. 2026**
- **Kaj smo naredili:** Nadaljevali smo z implementacijo, pregledali delovanje funkcionalnosti in pripravili testne primere za preverjanje preračunavanja sestavin.
- **Kaj bomo:** Izvedli bomo teste, odpravili morebitne napake in preverili, ali so izpolnjeni sprejemni kriteriji.
- **Ovire:** Preveriti je bilo treba tudi pravilnost preračunavanja pri povečanju in zmanjšanju števila porcij.

**Četrtek, 17. 12. 2026**
- **Kaj smo naredili:** Pregledali smo implementirano funkcionalnost, izvedli teste in preverili, ali deluje skladno s sprejemnimi kriteriji. Pregledali smo tudi opravljene naloge na GitHub agilni tabli.
- **Kaj bomo:** Pripravili bomo končno različico funkcionalnosti in dokumentacijo ter posodobili stanje vseh nalog.
- **Ovire:** Potrebno je bilo še preveriti vse scenarije uporabe in uskladiti končne spremembe.

---

## Sprint review

Na sprint review sestanku smo pregledali implementirano funkcionalnost prilagajanja količin sestavin glede na število porcij. Preverili smo, ali se količine sestavin samodejno preračunajo ob spremembi števila porcij.

Ugotovili smo, da je glavna funkcionalnost implementirana in da jo je mogoče preveriti s testnimi primeri. Pregledali smo tudi opravljene naloge in njihov status na GitHub agilni tabli.

## Sprint retrospektiva

**Kaj je šlo dobro:**
- Uspešno smo razdelili uporabniško zgodbo na manjše naloge.
- Člani ekipe so sodelovali pri načrtovanju in implementaciji.
- Uporabili smo metodo Planning Poker za ocenjevanje zahtevnosti nalog.
- Redno smo spremljali napredek na GitHub agilni tabli.
- Uspelo nam je implementirati glavno funkcionalnost.

**Kaj bi lahko izboljšali:**
- Bolje bi lahko razporedili naloge med člane ekipe.
- Že na začetku bi lahko natančneje določili vse robne primere.
- Testiranje bi lahko začeli prej, vzporedno z implementacijo.
- Komunikacijo in posodabljanje statusov nalog na GitHubu bi lahko izvajali še bolj redno.

**Sklep:** Sprint je bil uspešen, saj smo napredovali pri implementaciji izbrane uporabniške zgodbe in pridobili izkušnje s praktično uporabo Scrum metodologije.




