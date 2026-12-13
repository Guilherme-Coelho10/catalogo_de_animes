import { useEffect, useState } from 'react'
import { Link, useLocation, useNavigate, useParams } from 'react-router-dom'
import { coverImageUrl, deleteAnime, getAnime } from '../services/api'
import type { Anime } from '../types'

export function AnimeDetailsPage() {
  const { id } = useParams()
  const navigate = useNavigate()
  const location = useLocation()
  const [anime, setAnime] = useState<Anime | null>(null)
  const [error, setError] = useState('')
  const locationState: unknown = location.state
  const notice = typeof locationState === 'object'
    && locationState !== null
    && 'notice' in locationState
    && typeof locationState.notice === 'string'
    ? locationState.notice
    : ''

  useEffect(() => {
    if (!id) return
    getAnime(Number(id))
      .then(setAnime)
      .catch((reason) => setError(reason.message))
  }, [id])

  async function handleDelete() {
    if (!anime || !window.confirm(`Excluir "${anime.title}"?`)) return
    try {
      await deleteAnime(anime.id)
      navigate('/')
    } catch (reason) {
      setError(reason instanceof Error ? reason.message : 'Não foi possível excluir.')
    }
  }

  if (error) return <div className="alert error" role="alert">{error}</div>
  if (!anime) return <div className="loading">Carregando detalhes...</div>

  return (
    <article className="details-layout">
      <div className="details-cover">
        <img src={coverImageUrl(anime.coverUrl)} alt={`Capa de ${anime.title}`} />
      </div>
      <div className="details-info">
        {notice && <div className="alert success" role="status">{notice}</div>}
        <Link className="back-link" to="/">← Voltar ao catálogo</Link>
        <span className="eyebrow">{anime.releaseYear} · {anime.studio}</span>
        <h1>{anime.title}</h1>
        <div className="genre-list detail-genres">
          {anime.genres.map((genre) => <span className="genre-tag" key={genre.id}>{genre.name}</span>)}
        </div>
        <dl className="detail-facts">
          <div><dt>Episódios</dt><dd>{anime.episodes}</dd></div>
          <div><dt>Estúdio</dt><dd>{anime.studio}</dd></div>
          <div><dt>Ano</dt><dd>{anime.releaseYear}</dd></div>
        </dl>
        <h2>Sinopse</h2>
        <p className="synopsis">{anime.synopsis}</p>
        <div className="detail-actions">
          <Link className="primary-button" to={`/animes/${anime.id}/editar`}>Editar anime</Link>
          <button className="danger-button" type="button" onClick={handleDelete}>Excluir</button>
        </div>
      </div>
    </article>
  )
}
