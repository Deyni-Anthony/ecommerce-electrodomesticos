import { Component, inject, signal } from '@angular/core';
import { Cliente } from '../../../core/models/cliente.model';
import { ClienteService } from '../../../core/services/cliente.service';
import { NotificacionService } from '../../../core/services/notificacion.service';

@Component({
  selector: 'app-admin-clientes',
  standalone: true,
  templateUrl: './admin-clientes.component.html',
})
export class AdminClientesComponent {
  private readonly clienteService = inject(ClienteService);
  private readonly notificaciones = inject(NotificacionService);

  readonly clientes = signal<Cliente[]>([]);
  readonly cargando = signal(true);

  constructor() {
    this.cargar();
  }

  cargar(): void {
    this.cargando.set(true);
    this.clienteService.listar().subscribe({
      next: (lista) => {
        this.clientes.set(lista);
        this.cargando.set(false);
      },
      error: () => this.cargando.set(false),
    });
  }

  cambiarEstado(cliente: Cliente): void {
    const activar = !cliente.activo;
    this.clienteService.cambiarEstado(cliente.id, activar).subscribe({
      next: () => {
        this.notificaciones.exito(activar ? 'Cuenta activada.' : 'Cuenta desactivada.');
        this.cargar();
      },
    });
  }
}
