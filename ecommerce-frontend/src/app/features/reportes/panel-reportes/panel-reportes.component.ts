import { DecimalPipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { forkJoin } from 'rxjs';
import { Producto } from '../../../core/models/producto.model';
import { ProductoVendido, ResumenReporte } from '../../../core/models/reporte.model';
import { ReporteService } from '../../../core/services/reporte.service';

interface DatosReporte {
  resumen: ResumenReporte;
  masVendidos: ProductoVendido[];
  stockBajo: Producto[];
}

const LIMITE_STOCK_BAJO = 5;

@Component({
  selector: 'app-panel-reportes',
  standalone: true,
  imports: [DecimalPipe],
  templateUrl: './panel-reportes.component.html',
  styleUrl: './panel-reportes.component.scss',
})
export class PanelReportesComponent {
  private readonly reporteService = inject(ReporteService);

  readonly limiteStock = LIMITE_STOCK_BAJO;
  readonly datos = signal<DatosReporte | null>(null);
  readonly cargando = signal(true);

  // La barra más larga corresponde al producto más vendido
  private readonly maximoVendido = computed(() =>
    Math.max(1, ...(this.datos()?.masVendidos.map((p) => p.unidadesVendidas) ?? [0])),
  );

  constructor() {
    this.cargar();
  }

  cargar(): void {
    this.cargando.set(true);

    // Las tres consultas se hacen al mismo tiempo
    forkJoin({
      resumen: this.reporteService.resumen(),
      masVendidos: this.reporteService.productosMasVendidos(),
      stockBajo: this.reporteService.stockBajo(LIMITE_STOCK_BAJO),
    }).subscribe({
      next: (datos) => {
        this.datos.set(datos);
        this.cargando.set(false);
      },
      error: () => this.cargando.set(false),
    });
  }

  porcentaje(producto: ProductoVendido): number {
    return (producto.unidadesVendidas / this.maximoVendido()) * 100;
  }
}
