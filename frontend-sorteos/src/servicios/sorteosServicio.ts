import axios from 'axios'
import { URL_API_BACKEND } from '../configuracion/entorno'
import type { SorteoResumen } from '../modelo/SorteoResumen'

const clienteApi = axios.create({
  baseURL: URL_API_BACKEND,
  timeout: 10000,
})

export async function obtenerSorteosPublicos(): Promise<SorteoResumen[]> {
  const respuesta = await clienteApi.get<SorteoResumen[]>('/api/sorteos')
  return respuesta.data
}