import { useEffect, useState } from 'react'
import { Link, useLocation, useNavigate } from 'react-router-dom'
import axios from 'axios'
import '../App.css'
import { iniciarSesion, registrarUsuario } from '../servicios/autenticacionServicio'
import { consultarNombreCompletoPorDni } from '../servicios/reniecServicio'

type EstadoAccesoCompra = {
  mensajeCompra?: string
  sorteoId?: number
  tituloSorteo?: string
} | null

export default function AccesoPagina() {
  const navigate = useNavigate()
  const location = useLocation()
  const estadoInicial = (location.state as EstadoAccesoCompra) ?? null
  const [modoAcceso, setModoAcceso] = useState<'login' | 'registro'>('login')
  const [cargandoReniec, setCargandoReniec] = useState(false)
  const [procesandoAcceso, setProcesandoAcceso] = useState(false)
  const [errorAcceso, setErrorAcceso] = useState('')
  const [mensajeAcceso, setMensajeAcceso] = useState('')
  const [mensajeContexto, setMensajeContexto] = useState(estadoInicial?.mensajeCompra ?? '')
  const [sorteoPendienteId, setSorteoPendienteId] = useState<number | null>(estadoInicial?.sorteoId ?? null)
  const [tituloSorteoPendiente, setTituloSorteoPendiente] = useState(estadoInicial?.tituloSorteo ?? '')
  const [formularioLogin, setFormularioLogin] = useState({
    dni: '',
    contrasena: '',
  })
  const [formularioRegistro, setFormularioRegistro] = useState({
    dni: '',
    nombres: '',
    celular: '',
    contrasena: '',
  })

  const actualizarLogin = (campo: 'dni' | 'contrasena', valor: string) => {
    setFormularioLogin((previo) => ({ ...previo, [campo]: valor }))
  }

  const actualizarRegistro = (campo: 'dni' | 'celular' | 'contrasena', valor: string) => {
    setFormularioRegistro((previo) => ({ ...previo, [campo]: valor }))
  }

  useEffect(() => {
    const estadoActual = (location.state as EstadoAccesoCompra) ?? null
    setMensajeContexto(estadoActual?.mensajeCompra ?? '')
    setSorteoPendienteId(estadoActual?.sorteoId ?? null)
    setTituloSorteoPendiente(estadoActual?.tituloSorteo ?? '')
  }, [location.state])

  const consultarDni = async () => {
    const dniNormalizado = formularioRegistro.dni.trim()
    setErrorAcceso('')
    setMensajeAcceso('')

    if (!/^\d{8}$/.test(dniNormalizado)) {
      setErrorAcceso('Ingresa un DNI valido de 8 digitos para consultar RENIEC.')
      return
    }

    try {
      setCargandoReniec(true)
      const nombresCompletos = await consultarNombreCompletoPorDni(dniNormalizado)
      setFormularioRegistro((previo) => ({ ...previo, nombres: nombresCompletos }))
      setMensajeAcceso('Datos obtenidos correctamente desde RENIEC.')
    } catch (errorConsulta) {
      console.error('Error al consultar RENIEC', errorConsulta)
      const mensajeError = errorConsulta instanceof Error ? errorConsulta.message : 'No se pudo consultar el DNI.'
      setErrorAcceso(mensajeError)
    } finally {
      setCargandoReniec(false)
    }
  }

  const enviarRegistro = async (evento: React.FormEvent<HTMLFormElement>) => {
    evento.preventDefault()
    const dniNormalizado = formularioRegistro.dni.trim()
    const nombresNormalizados = formularioRegistro.nombres.trim()
    const celularNormalizado = formularioRegistro.celular.trim()

    setErrorAcceso('')
    setMensajeAcceso('')

    if (!/^\d{8}$/.test(dniNormalizado)) {
      setErrorAcceso('El DNI debe tener 8 digitos.')
      return
    }

    if (!nombresNormalizados) {
      setErrorAcceso('Primero consulta el DNI para completar nombres y apellidos.')
      return
    }

    if (formularioRegistro.contrasena.length < 6) {
      setErrorAcceso('La contrasena debe tener al menos 6 caracteres.')
      return
    }

    if (!/^\d{9}$/.test(celularNormalizado)) {
      setErrorAcceso('El celular debe tener 9 digitos numericos.')
      return
    }

    try {
      setProcesandoAcceso(true)
      const respuesta = await registrarUsuario({
        dni: dniNormalizado,
        nombres: nombresNormalizados,
        celular: celularNormalizado,
        contrasena: formularioRegistro.contrasena,
      })
      setMensajeAcceso(`Registro exitoso. Bienvenido, ${respuesta.nombres}.`)
      setFormularioLogin({ dni: dniNormalizado, contrasena: '' })
      navigate('/', {
        replace: true,
        state: sorteoPendienteId
          ? {
              abrirSorteoId: sorteoPendienteId,
            }
          : null,
      })
    } catch (errorRegistro) {
      console.error('Error al registrar usuario', errorRegistro)
      if (axios.isAxiosError(errorRegistro)) {
        const mensajeServidor = (errorRegistro.response?.data as { message?: string } | undefined)?.message
        const estado = errorRegistro.response?.status
        setErrorAcceso(mensajeServidor ?? `No se pudo completar el registro (HTTP ${estado ?? 'sin respuesta'}).`)
      } else {
        setErrorAcceso('No se pudo completar el registro. Verifica los datos e intenta nuevamente.')
      }
    } finally {
      setProcesandoAcceso(false)
    }
  }

  const enviarLogin = async (evento: React.FormEvent<HTMLFormElement>) => {
    evento.preventDefault()
    const dniNormalizado = formularioLogin.dni.trim()

    setErrorAcceso('')
    setMensajeAcceso('')

    if (!/^\d{8}$/.test(dniNormalizado)) {
      setErrorAcceso('El DNI debe tener 8 digitos.')
      return
    }

    if (!formularioLogin.contrasena) {
      setErrorAcceso('Ingresa tu contrasena para iniciar sesion.')
      return
    }

    try {
      setProcesandoAcceso(true)
      const respuesta = await iniciarSesion({
        dni: dniNormalizado,
        contrasena: formularioLogin.contrasena,
      })
      setMensajeAcceso(`Sesion iniciada correctamente. Bienvenido, ${respuesta.nombres}.`)
      navigate('/', {
        replace: true,
        state: sorteoPendienteId
          ? {
              abrirSorteoId: sorteoPendienteId,
            }
          : null,
      })
    } catch (errorLogin) {
      console.error('Error al iniciar sesion', errorLogin)
      setErrorAcceso('Credenciales invalidas o servicio no disponible.')
    } finally {
      setProcesandoAcceso(false)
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
        <section id="acceso" className="bloque seccion-acceso">
          <div className="encabezado-seccion">
            <h2>Acceso de usuarios</h2>
            <p>Inicia sesion o crea tu cuenta usando DNI y contrasena.</p>
            {mensajeContexto && (
              <p className="estado estado-token">
                {mensajeContexto} {tituloSorteoPendiente ? `Sorteo seleccionado: ${tituloSorteoPendiente}.` : ''}
              </p>
            )}
          </div>

          <div className="pestanas-acceso" role="tablist" aria-label="Tipo de acceso">
            <button
              type="button"
              className={`tab-acceso ${modoAcceso === 'login' ? 'tab-activa' : ''}`}
              onClick={() => setModoAcceso('login')}
            >
              Iniciar sesion
            </button>
            <button
              type="button"
              className={`tab-acceso ${modoAcceso === 'registro' ? 'tab-activa' : ''}`}
              onClick={() => setModoAcceso('registro')}
            >
              Registrarme
            </button>
          </div>

          <div className="panel-acceso">
            {modoAcceso === 'login' ? (
              <form className="formulario-acceso" onSubmit={enviarLogin}>
                <label htmlFor="dni-login">DNI</label>
                <input
                  id="dni-login"
                  type="text"
                  inputMode="numeric"
                  maxLength={8}
                  value={formularioLogin.dni}
                  onChange={(evento) => actualizarLogin('dni', evento.target.value.replace(/\D/g, ''))}
                  placeholder="Ej: 12345678"
                />

                <label htmlFor="clave-login">Contrasena</label>
                <input
                  id="clave-login"
                  type="password"
                  value={formularioLogin.contrasena}
                  onChange={(evento) => actualizarLogin('contrasena', evento.target.value)}
                  placeholder="Ingresa tu contrasena"
                />

                <button type="submit" className="boton-primario boton-enviar" disabled={procesandoAcceso}>
                  {procesandoAcceso ? 'Validando...' : 'Ingresar'}
                </button>
              </form>
            ) : (
              <form className="formulario-acceso" onSubmit={enviarRegistro}>
                <label htmlFor="dni-registro">DNI</label>
                <div className="fila-consulta-dni">
                  <input
                    id="dni-registro"
                    type="text"
                    inputMode="numeric"
                    maxLength={8}
                    value={formularioRegistro.dni}
                    onChange={(evento) => actualizarRegistro('dni', evento.target.value.replace(/\D/g, ''))}
                    placeholder="Ej: 12345678"
                  />
                  <button type="button" className="boton-secundario boton-consultar" onClick={consultarDni} disabled={cargandoReniec}>
                    {cargandoReniec ? 'Consultando...' : 'Consultar RENIEC'}
                  </button>
                </div>

                <label htmlFor="nombres-registro">Nombres y apellidos</label>
                <input
                  id="nombres-registro"
                  type="text"
                  value={formularioRegistro.nombres}
                  placeholder="Se completa automaticamente"
                  readOnly
                />

                <label htmlFor="clave-registro">Contrasena</label>
                <input
                  id="clave-registro"
                  type="password"
                  value={formularioRegistro.contrasena}
                  onChange={(evento) => actualizarRegistro('contrasena', evento.target.value)}
                  placeholder="Minimo 6 caracteres"
                />

                <label htmlFor="celular-registro">Celular</label>
                <input
                  id="celular-registro"
                  type="text"
                  inputMode="numeric"
                  maxLength={9}
                  value={formularioRegistro.celular}
                  onChange={(evento) => actualizarRegistro('celular', evento.target.value.replace(/\D/g, ''))}
                  placeholder="Ej: 987654321"
                />

                <p className="nota-acceso">
                  Los demas datos de perfil se completaran mas adelante. Ahora solo guardamos DNI, nombres, celular y contrasena.
                </p>

                <button type="submit" className="boton-primario boton-enviar" disabled={procesandoAcceso || cargandoReniec}>
                  {procesandoAcceso ? 'Creando cuenta...' : 'Crear cuenta'}
                </button>
              </form>
            )}

            {errorAcceso && <p className="estado estado-error">{errorAcceso}</p>}
            {mensajeAcceso && <p className="estado estado-ok">{mensajeAcceso}</p>}
          </div>
        </section>
      </main>
    </div>
  )
}
