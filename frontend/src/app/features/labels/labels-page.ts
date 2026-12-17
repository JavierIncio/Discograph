import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { LabelResponse } from './label.model';
import { LabelService } from './label.service';

@Component({
  selector: 'app-labels-page',
  imports: [RouterLink],
  templateUrl: './labels-page.html',
  styleUrl: './labels-page.css',
})
export class LabelsPage {
  private readonly labelService = inject(LabelService);

  protected readonly labels = signal<LabelResponse[]>([]);
  protected readonly loading = signal(true);
  protected readonly error = signal<string | null>(null);

  constructor() {
    this.load();
  }

  protected load(search?: string): void {
    this.loading.set(true);
    this.error.set(null);
    this.labelService.list({ search, sort: 'name,asc', size: 100 }).subscribe({
      next: (response) => {
        this.labels.set(response.content);
        this.loading.set(false);
      },
      error: () => {
        this.error.set('No se pudieron cargar los sellos.');
        this.loading.set(false);
      },
    });
  }

  protected onSearch(value: string): void {
    this.load(value.trim() || undefined);
  }
}
