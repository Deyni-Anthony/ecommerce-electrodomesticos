import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Producto } from '../models/producto.model';
import { ProductoVendido, ResumenReporte } from '../models/reporte.model';

@Injectable({ providedIn: 'root' })
export class ReporteService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/administradores/reportes`;

  // GET /api/administradores/reportes/resumen
  resumen(): Observable<ResumenReporte> {
    return this.http.get<ResumenReporte>(`${this.url}/resumen`);
  }

  // GET /api/administradores/reportes/productos-mas-vendidos
  productosMasVendidos(): Observable<ProductoVendido[]> {
    return this.http.get<ProductoVendido[]>(`${this.url}/productos-mas-vendidos`);
  }

  // GET /api/administradores/reportes/stock-bajo?limite=
  stockBajo(limite: number): Observable<Producto[]> {
    const params = new HttpParams().set('limite', limite);
    return this.http.get<Producto[]>(`${this.url}/stock-bajo`, { params });
  }
}
