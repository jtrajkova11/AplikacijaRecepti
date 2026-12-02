
import { useEffect, useState } from 'react'
import './App.css'

function formatRecipe(recipe) {
    return {
        id: recipe.id,
        name: recipe.ime,
        description: recipe.opis || '',
        ingredients: recipe.sestavine
            ? recipe.sestavine.split(',').map(item => item.trim())
            : [],
        prepTime: recipe.casPriprave,
        ownerUsername: recipe.user?.username || null
    }
}

function App() {
    const [recipes, setRecipes] = useState([])
    const [favoriteIds, setFavoriteIds] = useState(new Set())
    const [showFavorites, setShowFavorites] = useState(false)

    const [darkMode, setDarkMode] = useState(
        localStorage.getItem('darkMode') === 'true'
    )

    const [searchTerm, setSearchTerm] = useState('')
    const [sortBy, setSortBy] = useState('id')
    const [sortDirection, setSortDirection] = useState('asc')

    const [currentUser, setCurrentUser] = useState(
        localStorage.getItem('username')
    )
    const [token, setToken] = useState(
        localStorage.getItem('token')
    )
    const [userRole, setUserRole] = useState(
        localStorage.getItem('role')
    )

    const [users, setUsers] = useState([])
    const [showUsers, setShowUsers] = useState(false)
    const [usersMessage, setUsersMessage] = useState('')

    const [authMode, setAuthMode] = useState('login')
    const [username, setUsername] = useState('')
    const [password, setPassword] = useState('')
    const [authMessage, setAuthMessage] = useState('')

    const [name, setName] = useState('')
    const [description, setDescription] = useState('')
    const [ingredients, setIngredients] = useState('')
    const [prepTime, setPrepTime] = useState('')
    const [editingId, setEditingId] = useState(null)

    const isAdmin = userRole?.trim().toUpperCase() === 'ADMIN'

    useEffect(() => {
        localStorage.setItem('darkMode', String(darkMode))
    }, [darkMode])

    useEffect(() => {
        const params = new URLSearchParams({
            ime: searchTerm,
            sortBy,
            direction: sortDirection
        })

        fetch(`http://localhost:8080/api/recipes?${params}`)
            .then(response => {
                if (!response.ok) {
                    throw new Error('Error loading recipes.')
                }
                return response.json()
            })
            .then(data => {
                setRecipes(data.map(formatRecipe))
            })
            .catch(error => {
                console.error(error)
                alert('Receptov ni bilo mogoče naložiti. Preveri, ali backend deluje.')
            })
    }, [searchTerm, sortBy, sortDirection])

    useEffect(() => {
        if (!token) {
            setFavoriteIds(new Set())
            return
        }

        fetch('http://localhost:8080/api/favorites', {
            headers: {
                Authorization: `Bearer ${token}`
            }
        })
            .then(response => {
                if (!response.ok) {
                    throw new Error('Error loading favorites.')
                }
                return response.json()
            })
            .then(data => {
                setFavoriteIds(new Set(data.map(recipe => recipe.id)))
            })
            .catch(error => {
                console.error(error)
                setFavoriteIds(new Set())
            })
    }, [token])

    async function handleAuthSubmit(event) {
        event.preventDefault()
        setAuthMessage('')

        const endpoint = authMode === 'login' ? 'login' : 'register'

        try {
            const response = await fetch(
                `http://localhost:8080/api/auth/${endpoint}`,
                {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json'
                    },
                    body: JSON.stringify({ username, password })
                }
            )

            const data = await response.json()

            if (!response.ok) {
                throw new Error(data.message || 'Authentication failed')
            }

            if (authMode === 'login') {
                const role = String(data.role || '').trim().toUpperCase()

                if (!role) {
                    throw new Error('Backend did not return the user role.')
                }

                localStorage.setItem('token', data.token)
                localStorage.setItem('username', data.username)
                localStorage.setItem('role', role)

                setToken(data.token)
                setCurrentUser(data.username)
                setUserRole(role)
                setAuthMessage('Login successful')
            } else {
                setAuthMessage('Registration successful. You can now log in.')
                setAuthMode('login')
            }

            setUsername('')
            setPassword('')
        } catch (error) {
            setAuthMessage(error.message)
        }
    }

    async function handleLogout() {
        try {
            if (token) {
                const response = await fetch(
                    'http://localhost:8080/api/auth/logout',
                    {
                        method: 'POST',
                        headers: {
                            'Content-Type': 'application/json'
                        },
                        body: JSON.stringify({ token })
                    }
                )

                if (!response.ok) {
                    throw new Error('Logout failed')
                }
            }
        } catch (error) {
            console.error('Logout failed:', error)
        }

        localStorage.removeItem('token')
        localStorage.removeItem('username')
        localStorage.removeItem('role')

        setToken(null)
        setCurrentUser(null)
        setUserRole(null)
        setFavoriteIds(new Set())
        setShowFavorites(false)
        setUsers([])
        setShowUsers(false)
        setUsersMessage('')
        setAuthMessage('')
        setAuthMode('login')
        resetForm()
    }

    async function toggleFavorite(recipeId) {
        if (!token) {
            alert('Please log in to manage favorite recipes.')
            return
        }

        const isFavorite = favoriteIds.has(recipeId)

        try {
            const response = await fetch(
                `http://localhost:8080/api/favorites/${recipeId}`,
                {
                    method: isFavorite ? 'DELETE' : 'POST',
                    headers: {
                        Authorization: `Bearer ${token}`
                    }
                }
            )

            if (!response.ok) {
                throw new Error('Error updating favorites.')
            }

            setFavoriteIds(previousIds => {
                const updatedIds = new Set(previousIds)

                if (isFavorite) {
                    updatedIds.delete(recipeId)
                } else {
                    updatedIds.add(recipeId)
                }

                return updatedIds
            })
        } catch (error) {
            console.error(error)
            alert('Priljubljenih receptov ni bilo mogoče posodobiti.')
        }
    }

    async function handleSubmit(event) {
        event.preventDefault()

        if (!currentUser || !token) {
            alert('Please log in to add a recipe.')
            return
        }

        if (!name.trim() || !ingredients.trim() || !prepTime) {
            alert('Izpolni vsa obvezna polja.')
            return
        }

        const recipeData = {
            ime: name.trim(),
            opis: description.trim(),
            sestavine: ingredients
                .split(',')
                .map(item => item.trim())
                .filter(Boolean)
                .join(', '),
            casPriprave: Number(prepTime)
        }

        try {
            const response = editingId !== null
                ? await fetch(`http://localhost:8080/api/recipes/${editingId}`, {
                    method: 'PUT',
                    headers: {
                        'Content-Type': 'application/json',
                        Authorization: `Bearer ${token}`
                    },
                    body: JSON.stringify(recipeData)
                })
                : await fetch('http://localhost:8080/api/recipes', {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json',
                        Authorization: `Bearer ${token}`
                    },
                    body: JSON.stringify(recipeData)
                })

            if (!response.ok) {
                throw new Error('Error saving recipe.')
            }

            const savedRecipe = await response.json()

            const formattedRecipe = {
                ...formatRecipe(savedRecipe),
                ownerUsername: savedRecipe.user?.username || currentUser
            }

            if (editingId !== null) {
                setRecipes(previousRecipes =>
                    previousRecipes.map(recipe =>
                        recipe.id === editingId ? formattedRecipe : recipe
                    )
                )
            } else {
                setRecipes(previousRecipes => [...previousRecipes, formattedRecipe])
            }

            resetForm()
        } catch (error) {
            console.error(error)
            alert('Recepta ni bilo mogoče shraniti. Preveri backend.')
        }
    }

    function resetForm() {
        setName('')
        setDescription('')
        setIngredients('')
        setPrepTime('')
        setEditingId(null)
    }

    function editRecipe(recipe) {
        if (!currentUser || recipe.ownerUsername !== currentUser) {
            return
        }

        setEditingId(recipe.id)
        setName(recipe.name)
        setDescription(recipe.description)
        setIngredients(recipe.ingredients.join(', '))
        setPrepTime(String(recipe.prepTime))

        window.scrollTo({ top: 0, behavior: 'smooth' })
    }

    async function deleteRecipe(id) {
        if (!currentUser || !token) {
            return
        }

        const recipe = recipes.find(item => item.id === id)
        const isOwner = recipe?.ownerUsername === currentUser

        if (!recipe || (!isAdmin && !isOwner)) {
            return
        }

        if (!window.confirm('Ali res želiš izbrisati ta recept?')) {
            return
        }

        try {
            const response = await fetch(
                `http://localhost:8080/api/recipes/${id}`,
                {
                    method: 'DELETE',
                    headers: {
                        Authorization: `Bearer ${token}`
                    }
                }
            )

            if (!response.ok) {
                throw new Error('Error deleting recipe.')
            }

            setRecipes(previousRecipes =>
                previousRecipes.filter(recipe => recipe.id !== id)
            )

            setFavoriteIds(previousIds => {
                const updatedIds = new Set(previousIds)
                updatedIds.delete(id)
                return updatedIds
            })

            if (editingId === id) {
                resetForm()
            }
        } catch (error) {
            console.error(error)
            alert('Recepta ni bilo mogoče izbrisati iz baze.')
        }
    }

    async function loadUsers() {
        if (!token || !isAdmin) return

        try {
            const response = await fetch(
                'http://localhost:8080/api/admin/users',
                {
                    headers: {
                        Authorization: `Bearer ${token}`
                    }
                }
            )

            if (!response.ok) {
                throw new Error('Uporabnikov ni bilo mogoče naložiti.')
            }

            const data = await response.json()
            setUsers(data)
            setUsersMessage('')
        } catch (error) {
            console.error(error)
            setUsersMessage(error.message)
        }
    }

    async function toggleUsers() {
        if (showUsers) {
            setShowUsers(false)
            return
        }

        await loadUsers()
        setShowUsers(true)
    }

    async function deleteUser(userId, usernameToDelete) {
        if (!token || !isAdmin) return

        if (!window.confirm(
            `Ali res želiš izbrisati uporabnika ${usernameToDelete}?`
        )) {
            return
        }

        try {
            const response = await fetch(
                `http://localhost:8080/api/admin/users/${userId}`,
                {
                    method: 'DELETE',
                    headers: {
                        Authorization: `Bearer ${token}`
                    }
                }
            )

            if (!response.ok) {
                if (response.status === 400) {
                    throw new Error('Administrator ne more izbrisati svojega računa.')
                }

                if (response.status === 404) {
                    throw new Error('Uporabnik ne obstaja.')
                }

                if (response.status === 403) {
                    throw new Error('Za to dejanje nimaš dovoljenja.')
                }

                throw new Error('Uporabnika ni bilo mogoče izbrisati.')
            }

            setUsers(previousUsers =>
                previousUsers.filter(user => user.id !== userId)
            )

            alert('Uporabnik je bil uspešno izbrisan.')
        } catch (error) {
            console.error(error)
            alert(error.message)
        }
    }

    const displayedRecipes = showFavorites
        ? recipes.filter(recipe => favoriteIds.has(recipe.id))
        : recipes

    return (
        <main className={darkMode ? 'app dark-mode' : 'app'}>
            <header className="hero">
                <p className="eyebrow">TVOJA KUHINJA, TVOJI RECEPTI</p>
                <h1>Knjiga receptov</h1>
                <p className="subtitle">
                    Vsi tvoji najljubši okusi na enem mestu.
                </p>
            </header>

            <div className="user-info">
                {currentUser ? (
                    <>
                        <span>
                            Logged in as: {currentUser}
                            {isAdmin && ' (ADMIN)'}
                        </span>

                        <button className="secondary-button" onClick={handleLogout}>
                            Logout
                        </button>
                    </>
                ) : (
                    <>
                        <span>Browsing as a guest</span>
                        <button
                            className="secondary-button"
                            onClick={() => {
                                setAuthMode('login')
                                setAuthMessage('')
                                document.getElementById('auth-section')?.scrollIntoView({
                                    behavior: 'smooth'
                                })
                            }}
                        >
                            Login
                        </button>
                    </>
                )}

                <button
                    className="dark-mode-toggle"
                    type="button"
                    onClick={() => setDarkMode(previousMode => !previousMode)}
                    aria-pressed={darkMode}
                >
                    {darkMode ? '☀ Light mode' : '☾ Dark mode'}
                </button>
            </div>

            {isAdmin && (
                <section className="admin-section">
                    <div className="section-heading admin-heading">
                        <div>
                            <p className="eyebrow">ADMINISTRACIJA</p>
                            <h2>Upravljanje uporabnikov</h2>
                        </div>
                    </div>

                    <button
                        className="primary-button"
                        type="button"
                        onClick={toggleUsers}
                    >
                        {showUsers ? 'Skrij uporabnike' : 'Prikaži uporabnike'}
                    </button>

                    {showUsers && (
                        <div className="users-list">
                            {usersMessage && <p>{usersMessage}</p>}

                            {!usersMessage && users.length === 0 && (
                                <p>Ni uporabnikov za prikaz.</p>
                            )}

                            {users.map(user => (
                                <div className="user-card" key={user.id}>
                                    <div>
                                        <strong>{user.username}</strong>
                                        <p>Vloga: {user.role}</p>
                                    </div>

                                    {user.id !== Number(
                                        users.find(item => item.username === currentUser)?.id
                                    ) && user.role !== 'ADMIN' && (
                                        <button
                                            className="delete-button"
                                            type="button"
                                            onClick={() =>
                                                deleteUser(user.id, user.username)
                                            }
                                        >
                                            Izbriši
                                        </button>
                                    )}
                                </div>
                            ))}
                        </div>
                    )}
                </section>
            )}

            {!currentUser && (
                <section className="auth-section" id="auth-section">
                    <h2>{authMode === 'login' ? 'Login' : 'Register'}</h2>

                    <form onSubmit={handleAuthSubmit}>
                        <div className="control-group">
                            <label htmlFor="username">Username</label>
                            <input
                                id="username"
                                type="text"
                                value={username}
                                onChange={event => setUsername(event.target.value)}
                                placeholder="Enter your username"
                                required
                            />
                        </div>

                        <div className="control-group">
                            <label htmlFor="password">Password</label>
                            <input
                                id="password"
                                type="password"
                                value={password}
                                onChange={event => setPassword(event.target.value)}
                                placeholder="Enter your password"
                                required
                            />
                        </div>

                        <button className="primary-button" type="submit">
                            {authMode === 'login' ? 'Login' : 'Register'}
                        </button>
                    </form>

                    {authMessage && <p>{authMessage}</p>}

                    <button
                        className="secondary-button"
                        type="button"
                        onClick={() => {
                            setAuthMode(authMode === 'login' ? 'register' : 'login')
                            setAuthMessage('')
                        }}
                    >
                        {authMode === 'login'
                            ? 'Create an account'
                            : 'Already have an account? Login'}
                    </button>
                </section>
            )}

            {currentUser && (
                <section className="recipe-form-section">
                    <div className="section-heading">
                        <div>
                            <p className="eyebrow">USTVARI NEKAJ DOBREGA</p>
                            <h2>{editingId !== null ? 'Uredi recept' : 'Dodaj nov recept'}</h2>
                        </div>
                        <span className="heading-icon">✎</span>
                    </div>

                    <form onSubmit={handleSubmit} className="recipe-form">
                        <div className="control-group">
                            <label htmlFor="name">Ime recepta *</label>
                            <input
                                id="name"
                                value={name}
                                onChange={event => setName(event.target.value)}
                                placeholder="Npr. Domača testeninska solata"
                                required
                            />
                        </div>

                        <div className="control-group">
                            <label htmlFor="prepTime">Čas priprave (v minutah) *</label>
                            <input
                                id="prepTime"
                                type="number"
                                min="1"
                                value={prepTime}
                                onChange={event => setPrepTime(event.target.value)}
                                placeholder="Npr. 30"
                                required
                            />
                        </div>

                        <div className="control-group full-width">
                            <label htmlFor="description">Opis</label>
                            <textarea
                                id="description"
                                value={description}
                                onChange={event => setDescription(event.target.value)}
                                placeholder="Na kratko opiši svojo jed ..."
                                rows="3"
                            />
                        </div>

                        <div className="control-group full-width">
                            <label htmlFor="ingredients">
                                Sestavine * (ločene z vejico)
                            </label>
                            <textarea
                                id="ingredients"
                                value={ingredients}
                                onChange={event => setIngredients(event.target.value)}
                                placeholder="Testenine, paradižnik, olivno olje ..."
                                rows="3"
                                required
                            />
                        </div>

                        <div className="form-actions full-width">
                            <button className="primary-button" type="submit">
                                {editingId !== null ? 'Shrani spremembe' : '+ Dodaj recept'}
                            </button>

                            {editingId !== null && (
                                <button
                                    className="secondary-button"
                                    type="button"
                                    onClick={resetForm}
                                >
                                    Prekliči
                                </button>
                            )}
                        </div>
                    </form>
                </section>
            )}

            <section className="recipes-section">
                <div className="section-heading">
                    <div>
                        <p className="eyebrow">TVOJA ZBIRKA</p>
                        <h2>
                            {showFavorites ? 'Priljubljeni recepti' : 'Recepti'}{' '}
                            <span className="count">{displayedRecipes.length}</span>
                        </h2>
                    </div>
                    <span className="heading-icon">
                        {showFavorites ? '♥' : '♡'}
                    </span>
                </div>

                {currentUser && (
                    <div className="recipe-view-controls">
                        <button
                            className="secondary-button"
                            onClick={() => setShowFavorites(false)}
                            disabled={!showFavorites}
                        >
                            Vsi recepti
                        </button>

                        <button
                            className="secondary-button"
                            onClick={() => setShowFavorites(true)}
                            disabled={showFavorites}
                        >
                            ♥ Priljubljeni ({favoriteIds.size})
                        </button>
                    </div>
                )}

                <div className="recipe-controls">
                    <div className="control-group search-control">
                        <label htmlFor="search">Išči recepte</label>
                        <input
                            id="search"
                            type="text"
                            value={searchTerm}
                            onChange={event => setSearchTerm(event.target.value)}
                            placeholder="Vnesi ime recepta ..."
                        />
                    </div>

                    <div className="control-group">
                        <label htmlFor="sortBy">Razvrsti po</label>
                        <select
                            id="sortBy"
                            value={sortBy}
                            onChange={event => setSortBy(event.target.value)}
                        >
                            <option value="id">Privzeto</option>
                            <option value="ime">Ime recepta</option>
                            <option value="casPriprave">Čas priprave</option>
                        </select>
                    </div>

                    <div className="control-group">
                        <label htmlFor="sortDirection">Vrstni red</label>
                        <select
                            id="sortDirection"
                            value={sortDirection}
                            onChange={event => setSortDirection(event.target.value)}
                        >
                            <option value="asc">Naraščajoče</option>
                            <option value="desc">Padajoče</option>
                        </select>
                    </div>
                </div>

                {displayedRecipes.length === 0 ? (
                    <div className="empty-state">
                        <h3>
                            {showFavorites
                                ? 'Še nimaš priljubljenih receptov'
                                : 'Za zdaj še ni receptov'}
                        </h3>
                        <p>
                            {showFavorites
                                ? 'Pritisni ♡ na receptu, da ga dodaš med priljubljene.'
                                : 'Dodaj svoj prvi recept in začni ustvarjati svojo zbirko.'}
                        </p>
                    </div>
                ) : (
                    <div className="recipe-grid">
                        {displayedRecipes.map(recipe => {
                            const isOwner = recipe.ownerUsername === currentUser
                            const canDelete = isAdmin || isOwner

                            return (
                                <article className="recipe-card" key={recipe.id}>
                                    <div className="card-top">
                                        <span className="food-icon">🍽️</span>
                                        <span className="time">
                                            ◷ {recipe.prepTime} min
                                        </span>
                                    </div>

                                    <h3>{recipe.name}</h3>

                                    {recipe.description && <p>{recipe.description}</p>}

                                    <h4>Sestavine</h4>
                                    <ul>
                                        {recipe.ingredients.map((ingredient, index) => (
                                            <li key={index}>{ingredient}</li>
                                        ))}
                                    </ul>

                                    {currentUser && (
                                        <div className="card-actions">
                                            <button
                                                className="favorite-button"
                                                onClick={() => toggleFavorite(recipe.id)}
                                                aria-label={
                                                    favoriteIds.has(recipe.id)
                                                        ? 'Odstrani iz priljubljenih'
                                                        : 'Dodaj med priljubljene'
                                                }
                                            >
                                                {favoriteIds.has(recipe.id) ? '♥' : '♡'}
                                            </button>

                                            {isOwner && (
                                                <button
                                                    className="secondary-button"
                                                    onClick={() => editRecipe(recipe)}
                                                >
                                                    Uredi
                                                </button>
                                            )}

                                            {canDelete && (
                                                <button
                                                    className="delete-button"
                                                    onClick={() => deleteRecipe(recipe.id)}
                                                >
                                                    Izbriši
                                                </button>
                                            )}
                                        </div>
                                    )}
                                </article>
                            )
                        })}
                    </div>
                )}
            </section>

            <footer>Pripravljeno z ljubeznijo do dobre hrane ♡</footer>
        </main>
    )
}

export default App
