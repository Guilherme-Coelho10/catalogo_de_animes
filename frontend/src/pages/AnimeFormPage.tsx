import { useEffect, useState, type FormEvent } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import {
  ApiRequestError,
  coverImageUrl,
  createAnimeWithCover,
  createGenre,
  getAnime,
  getGenres,
  updateAnime,
  updateAnimeWithCover,
} from '../services/api'
import type { AnimeRequest, Genre } from '../types'

const emptyAnime: AnimeRequest = {
  title: '',
  synopsis: '',
  genreIds: [],
  episodes: 1,
  releaseYear: new Date().getFullYear(),
  studio: '',
}

export function AnimeFormPage() {
  const { id } = useParams()
  const navigate = useNavigate()
  const isEditing = Boolean(id)
  const [genres, setGenres] = useState<Genre[]>([])
  const [form, setForm] = useState<AnimeRequest>(emptyAnime)
  const [error, setError] = useState('')
  const [fieldErrors, setFieldErrors] = useState<Record<string, string>>({})
  const [saving, setSaving] = useState(false)
  const [newGenreName, setNewGenreName] = useState('')
  const [addingGenre, setAddingGenre] = useState(false)
  const [coverFile, setCoverFile] = useState<File | null>(null)
  const [currentCoverUrl, setCurrentCoverUrl] = useState('')
  const [coverPreviewUrl, setCoverPreviewUrl] = useState('')

  useEffect(() => {
    if (!coverFile) {
      setCoverPreviewUrl(currentCoverUrl ? coverImageUrl(currentCoverUrl) : '')
      return
    }

    const objectUrl = URL.createObjectURL(coverFile)
    setCoverPreviewUrl(objectUrl)
    return () => URL.revokeObjectURL(objectUrl)
  }, [coverFile, currentCoverUrl])

  useEffect(() => {
    getGenres().then(setGenres).catch((reason) => setError(reason.message))
    if (id) {
      getAnime(Number(id))
        .then((anime) => {
          setForm({
            title: anime.title,
            synopsis: anime.synopsis,
            genreIds: anime.genres.map((genre) => genre.id),
            episodes: anime.episodes,
            releaseYear: anime.releaseYear,
            studio: anime.studio,
          })
          setCurrentCoverUrl(anime.coverUrl)
        })
        .catch((reason) => setError(reason.message))
    }
  }, [id])

  function updateField(name: keyof AnimeRequest, value: string | number) {
    setForm((current) => ({ ...current, [name]: value }))
    setFieldErrors((current) => {
      const next = { ...current }
      delete next[name]
      return next
    })
  }

  function toggleGenre(genreId: number) {
    setForm((current) => ({
      ...current,
      genreIds: current.genreIds.includes(genreId)
        ? current.genreIds.filter((item) => item !== genreId)
        : [...current.genreIds, genreId],
    }))
    setFieldErrors((current) => {
      const next = { ...current }
      delete next.genreIds
      return next
    })
  }

  async function handleAddGenre() {
    const name = newGenreName.trim()
    if (!name) {
      setError('Informe o nome do gênero.')
      return
    }

    setAddingGenre(true)
    setError('')
    try {
      const createdGenre = await createGenre(name)
      setGenres((current) => [...current, createdGenre].sort((a, b) => a.name.localeCompare(b.name)))
      setForm((current) => ({
        ...current,
        genreIds: [...new Set([...current.genreIds, createdGenre.id])],
      }))
      setNewGenreName('')
    } catch (reason) {
      setError(reason instanceof Error ? reason.message : 'Não foi possível criar o gênero.')
    } finally {
      setAddingGenre(false)
    }
  }

  async function handleSubmit(event: FormEvent) {
    event.preventDefault()
    const errors: Record<string, string> = {}
    if (!form.title.trim()) errors.title = 'Informe o título.'
    if (!form.synopsis.trim()) errors.synopsis = 'Informe a sinopse.'
    if (form.genreIds.length === 0) errors.genreIds = 'Selecione pelo menos um gênero.'
    if (!Number.isInteger(form.episodes) || form.episodes < 1) errors.episodes = 'Informe pelo menos um episódio.'
    if (!Number.isInteger(form.releaseYear) || form.releaseYear < 1888 || form.releaseYear > 2100) {
      errors.releaseYear = 'Informe um ano entre 1888 e 2100.'
    }
    if (!form.studio.trim()) errors.studio = 'Informe o estúdio.'
    if (!coverFile && !currentCoverUrl) {
      errors.cover = 'Selecione uma imagem para a capa.'
    }
    if (Object.keys(errors).length > 0) {
      setFieldErrors(errors)
      setError('Revise os campos destacados antes de salvar.')
      return
    }

    setSaving(true)
    setError('')
    setFieldErrors({})
    try {
      const request = {
        ...form,
        title: form.title.trim(),
        synopsis: form.synopsis.trim(),
        studio: form.studio.trim(),
      }
      let saved
      if (isEditing) {
        saved = coverFile
          ? await updateAnimeWithCover(Number(id), request, coverFile)
          : await updateAnime(Number(id), request)
      } else {
        if (!coverFile) {
          throw new Error('Selecione uma imagem para a capa.')
        }
        saved = await createAnimeWithCover(request, coverFile)
      }
      navigate(`/animes/${saved.id}`, {
        state: { notice: isEditing ? 'Anime atualizado com sucesso.' : 'Anime cadastrado com sucesso.' },
      })
    } catch (reason) {
      if (reason instanceof ApiRequestError) {
        setError(reason.message)
        setFieldErrors(reason.validationErrors)
      } else {
        setError(reason instanceof Error ? reason.message : 'Não foi possível salvar.')
      }
    } finally {
      setSaving(false)
    }
  }

  return (
    <section className="form-page">
      <Link className="back-link" to={isEditing ? `/animes/${id}` : '/'}>← Voltar</Link>
      <div className="form-heading">
        <span className="eyebrow">{isEditing ? 'Atualizar cadastro' : 'Novo cadastro'}</span>
        <h1>{isEditing ? 'Editar anime' : 'Cadastrar anime'}</h1>
      </div>
      {error && <div className="alert error" role="alert">{error}</div>}
      <form className="anime-form" onSubmit={handleSubmit}>
        <label>Título
          <input required maxLength={150} value={form.title} aria-invalid={Boolean(fieldErrors.title)} onChange={(event) => updateField('title', event.target.value)} />
          {fieldErrors.title && <span className="field-error">{fieldErrors.title}</span>}
        </label>
        <label className="full-width">Sinopse
          <textarea required rows={5} value={form.synopsis} aria-invalid={Boolean(fieldErrors.synopsis)} onChange={(event) => updateField('synopsis', event.target.value)} />
          {fieldErrors.synopsis && <span className="field-error">{fieldErrors.synopsis}</span>}
        </label>

        <fieldset className="full-width">
          <legend>Gêneros (selecione pelo menos um)</legend>
          <div className="genre-options">
            {genres.map((genre) => (
              <label className="genre-option" key={genre.id}>
                <input type="checkbox" checked={form.genreIds.includes(genre.id)} onChange={() => toggleGenre(genre.id)} />
                {genre.name}
              </label>
            ))}
            {genres.length === 0 && <p className="genre-help">Ainda não há gêneros cadastrados. Crie o primeiro abaixo.</p>}
          </div>
          {fieldErrors.genreIds && <span className="field-error">{fieldErrors.genreIds}</span>}
          <div className="genre-create-row">
            <input
              aria-label="Nome do novo gênero"
              maxLength={50}
              placeholder="Novo gênero"
              value={newGenreName}
              onChange={(event) => setNewGenreName(event.target.value)}
              onKeyDown={(event) => {
                if (event.key === 'Enter') {
                  event.preventDefault()
                  void handleAddGenre()
                }
              }}
            />
            <button type="button" className="secondary-button" disabled={addingGenre} onClick={handleAddGenre}>
              {addingGenre ? 'Adicionando...' : 'Adicionar gênero'}
            </button>
          </div>
        </fieldset>

        <label>Número de episódios
          <input required type="number" min={1} step={1} value={form.episodes} aria-invalid={Boolean(fieldErrors.episodes)} onChange={(event) => updateField('episodes', Number(event.target.value))} />
          {fieldErrors.episodes && <span className="field-error">{fieldErrors.episodes}</span>}
        </label>
        <label>Ano de lançamento
          <input required type="number" min={1888} max={2100} step={1} value={form.releaseYear} aria-invalid={Boolean(fieldErrors.releaseYear)} onChange={(event) => updateField('releaseYear', Number(event.target.value))} />
          {fieldErrors.releaseYear && <span className="field-error">{fieldErrors.releaseYear}</span>}
        </label>
        <label>Estúdio
          <input required maxLength={100} value={form.studio} aria-invalid={Boolean(fieldErrors.studio)} onChange={(event) => updateField('studio', event.target.value)} />
          {fieldErrors.studio && <span className="field-error">{fieldErrors.studio}</span>}
        </label>
        <label className="full-width">Imagem da capa
          <input
            required={!currentCoverUrl && !coverFile}
            type="file"
            accept=".jpg,.jpeg,.png,.gif,image/jpeg,image/png,image/gif"
            aria-invalid={Boolean(fieldErrors.cover)}
            onChange={(event) => {
              const file = event.target.files?.[0] ?? null
              setFieldErrors((current) => {
                const next = { ...current }
                delete next.cover
                return next
              })
              if (!file) {
                setCoverFile(null)
                return
              }
              const acceptedTypes = ['image/jpeg', 'image/png', 'image/gif']
              if (!acceptedTypes.includes(file.type)) {
                setCoverFile(null)
                setFieldErrors((current) => ({ ...current, cover: 'Use uma imagem JPG, PNG ou GIF.' }))
                return
              }
              if (file.size > 5 * 1024 * 1024) {
                setCoverFile(null)
                setFieldErrors((current) => ({ ...current, cover: 'A imagem deve ter no máximo 5 MB.' }))
                return
              }
              setCoverFile(file)
            }}
          />
          <span className="field-hint">JPG, PNG ou GIF · até 5 MB{isEditing ? ' · opcional para manter a capa atual' : ''}</span>
          {fieldErrors.cover && <span className="field-error">{fieldErrors.cover}</span>}
          {coverPreviewUrl && (
            <img className="cover-preview" src={coverPreviewUrl} alt="Pré-visualização da capa" />
          )}
        </label>

        <div className="form-actions full-width">
          <Link className="secondary-button" to={isEditing ? `/animes/${id}` : '/'}>Cancelar</Link>
          <button className="primary-button" type="submit" disabled={saving}>{saving ? 'Salvando...' : 'Salvar anime'}</button>
        </div>
      </form>
    </section>
  )
}
