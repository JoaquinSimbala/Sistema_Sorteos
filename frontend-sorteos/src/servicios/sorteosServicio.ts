import type { SorteoResumen } from '../modelo/SorteoResumen'
import type { DetalleSorteo } from '../modelo/DetalleSorteo'
import { clienteApi } from './clienteApi'

export async function obtenerSorteosPublicos(): Promise<SorteoResumen[]> {
  const respuesta = await clienteApi.get<SorteoResumen[]>('/api/sorteos')
  return respuesta.data
}

export async function obtenerDetalleSorteo(id: number): Promise<DetalleSorteo> {
  const respuesta = await clienteApi.get<DetalleSorteo>(`/api/sorteos/${id}/detalle`)
  return respuesta.data
}