import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { NotificacionService } from '../../../core/services/notificacion.service';
import { ProductoService } from '../../../core/services/producto.service';
import { ErrorCampoComponent } from '../../../shared/error-campo/error-campo.component';

@Component({
  selector: 'app-producto-form',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink, ErrorCampoComponent],
  templateUrl: './producto-form.component.html',
})
export class ProductoFormComponent {
  private readonly fb = inject(FormBuilder);
  private readonly productoService = inject(ProductoService);
  private readonly notificaciones = inject(NotificacionService);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);

  // Si la ruta trae :id se edita; si no, se crea
  private readonly id = Number(this.route.snapshot.paramMap.get('id')) || null;
  readonly editando = this.id !== null;
  readonly cargando = signal(false);

  readonly form = this.fb.nonNullable.group({
    nombre: ['', [Validators.required, Validators.maxLength(100)]],
    descripcion: ['', [Validators.maxLength(500)]],
    precio: [0, [Validators.required, Validators.min(0.01)]],
    stock: [0, [Validators.required, Validators.min(0), Validators.pattern(/^[0-9]+$/)]],
  });

  constructor() {
    if (this.id !== null) {
      this.productoService.obtener(this.id).subscribe({
        next: (p) =>
          this.form.patchValue({
            nombre: p.nombre,
            descripcion: p.descripcion ?? '',
            precio: p.precio,
            stock: p.stock,
          }),
        error: () => this.router.navigate(['/admin/productos']),
      });
    }
  }

  guardar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.cargando.set(true);
    const datos = this.form.getRawValue();
    const peticion =
      this.id !== null ? this.productoService.actualizar(this.id, datos) : this.productoService.crear(datos);

    peticion.subscribe({
      next: () => {
        this.notificaciones.exito(this.editando ? 'Producto actualizado.' : 'Producto creado.');
        this.router.navigate(['/admin/productos']);
      },
      error: () => this.cargando.set(false),
    });
  }
}
