import { Component, inject, signal } from '@angular/core';
import { AbstractControl, FormBuilder, ReactiveFormsModule, ValidationErrors, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { ClienteService } from '../../../core/services/cliente.service';
import { NotificacionService } from '../../../core/services/notificacion.service';
import { ErrorCampoComponent } from '../../../shared/error-campo/error-campo.component';

// Validador de grupo: la confirmación debe ser igual a la contraseña
function contraseñasIguales(grupo: AbstractControl): ValidationErrors | null {
  const password = grupo.get('password')?.value;
  const confirmar = grupo.get('confirmar')?.value;
  return password === confirmar ? null : { noCoinciden: true };
}

@Component({
  selector: 'app-registro',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink, ErrorCampoComponent],
  templateUrl: './registro.component.html',
})
export class RegistroComponent {
  private readonly fb = inject(FormBuilder);
  private readonly clienteService = inject(ClienteService);
  private readonly notificaciones = inject(NotificacionService);
  private readonly router = inject(Router);

  readonly cargando = signal(false);

  readonly form = this.fb.nonNullable.group(
    {
      nombre: ['', [Validators.required, Validators.minLength(2), Validators.maxLength(80)]],
      correo: ['', [Validators.required, Validators.email]],
      password: ['', [Validators.required, Validators.minLength(8)]],
      confirmar: ['', [Validators.required]],
      direccion: ['', [Validators.maxLength(150)]],
      telefono: ['', [Validators.pattern(/^[0-9+ ]{7,15}$/)]],
    },
    { validators: contraseñasIguales },
  );

  enviar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.cargando.set(true);
    const { nombre, correo, password, direccion, telefono } = this.form.getRawValue();

    this.clienteService.registrar({ nombre, correo, password, direccion, telefono }).subscribe({
      next: () => {
        this.notificaciones.exito('Cuenta creada. Ya puedes iniciar sesión.');
        this.router.navigate(['/login']);
      },
      // El mensaje del servidor (por ejemplo, correo repetido) lo muestra el interceptor
      error: () => this.cargando.set(false),
    });
  }
}
