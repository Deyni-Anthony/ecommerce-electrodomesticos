export type EstadoPedido = 'PENDIENTE' | 'CANCELADO';

export interface DetallePedido {
  productoId: number;
  productoNombre: string;
  cantidad: number;
  precioUnitario: number;
  subtotal: number;
}

export interface Pedido {
  id: number;
  clienteId: number;
  clienteNombre: string;
  fecha: string;
  estado: EstadoPedido;
  total: number;
  detalles: DetallePedido[];
}

export interface ItemPedidoRequest {
  productoId: number;
  cantidad: number;
}

export interface PedidoRequest {
  items: ItemPedidoRequest[];
}
