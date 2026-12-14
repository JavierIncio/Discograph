import { Component, inject, signal } from '@angular/core';
import { ArtistService } from './artist.service';
import { ArtistSummary } from './artist.model';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-artists-page',
  imports: [RouterLink],
  templateUrl: './artists-page.html',
  styleUrl: './artists-page.css',
})
export class ArtistsPage {
  private readonly artistService = inject(ArtistService);

  protected readonly artists = signal<ArtistSummary[]>([]);
  protected readonly loading = signal<boolean>(true);
  protected readonly error = signal<string | null>(null);

  constructor() {
    this.load();
  }

  protected load(search?: string): void {
    this.loading.set(true);
    this.error.set(null);
    this.artistService.list({ search, sort: 'name,asc', size: 50 }).subscribe({
      next: (response) => {
        this.artists.set(response.content);
        this.loading.set(false);
      },
      error: () => {
        this.error.set('No se pudieron cargar los artistas.');
        this.loading.set(false);
      },
    });
  }

  protected onSearch(value: string): void {
    this.load(value.trim() || undefined);
  }
}
