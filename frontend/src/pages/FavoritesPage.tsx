import { useEffect, useState } from 'react'
import { AnimeCard } from '../components/AnimeCard'
import {
  addTracking,
  getAnimes,
  getFavorites,
  getTracking,
  removeFavorite,
  removeTracking,
  updateTracking,
} from '../services/api'
import type {
  Anime,
  FavoriteRecord,
  TrackingRecord,
  TrackingRequest,
} from '../types'

export function FavoritesPage() {
  const [animes, setAnimes] = useState<Anime[]>([])
  const [favorites, setFavorites] = useState<FavoriteRecord[]>([])
  const [tracking, setTracking] = useState<TrackingRecord[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    Promise.all([getAnimes({ favorite: true }), getFavorites(), getTracking()])
      .then(([loadedAnimes, loadedFavorites, loadedTracking]) => {
        setAnimes(loadedAnimes)
        setFavorites(loadedFavorites)
        setTracking(loadedTracking)
      })
      .catch((reason) => setError(reason.message))
      .finally(() => setLoading(false))
  }, [])

  async function toggleFavorite(animeId: number) {
    await removeFavorite(animeId)
    setFavorites((current) => current.filter((favorite) => favorite.animeId !== animeId))
    setAnimes((current) => current.filter((anime) => anime.id !== animeId))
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
          <span className="eyebrow">Sua coleção</span>
          <h1>Favoritos</h1>
        </div>
        <span className="result-count">{animes.length} anime(s)</span>
      </div>
      {error && <div className="alert error" role="alert">{error}</div>}
      {loading ? (
        <div className="loading">Carregando favoritos...</div>
      ) : animes.length === 0 ? (
        <div className="empty-state">
          <h2>Sua lista de favoritos está vazia</h2>
          <p>Adicione animes aos favoritos pelo catálogo.</p>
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
