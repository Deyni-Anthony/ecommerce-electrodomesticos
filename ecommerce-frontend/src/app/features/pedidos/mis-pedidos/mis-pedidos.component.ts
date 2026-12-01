import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Pedido } from '../../../core/models/pedido.model';
import { NotificacionService } from '../../../core/services/notificacion.service';
import { PedidoService } from '../../../core/services/pedido.service';

@Component({
  selector: 'app-mis-pedidos',
  standalone: true,
  imports: [RouterLink, DatePipe, DecimalPipe],
  templateUrl: './mis-pedidos.component.html',
})
export class MisPedidosComponent {
  private readonly pedidoService = inject(PedidoService);
  private readonly notificaciones = inject(NotificacionService);

  readonly pedidos = signal<Pedido[]>([]);
  readonly cargando = signal(true);

  constructor() {
    this.cargar();
  }

  cargar(): void {
    this.cargando.set(true);
    this.pedidoService.misPedidos().subscribe({
      next: (lista) => {
        this.pedidos.set(lista);
        this.cargando.set(false);
      },
      error: () => this.cargando.set(false),
    });
  }

  cancelar(pedido: Pedido): void {
    if (!confirm(`¿Cancelar el pedido #${pedido.id}?`)) {
      return;
    }

    this.pedidoService.cancelar(pedido.id).subscribe({
      next: () => {
        this.notificaciones.exito('Pedido cancelado.');
        this.cargar();
      },
    });
  }
}
