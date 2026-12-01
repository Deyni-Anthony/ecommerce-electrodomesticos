import { Component, Input } from '@angular/core';
import { AbstractControl } from '@angular/forms';

// Muestra el mensaje de validación de un campo cuando el usuario ya lo tocó
@Component({
  selector: 'app-error-campo',
  standalone: true,
  template: `@if (mensaje) {<small class="error-texto">{{ mensaje }}</small>}`,
})
export class ErrorCampoComponent {
  @Input({ required: true }) control!: AbstractControl;
  @Input() mensajePatron = 'El formato no es válido.';

  get mensaje(): string | null {
    const c = this.control;
    if (!c || !c.errors || !(c.touched || c.dirty)) {
      return null;
    }

    const e = c.errors;
    if (e['required']) return 'Este campo es obligatorio.';
    if (e['email']) return 'Escribe un correo válido.';
    if (e['minlength']) return `Debe tener al menos ${e['minlength'].requiredLength} caracteres.`;
    if (e['maxlength']) return `No puede superar los ${e['maxlength'].requiredLength} caracteres.`;
    if (e['min']) return `El valor mínimo es ${e['min'].min}.`;
    if (e['max']) return `El valor máximo es ${e['max'].max}.`;
    if (e['pattern']) return this.mensajePatron;
    return 'El valor no es válido.';
  }
}
