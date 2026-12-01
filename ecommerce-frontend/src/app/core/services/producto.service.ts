import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Producto, ProductoRequest } from '../models/producto.model';

@Injectable({ providedIn: 'root' })
export class ProductoService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/productos`;

  // GET /api/productos (opcional ?nombre=)
  listar(nombre?: string): Observable<Producto[]> {
    let params = new HttpParams();
    if (nombre && nombre.trim()) {
      params = params.set('nombre', nombre.trim());
    }
    return this.http.get<Producto[]>(this.url, { params });
  }

  // GET /api/productos/disponibles
  disponibles(): Observable<Producto[]> {
    return this.http.get<Producto[]>(`${this.url}/disponibles`);
  }

  obtener(id: number): Observable<Producto> {
    return this.http.get<Producto>(`${this.url}/${id}`);
  }

  crear(producto: ProductoRequest): Observable<Producto> {
    return this.http.post<Producto>(this.url, producto);
  }

  actualizar(id: number, producto: ProductoRequest): Observable<Producto> {
    return this.http.put<Producto>(`${this.url}/${id}`, producto);
  }

  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }
}
