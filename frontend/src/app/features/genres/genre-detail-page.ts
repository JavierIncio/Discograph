import { Component, inject, signal } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { GenreResponse } from './genre.model';
import { GenreService } from './genre.service';

@Component({
  selector: 'app-genre-detail-page',
  imports: [RouterLink],
  templateUrl: './genre-detail-page.html',
  styleUrl: './genre-detail-page.css',
})
export class GenreDetailPage {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly genreService = inject(GenreService);

  protected readonly genre = signal<GenreResponse | null>(null);
  protected readonly allGenres = signal<GenreResponse[]>([]);
  protected readonly loading = signal(true);
  protected readonly error = signal<string | null>(null);
  protected readonly deleting = signal(false);

  constructor() {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    if (!Number.isFinite(id)) {
      this.error.set('Identificador de género no válido.');
      this.loading.set(false);
      return;
    }

    this.genreService.getById(id).subscribe({
      next: (genre) => {
        this.genre.set(genre);
        this.loading.set(false);
      },
      error: () => {
        this.error.set('No se pudo cargar el género.');
        this.loading.set(false);
      },
    });

    this.genreService.list({ size: 100, sort: 'name,asc' }).subscribe({
      next: (response) => this.allGenres.set(response.content),
      error: () => this.allGenres.set([]),
    });
  }

  protected parentName(): string {
    const genre = this.genre();
    if (!genre || genre.parentGenreId === null) return '—';
    return (
      this.allGenres().find((candidate) => candidate.id === genre.parentGenreId)?.name ??
      `#${genre.parentGenreId}`
    );
  }

  protected deleteGenre(): void {
    const genre = this.genre();
    if (!genre) return;
    if (!window.confirm(`¿Eliminar "${genre.name}"?`)) return;

    this.deleting.set(true);
    this.error.set(null);
    this.genreService.delete(genre.id).subscribe({
      next: () => this.router.navigate(['/genres']),
      error: () => {
        this.error.set('No se pudo eliminar el género. Puede que esté asociado a algún álbum.');
        this.deleting.set(false);
      },
    });
  }
}
