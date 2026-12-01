import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';
import { AuthService } from '../services/auth.service';
import { NotificacionService } from '../services/notificacion.service';
import { extraerMensaje } from '../utils/errores';

// Manejo centralizado de errores HTTP: muestra un mensaje al usuario
// y cierra la sesión si el servidor responde 401 con una sesión activa.
export const errorInterceptor: HttpInterceptorFn = (req, next) => {
  const auth = inject(AuthService);
  const notificaciones = inject(NotificacionService);

  return next(req).pipe(
    catchError((error: HttpErrorResponse) => {
      // El error del inicio de sesión lo muestra el propio formulario
      const esInicioSesion = req.url.endsWith('/auth/login') && !auth.estaLogueado();

      if (!esInicioSesion) {
        if (error.status === 401 && auth.estaLogueado()) {
          auth.cerrarSesion();
          notificaciones.error('Tu sesión ya no es válida. Inicia sesión nuevamente.');
        } else {
          notificaciones.error(extraerMensaje(error));
        }
      }

      return throwError(() => error);
    }),
  );
};
