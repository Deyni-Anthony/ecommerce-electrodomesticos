export interface ResumenReporte {
  totalClientes: number;
  clientesActivos: number;
  clientesDesactivados: number;
  totalProductos: number;
  pedidosPendientes: number;
  pedidosCancelados: number;
  montoVendido: number;
}

export interface ProductoVendido {
  productoId: number;
  nombre: string;
  unidadesVendidas: number;
}
