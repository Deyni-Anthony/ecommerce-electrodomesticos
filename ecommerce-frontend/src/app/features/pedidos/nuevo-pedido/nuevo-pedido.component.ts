import { DecimalPipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { AbstractControl, FormBuilder, ReactiveFormsModule, ValidationErrors, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { Producto } from '../../../core/models/producto.model';
import { NotificacionService } from '../../../core/services/notificacion.service';
import { PedidoService } from '../../../core/services/pedido.service';
import { ProductoService } from '../../../core/services/producto.service';
import { ErrorCampoComponent } from '../../../shared/error-campo/error-campo.component';

@Component({
  selector: 'app-nuevo-pedido',
  standalone: true,
  imports: [ReactiveFormsModule, ErrorCampoComponent, DecimalPipe],
  templateUrl: './nuevo-pedido.component.html',
})
export class NuevoPedidoComponent {
  private readonly fb = inject(FormBuilder);
  private readonly productoService = inject(ProductoService);
  private readonly pedidoService = inject(PedidoService);
  private readonly notificaciones = inject(NotificacionService);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);

  readonly productos = signal<Producto[]>([]);
  readonly cargando = signal(true);
  readonly enviando = signal(false);

  // El pedido es una lista (FormArray) de productos con su cantidad
  readonly form = this.fb.nonNullable.group({
    items: this.fb.array([] as ReturnType<NuevoPedidoComponent['crearItem']>[], [Validators.required]),
  });

  get items() {
    return this.form.controls.items;
  }

  constructor() {
    this.productoService.disponibles().subscribe({
      next: (lista) => {
        this.productos.set(lista);
        this.cargando.set(false);
        // Si llegó desde el catálogo, el producto elegido ya aparece en la primera fila
        const productoId = Number(this.route.snapshot.queryParamMap.get('productoId')) || null;
        this.items.push(this.crearItem(productoId));
      },
      error: () => this.cargando.set(false),
    });
  }

  crearItem(productoId: number | null = null) {
    return this.fb.group(
      {
        productoId: this.fb.control<number | null>(productoId, [Validators.required]),
        cantidad: this.fb.nonNullable.control(1, [Validators.required, Validators.min(1), Validators.pattern(/^[0-9]+$/)]),
      },
      { validators: [this.validarStock] },
    );
  }

  // La cantidad pedida no puede superar el stock del producto elegido
  private readonly validarStock = (grupo: AbstractControl): ValidationErrors | null => {
    const id = Number(grupo.get('productoId')?.value);
    const cantidad = Number(grupo.get('cantidad')?.value);
    const producto = this.productos().find((p) => p.id === id);
    return producto && cantidad > producto.stock ? { stockInsuficiente: { disponible: producto.stock } } : null;
  };

  agregarFila(): void {
    this.items.push(this.crearItem());
  }

  quitarFila(indice: number): void {
    this.items.removeAt(indice);
  }

  total(): number {
    return this.items.getRawValue().reduce((suma, item) => {
      const producto = this.productos().find((p) => p.id === Number(item.productoId));
      return suma + (producto ? producto.precio * (Number(item.cantidad) || 0) : 0);
    }, 0);
  }

  enviar(): void {
    if (this.items.length === 0) {
      this.notificaciones.error('Agrega al menos un producto al pedido.');
      return;
    }
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.enviando.set(true);
    const items = this.items.getRawValue().map((i) => ({ productoId: Number(i.productoId), cantidad: Number(i.cantidad) }));

    this.pedidoService.crear({ items }).subscribe({
      next: () => {
        this.notificaciones.exito('Pedido registrado correctamente.');
        this.router.navigate(['/pedidos']);
      },
      error: () => this.enviando.set(false),
    });
  }
}
