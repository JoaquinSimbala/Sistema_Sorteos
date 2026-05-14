import { clienteApi } from './clienteApi'
import { cerrarSesion as cerrarSesionServidor } from './autenticacionServicio'

export interface PerfilSesion {
  id: number
  dni: string
  nombres: string
  celular: string | null
  rol: string
}

export async function obtenerPerfilSesion(): Promise<PerfilSesion> {
  const respuesta = await clienteApi.get<PerfilSesion>('/api/usuarios/perfil')
  return respuesta.data
}

export async function cerrarSesion(): Promise<void> {
  await cerrarSesionServidor()
}