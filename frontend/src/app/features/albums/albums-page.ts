import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AlbumService } from './album.service';
import { AlbumSummary } from './album.model';

@Component({
  selector: 'app-albums-page',
  imports: [RouterLink],
  templateUrl: './albums-page.html',
  styleUrl: './albums-page.css',
})
export class AlbumsPage {
  private readonly albumService = inject(AlbumService);

  protected readonly albums = signal<AlbumSummary[]>([]);
  protected readonly loading = signal(true);
  protected readonly error = signal<string | null>(null);

  constructor() {
    this.load();
  }

  protected load(search?: string): void {
    this.loading.set(true);
    this.error.set(null);
    this.albumService.list({ search, sort: 'title,asc', size: 50 }).subscribe({
      next: (response) => {
        this.albums.set(response.content);
        this.loading.set(false);
      },
      error: () => {
        this.error.set('No se pudieron cargar los álbumes.');
        this.loading.set(false);
      },
    });
  }

  protected onSearch(value: string): void {
    this.load(value.trim() || undefined);
  }

  protected artistNames(album: AlbumSummary): string {
    return album.artists.map((artist) => artist.name).join(', ') || '—';
  }

  protected genreNames(album: AlbumSummary): string {
    return album.genres.map((genre) => genre.name).join(', ') || '—';
  }
}
