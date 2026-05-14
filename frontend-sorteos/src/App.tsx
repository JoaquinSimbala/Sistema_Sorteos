import { useEffect, useState } from 'react'
import './App.css'
import type { SorteoResumen } from './modelo/SorteoResumen'
import { obtenerSorteosPublicos } from './servicios/sorteosServicio'

function App() {
  const [sorteos, setSorteos] = useState<SorteoResumen[]>([])
  const [cargando, setCargando] = useState(true)
  const [error, setError] = useState('')
  const sorteoPrincipal = sorteos[0]
  const formatearPrecio = (precio: number) => `S/ ${Number(precio).toFixed(2)}`
  const formatearFecha = (fechaIso: string) =>
    new Intl.DateTimeFormat('es-PE', {
      day: '2-digit',
      month: 'short',
      year: 'numeric',
    }).format(new Date(`${fechaIso}T00:00:00`))

  useEffect(() => {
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

    void cargarSorteos()
  }, [])

  return (
    <div className="pagina-principal">
      <header className="navbar-principal">
        <div className="marca">
          <img className="logo-marca" src="/PremiosAlberca.svg" alt="Premios Alberca" />
        </div>
        <a className="boton-primario boton-login" href="#">
          Iniciar sesion
        </a>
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
              sorteo. En Premios Alberca reunimos autos, tecnología, viajes y sorpresas especiales para que siempre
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
                      <button type="button" className="boton-primario boton-comprar">
                        Comprar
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
    </div>
  )
}

export default App
