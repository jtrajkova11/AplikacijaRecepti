// Zagon: npm test   (uporablja vgrajeni Node test runner, dodatni paketi niso potrebni)
import { test } from 'node:test'
import assert from 'node:assert/strict'

import {
    scaleIngredient,
    scaleIngredients,
    parseServings,
    parseAmount,
    formatAmount,
} from './scaleIngredients.js'

test('AC-1: podvojitev porcij podvoji količine', () => {
    const result = scaleIngredients(
        ['200 g moka', '2 jajci', '1/2 žlice soli', '250 ml mleka'],
        4,
        8
    )
    assert.deepEqual(result, ['400 g moka', '4 jajci', '1 žlice soli', '500 ml mleka'])
})

test('AC-2: zmanjšanje porcij zmanjša količine (decimalna vejica)', () => {
    const result = scaleIngredients(
        ['200 g moka', '2 jajci', '1/2 žlice soli', '250 ml mleka'],
        4,
        2
    )
    assert.deepEqual(result, ['100 g moka', '1 jajci', '0,25 žlice soli', '125 ml mleka'])
})

test('AC-3: povečanje za eno porcijo (4 -> 5) pomnoži z 1,25', () => {
    assert.equal(scaleIngredient('200 g moka', 4, 5), '250 g moka')
})

test('AC-4: sestavine brez količine ostanejo nespremenjene', () => {
    assert.equal(scaleIngredient('sol po okusu', 4, 8), 'sol po okusu')
    assert.equal(scaleIngredient('peteršilj', 4, 8), 'peteršilj')
    assert.equal(scaleIngredient('', 4, 8), '')
})

test('mešani ulomek, razpon in unicode ulomek', () => {
    assert.equal(scaleIngredient('1 1/2 žlice olja', 4, 8), '3 žlice olja')
    assert.equal(scaleIngredient('2-3 jajca', 2, 4), '4-6 jajca')
    assert.equal(scaleIngredient('½ čebule', 2, 4), '1 čebule')
    assert.equal(scaleIngredient('1.5 kg krompirja', 3, 6), '3 kg krompirja')
})

test('število, ki je del imena, se ne spremeni', () => {
    assert.equal(scaleIngredient('7up 1 l', 4, 8), '7up 1 l')
})

test('neveljaven ulomek z imenovalcem 0 ostane nespremenjen', () => {
    assert.equal(scaleIngredient('1/0 žlice', 4, 8), '1/0 žlice')
})

test('osnovno število porcij 0 -> besedilo nespremenjeno', () => {
    assert.equal(scaleIngredient('200 g moka', 0, 8), '200 g moka')
})

test('AC-6: vrnitev na osnovno število porcij vrne izvirne količine', () => {
    assert.equal(scaleIngredient('200 g moka', 4, 4), '200 g moka')
})

test('AC-5: preverjanje vnosa števila porcij', () => {
    assert.deepEqual(parseServings('8'), { valid: true, value: 8 })
    assert.deepEqual(parseServings(' 12 '), { valid: true, value: 12 })
    for (const bad of ['0', '-3', '2.5', '2,5', 'abc', '', '  ', '51', '1e2']) {
        assert.equal(parseServings(bad).valid, false, `vnos "${bad}" mora biti zavrnjen`)
    }
    assert.equal(parseServings('1').valid, true)
    assert.equal(parseServings('50').valid, true)
})

test('pomožne funkcije', () => {
    assert.equal(parseAmount('1/4'), 0.25)
    assert.equal(parseAmount('2 1/2'), 2.5)
    assert.equal(formatAmount(0.333333), '0,33')
    assert.equal(formatAmount(4), '4')
    assert.equal(formatAmount(1.5), '1,5')
})
