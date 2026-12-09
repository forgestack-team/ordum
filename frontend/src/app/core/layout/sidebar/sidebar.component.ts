import { Component } from '@angular/core';
import { MatIconModule } from '@angular/material/icon';
import { RouterLink, RouterLinkActive } from '@angular/router';

interface NavItem {
  label: string;
  icon: string;
  route: string;
  enabled?: boolean;
}

@Component({
  selector: 'app-sidebar',
  imports: [RouterLink, RouterLinkActive, MatIconModule],
  templateUrl: './sidebar.component.html',
  styleUrl: './sidebar.component.scss',
})
export class SidebarComponent {
  readonly navItems: NavItem[] = [
    { label: 'Visão geral', icon: 'grid_view', route: '/', enabled: true },
    { label: 'Lançamentos', icon: 'receipt_long', route: '/transactions', enabled: false },
    { label: 'Contas', icon: 'account_balance_wallet', route: '/accounts', enabled: false },
    { label: 'Categorias', icon: 'category', route: '/categories', enabled: false },
    { label: 'Transferências', icon: 'swap_horiz', route: '/transfers', enabled: false },
    { label: 'Recorrências', icon: 'autorenew', route: '/recurrings', enabled: false },
  ];

  readonly bottomItems: NavItem[] = [
    { label: 'Configurações', icon: 'settings', route: '/settings', enabled: false },
  ];
}
