import type {
  Anime,
  AnimeRequest,
  AnimeFilters,
  FavoriteRecord,
  Genre,
  TrackingRecord,
  TrackingRequest,
} from '../types'

const API_URL = import.meta.env.VITE_API_URL ?? 'http://localhost:8080/api'

export class ApiRequestError extends Error {
  readonly status: number
  readonly validationErrors: Record<string, string>

  constructor(
    message: string,
    status: number,
    validationErrors: Record<string, string> = {},
  ) {
    super(message)
    this.name = 'ApiRequestError'
    this.status = status
    this.validationErrors = validationErrors
  }
}

async function request<T>(path: string, options?: RequestInit): Promise<T> {
  const isMultipart = options?.body instanceof FormData
  const response = await fetch(`${API_URL}${path}`, {
    ...options,
    headers: isMultipart
      ? options?.headers
      : {
          'Content-Type': 'application/json',
          ...options?.headers,
        },
  })

  if (!response.ok) {
    let message = 'Não foi possível concluir a operação.'
    let validationErrors: Record<string, string> = {}
    try {
      const body = await response.json()
      message = body.message ?? message
      validationErrors = body.validationErrors ?? {}
    } catch {
      message = `${message} (HTTP ${response.status})`
    }
    throw new ApiRequestError(message, response.status, validationErrors)
  }

  if (response.status === 204) {
    return undefined as T
  }
  return response.json() as Promise<T>
}

export function getAnimes(filters: AnimeFilters = {}) {
  const params = new URLSearchParams()
  if (filters.title) params.set('title', filters.title)
  if (filters.genreId) params.set('genreId', String(filters.genreId))
  if (filters.releaseYear) params.set('releaseYear', String(filters.releaseYear))
  if (filters.studio) params.set('studio', filters.studio)
  if (filters.episodes) params.set('episodes', String(filters.episodes))
  if (filters.status) params.set('status', filters.status)
  if (filters.favorite !== undefined) params.set('favorite', String(filters.favorite))
  const query = params.toString()
  return request<Anime[]>(`/animes${query ? `?${query}` : ''}`)
}

export function getAnime(id: number) {
  return request<Anime>(`/animes/${id}`)
}

export function createAnime(anime: AnimeRequest) {
  return request<Anime>('/animes', {
    method: 'POST',
    body: JSON.stringify(anime),
  })
}

export function createAnimeWithCover(anime: AnimeRequest, cover: File) {
  const body = new FormData()
  body.append('anime', new Blob([JSON.stringify(anime)], { type: 'application/json' }))
  body.append('cover', cover)
  return request<Anime>('/animes', {
    method: 'POST',
    body,
  })
}

export function updateAnime(id: number, anime: AnimeRequest) {
  return request<Anime>(`/animes/${id}`, {
    method: 'PUT',
    body: JSON.stringify(anime),
  })
}

export function updateAnimeWithCover(id: number, anime: AnimeRequest, cover: File) {
  const body = new FormData()
  body.append('anime', new Blob([JSON.stringify(anime)], { type: 'application/json' }))
  body.append('cover', cover)
  return request<Anime>(`/animes/${id}`, {
    method: 'PUT',
    body,
  })
}

export function coverImageUrl(coverUrl: string) {
  if (/^https?:\/\//i.test(coverUrl)) return coverUrl
  return new URL(coverUrl, `${API_URL}/`).toString()
}

export function deleteAnime(id: number) {
  return request<void>(`/animes/${id}`, { method: 'DELETE' })
}

export function getGenres() {
  return request<Genre[]>('/genres')
}

export function createGenre(name: string) {
  return request<Genre>('/genres', {
    method: 'POST',
    body: JSON.stringify({ name }),
  })
}

export function getFavorites() {
  return request<FavoriteRecord[]>('/favorites')
}

export function addFavorite(animeId: number) {
  return request<FavoriteRecord>(`/animes/${animeId}/favorite`, { method: 'POST' })
}

export function removeFavorite(animeId: number) {
  return request<void>(`/animes/${animeId}/favorite`, { method: 'DELETE' })
}

export function getTracking() {
  return request<TrackingRecord[]>('/tracking')
}

export function addTracking(animeId: number, tracking: TrackingRequest) {
  return request<TrackingRecord>(`/tracking/anime/${animeId}`, {
    method: 'POST',
    body: JSON.stringify(tracking),
  })
}

export function updateTracking(animeId: number, tracking: TrackingRequest) {
  return request<TrackingRecord>(`/tracking/anime/${animeId}`, {
    method: 'PUT',
    body: JSON.stringify(tracking),
  })
}

export function removeTracking(animeId: number) {
  return request<void>(`/tracking/anime/${animeId}`, { method: 'DELETE' })
}
