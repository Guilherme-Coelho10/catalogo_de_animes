import { NavLink } from 'react-router-dom'

export function Navbar() {
  return (
    <header className="navbar">
      <NavLink className="brand" to="/">
        <span className="brand-mark">A</span>
        <span>Catálogo de Animes</span>
      </NavLink>
      <nav className="nav-links" aria-label="Navegação principal">
        <NavLink to="/" end>Catálogo</NavLink>
        <NavLink to="/favoritos">Favoritos</NavLink>
        <NavLink to="/meus-animes">Meus Animes</NavLink>
      </nav>
      <NavLink className="primary-button small" to="/animes/novo">Novo anime</NavLink>
    </header>
  )
}
