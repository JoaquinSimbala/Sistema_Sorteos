import { useEffect, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { obtenerPerfilSesion } from '../servicios/sesionServicio'
import type { PerfilSesion } from '../servicios/sesionServicio'

export default function PerfilPagina() {
  const navigate = useNavigate()
  const [perfil, setPerfil] = useState<PerfilSesion | null>(null)
  const [cargando, setCargando] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    const cargarPerfil = async () => {
      try {
        setCargando(true)
        setError('')
        const respuesta = await obtenerPerfilSesion()
        setPerfil(respuesta)
      } catch (_error) {
        console.error('Error al cargar perfil', _error)
        setError('No se pudo cargar tu perfil. Vuelve a iniciar sesion.')
        navigate('/acceso', { replace: true })
      } finally {
        setCargando(false)
      }
    }

    void cargarPerfil()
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
            <h2>Mi perfil</h2>
            <p>Datos validados con tu sesion activa.</p>
          </div>
          {cargando && <p className="estado">Cargando perfil...</p>}
          {error && <p className="estado estado-error">{error}</p>}
          {!cargando && perfil && (
            <div className="panel-perfil">
              <p><strong>Nombre:</strong> {perfil.nombres}</p>
              <p><strong>DNI:</strong> {perfil.dni}</p>
              <p><strong>Celular:</strong> {perfil.celular ?? 'No registrado'}</p>
              <p><strong>Rol:</strong> {perfil.rol}</p>
            </div>
          )}
        </section>
      </main>
    </div>
  )
}