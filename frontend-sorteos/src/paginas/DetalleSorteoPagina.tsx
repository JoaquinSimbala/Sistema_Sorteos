import { useEffect, useMemo, useState } from 'react'
import { Link, useParams, useNavigate } from 'react-router-dom'
import axios from 'axios'
import type { DetalleSorteo } from '../modelo/DetalleSorteo'
import { obtenerDetalleSorteo } from '../servicios/sorteosServicio'
function formatearHora(horaIso?: string | null) {
  if (!horaIso) return 'Hora por confirmar'
  return horaIso.slice(0, 5)
}

export default function DetalleSorteoPagina() {
  const { id } = useParams<{ id: string }>()
  const navigate = useNavigate()

  const [detalle, setDetalle] = useState<DetalleSorteo | null>(null)
  const [cargando, setCargando] = useState(true)
  const [errorCarga, setErrorCarga] = useState('')

  const [indiceImagen, setIndiceImagen] = useState(0)
  const [entradaCantidadTickets, setEntradaCantidadTickets] = useState('1')
  const [errorPago, setErrorPago] = useState('')
  const [nombreArchivo, setNombreArchivo] = useState('')

  useEffect(() => {
    if (!id) return
    const cargarDetalle = async () => {
      try {
        setCargando(true)
        const data = await obtenerDetalleSorteo(Number(id))
        setDetalle(data)
      } catch (error) {
        console.error('Error al cargar detalle', error)
        if (axios.isAxiosError(error) && [401, 403].includes(error.response?.status ?? 0)) {
          navigate('/acceso', {
            state: {
              mensajeCompra: 'Debes iniciar sesion para ver este sorteo.',
            },
          })
          return
        }
        setErrorCarga('No se pudo cargar el detalle del sorteo.')
      } finally {
        setCargando(false)
      }
    }
    void cargarDetalle()
  }, [id, navigate])

  const imagenes = useMemo(() => {
    if (!detalle) return []
    if (detalle.imagenes.length > 0) {
      return detalle.imagenes
    }
    return [
      {
        id: detalle.id,
        urlImagen: detalle.fotoPremioUrl,
        orden: 1,
      },
    ]
  }, [detalle])

  useEffect(() => {
    if (imagenes.length <= 1) return
    const intervalo = setInterval(() => {
      setIndiceImagen((prev) => (prev + 1) % imagenes.length)
    }, 5000)
    return () => clearInterval(intervalo)
  }, [imagenes.length])

  if (cargando) {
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
          <div className="bloque">
            <p className="estado">Cargando detalle del sorteo...</p>
          </div>
        </main>
      </div>
    )
  }

  if (errorCarga || !detalle) {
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
          <div className="bloque">
            <p className="estado estado-error">{errorCarga || 'Sorteo no encontrado'}</p>
          </div>
        </main>
      </div>
    )
  }

  const imagenActiva = imagenes.length > 0 ? imagenes[indiceImagen % imagenes.length] : null
  const cantidadTicketsNormalizada = Number.parseInt(entradaCantidadTickets, 10)
  const cantidadTicketsValida =
    Number.isInteger(cantidadTicketsNormalizada) && cantidadTicketsNormalizada >= 1 && cantidadTicketsNormalizada <= 999
  const subtotal = detalle.precio * (cantidadTicketsValida ? cantidadTicketsNormalizada : 0)

  const irImagenAnterior = () => {
    setIndiceImagen((valorActual) => (valorActual === 0 ? imagenes.length - 1 : valorActual - 1))
  }

  const irImagenSiguiente = () => {
    setIndiceImagen((valorActual) => (valorActual + 1) % imagenes.length)
  }

  const manejarCambioCantidad = (valor: string) => {
    if (/^\d*$/.test(valor)) {
      setEntradaCantidadTickets(valor)
      setErrorPago('')
    }
  }

  const manejarSubidaArchivo = (evento: React.ChangeEvent<HTMLInputElement>) => {
    if (evento.target.files && evento.target.files.length > 0) {
      setNombreArchivo(evento.target.files[0].name)
    } else {
      setNombreArchivo('')
    }
  }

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
        <div className="bloque">
          <header className="modal-sorteo-header">
            <div>
              <h2 id="modal-sorteo-title">{detalle.titulo}</h2>
            </div>
          </header>

          <section className="modal-sorteo-carrusel">
            {imagenActiva && (
              <div className="modal-sorteo-imagen">
                <img src={imagenActiva.urlImagen} alt={`${detalle.titulo} - imagen ${indiceImagen + 1}`} />
                {imagenes.length > 1 && (
                  <>
                    <button type="button" className="carrusel-control carrusel-anterior" onClick={irImagenAnterior}>
                      ‹
                    </button>
                    <button type="button" className="carrusel-control carrusel-siguiente" onClick={irImagenSiguiente}>
                      ›
                    </button>
                  </>
                )}
              </div>
            )}

            {imagenes.length > 1 && (
              <div className="carrusel-indicadores" aria-label="Indicadores de imagen">
                {imagenes.map((imagen, indice) => (
                  <button
                    key={imagen.id}
                    type="button"
                    className={`indicador-carrusel ${indice === indiceImagen % imagenes.length ? 'activo' : ''}`}
                    onClick={() => setIndiceImagen(indice)}
                    aria-label={`Ver imagen ${indice + 1}`}
                  />
                ))}
              </div>
            )}
          </section>

          <section className="modal-sorteo-contenido">
            <div className="columna-izquierda" style={{ display: 'flex', flexDirection: 'column', borderRadius: '40px', backgroundColor: 'rgba(255, 255, 255, 0.99)', padding: '8px' }}>
              <div className="modal-sorteo-bloque">
                <h3 style={{ marginTop: '15px' }}>Fecha del sorteo</h3>
                <p className="texto-suave" style={{ marginBottom: '16px' }}>{detalle.fechaSorteo || 'Por confirmar'}</p>
                <p>{detalle.descripcion}</p>
              </div>

              <div className="modal-sorteo-bloque">
                <h3>Como se realizara</h3>
                <p>{detalle.metodoSorteo.descripcionMetodo}</p>
                <p className="texto-suave" style={{ marginTop: '16px' }}>Transmision: {formatearHora(detalle.horaRealizacion)}</p>
              </div>

              <div className="modal-sorteo-bloque modal-compra-info">
                <h3>Tickets a comprar</h3>
                <label htmlFor={`cantidad-ticket-${detalle.id}`} className="texto-suave">
                  Cantidad de tickets
                </label>
                <input
                  id={`cantidad-ticket-${detalle.id}`}
                  type="number"
                  min={1}
                  max={999}
                  step={1}
                  value={entradaCantidadTickets}
                  onChange={(evento) => manejarCambioCantidad(evento.target.value)}
                  className="input-cantidad-ticket"
                />
                {errorPago && <p className="estado estado-error">{errorPago}</p>}

                <div className="resumen-pago" style={{ marginTop: '16px' }}>
                  <span>Total a pagar</span>
                  <strong>S/ {subtotal.toFixed(2)}</strong>
                </div>
              </div>
            </div>

            <div className="columna-derecha" style={{ display: 'flex', flexDirection: 'column', borderRadius: '40px', backgroundColor: 'rgba(255, 254, 254, 0.99)', padding: '8px' }}>
              <div className="modal-sorteo-bloque modal-compra-accion" style={{ flex: 1, display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContent: 'center' }}>
                <div className="qr-pago" style={{ display: 'flex', flexDirection: 'column', alignItems: 'center' }}>
                  <h3>QR YAPE</h3>
                  <img src={detalle.qrYapeUrl} alt="QR Yape para pago" />
                  <p style={{ fontSize: '0.9rem', color: '#000', textAlign: 'center', margin: 0, maxWidth: '320px' }}>
                    Para obtener tus tickets realiza el pago con la cantidad correspondiente a traves del qr Yape y adjunta la evidencia del pago realizado. Analizaremos que tu pago se haya sido recibido y liberaremos tus tickets.
                  </p>
                </div>
              </div>
              <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'center', gap: '12px', width: '100%', padding: '15px' }}>
                <div style={{ display: 'flex', alignItems: 'center', width: '220px', minWidth: 0, gap: '10px', background: 'rgba(255, 255, 255, 1)', padding: '6px 14px', borderRadius: '9999px', minHeight: '48px', overflow: 'hidden', border: '2px solid #00ad65' }}>
                  <label style={{ cursor: 'pointer', display: 'flex', alignItems: 'center', justifyContent: 'center', width: '36px', height: '36px', borderRadius: '50%', background: 'radial-gradient(circle at 40% 10%, rgb(235, 253, 191) 0%, transparent 50%), linear-gradient(135deg, rgb(243, 255, 187) 0%, rgb(242, 255, 220) 50%, rgb(178, 255, 206) 70%)', border: '1px solid rgba(255, 255, 255, 0.3)', color: '#00ad65', flexShrink: 0 }}>
                    <input type="file" accept="image/*" style={{ display: 'none' }} onChange={manejarSubidaArchivo} />
                    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                      <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4" />
                      <polyline points="17 8 12 3 7 8" />
                      <line x1="12" y1="3" x2="12" y2="15" />
                    </svg>
                  </label>
                  <span style={{ color: '#000', display: 'block', overflow: 'hidden', whiteSpace: 'nowrap', textOverflow: 'ellipsis', fontSize: '0.9rem', flex: 1, minWidth: 0 }} title={nombreArchivo}>
                    {nombreArchivo || 'Ningun archivo seleccionado'}
                  </span>
                </div>
                <button
                  type="button"
                  className="boton-primario boton-comprobante"
                  style={{ margin: 0 }}
                  onClick={() => {
                    // Funcionalidad futura: solicitar comprobante
                  }}
                >
                  Enviar
                </button>
              </div>
            </div>
          </section>
        </div>
      </main >
    </div >
  )
}
