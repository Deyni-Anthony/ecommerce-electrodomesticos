import { Routes } from '@angular/router';
import { inicioGuard, rolGuard, soloInvitadoGuard } from './core/guards/auth.guard';

const soloCliente = [rolGuard('CLIENTE')];
const soloAdmin = [rolGuard('ADMIN')];

export const routes: Routes = [
  // La raíz redirige según haya sesión o no
  { path: '', pathMatch: 'full', canActivate: [inicioGuard], children: [] },

  // Públicas (solo sin sesión)
  {
    path: 'login',
    canActivate: [soloInvitadoGuard],
    loadComponent: () => import('./features/auth/login/login.component').then((m) => m.LoginComponent),
  },
  {
    path: 'registro',
    canActivate: [soloInvitadoGuard],
    loadComponent: () => import('./features/auth/registro/registro.component').then((m) => m.RegistroComponent),
  },

  // Rol CLIENTE
  {
    path: 'productos',
    canActivate: soloCliente,
    loadComponent: () => import('./features/productos/catalogo/catalogo.component').then((m) => m.CatalogoComponent),
  },
  {
    path: 'pedidos/nuevo',
    canActivate: soloCliente,
    loadComponent: () => import('./features/pedidos/nuevo-pedido/nuevo-pedido.component').then((m) => m.NuevoPedidoComponent),
  },
  {
    path: 'pedidos',
    canActivate: soloCliente,
    loadComponent: () => import('./features/pedidos/mis-pedidos/mis-pedidos.component').then((m) => m.MisPedidosComponent),
  },
  {
    path: 'perfil',
    canActivate: soloCliente,
    loadComponent: () => import('./features/clientes/perfil/perfil.component').then((m) => m.PerfilComponent),
  },

  // Rol ADMIN
  {
    path: 'admin/productos',
    canActivate: soloAdmin,
    loadComponent: () => import('./features/productos/admin-productos/admin-productos.component').then((m) => m.AdminProductosComponent),
  },
  {
    path: 'admin/productos/nuevo',
    canActivate: soloAdmin,
    loadComponent: () => import('./features/productos/producto-form/producto-form.component').then((m) => m.ProductoFormComponent),
  },
  {
    path: 'admin/productos/:id/editar',
    canActivate: soloAdmin,
    loadComponent: () => import('./features/productos/producto-form/producto-form.component').then((m) => m.ProductoFormComponent),
  },
  {
    path: 'admin/clientes',
    canActivate: soloAdmin,
    loadComponent: () => import('./features/clientes/admin-clientes/admin-clientes.component').then((m) => m.AdminClientesComponent),
  },
  {
    path: 'admin/reportes',
    canActivate: soloAdmin,
    loadComponent: () => import('./features/reportes/panel-reportes/panel-reportes.component').then((m) => m.PanelReportesComponent),
  },
  {
    path: 'admin/pedidos',
    canActivate: soloAdmin,
    loadComponent: () => import('./features/pedidos/admin-pedidos/admin-pedidos.component').then((m) => m.AdminPedidosComponent),
  },

  { path: '**', redirectTo: '' },
];
