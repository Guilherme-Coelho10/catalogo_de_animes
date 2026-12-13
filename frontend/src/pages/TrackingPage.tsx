import { useEffect, useState } from 'react'
import { AnimeCard } from '../components/AnimeCard'
import {
  addFavorite,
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
  TrackingStatus,
} from '../types'

const statuses: { value: TrackingStatus; label: string }[] = [
  { value: 'WATCHING', label: 'Assistindo' },
  { value: 'PLANNING', label: 'Quero assistir' },
  { value: 'COMPLETED', label: 'Concluído' },
]

export function TrackingPage() {
  const [animes, setAnimes] = useState<Anime[]>([])
  const [favorites, setFavorites] = useState<FavoriteRecord[]>([])
  const [tracking, setTracking] = useState<TrackingRecord[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    Promise.all([getAnimes(), getFavorites(), getTracking()])
      .then(([loadedAnimes, loadedFavorites, loadedTracking]) => {
        setAnimes(loadedAnimes)
        setFavorites(loadedFavorites)
        setTracking(loadedTracking)
      })
      .catch((reason) => setError(reason.message))
      .finally(() => setLoading(false))
  }, [])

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

  function animeFor(record: TrackingRecord) {
    return animes.find((anime) => anime.id === record.animeId)
  }

  return (
    <section>
      <div className="page-heading">
        <div>
          <span className="eyebrow">Minha biblioteca</span>
          <h1>Meus Animes</h1>
        </div>
        <span className="result-count">{tracking.length} acompanhado(s)</span>
      </div>
      {error && <div className="alert error" role="alert">{error}</div>}
      {loading ? (
        <div className="loading">Carregando sua biblioteca...</div>
      ) : tracking.length === 0 ? (
        <div className="empty-state">
          <h2>Você ainda não acompanha nenhum anime</h2>
          <p>Adicione um anime à sua lista pelo catálogo.</p>
        </div>
      ) : (
        <div className="tracking-sections">
          {statuses.map(({ value, label }) => {
            const records = tracking.filter((record) => record.status === value)
            return (
              <section className="tracking-section" key={value}>
                <div className="tracking-heading">
                  <h2><span className={`status-dot ${value.toLowerCase()}`} />{label}</h2>
                  <span>{records.length}</span>
                </div>
                {records.length > 0 ? (
                  <div className="anime-grid">
                    {records.map((record) => {
                      const anime = animeFor(record)
                      return anime ? (
                        <AnimeCard
                          anime={anime}
                          key={record.id}
                          favorite={favorites.some((favorite) => favorite.animeId === anime.id)}
                          tracking={record}
                          onToggleFavorite={toggleFavorite}
                          onSaveTracking={saveTracking}
                          onRemoveTracking={deleteTracking}
                        />
                      ) : null
                    })}
                  </div>
                ) : (
                  <p className="status-empty">Nenhum anime nesta lista.</p>
                )}
              </section>
            )
          })}
        </div>
      )}
    </section>
  )
}
