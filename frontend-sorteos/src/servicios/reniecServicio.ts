import axios from 'axios'
import { TOKEN_API_RENIEC, URL_API_RENIEC } from '../configuracion/entorno'

interface RespuestaDniReniec {
  dni?: string
  nombres?: string
  apellidoPaterno?: string
  apellidoMaterno?: string
  success?: boolean
  message?: string
}

const clienteReniec = axios.create({
  baseURL: URL_API_RENIEC,
  timeout: 12000,
})

export async function consultarNombreCompletoPorDni(dni: string): Promise<string> {
  const dniNormalizado = dni.trim()

  if (!/^\d{8}$/.test(dniNormalizado)) {
    throw new Error('El DNI debe tener 8 digitos.')
  }

  if (!TOKEN_API_RENIEC || TOKEN_API_RENIEC.includes('PEGA_AQUI') || TOKEN_API_RENIEC.includes('TEMPORAL')) {
    throw new Error('Token RENIEC no configurado correctamente en variables de entorno.')
  }

  try {
    const respuesta = await clienteReniec.get<RespuestaDniReniec>(`/dni/${dniNormalizado}`, {
      params: {
        token: TOKEN_API_RENIEC,
      },
    })

    const data = respuesta.data

    if (!data?.nombres) {
      throw new Error(data?.message ?? 'No fue posible obtener datos del DNI.')
    }

    return [data.nombres, data.apellidoPaterno, data.apellidoMaterno]
      .filter((valor): valor is string => Boolean(valor && valor.trim()))
      .join(' ')
      .replace(/\s+/g, ' ')
      .trim()
  } catch (errorConsulta) {
    if (axios.isAxiosError(errorConsulta)) {
      const detalle = (errorConsulta.response?.data as { message?: string } | undefined)?.message
      const estado = errorConsulta.response?.status
      throw new Error(detalle ?? `No se pudo consultar RENIEC (HTTP ${estado ?? 'sin respuesta'}).`)
    }

    throw errorConsulta
  }
}