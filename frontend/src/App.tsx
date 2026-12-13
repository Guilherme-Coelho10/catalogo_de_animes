import { Navigate, Route, Routes } from 'react-router-dom'
import './App.css'
import { Navbar } from './components/Navbar'
import { AnimeCatalogPage } from './pages/AnimeCatalogPage'
import { AnimeDetailsPage } from './pages/AnimeDetailsPage'
import { AnimeFormPage } from './pages/AnimeFormPage'
import { FavoritesPage } from './pages/FavoritesPage'
import { TrackingPage } from './pages/TrackingPage'

function App() {
  return (
    <div className="app-shell">
      <Navbar />
      <main className="main-content">
        <Routes>
          <Route path="/" element={<AnimeCatalogPage />} />
          <Route path="/animes" element={<Navigate to="/" replace />} />
          <Route path="/animes/novo" element={<AnimeFormPage />} />
          <Route path="/animes/:id" element={<AnimeDetailsPage />} />
          <Route path="/animes/:id/editar" element={<AnimeFormPage />} />
          <Route path="/favoritos" element={<FavoritesPage />} />
          <Route path="/meus-animes" element={<TrackingPage />} />
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </main>
    </div>
  )
}

export default App
