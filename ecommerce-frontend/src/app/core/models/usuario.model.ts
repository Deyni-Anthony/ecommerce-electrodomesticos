export type Rol = 'ADMIN' | 'CLIENTE';

// Respuesta de GET /api/auth/perfil
export interface Usuario {
  id: number;
  nombre: string;
  correo: string;
  rol: Rol;
  direccion: string | null;
  telefono: string | null;
}

// Respuesta de POST /api/auth/login
export interface LoginResponse {
  token: string;
  tipo: string;
  expiraEnSegundos: number;
  usuario: Usuario;
}
