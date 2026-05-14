export interface ImagenSorteoDetalle {
  id: number
  urlImagen: string
  orden: number
}

export interface MetodoSorteoDetalle {
  id: number
  descripcionMetodo: string
}

export interface DetalleSorteo {
  id: number
  titulo: string
  descripcion: string
  precio: number
  fotoPremioUrl: string
  fechaSorteo?: string
  horaRealizacion: string
  imagenes: ImagenSorteoDetalle[]
  metodoSorteo: MetodoSorteoDetalle
  qrYapeUrl: string
}