import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Cliente, EditarPerfilRequest, RegistroClienteRequest } from '../models/cliente.model';

@Injectable({ providedIn: 'root' })
export class ClienteService {
  private readonly http = inject(HttpClient);
  private readonly api = environment.apiUrl;

  // POST /api/clientes/registro (público)
  registrar(datos: RegistroClienteRequest): Observable<Cliente> {
    return this.http.post<Cliente>(`${this.api}/clientes/registro`, datos);
  }

  // PUT /api/clientes/{id}/perfil
  editarPerfil(id: number, datos: EditarPerfilRequest): Observable<Cliente> {
    return this.http.put<Cliente>(`${this.api}/clientes/${id}/perfil`, datos);
  }

  // GET /api/administradores/clientes
  listar(): Observable<Cliente[]> {
    return this.http.get<Cliente[]>(`${this.api}/administradores/clientes`);
  }

  // PATCH /api/administradores/clientes/{id}/estado?activo=
  cambiarEstado(id: number, activo: boolean): Observable<Cliente> {
    const params = new HttpParams().set('activo', activo);
    return this.http.patch<Cliente>(`${this.api}/administradores/clientes/${id}/estado`, {}, { params });
  }
}
