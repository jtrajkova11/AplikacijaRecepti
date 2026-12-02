# Uporabniške zgodbe – nadgradnja skrbniškega upravljanja in temni način (vaja 8)

V dokumentu sta predstavljeni dve novi oziroma razširjeni funkcionalnosti, implementirani v okviru vaje 8.

Obstoječe uporabniške zgodbe US-01 do US-05 so opisane v dokumentu [Uporabniške zgodbe – vaja 6](user-stories.md). V tem dokumentu sta podrobneje predstavljeni nadgradnja skrbniškega upravljanja uporabnikov in nova funkcionalnost temnega načina prikaza.

---

## US-05 – Nadgradnja skrbniškega upravljanja uporabnikov

**Povezava do GitHub Issue:** [US-05 – Skrbniško moderiranje (#7)](https://github.com/jtrajkova11/AplikacijaRecepti/issues/7)

**Opis nadgradnje:**

V okviru vaje 8 je bilo skrbniško moderiranje razširjeno z možnostjo pregleda seznama registriranih uporabnikov in odstranjevanja njihovih uporabniških računov.

**Uporabniška zgodba:**

Kot administrator želim pregledovati registrirane uporabnike in odstranjevati njihove račune, da lahko upravljam uporabnike aplikacije in preprečujem zlorabe.

**Odgovorna oseba:** Jovana Trajkova

**Težavnost:** Srednja

**Prioriteta:** Visoka

### Kriteriji sprejemljivosti

**AC-05.6 – Pregled registriranih uporabnikov**

- Given: administrator je prijavljen v aplikacijo.
- When: odpre razdelek za upravljanje uporabnikov.
- Then: sistem prikaže seznam registriranih uporabnikov in njihove vloge.

**AC-05.7 – Uspešno brisanje uporabniškega računa**

- Given: administrator je prijavljen in v seznamu obstaja uporabnik, ki ga želi odstraniti.
- When: administrator potrdi brisanje uporabniškega računa.
- Then: sistem odstrani uporabniški račun, njegove priljubljene recepte in prijavne žetone.

**AC-05.8 – Preprečevanje brisanja lastnega računa**

- Given: administrator je prijavljen.
- When: poskuša odstraniti svoj uporabniški račun.
- Then: sistem zavrne zahtevo in prikaže ustrezno sporočilo.

**AC-05.9 – Preprečevanje dostopa običajnim uporabnikom**

- Given: uporabnik z vlogo USER je prijavljen.
- When: poskuša dostopati do funkcionalnosti za upravljanje uporabnikov.
- Then: sistem zavrne zahtevo in vrne odgovor HTTP 403.

**AC-05.10 – Brisanje neobstoječega uporabnika**

- Given: administrator je prijavljen.
- When: poskuša odstraniti uporabnika, ki ne obstaja.
- Then: sistem vrne odgovor HTTP 404.

### Podrobnosti implementacije

- V razredu `AdminController` sta dodani končni točki za pregled in brisanje uporabnikov.
- GET `/api/admin/users` vrne seznam registriranih uporabnikov.
- DELETE `/api/admin/users/{userId}` omogoča administratorju odstranitev izbranega uporabniškega računa.
- Dostop do obeh končnih točk je zaščiten s preverjanjem veljavnega prijavnega žetona in administratorske vloge.
- Sistem preprečuje, da bi administrator izbrisal svoj račun.
- Pred odstranitvijo uporabnika se izbrišejo njegovi priljubljeni recepti in prijavni žetoni.
- Recepti, ki jih je ustvaril odstranjeni uporabnik, ostanejo v aplikaciji, njihova povezava z uporabniškim računom pa se odstrani.
- V komponenti `App.jsx` je dodan prikaz seznama uporabnikov in možnost brisanja uporabniških računov.
- Funkcionalnost je povezana z obstoječim sistemom prijave in uporabniških vlog.

---

## US-06 – Temni način prikaza

**Povezava do GitHub Issue:** [Vaja 8: Implementacija temnega načina prikaza (#28)](https://github.com/jtrajkova11/AplikacijaRecepti/issues/28)

**Uporabniška zgodba:**

Kot uporabnik želim preklapljati med svetlim in temnim načinom prikaza aplikacije, da lahko aplikacijo uporabljam v načinu, ki mi bolj ustreza.

**Odgovorna oseba:** Jovana Trajkova

**Težavnost:** Lahka

**Prioriteta:** Nizka

### Kriteriji sprejemljivosti

**AC-06.1 – Preklop v temni način**

- Given: uporabnik uporablja aplikacijo v svetlem načinu.
- When: vklopi temni način.
- Then: aplikacija se prikaže v temni barvni shemi.

**AC-06.2 – Preklop nazaj v svetli način**

- Given: aplikacija je v temnem načinu.
- When: uporabnik izklopi temni način.
- Then: aplikacija se vrne v svetlo barvno shemo.

**AC-06.3 – Shranjevanje izbire**

- Given: uporabnik izbere način prikaza.
- When: osveži stran.
- Then: aplikacija ohrani nazadnje izbrani način.

**AC-06.4 – Privzeti način prikaza**

- Given: v brskalniku ni shranjene veljavne nastavitve.
- When: uporabnik odpre aplikacijo.
- Then: aplikacija se prikaže v svetlem načinu.

### Podrobnosti implementacije

- V komponenti `App.jsx` je dodana možnost preklapljanja med svetlim in temnim načinom prikaza.
- Za upravljanje izbranega načina se uporablja stanje komponente.
- Izbrani način prikaza se shrani v `localStorage`.
- Ob ponovnem odprtju ali osvežitvi strani se uporabi shranjena nastavitev.
- V datoteki `App.css` so dodani slogi za temni način prikaza.
- Barve ozadja, besedila, obrazcev, gumbov in drugih elementov aplikacije se prilagodijo izbranemu načinu.
- Funkcionalnost je na voljo tudi neprijavljenim uporabnikom.

---

## Povzetek implementacije

V okviru vaje 8 sta bili implementirani naslednji funkcionalnosti:

1. **US-05 – Nadgradnja skrbniškega upravljanja uporabnikov:** administrator lahko pregleda registrirane uporabnike in odstranjuje njihove uporabniške račune ob upoštevanju varnostnih pravil.
2. **US-06 – Temni način prikaza:** uporabnik lahko preklaplja med svetlim in temnim načinom, izbrana nastavitev pa se shrani tudi po osvežitvi strani.

Podrobnosti o prejšnjih uporabniških zgodbah US-01 do US-05 so na voljo v dokumentu za vajo 6.