#!/usr/bin/env bash
# Ustvari GitHub Project (tabla), Issue za zgodbo in 8 podnalog (sub-issues), vse doda na tablo
# in v docs/scrum_v1.md vpiše prave povezave ter ocene.
#
# PRED ZAGONOM:
#   1. gh auth login
#   2. gh auth refresh -s project        (dovoljenje za GitHub Projects)
#   3. izvedite planning poker in vpišite DOGOVORJENE ocene v ESTIMATES spodaj
#   4. vpišite GitHub uporabniška imena članov
# Zagon iz korena repozitorija (Git Bash):  bash scripts/scrum-setup.sh
set -euo pipefail

REPO="jtrajkova11/AplikacijaRecepti"
OWNER="jtrajkova11"
PROJECT_TITLE="Scrum – prilagoditev porcij (sprint 1)"
DOC="docs/scrum_v1.md"

JOVANA="jtrajkova11"
NIKI="CHANGE_ME_NIKI"
ANDJELA="CHANGE_ME_ANDJELA"

# Dogovorjene ocene (story points) po planning pokru: T1..T8
declare -A EST=( [T1]="" [T2]="" [T3]="" [T4]="" [T5]="" [T6]="" [T7]="" [T8]="" )

for k in T1 T2 T3 T4 T5 T6 T7 T8; do
  if [[ -z "${EST[$k]}" ]]; then
    echo "Vpišite oceno za $k (planning poker) v skripti in zaženite znova."; exit 1
  fi
done
for u in "$NIKI" "$ANDJELA"; do
  if [[ "$u" == CHANGE_ME* ]]; then echo "Vpišite GitHub uporabniška imena članov v skripti."; exit 1; fi
done

# ---- 1. Project (tabla) ----
PNUM=$(gh project create --owner "$OWNER" --title "$PROJECT_TITLE" --format json --jq '.number')
gh project link "$PNUM" --owner "$OWNER" --repo "$REPO" || true
PURL="https://github.com/users/$OWNER/projects/$PNUM"
echo "Project: $PURL"

add_to_project() { gh project item-add "$PNUM" --owner "$OWNER" --url "$1" >/dev/null; }

# ---- 2. Issue za zgodbo ----
TMP=$(mktemp)
awk '/<!-- STORY-START -->/{f=1;next} /<!-- STORY-END -->/{f=0} f' "$DOC" > "$TMP"
STORY_URL=$(gh issue create --repo "$REPO" --title "Scrum: Prilagoditev količin sestavin glede na število porcij" \
  --body-file "$TMP" --assignee "$JOVANA")
STORY_NUM=${STORY_URL##*/}
add_to_project "$STORY_URL"
echo "Zgodba: $STORY_URL"

issue_id() { gh api "repos/$REPO/issues/$1" --jq .id; }

declare -A URL
task() { # ključ naslov opis uporabnik
  local key="$1" title="$2" body="$3" user="$4"
  local full="$body

**Odgovorni član:** @$user
**Ocena zahtevnosti (planning poker):** ${EST[$key]} SP
**Nadrejena zgodba:** #$STORY_NUM

**Definition of Done:** koda v veji feature/*, testi uspešni, Pull Request pregledan in združen, issue zaprt."
  local url
  url=$(gh issue create --repo "$REPO" --title "$key: $title" --body "$full" --assignee "$user")
  gh api -X POST "repos/$REPO/issues/$STORY_NUM/sub_issues" -F sub_issue_id="$(issue_id "${url##*/}")" >/dev/null
  add_to_project "$url"
  URL[$key]="$url"
  echo "  $key -> $url"
}

task T1 "Backend: polje porcije, privzeta vrednost in validacija" "V Recipe dodaj polje porcije (Integer), v RecipeController pri POST/PUT privzeto 4 in zavrni vrednosti izven 1–50 s 400." "$ANDJELA"
task T2 "Backend: unit testi za število porcij" "Dodaj RecipePortionsTest (JUnit 5 + Mockito): privzeta vrednost, mejni vrednosti 1 in 50, neveljavne vrednosti, urejanje." "$ANDJELA"
task T3 "Frontend: funkcije za preračun količin" "Ustvari scaleIngredients.js: prepoznava količine (celo število, decimalno, ulomek, razpon), preračun, zapis z vejico, preverjanje vnosa porcij." "$JOVANA"
task T4 "Frontend: unit testi preračuna" "Ustvari scaleIngredients.test.js (node --test) in skripto npm test; pokrij AC-1 do AC-6." "$JOVANA"
task T5 "Frontend: komponenta IngredientList s števcem porcij" "Ustvari IngredientList.jsx: gumba + in −, polje za vnos, Ponastavi, sporočilo o napaki; uporabi jo na kartici recepta v App.jsx." "$NIKI"
task T6 "Frontend: polje Število porcij v obrazcu" "V obrazec za recept dodaj polje (privzeto 4), validacijo in pošiljanje porcije na backend; formatRecipe bere porcije (privzeto 4)." "$NIKI"
task T7 "Frontend: slogi in ročno preverjanje kriterijev" "Dodaj CSS za števec (tudi temni način) in ročno preveri AC-1 do AC-11; napake zabeleži v issue." "$JOVANA"
task T8 "Dokumentacija: scrum_v1.md, EPIC ocena in README" "Dopolni docs/scrum_v1.md (EPIC ocena, planning poker, zapisi sestankov) in dodaj povezavo v README." "$ANDJELA"

# ---- 3. Povezave in ocene v dokumentu ----
sed -i "s|PROJECT_URL|$PURL|g; s|ISSUE_URL_STORY|$STORY_URL|g" "$DOC"
for k in T1 T2 T3 T4 T5 T6 T7 T8; do
  sed -i "s|ISSUE_URL_$k|${URL[$k]}|g; s|EST_$k|${EST[$k]}|g" "$DOC"
done

rm -f "$TMP"
echo
echo "Končano. Odprite tablo: $PURL"
echo "V tablo dodajte pogled 'Board' (+ New view -> Board), da boste videli stolpce Todo / In Progress / Done."
echo "Nato commitajte dokument:  git add $DOC && git commit -m 'Scrum: povezave do issue-jev in ocene' && git push"
