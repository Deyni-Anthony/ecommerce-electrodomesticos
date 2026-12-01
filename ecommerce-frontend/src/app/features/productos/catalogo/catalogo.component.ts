import { DecimalPipe } from '@angular/common';
import { Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { catchError, debounceTime, distinctUntilChanged, of, startWith, switchMap, tap } from 'rxjs';
import { Producto } from '../../../core/models/producto.model';
import { ProductoService } from '../../../core/services/producto.service';

@Component({
  selector: 'app-catalogo',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink, DecimalPipe],
  templateUrl: './catalogo.component.html',
})
export class CatalogoComponent {
  private readonly productoService = inject(ProductoService);

  readonly productos = signal<Producto[]>([]);
  readonly cargando = signal(true);
  readonly busqueda = new FormControl('', { nonNullable: true });

  constructor() {
    // Busca en la API mientras el usuario escribe (GET /api/productos?nombre=)
    this.busqueda.valueChanges
      .pipe(
        debounceTime(350),
        startWith(''),
        distinctUntilChanged(),
        tap(() => this.cargando.set(true)),
        switchMap((texto) => this.productoService.listar(texto).pipe(catchError(() => of([] as Producto[])))),
        takeUntilDestroyed(inject(DestroyRef)),
      )
      .subscribe((lista) => {
        this.productos.set(lista);
        this.cargando.set(false);
      });
  }
}
