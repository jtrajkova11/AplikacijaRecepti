// Preračun količin sestavin glede na število porcij.
// Čiste funkcije brez odvisnosti od Reacta, zato jih je mogoče testirati z `npm test`.

export const MIN_SERVINGS = 1
export const MAX_SERVINGS = 50
export const DEFAULT_SERVINGS = 4

const UNICODE_FRACTIONS = {
    '½': 0.5,
    '¼': 0.25,
    '¾': 0.75,
    '⅓': 1 / 3,
    '⅔': 2 / 3,
    '⅛': 0.125,
}

// Ena količina: "1 1/2", "1/2", "1.5", "200", "½"
const AMOUNT = '(?:\\d+\\s+\\d+\\/\\d+|\\d+\\/\\d+|\\d+(?:\\.\\d+)?|[½¼¾⅓⅔⅛])'
// Količina ali razpon na začetku sestavine, npr. "2-3 jajca"
const LEADING_AMOUNT = new RegExp(`^(${AMOUNT})(?:\\s*([-–])\\s*(${AMOUNT}))?(?=\\s|$)`)

// Pretvori besedilo količine v število. Vrne null, če ga ni mogoče prebrati
// (npr. ulomek z imenovalcem 0).
export function parseAmount(text) {
    const value = text.trim()

    if (UNICODE_FRACTIONS[value] !== undefined) {
        return UNICODE_FRACTIONS[value]
    }

    const mixed = value.match(/^(\d+)\s+(\d+)\/(\d+)$/)
    if (mixed) {
        const denominator = Number(mixed[3])
        return denominator === 0 ? null : Number(mixed[1]) + Number(mixed[2]) / denominator
    }

    const fraction = value.match(/^(\d+)\/(\d+)$/)
    if (fraction) {
        const denominator = Number(fraction[2])
        return denominator === 0 ? null : Number(fraction[1]) / denominator
    }

    const number = Number(value)
    return Number.isFinite(number) ? number : null
}

// Zapiše število za prikaz: največ dve decimalki, decimalna vejica, brez končnih ničel.
export function formatAmount(value) {
    const rounded = Math.round(value * 100) / 100
    return String(rounded).replace('.', ',')
}

// Preračuna eno sestavino (npr. "200 g moka"). Sestavine brez količine
// na začetku (npr. "sol po okusu") ostanejo nespremenjene.
export function scaleIngredient(ingredient, baseServings, targetServings) {
    const match = ingredient.match(LEADING_AMOUNT)
    if (!match || !baseServings || baseServings <= 0) {
        return ingredient
    }

    const factor = targetServings / baseServings
    const first = parseAmount(match[1])
    const hasRange = match[3] !== undefined
    const second = hasRange ? parseAmount(match[3]) : null

    if (first === null || (hasRange && second === null)) {
        return ingredient
    }

    const rest = ingredient.slice(match[0].length)
    const scaled = hasRange
        ? `${formatAmount(first * factor)}${match[2]}${formatAmount(second * factor)}`
        : formatAmount(first * factor)

    return scaled + rest
}

export function scaleIngredients(ingredients, baseServings, targetServings) {
    return ingredients.map(ingredient => scaleIngredient(ingredient, baseServings, targetServings))
}

// Preveri vnos števila porcij (besedilo iz polja). Veljavno je celo število od 1 do 50.
export function parseServings(input) {
    const text = String(input).trim()

    if (!/^\d+$/.test(text)) {
        return { valid: false, value: null }
    }

    const value = Number(text)
    if (value < MIN_SERVINGS || value > MAX_SERVINGS) {
        return { valid: false, value: null }
    }

    return { valid: true, value }
}

export const SERVINGS_ERROR = `Število porcij mora biti celo število med ${MIN_SERVINGS} in ${MAX_SERVINGS}.`
