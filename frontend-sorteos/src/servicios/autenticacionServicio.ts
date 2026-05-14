import { clienteBase } from './clienteBase'

export interface SolicitudRegistroUsuario {
  dni: string
  nombres: string
  celular: string
  contrasena: string
}

export interface SolicitudInicioSesion {
  dni: string
  contrasena: string
}

export interface RespuestaSesion {
  usuarioId: number
  nombres: string
  rol: string
}

export async function registrarUsuario(solicitud: SolicitudRegistroUsuario): Promise<RespuestaSesion> {
  const respuesta = await clienteBase.post<RespuestaSesion>('/api/usuarios/registrar', {
    dni: solicitud.dni,
    nombres: solicitud.nombres,
    celular: solicitud.celular,
    contrasena: solicitud.contrasena,
  })
  return respuesta.data
}

export async function iniciarSesion(solicitud: SolicitudInicioSesion): Promise<RespuestaSesion> {
  const respuesta = await clienteBase.post<RespuestaSesion>('/api/usuarios/iniciar-sesion', solicitud)
  return respuesta.data
}

export async function cerrarSesion(): Promise<void> {
  await clienteBase.post('/api/usuarios/cerrar-sesion')
}

export async function renovarSesion(): Promise<RespuestaSesion> {
  const respuesta = await clienteBase.post<RespuestaSesion>('/api/usuarios/renovar-sesion')
  return respuesta.data
}