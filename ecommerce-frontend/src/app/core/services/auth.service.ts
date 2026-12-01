import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, map, tap } from 'rxjs';
import { environment } from '../../../environments/environment';
import { LoginResponse, Rol, Usuario } from '../models/usuario.model';

interface Sesion {
  usuario: Usuario;
  token: string;
  expiraEn: number; // momento (en milisegundos) en que vence el token
}

const CLAVE_SESION = 'sesion-ecommerce';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);

  private readonly sesion = signal<Sesion | null>(this.leerSesion());

  readonly usuario = computed(() => this.sesion()?.usuario ?? null);
  readonly estaLogueado = computed(() => this.sesion() !== null);
  readonly rol = computed<Rol | null>(() => this.sesion()?.usuario.rol ?? null);

  get token(): string | null {
    return this.sesion()?.token ?? null;
  }

  // POST /api/auth/login: si las credenciales son correctas el backend devuelve un token JWT
  iniciarSesion(correo: string, password: string): Observable<Usuario> {
    return this.http.post<LoginResponse>(`${environment.apiUrl}/auth/login`, { correo, password }).pipe(
      tap((respuesta) =>
        this.guardar({
          usuario: respuesta.usuario,
          token: respuesta.token,
          expiraEn: Date.now() + respuesta.expiraEnSegundos * 1000,
        }),
      ),
      map((respuesta) => respuesta.usuario),
    );
  }

  cerrarSesion(): void {
    sessionStorage.removeItem(CLAVE_SESION);
    this.sesion.set(null);
    this.router.navigate(['/login']);
  }

  // Actualiza los datos del usuario guardados (por ejemplo, después de editar el perfil)
  actualizarUsuario(cambios: Partial<Usuario>): void {
    const actual = this.sesion();
    if (actual) {
      this.guardar({ ...actual, usuario: { ...actual.usuario, ...cambios } });
    }
  }

  rutaInicio(): string {
    return this.rol() === 'ADMIN' ? '/admin/productos' : '/productos';
  }

  private guardar(sesion: Sesion): void {
    sessionStorage.setItem(CLAVE_SESION, JSON.stringify(sesion));
    this.sesion.set(sesion);
  }

  // Al recargar la página se recupera la sesión, salvo que el token ya haya vencido
  private leerSesion(): Sesion | null {
    try {
      const texto = sessionStorage.getItem(CLAVE_SESION);
      const sesion = texto ? (JSON.parse(texto) as Sesion) : null;
      if (!sesion || sesion.expiraEn <= Date.now()) {
        sessionStorage.removeItem(CLAVE_SESION);
        return null;
      }
      return sesion;
    } catch {
      return null;
    }
  }
}
