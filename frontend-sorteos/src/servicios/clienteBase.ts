import axios, { AxiosHeaders } from 'axios'
import { URL_API_BACKEND } from '../configuracion/entorno'

export const clienteBase = axios.create({
  baseURL: URL_API_BACKEND,
  timeout: 10000,
  withCredentials: true,
})

const clienteSinIntercepcion = axios.create({
  baseURL: URL_API_BACKEND,
  timeout: 10000,
  withCredentials: true,
})

const NOMBRE_COOKIE_CSRF = 'XSRF-TOKEN'
const NOMBRE_HEADER_CSRF = 'X-XSRF-TOKEN'

function obtenerValorCookie(nombreCookie: string): string | null {
  const coincidencia = document.cookie
    .split('; ')
    .find((par) => par.startsWith(`${nombreCookie}=`))

  if (!coincidencia) {
    return null
  }

  return decodeURIComponent(coincidencia.split('=').slice(1).join('='))
}

async function asegurarTokenCsrf(): Promise<string | null> {
  const tokenExistente = obtenerValorCookie(NOMBRE_COOKIE_CSRF)

  if (tokenExistente) {
    return tokenExistente
  }

  try {
    const respuesta = await clienteSinIntercepcion.get('/api/seguridad/csrf')
    // El endpoint devuelve { token, headerName, parameterName }
    const token = (respuesta.data && (respuesta.data as any).token) ?? null
    if (token) {
      return token
    }
  } catch (e) {
    // No abortamos: intentaremos leer la cookie como fallback
    console.warn('No se pudo obtener CSRF desde el endpoint', e)
  }

  return obtenerValorCookie(NOMBRE_COOKIE_CSRF)
}

clienteBase.interceptors.request.use(async (config) => {
  const metodo = (config.method ?? 'get').toLowerCase()
  const esMetodoSeguro = ['get', 'head', 'options'].includes(metodo)

  if (esMetodoSeguro || config.url?.includes('/api/seguridad/csrf')) {
    return config
  }

  const tokenCsrf = await asegurarTokenCsrf()

  if (tokenCsrf) {
    const headers = AxiosHeaders.from(config.headers)
    headers.set(NOMBRE_HEADER_CSRF, tokenCsrf)
    config.headers = headers
  }

  return config
})