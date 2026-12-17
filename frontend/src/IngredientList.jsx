import { useState } from 'react'
import {
    MIN_SERVINGS,
    MAX_SERVINGS,
    SERVINGS_ERROR,
    parseServings,
    scaleIngredients,
} from './scaleIngredients'

// Seznam sestavin s števcem porcij. Količine se preračunajo samo za prikaz,
// shranjeni recept se ne spremeni (po osvežitvi strani so spet izvirne količine).
function IngredientList({ ingredients, baseServings }) {
    const [input, setInput] = useState(String(baseServings))
    const [servings, setServings] = useState(baseServings)

    const inputIsValid = parseServings(input).valid

    function handleChange(value) {
        setInput(value)

        const result = parseServings(value)
        if (result.valid) {
            setServings(result.value)
        }
        // pri neveljavnem vnosu ostanejo količine pri zadnji veljavni vrednosti
    }

    function step(delta) {
        const next = Math.min(MAX_SERVINGS, Math.max(MIN_SERVINGS, servings + delta))
        setServings(next)
        setInput(String(next))
    }

    function reset() {
        setServings(baseServings)
        setInput(String(baseServings))
    }

    const scaled = scaleIngredients(ingredients, baseServings, servings)

    return (
        <>
            <div className="servings-scaler">
                <span className="servings-label">Porcije</span>

                <button
                    type="button"
                    className="servings-button"
                    aria-label="Zmanjšaj število porcij"
                    onClick={() => step(-1)}
                    disabled={servings <= MIN_SERVINGS}
                >
                    −
                </button>

                <input
                    className="servings-input"
                    type="text"
                    inputMode="numeric"
                    aria-label="Število porcij"
                    value={input}
                    onChange={event => handleChange(event.target.value)}
                />

                <button
                    type="button"
                    className="servings-button"
                    aria-label="Povečaj število porcij"
                    onClick={() => step(1)}
                    disabled={servings >= MAX_SERVINGS}
                >
                    +
                </button>

                {servings !== baseServings && (
                    <button type="button" className="servings-reset" onClick={reset}>
                        Ponastavi ({baseServings})
                    </button>
                )}
            </div>

            {!inputIsValid && (
                <p className="servings-error" role="alert">{SERVINGS_ERROR}</p>
            )}

            <h4>Sestavine</h4>
            <ul>
                {scaled.map((ingredient, index) => (
                    <li key={index}>{ingredient}</li>
                ))}
            </ul>
        </>
    )
}

export default IngredientList
