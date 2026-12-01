import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { Rol } from '../models/usuario.model';
import { AuthService } from '../services/auth.service';

// Ruta protegida por rol: exige sesión iniciada y el rol indicado
export const rolGuard = (rol: Rol): CanActivateFn => (_route, state) => {
  const auth = inject(AuthService);
  const router = inject(Router);

  if (!auth.estaLogueado()) {
    return router.createUrlTree(['/login'], { queryParams: { returnUrl: state.url } });
  }
  if (auth.rol() !== rol) {
    return router.createUrlTree([auth.rutaInicio()]);
  }
  return true;
};

// Login y registro: si ya hay sesión, redirige a la pantalla de inicio del rol
export const soloInvitadoGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  const router = inject(Router);
  return auth.estaLogueado() ? router.createUrlTree([auth.rutaInicio()]) : true;
};

// Ruta raíz: redirige según haya sesión o no
export const inicioGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  const router = inject(Router);
  return router.createUrlTree([auth.estaLogueado() ? auth.rutaInicio() : '/login']);
};
