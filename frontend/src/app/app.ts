import { Component, inject, signal } from '@angular/core';
import { PingResponse, PingService } from './core/api/ping.service';

@Component({
  imports: [],
  selector: 'app-root',
  styleUrl: './app.css',
  templateUrl: './app.html',
})
export class App {
  private readonly pingService = inject(PingService);

  protected readonly ping = signal<PingResponse | null>(null);
  protected readonly error = signal<string | null>(null);

  constructor() {
    this.pingService.ping().subscribe({
      next: (response) => this.ping.set(response),
      error: () => this.error.set('No se pudo contactar con el backend'),
    });
  }
}
