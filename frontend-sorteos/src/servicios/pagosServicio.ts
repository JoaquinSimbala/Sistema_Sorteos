import { clienteApi } from './clienteApi'

export interface RespuestaPagoPendiente {
  pagoId: number
  estado: string
  cantidadTickets: number
  montoTotal: number
  qrYapeUrl: string
  mensaje: string
}

export async function crearPagoPendiente(sorteoId: number, cantidadTickets: number): Promise<RespuestaPagoPendiente> {
  const respuesta = await clienteApi.post<RespuestaPagoPendiente>('/api/pagos', {
    sorteoId,
    cantidadTickets,
  })
  return respuesta.data
}