export interface Genre {
  id: number
  name: string
}

export interface Anime {
  id: number
  title: string
  synopsis: string
  genres: Genre[]
  episodes: number
  releaseYear: number
  studio: string
  coverUrl: string
  createdAt: string
}

export interface AnimeRequest {
  title: string
  synopsis: string
  genreIds: number[]
  episodes: number
  releaseYear: number
  studio: string
}

export interface AnimeFilters {
  title?: string
  genreId?: number
  releaseYear?: number
  studio?: string
  episodes?: number
  status?: 'WATCHING' | 'PLANNING' | 'COMPLETED'
  favorite?: boolean
}

export type TrackingStatus = 'WATCHING' | 'PLANNING' | 'COMPLETED'

export interface TrackingRequest {
  status: TrackingStatus
  score: number | null
}

export interface TrackingRecord extends TrackingRequest {
  id: number
  animeId: number
  animeTitle: string
  updatedAt: string
}

export interface FavoriteRecord {
  id: number
  animeId: number
  animeTitle: string
  createdAt: string
}
