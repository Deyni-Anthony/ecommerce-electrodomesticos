export interface Cliente {
  id: number;
  nombre: string;
  correo: string;
  direccion: string | null;
  telefono: string | null;
  activo: boolean;
}

export interface RegistroClienteRequest {
  nombre: string;
  correo: string;
  password: string;
  direccion: string;
  telefono: string;
}

export interface EditarPerfilRequest {
  nombre: string;
  direccion: string;
  telefono: string;
}
