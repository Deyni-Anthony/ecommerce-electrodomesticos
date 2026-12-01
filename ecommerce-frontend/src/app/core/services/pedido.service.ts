import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { EstadoPedido, Pedido, PedidoRequest } from '../models/pedido.model';

@Injectable({ providedIn: 'root' })
export class PedidoService {
  private readonly http = inject(HttpClient);
  private readonly api = environment.apiUrl;

  // POST /api/pedidos
  crear(pedido: PedidoRequest): Observable<Pedido> {
    return this.http.post<Pedido>(`${this.api}/pedidos`, pedido);
  }

  // GET /api/pedidos/mis-pedidos (historial del cliente)
  misPedidos(): Observable<Pedido[]> {
    return this.http.get<Pedido[]>(`${this.api}/pedidos/mis-pedidos`);
  }

  // PATCH /api/pedidos/{id}/cancelar
  cancelar(id: number): Observable<Pedido> {
    return this.http.patch<Pedido>(`${this.api}/pedidos/${id}/cancelar`, {});
  }

  // GET /api/administradores/pedidos (opcional ?estado=)
  todos(estado?: EstadoPedido | ''): Observable<Pedido[]> {
    let params = new HttpParams();
    if (estado) {
      params = params.set('estado', estado);
    }
    return this.http.get<Pedido[]>(`${this.api}/administradores/pedidos`, { params });
  }
}
