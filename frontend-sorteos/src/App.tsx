import { useCallback, useEffect, useRef, useState } from 'react'
import axios from 'axios'
import { Link, useLocation, useNavigate } from 'react-router-dom'
import './App.css'
import type { SorteoResumen } from './modelo/SorteoResumen'
import type { DetalleSorteo } from './modelo/DetalleSorteo'
import { obtenerDetalleSorteo, obtenerSorteosPublicos } from './servicios/sorteosServicio'
import { cerrarSesion, obtenerPerfilSesion, type PerfilSesion } from './servicios/sesionServicio'
import DetalleSorteoModal from './componentes/DetalleSorteoModal'

type EstadoCompraNavegacion = {
  abrirSorteoId?: number
} | null

function App() {
  const navigate = useNavigate()
  const location = useLocation()
  const [usuario, setUsuario] = useState<PerfilSesion | null>(null)
  const [cargandoSesion, setCargandoSesion] = useState(true)
  const [menuAbierto, setMenuAbierto] = useState(false)
  const [sorteos, setSorteos] = useState<SorteoResumen[]>([])
  const [cargando, setCargando] = useState(true)
  const [error, setError] = useState('')
  const [cargandoDetalle, setCargandoDetalle] = useState(false)
  const [sorteoDetalle, setSorteoDetalle] = useState<DetalleSorteo | null>(null)
  const sorteoPendienteIdRef = useRef<number | null>(null)
  const sorteoPrincipal = sorteos[0]
  const formatearPrecio = (precio: number) => `S/ ${Number(precio).toFixed(2)}`
  const formatearFecha = (fechaIso: string) =>
    new Intl.DateTimeFormat('es-PE', {
      day: '2-digit',
      month: 'short',
      year: 'numeric',
    }).format(new Date(`${fechaIso}T00:00:00`))

  const manejarComprar = useCallback(
    async (sorteo: SorteoResumen) => {
      setError('')

      try {
        const perfil = await obtenerPerfilSesion()
        setUsuario(perfil)
      } catch {
        setUsuario(null)
        navigate('/acceso', {
          state: {
            mensajeCompra: 'Debes iniciar sesion o registrarte para ver el detalle y continuar con la compra.',
            sorteoId: sorteo.id,
            tituloSorteo: sorteo.titulo,
          },
        })
        return
      }

      try {
        setCargandoDetalle(true)
        const detalle = await obtenerDetalleSorteo(sorteo.id)
        setSorteoDetalle(detalle)
      } catch (errorDetalle) {
        console.error('Error al cargar detalle del sorteo', errorDetalle)
        if (axios.isAxiosError(errorDetalle) && [401, 403].includes(errorDetalle.response?.status ?? 0)) {
          navigate('/acceso', {
            state: {
              mensajeCompra: 'Debes iniciar sesion o registrarte para ver el detalle y continuar con la compra.',
              sorteoId: sorteo.id,
              tituloSorteo: sorteo.titulo,
            },
          })
          return
        }

        setError('No se pudo cargar el detalle del sorteo. Intenta nuevamente.')
      } finally {
        setCargandoDetalle(false)
      }
    },
    [navigate]
  )

  const cerrarModalDetalle = () => {
    setSorteoDetalle(null)
  }

  useEffect(() => {
    const cargarSesion = async () => {
      try {
        const perfil = await obtenerPerfilSesion()
        setUsuario(perfil)
      } catch {
        setUsuario(null)
      } finally {
        setCargandoSesion(false)
      }
    }

    const cargarSorteos = async () => {
      try {
        setCargando(true)
        setError('')
        const data = await obtenerSorteosPublicos()
        setSorteos(data)
      } catch (_error) {
        console.error('Error al cargar sorteos', _error)
        setError('No se pudo cargar la lista de sorteos. Intenta nuevamente.')
      } finally {
        setCargando(false)
      }
    }

    void cargarSesion()
    void cargarSorteos()
  }, [])

  useEffect(() => {
    const estadoNavegacion = (location.state as EstadoCompraNavegacion) ?? null
    if (estadoNavegacion?.abrirSorteoId) {
      sorteoPendienteIdRef.current = estadoNavegacion.abrirSorteoId
      navigate(location.pathname, { replace: true, state: null })
    }
  }, [location.pathname, location.state, navigate])

  useEffect(() => {
    const sorteoPendienteId = sorteoPendienteIdRef.current

    if (sorteoPendienteId === null || cargandoSesion || cargando) {
      return
    }

    const sorteoPendiente = sorteos.find((sorteo) => sorteo.id === sorteoPendienteId)

    if (sorteoPendiente) {
      sorteoPendienteIdRef.current = null
      void manejarComprar(sorteoPendiente)
    }
  }, [cargandoSesion, cargando, sorteos, manejarComprar])

  const manejarCerrarSesion = async () => {
    try {
      await cerrarSesion()
    } catch (err) {
      console.error('Error al cerrar sesion', err)
    } finally {
      setUsuario(null)
      setMenuAbierto(false)
      navigate('/')
    }
  }

  return (
    <div className="pagina-principal">
      <header className="navbar-principal">
        <div className="marca">
          <img className="logo-marca" src="/PremiosAlberca.svg" alt="Premios Alberca" />
        </div>
        {cargandoSesion ? (
          <span className="estado-sesion">Cargando sesion...</span>
        ) : !usuario ? (
          <Link className="boton-primario boton-login" to="/acceso">
            Iniciar sesion
          </Link>
        ) : (
          <div className="usuario-contenedor">
            <button
              type="button"
              className="boton-usuario"
              onClick={() => setMenuAbierto((v) => !v)}
              aria-haspopup="true"
              aria-expanded={menuAbierto}
            >
              <svg width="20" height="20" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                <path d="M12 12c2.761 0 5-2.239 5-5s-2.239-5-5-5-5 2.239-5 5 2.239 5 5 5z" fill="#fff" />
                <path d="M4 20c0-4 4-6 8-6s8 2 8 6v1H4v-1z" fill="#fff" />
                <path d="M18 6l2 2" stroke="#fff" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round" />
              </svg>
              <span className="texto-usuario">{usuario.nombres.split(' ')[0]}</span>
            </button>
            {menuAbierto && (
              <div className="menu-usuario">
                <Link to="/perfil" className="menu-item" onClick={() => setMenuAbierto(false)}>
                  Mi perfil
                </Link>
                <Link
                  to={usuario.rol === 'ADMIN' ? '/admin' : '/mis-tickets'}
                  className="menu-item"
                  onClick={() => setMenuAbierto(false)}
                >
                  {usuario.rol === 'ADMIN' ? 'Panel Admin' : 'Mis tickets'}
                </Link>
                <button type="button" className="menu-item" onClick={() => void manejarCerrarSesion()}>
                  Cerrar sesion
                </button>
              </div>
            )}
          </div>
        )}
      </header>

      <main>
        <section className="hero">
          <div className="contenido-hero">
            <h1>
              <span className="linea-1">ÚNETE</span>
              <span className="linea-2">CON UN TICKET ACCEDE A</span>
              <span className="linea-3">GRANDES PREMIOS</span>
            </h1>
            <p className="descripcion">
              Descubre una experiencia pensada para quienes buscan emoción, variedad y premios memorables en cada
              sorteo. En Premios Alberca reunimos vehículos, tecnología y sorpresas especiales para que siempre
              encuentres una oportunidad que te encante.
            </p>
            <div className="acciones-hero">
              <a className="boton-primario boton-ver-sorteos" href="#sorteos">
                Ver sorteos activos
              </a>
              <a className="boton-secundario boton-como-funciona" href="#como-funciona">
                Como funciona
              </a>
            </div>
          </div>

          <aside className="carta-destacada">
            {sorteoPrincipal ? (
              <>
                <img
                  className="imagen-destacada"
                  src={sorteoPrincipal.fotoPremioUrl}
                  alt={`Premio principal: ${sorteoPrincipal.titulo}`}
                />
                <div className="contenido-destacado">
                  <h2>{sorteoPrincipal.titulo}</h2>
                </div>
              </>
            ) : (
              <p className="estado">Cargando premio principal...</p>
            )}
          </aside>
        </section>



        <section id="sorteos" className="bloque seccion-sorteos">
          <div className="encabezado-seccion">
            <h2>Premios</h2>
          </div>

          {cargando && <p className="estado">Cargando sorteos...</p>}
          {error && <p className="estado estado-error">{error}</p>}

          {!cargando && !error && (
            <div className="grid-sorteos">
              {sorteos.map((sorteo) => (
                <article key={sorteo.id} className="carta-sorteo">
                  <div className="envoltura-imagen">
                    <img
                      className="imagen-premio"
                      src={sorteo.fotoPremioUrl}
                      alt={`Premio del ${sorteo.titulo}`}
                      loading="lazy"
                    />
                  </div>
                  <div className="contenido-carta">
                    {sorteo.fechaSorteo && <span className="fecha">FECHA: {formatearFecha(sorteo.fechaSorteo)}</span>}
                    <h3>{sorteo.titulo}</h3>
                    <p>{sorteo.descripcion}</p>
                    <div className="pie-carta">
                      <div>
                        <span className="texto-suave">Precio por ticket</span>
                        <strong className="precio">{formatearPrecio(sorteo.precio)}</strong>
                      </div>
                      <button
                        type="button"
                        className="boton-primario boton-comprar"
                        onClick={() => void manejarComprar(sorteo)}
                        disabled={cargandoSesion || cargandoDetalle}
                      >
                        {cargandoDetalle ? 'Cargando...' : 'Comprar'}
                      </button>
                    </div>
                  </div>
                </article>
              ))}
            </div>
          )}
        </section>

        <section id="como-funciona" className="bloque">
          <div className="encabezado-seccion">
            <h2>Como funciona</h2>
            <p>Tres pasos simples para participar.</p>
          </div>
          <ol className="lista-pasos">
            <li>
              <h3>1. Registrate</h3>
              <p>Crea tu cuenta para guardar tus tickets, pagos y resultados de sorteos.</p>
            </li>
            <li>
              <h3>2. Realiza tu pago</h3>
              <p>Compra tus tickets de forma segura y valida tu participacion en minutos.</p>
            </li>
            <li>
              <h3>3. Participa y gana</h3>
              <p>Recibe tu confirmacion y sigue el sorteo para conocer al ganador en tiempo real.</p>
            </li>
          </ol>
        </section>

        <section className="bloque seccion-ganadores">
          <div className="encabezado-seccion">
            <h2>Mas sorteos para ti</h2>
            <p>Tarjetas dinamicas cargadas desde backend.</p>
          </div>
          {cargando && <p className="estado">Cargando recomendaciones...</p>}
          {error && <p className="estado estado-error">{error}</p>}
          {!cargando && !error && (
            <div className="grid-ganadores">
              {sorteos.slice(0, 3).map((sorteo) => (
                <article key={`destacado-${sorteo.id}`} className="ganador">
                  <img className="imagen-ganador" src={sorteo.fotoPremioUrl} alt={`Imagen de ${sorteo.titulo}`} loading="lazy" />
                  <h3>{sorteo.titulo}</h3>
                  <p>{sorteo.descripcion}</p>
                  <span>{formatearPrecio(sorteo.precio)}</span>
                </article>
              ))}
            </div>
          )}
        </section>

        <section className="bloque cta-final">
          <h2>Listo para ganar?</h2>
          <p>Conecta, participa y sigue tus sorteos desde una interfaz clara y rapida.</p>
          <a className="boton-primario" href="#sorteos">
            Participar ahora
          </a>
        </section>
      </main>

      {sorteoDetalle && <DetalleSorteoModal detalle={sorteoDetalle} onCerrar={cerrarModalDetalle} />}
    </div>
  )
}

export default App
