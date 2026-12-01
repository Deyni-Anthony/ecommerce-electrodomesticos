import { HttpErrorResponse } from '@angular/common/http';

// Convierte un error HTTP en un mensaje entendible para el usuario.
// Si el backend envió un campo "mensaje" (GlobalExceptionHandler), se usa ese.
export function extraerMensaje(error: HttpErrorResponse): string {
  if (error.status === 0) {
    return 'No se pudo conectar con el servidor. Verifica que el backend esté en ejecución.';
  }

  const mensaje = error.error?.mensaje;
  if (typeof mensaje === 'string' && mensaje.length > 0) {
    return mensaje;
  }

  switch (error.status) {
    case 401:
      return 'Credenciales inválidas o sesión expirada.';
    case 403:
      return 'No tienes permiso para realizar esta acción.';
    case 404:
      return 'No se encontró el recurso solicitado.';
    default:
      return error.status >= 500
        ? 'Error interno del servidor. Intenta nuevamente.'
        : 'Ocurrió un error inesperado.';
  }
}
