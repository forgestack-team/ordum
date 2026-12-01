import { Component, inject, OnInit, signal } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { HeaderComponent } from './header/header.component';
import { SidebarComponent } from './sidebar/sidebar.component';
import { ApiState } from '../../features/dashboard/dashboard';
import { ApiStatus } from '../../features/dashboard/services/api-status';

@Component({
  selector: 'app-shell',
  imports: [RouterOutlet, HeaderComponent, SidebarComponent],
  templateUrl: './shell.component.html',
  styleUrl: './shell.component.scss',
})
export class ShellComponent implements OnInit {
  private readonly apiStatusService = inject(ApiStatus);
  protected readonly apiState = signal<ApiState>('checking');

  ngOnInit(): void {
    this.apiStatusService.getHealth().subscribe({
      next: () => this.apiState.set('online'),
      error: () => this.apiState.set('offline'),
    });
  }
}
