import { useEffect, useMemo, useState } from 'react'
import axios from 'axios'
import type { DetalleSorteo } from '../modelo/DetalleSorteo'
import { crearPagoPendiente } from '../servicios/pagosServicio'

interface Props {
  detalle: DetalleSorteo
  onCerrar: () => void
}

function formatearHora(horaIso?: string | null) {
  if (!horaIso) return 'Hora por confirmar'
  return horaIso.slice(0, 5)
}

export default function DetalleSorteoModal({ detalle, onCerrar }: Props) {
  const [indiceImagen, setIndiceImagen] = useState(0)
  const [entradaCantidadTickets, setEntradaCantidadTickets] = useState('1')
  const [mostrarQr, setMostrarQr] = useState(false)
  const [procesandoPago, setProcesandoPago] = useState(false)
  const [errorPago, setErrorPago] = useState('')
  const [mensajePago, setMensajePago] = useState('')
  const [pagoId, setPagoId] = useState<number | null>(null)
  const [qrPagoUrl, setQrPagoUrl] = useState('')

  useEffect(() => {
    setIndiceImagen(0)
    setEntradaCantidadTickets('1')
    setMostrarQr(false)
    setProcesandoPago(false)
    setErrorPago('')
    setMensajePago('')
    setPagoId(null)
    setQrPagoUrl('')
  }, [detalle.id])

  const imagenes = useMemo(() => {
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

  const imagenActiva = imagenes[indiceImagen % imagenes.length]
  const cantidadTicketsNormalizada = Number.parseInt(entradaCantidadTickets, 10)
  const cantidadTicketsValida = Number.isInteger(cantidadTicketsNormalizada) && cantidadTicketsNormalizada >= 1 && cantidadTicketsNormalizada <= 999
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

  const solicitarPago = async () => {
    setErrorPago('')
    setMensajePago('')

    if (!cantidadTicketsValida) {
      setErrorPago('La cantidad debe ser un numero entero entre 1 y 999.')
      return
    }

    try {
      setProcesandoPago(true)
      const respuesta = await crearPagoPendiente(detalle.id, cantidadTicketsNormalizada)
      setPagoId(respuesta.pagoId)
      setQrPagoUrl(respuesta.qrYapeUrl)
      setMensajePago(respuesta.mensaje)
      setMostrarQr(true)
    } catch (errorSolicitud) {
      if (axios.isAxiosError(errorSolicitud)) {
        const mensajeBackend = (errorSolicitud.response?.data as { message?: string } | undefined)?.message
        setErrorPago(mensajeBackend ?? 'No se pudo registrar el pago pendiente. Intenta nuevamente.')
      } else {
        setErrorPago('No se pudo registrar el pago pendiente. Intenta nuevamente.')
      }
    } finally {
      setProcesandoPago(false)
    }
  }

  return (
    <div className="modal-sorteo-overlay" role="dialog" aria-modal="true" aria-labelledby="modal-sorteo-title">
      <div className="modal-sorteo">
        <header className="modal-sorteo-header">
          <div>
            <p className="modal-sorteo-subtitulo">Detalle del sorteo</p>
            <h2 id="modal-sorteo-title">{detalle.titulo}</h2>
          </div>
          <button type="button" className="modal-cerrar" onClick={onCerrar} aria-label="Cerrar detalle del sorteo">
            ×
          </button>
        </header>

        <section className="modal-sorteo-carrusel">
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
        </section>

        <section className="modal-sorteo-contenido">
          <div className="modal-sorteo-bloque">
            <h3>Descripcion</h3>
            <p>{detalle.descripcion}</p>
            {detalle.fechaSorteo && <p className="texto-suave-modal">Fecha del sorteo: {detalle.fechaSorteo}</p>}
          </div>

          <div className="modal-sorteo-bloque">
            <h3>Como se realizara</h3>
            <p>{detalle.metodoSorteo.descripcionMetodo}</p>
            <p className="texto-suave-modal">Transmision: {formatearHora(detalle.horaRealizacion)}</p>
          </div>

          <div className="modal-sorteo-bloque modal-compra">
            <div>
              <h3>Tickets a comprar</h3>
              <label htmlFor={`cantidad-ticket-${detalle.id}`} className="texto-suave-modal">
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
            </div>

            <div className="resumen-pago">
              <span>Total a pagar</span>
              <strong>S/ {subtotal.toFixed(2)}</strong>
            </div>

            {!mostrarQr ? (
              <button type="button" className="boton-primario boton-accion-modal" onClick={() => void solicitarPago()} disabled={procesandoPago}>
                {procesandoPago ? 'Registrando...' : 'Registrar pago y mostrar QR'}
              </button>
            ) : (
              <div className="qr-pago">
                <img src={qrPagoUrl || detalle.qrYapeUrl} alt="QR Yape para pago" />
                <p>
                  {mensajePago || 'Escanea el QR para pagar. Cuando el admin verifique el comprobante se generaran tus tickets.'}
                </p>
                {pagoId && <p className="texto-suave-modal">Codigo de pago: {pagoId}</p>}
              </div>
            )}
          </div>
        </section>
      </div>
    </div>
  )
}