import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { GenreResponse } from './genre.model';
import { GenreService } from './genre.service';

@Component({
  selector: 'app-genres-page',
  imports: [RouterLink],
  templateUrl: './genres-page.html',
  styleUrl: './genres-page.css',
})
export class GenresPage {
  private readonly genreService = inject(GenreService);

  protected readonly genres = signal<GenreResponse[]>([]);
  protected readonly loading = signal(true);
  protected readonly error = signal<string | null>(null);

  constructor() {
    this.load();
  }

  protected load(search?: string): void {
    this.loading.set(true);
    this.error.set(null);
    this.genreService.list({ search, sort: 'name,asc', size: 100 }).subscribe({
      next: (response) => {
        this.genres.set(response.content);
        this.loading.set(false);
      },
      error: () => {
        this.error.set('No se pudieron cargar los géneros.');
        this.loading.set(false);
      },
    });
  }

  protected onSearch(value: string): void {
    this.load(value.trim() || undefined);
  }

  protected parentName(genre: GenreResponse): string {
    if (genre.parentGenreId === null) return '—';
    return (
      this.genres().find((candidate) => candidate.id === genre.parentGenreId)?.name ??
      `#${genre.parentGenreId}`
    );
  }
}
