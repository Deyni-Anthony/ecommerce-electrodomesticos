import { DecimalPipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Producto } from '../../../core/models/producto.model';
import { NotificacionService } from '../../../core/services/notificacion.service';
import { ProductoService } from '../../../core/services/producto.service';

@Component({
  selector: 'app-admin-productos',
  standalone: true,
  imports: [RouterLink, DecimalPipe],
  templateUrl: './admin-productos.component.html',
})
export class AdminProductosComponent {
  private readonly productoService = inject(ProductoService);
  private readonly notificaciones = inject(NotificacionService);

  readonly productos = signal<Producto[]>([]);
  readonly cargando = signal(true);

  constructor() {
    this.cargar();
  }

  cargar(): void {
    this.cargando.set(true);
    this.productoService.listar().subscribe({
      next: (lista) => {
        this.productos.set(lista);
        this.cargando.set(false);
      },
      error: () => this.cargando.set(false),
    });
  }

  eliminar(producto: Producto): void {
    if (!confirm(`¿Eliminar el producto "${producto.nombre}"?`)) {
      return;
    }

    this.productoService.eliminar(producto.id).subscribe({
      next: () => {
        this.notificaciones.exito('Producto eliminado.');
        this.cargar();
      },
    });
  }
}
