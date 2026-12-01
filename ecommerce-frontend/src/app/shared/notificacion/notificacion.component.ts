import { Component, inject } from '@angular/core';
import { NotificacionService } from '../../core/services/notificacion.service';

// Mensaje emergente (éxito, error o información) en la esquina de la pantalla
@Component({
  selector: 'app-notificacion',
  standalone: true,
  template: `
    @if (notificaciones.actual(); as n) {
      <div class="toast" [class]="n.tipo" role="alert">
        <span>{{ n.texto }}</span>
        <button type="button" aria-label="Cerrar" (click)="notificaciones.cerrar()">×</button>
      </div>
    }
  `,
  styles: `
    .toast {
      position: fixed;
      top: 4.5rem;
      right: 1rem;
      left: 1rem;
      z-index: 50;
      display: flex;
      justify-content: space-between;
      align-items: center;
      gap: 1rem;
      padding: 0.8rem 1rem;
      border-radius: 10px;
      color: #fff;
      font-size: 0.92rem;
      box-shadow: 0 4px 14px rgba(0, 0, 0, 0.2);
    }
    .exito { background: #27ae60; }
    .error { background: #c0392b; }
    .info { background: #1e2761; }
    button {
      background: transparent;
      border: none;
      color: #fff;
      font-size: 1.3rem;
      cursor: pointer;
      line-height: 1;
    }
    @media (min-width: 768px) {
      .toast { left: auto; max-width: 420px; }
    }
  `,
})
export class NotificacionComponent {
  readonly notificaciones = inject(NotificacionService);
}
