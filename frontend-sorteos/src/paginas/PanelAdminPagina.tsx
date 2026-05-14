import { useEffect } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { obtenerPerfilSesion } from '../servicios/sesionServicio'

export default function PanelAdminPagina() {
  const navigate = useNavigate()

  useEffect(() => {
    const validarSesion = async () => {
      try {
        const usuario = await obtenerPerfilSesion()

        if (usuario.rol !== 'ADMIN') {
          navigate('/', { replace: true })
        }
      } catch {
        navigate('/acceso', { replace: true })
      }
    }

    void validarSesion()
  }, [navigate])

  return (
    <div className="pagina-principal">
      <header className="navbar-principal">
        <div className="marca">
          <img className="logo-marca" src="/PremiosAlberca.svg" alt="Premios Alberca" />
        </div>
        <Link className="boton-primario boton-login" to="/">
          Volver al inicio
        </Link>
      </header>

      <main>
        <section className="bloque">
          <div className="encabezado-seccion">
            <h2>Panel Admin</h2>
            <p>Solo disponible para usuarios con rol ADMIN.</p>
          </div>
          <p className="estado">Desde aqui se pueden enlazar las acciones administrativas del sistema.</p>
        </section>
      </main>
    </div>
  )
}