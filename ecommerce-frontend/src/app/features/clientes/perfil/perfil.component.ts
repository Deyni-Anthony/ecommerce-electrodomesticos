import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { AuthService } from '../../../core/services/auth.service';
import { ClienteService } from '../../../core/services/cliente.service';
import { NotificacionService } from '../../../core/services/notificacion.service';
import { ErrorCampoComponent } from '../../../shared/error-campo/error-campo.component';

@Component({
  selector: 'app-perfil',
  standalone: true,
  imports: [ReactiveFormsModule, ErrorCampoComponent],
  templateUrl: './perfil.component.html',
})
export class PerfilComponent {
  private readonly fb = inject(FormBuilder);
  private readonly auth = inject(AuthService);
  private readonly clienteService = inject(ClienteService);
  private readonly notificaciones = inject(NotificacionService);

  readonly usuario = this.auth.usuario;
  readonly cargando = signal(false);

  readonly form = this.fb.nonNullable.group({
    nombre: [this.usuario()?.nombre ?? '', [Validators.required, Validators.minLength(2), Validators.maxLength(80)]],
    direccion: [this.usuario()?.direccion ?? '', [Validators.maxLength(150)]],
    telefono: [this.usuario()?.telefono ?? '', [Validators.pattern(/^[0-9+ ]{7,15}$/)]],
  });

  guardar(): void {
    const usuario = this.usuario();
    if (!usuario) {
      return;
    }
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.cargando.set(true);
    this.clienteService.editarPerfil(usuario.id, this.form.getRawValue()).subscribe({
      next: (cliente) => {
        this.auth.actualizarUsuario({
          nombre: cliente.nombre,
          direccion: cliente.direccion,
          telefono: cliente.telefono,
        });
        this.notificaciones.exito('Perfil actualizado.');
        this.cargando.set(false);
      },
      error: () => this.cargando.set(false),
    });
  }
}
