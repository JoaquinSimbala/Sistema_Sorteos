import { AxiosError, type AxiosRequestConfig } from 'axios'
import { clienteBase } from './clienteBase'

type ConfiguracionConReintento = AxiosRequestConfig & {
  _reintentoAutenticacion?: boolean
}

export const clienteApi = clienteBase

clienteApi.interceptors.response.use(
  (respuesta) => respuesta,
  async (error: AxiosError) => {
    const configuracion = error.config as ConfiguracionConReintento | undefined
    const codigoEstado = error.response?.status
    const rutaOriginal = configuracion?.url ?? ''

    const requiereReintento =
      codigoEstado === 401 &&
      configuracion !== undefined &&
      !configuracion._reintentoAutenticacion &&
      !rutaOriginal.includes('/api/usuarios/iniciar-sesion') &&
      !rutaOriginal.includes('/api/usuarios/registrar') &&
      !rutaOriginal.includes('/api/usuarios/renovar-sesion') &&
      !rutaOriginal.includes('/api/usuarios/cerrar-sesion')

    if (!requiereReintento) {
      return Promise.reject(error)
    }

    configuracion._reintentoAutenticacion = true

    try {
      await clienteBase.post('/api/usuarios/renovar-sesion')
      return clienteApi.request(configuracion)
    } catch (errorRenovacion) {
      return Promise.reject(errorRenovacion)
    }
  }
)