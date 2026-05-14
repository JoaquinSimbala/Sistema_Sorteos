import { useEffect } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { obtenerPerfilSesion } from '../servicios/sesionServicio'

export default function MisTicketsPagina() {
  const navigate = useNavigate()

  useEffect(() => {
    const validarSesion = async () => {
      try {
        const usuario = await obtenerPerfilSesion()

        if (usuario.rol === 'ADMIN') {
          navigate('/admin', { replace: true })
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
            <h2>Mis tickets</h2>
            <p>Se mostrara aqui el historial de tickets del usuario.</p>
          </div>
          <p className="estado">Pantalla base lista para conectar con el backend de tickets.</p>
        </section>
      </main>
    </div>
  )
}