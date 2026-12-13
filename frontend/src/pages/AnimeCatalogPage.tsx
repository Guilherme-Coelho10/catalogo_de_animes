import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { AnimeCard } from '../components/AnimeCard'
import {
  addFavorite,
  addTracking,
  getAnimes,
  getFavorites,
  getGenres,
  getTracking,
  removeFavorite,
  removeTracking,
  updateTracking,
} from '../services/api'
import type { Anime, AnimeFilters, FavoriteRecord, Genre, TrackingRecord, TrackingRequest } from '../types'

export function AnimeCatalogPage() {
  const [animes, setAnimes] = useState<Anime[]>([])
  const [genres, setGenres] = useState<Genre[]>([])
  const [favorites, setFavorites] = useState<FavoriteRecord[]>([])
  const [tracking, setTracking] = useState<TrackingRecord[]>([])
  const [filters, setFilters] = useState<AnimeFilters>({})
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    Promise.all([getGenres(), getFavorites(), getTracking()])
      .then(([loadedGenres, loadedFavorites, loadedTracking]) => {
        setGenres(loadedGenres)
        setFavorites(loadedFavorites)
        setTracking(loadedTracking)
      })
      .catch((reason) => setError(reason.message))
  }, [])

  useEffect(() => {
    setLoading(true)
    setError('')
    let active = true
    const timeout = window.setTimeout(() => {
      getAnimes(filters)
        .then((loadedAnimes) => {
          if (active) setAnimes(loadedAnimes)
        })
        .catch((reason) => {
          if (active) setError(reason instanceof Error ? reason.message : 'Não foi possível carregar o catálogo.')
        })
        .finally(() => {
          if (active) setLoading(false)
        })
    }, 250)
    return () => {
      active = false
      window.clearTimeout(timeout)
    }
  }, [filters])

  function updateFilter(name: keyof AnimeFilters, value: string) {
    setFilters((current) => {
      if (!value) {
        const next = { ...current }
        delete next[name]
        return next
      }
      if (name === 'genreId' || name === 'releaseYear' || name === 'episodes') {
        return { ...current, [name]: Number(value) }
      }
      if (name === 'favorite') {
        return { ...current, favorite: value === 'true' }
      }
      return { ...current, [name]: value }
    })
  }

  async function toggleFavorite(animeId: number) {
    const isFavorite = favorites.some((favorite) => favorite.animeId === animeId)
    if (isFavorite) {
      await removeFavorite(animeId)
      setFavorites((current) => current.filter((favorite) => favorite.animeId !== animeId))
    } else {
      const favorite = await addFavorite(animeId)
      setFavorites((current) => [...current, favorite])
    }
  }

  async function saveTracking(animeId: number, request: TrackingRequest) {
    const existing = tracking.find((record) => record.animeId === animeId)
    const saved = existing
      ? await updateTracking(animeId, request)
      : await addTracking(animeId, request)
    setTracking((current) => [
      ...current.filter((record) => record.animeId !== animeId),
      saved,
    ])
  }

  async function deleteTracking(animeId: number) {
    await removeTracking(animeId)
    setTracking((current) => current.filter((record) => record.animeId !== animeId))
  }

  return (
    <section>
      <div className="page-heading">
        <div>
          <span className="eyebrow">Explore a coleção</span>
          <h1>Catálogo de Animes</h1>
        </div>
        <span className="result-count">{animes.length} resultado(s)</span>
      </div>

      <div className="filter-panel">
        <input
          className="search-input"
          type="search"
          placeholder="Pesquisar pelo título"
          value={filters.title ?? ''}
          onChange={(event) => updateFilter('title', event.target.value)}
        />
        <select value={filters.genreId ?? ''} onChange={(event) => updateFilter('genreId', event.target.value)}>
          <option value="">Todos os gêneros</option>
          {genres.map((genre) => <option value={genre.id} key={genre.id}>{genre.name}</option>)}
        </select>
        <input
          type="number"
          placeholder="Ano"
          value={filters.releaseYear ?? ''}
          onChange={(event) => updateFilter('releaseYear', event.target.value)}
        />
        <input
          type="search"
          placeholder="Estúdio"
          value={filters.studio ?? ''}
          onChange={(event) => updateFilter('studio', event.target.value)}
        />
        <input
          type="number"
          placeholder="Episódios"
          value={filters.episodes ?? ''}
          onChange={(event) => updateFilter('episodes', event.target.value)}
        />
        <select value={filters.status ?? ''} onChange={(event) => updateFilter('status', event.target.value)}>
          <option value="">Qualquer status</option>
          <option value="WATCHING">Assistindo</option>
          <option value="PLANNING">Quero assistir</option>
          <option value="COMPLETED">Concluído</option>
        </select>
        <select
          value={filters.favorite === undefined ? '' : String(filters.favorite)}
          onChange={(event) => updateFilter('favorite', event.target.value)}
        >
          <option value="">Todos os animes</option>
          <option value="true">Somente favoritos</option>
          <option value="false">Sem favoritos</option>
        </select>
        {Object.keys(filters).length > 0 && (
          <button className="clear-filters" type="button" onClick={() => setFilters({})}>
            Limpar filtros
          </button>
        )}
      </div>

      {error && <div className="alert error">{error}</div>}
      {loading ? (
        <div className="loading">Carregando animes...</div>
      ) : animes.length === 0 ? (
        <div className="empty-state">
          <h2>Nenhum anime encontrado</h2>
          <p>Altere os filtros ou cadastre um novo anime.</p>
          <Link className="primary-button" to="/animes/novo">Cadastrar anime</Link>
        </div>
      ) : (
        <div className="anime-grid">
          {animes.map((anime) => (
            <AnimeCard
              anime={anime}
              key={anime.id}
              favorite={favorites.some((favorite) => favorite.animeId === anime.id)}
              tracking={tracking.find((record) => record.animeId === anime.id)}
              onToggleFavorite={toggleFavorite}
              onSaveTracking={saveTracking}
              onRemoveTracking={deleteTracking}
            />
          ))}
        </div>
      )}
    </section>
  )
}
