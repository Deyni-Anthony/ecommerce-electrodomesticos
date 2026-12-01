import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import { catchError, of, startWith, switchMap, tap } from 'rxjs';
import { EstadoPedido, Pedido } from '../../../core/models/pedido.model';
import { PedidoService } from '../../../core/services/pedido.service';

@Component({
  selector: 'app-admin-pedidos',
  standalone: true,
  imports: [ReactiveFormsModule, DatePipe, DecimalPipe],
  templateUrl: './admin-pedidos.component.html',
})
export class AdminPedidosComponent {
  private readonly pedidoService = inject(PedidoService);

  readonly pedidos = signal<Pedido[]>([]);
  readonly cargando = signal(true);
  readonly estado = new FormControl<EstadoPedido | ''>('', { nonNullable: true });

  constructor() {
    // Cada vez que cambia el filtro se vuelve a consultar la API (GET /api/administradores/pedidos?estado=)
    this.estado.valueChanges
      .pipe(
        startWith(this.estado.value),
        tap(() => this.cargando.set(true)),
        switchMap((estado) => this.pedidoService.todos(estado).pipe(catchError(() => of([] as Pedido[])))),
        takeUntilDestroyed(inject(DestroyRef)),
      )
      .subscribe((lista) => {
        this.pedidos.set(lista);
        this.cargando.set(false);
      });
  }
}
