import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { coverImageUrl } from '../services/api'
import type { Anime, TrackingRecord, TrackingRequest, TrackingStatus } from '../types'

interface AnimeCardProps {
  anime: Anime
  favorite?: boolean
  tracking?: TrackingRecord
  onToggleFavorite?: (animeId: number) => Promise<void>
  onSaveTracking?: (animeId: number, tracking: TrackingRequest) => Promise<void>
  onRemoveTracking?: (animeId: number) => Promise<void>
}

const statusLabels: Record<TrackingStatus, string> = {
  WATCHING: 'Assistindo',
  PLANNING: 'Quero assistir',
  COMPLETED: 'Concluído',
}

export function AnimeCard({
  anime,
  favorite = false,
  tracking,
  onToggleFavorite,
  onSaveTracking,
  onRemoveTracking,
}: AnimeCardProps) {
  const [status, setStatus] = useState<TrackingStatus>(tracking?.status ?? 'PLANNING')
  const [score, setScore] = useState(tracking?.score?.toString() ?? '')
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')

  function isTrackingStatus(value: string): value is TrackingStatus {
    return value === 'WATCHING' || value === 'PLANNING' || value === 'COMPLETED'
  }

  useEffect(() => {
    setStatus(tracking?.status ?? 'PLANNING')
    setScore(tracking?.score?.toString() ?? '')
  }, [tracking])

  async function perform(action: () => Promise<void>, successMessage: string) {
    setBusy(true)
    setError('')
    setNotice('')
    try {
      await action()
      setNotice(successMessage)
    } catch (reason) {
      setError(reason instanceof Error ? reason.message : 'Não foi possível concluir a operação.')
    } finally {
      setBusy(false)
    }
  }

  function saveTracking() {
    if (!onSaveTracking) return
    const parsedScore = score === '' ? null : Number(score)
    if (parsedScore !== null && (!Number.isInteger(parsedScore) || parsedScore < 0 || parsedScore > 10)) {
      setError('A nota deve ser um número inteiro entre 0 e 10.')
      setNotice('')
      return
    }

    void perform(
      () => onSaveTracking(anime.id, { status, score: parsedScore }),
      tracking ? 'Acompanhamento atualizado.' : 'Adicionado a Meus Animes.',
    )
  }

  function confirmRemoveTracking() {
    if (!onRemoveTracking || !window.confirm(`Remover "${anime.title}" de Meus Animes?`)) return
    void perform(() => onRemoveTracking(anime.id), 'Removido de Meus Animes.')
  }

  return (
    <article className="anime-card">
      <Link className="card-cover" to={`/animes/${anime.id}`} aria-label={`Ver detalhes de ${anime.title}`}>
        {anime.coverUrl ? (
          <img src={coverImageUrl(anime.coverUrl)} alt={`Capa de ${anime.title}`} />
        ) : (
          <div className="cover-placeholder">{anime.title}</div>
        )}
        <span className="year-badge">{anime.releaseYear}</span>
      </Link>
      <div className="card-body">
        <Link className="card-title" to={`/animes/${anime.id}`}>{anime.title}</Link>
        <div className="genre-list">
          {anime.genres.map((genre) => (
            <span className="genre-tag" key={genre.id}>{genre.name}</span>
          ))}
        </div>
        <p className="card-meta">{anime.episodes} episódios · {anime.studio}</p>
        {(onToggleFavorite || onSaveTracking) && (
          <div className="card-actions">
            {onToggleFavorite && (
              <button
                className={`favorite-button${favorite ? ' selected' : ''}`}
                type="button"
                aria-pressed={favorite}
                disabled={busy}
                onClick={() => void perform(
                  () => onToggleFavorite(anime.id),
                  favorite ? 'Removido dos favoritos.' : 'Adicionado aos favoritos.',
                )}
              >
                {favorite ? '♥ Favorito' : '♡ Favoritar'}
              </button>
            )}
            {onSaveTracking && (
              <div className="tracking-controls">
                <select
                  aria-label={`Status de ${anime.title}`}
                  value={status}
                  disabled={busy}
                  onChange={(event) => {
                    if (isTrackingStatus(event.target.value)) setStatus(event.target.value)
                  }}
                >
                  {Object.entries(statusLabels).map(([value, label]) => (
                    <option value={value} key={value}>{label}</option>
                  ))}
                </select>
                <input
                  aria-label={`Nota de ${anime.title}`}
                  type="number"
                  min={0}
                  max={10}
                  step={1}
                  placeholder="Nota"
                  value={score}
                  disabled={busy}
                  onChange={(event) => setScore(event.target.value)}
                />
                <button
                  className="tracking-save"
                  type="button"
                  disabled={busy}
                  onClick={saveTracking}
                >
                  {tracking ? 'Salvar' : 'Acompanhar'}
                </button>
                {tracking && onRemoveTracking && (
                  <button
                    className="tracking-remove"
                    type="button"
                    disabled={busy}
                    onClick={confirmRemoveTracking}
                  >
                    Remover
                  </button>
                )}
              </div>
            )}
            {error && <p className="card-action-error" role="alert">{error}</p>}
            {notice && <p className="card-action-notice" role="status">{notice}</p>}
          </div>
        )}
      </div>
    </article>
  )
}
