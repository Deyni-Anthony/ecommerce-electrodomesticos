import { Injectable, signal } from '@angular/core';

export interface Notificacion {
  tipo: 'exito' | 'error' | 'info';
  texto: string;
}

// Mensajes emergentes (éxito, error, información) que se muestran al usuario.
@Injectable({ providedIn: 'root' })
export class NotificacionService {
  readonly actual = signal<Notificacion | null>(null);
  private temporizador?: ReturnType<typeof setTimeout>;

  exito(texto: string): void {
    this.mostrar('exito', texto);
  }

  error(texto: string): void {
    this.mostrar('error', texto);
  }

  info(texto: string): void {
    this.mostrar('info', texto);
  }

  cerrar(): void {
    clearTimeout(this.temporizador);
    this.actual.set(null);
  }

  private mostrar(tipo: Notificacion['tipo'], texto: string): void {
    clearTimeout(this.temporizador);
    this.actual.set({ tipo, texto });
    this.temporizador = setTimeout(() => this.actual.set(null), 5000);
  }
}
