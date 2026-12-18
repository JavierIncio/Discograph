import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { CollectionSummary } from './collection.model';
import { CollectionService } from './collection.service';

@Component({
  selector: 'app-collections-page',
  imports: [RouterLink],
  templateUrl: './collections-page.html',
  styleUrl: './collections-page.css',
})
export class CollectionsPage {
  private readonly collectionService = inject(CollectionService);

  protected readonly collections = signal<CollectionSummary[]>([]);
  protected readonly loading = signal(true);
  protected readonly error = signal<string | null>(null);

  constructor() {
    this.load();
  }

  protected load(search?: string): void {
    this.loading.set(true);
    this.error.set(null);
    this.collectionService.list({ search, sort: 'name,asc', size: 100 }).subscribe({
      next: (response) => {
        this.collections.set(response.content);
        this.loading.set(false);
      },
      error: () => {
        this.error.set('No se pudieron cargar las colecciones.');
        this.loading.set(false);
      },
    });
  }

  protected onSearch(value: string): void {
    this.load(value.trim() || undefined);
  }
}
