import { Component, inject, signal } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { AlbumDetail } from './album.model';
import { AlbumService } from './album.service';

@Component({
  selector: 'app-album-detail-page',
  imports: [RouterLink],
  templateUrl: './album-detail-page.html',
  styleUrl: './album-detail-page.css',
})
export class AlbumDetailPage {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly albumService = inject(AlbumService);

  protected readonly album = signal<AlbumDetail | null>(null);
  protected readonly loading = signal(true);
  protected readonly error = signal<string | null>(null);
  protected readonly deleting = signal(false);

  constructor() {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    if (!Number.isFinite(id)) {
      this.error.set('Identificador de álbum no válido.');
      this.loading.set(false);
      return;
    }

    this.albumService.getById(id).subscribe({
      next: (album) => {
        this.album.set(album);
        this.loading.set(false);
      },
      error: () => {
        this.error.set('No se pudo cargar el álbum.');
        this.loading.set(false);
      },
    });
  }

  protected deleteAlbum(): void {
    const album = this.album();
    if (!album) return;
    if (!window.confirm(`¿Eliminar "${album.title}"? Esta acción no se puede deshacer.`)) return;

    this.deleting.set(true);
    this.error.set(null);
    this.albumService.delete(album.id).subscribe({
      next: () => this.router.navigate(['/albums']),
      error: () => {
        this.error.set('No se pudo eliminar el álbum.');
        this.deleting.set(false);
      },
    });
  }

  protected artistNames(): string {
    const album = this.album();
    if (!album || album.artists.length === 0) return '—';
    return album.artists.map((a) => a.name).join(', ');
  }

  protected genreNames(): string {
    const album = this.album();
    if (!album || album.genres.length === 0) return '—';
    return album.genres.map((g) => g.name).join(', ');
  }

  protected formatDuration(seconds: number | null): string {
    if (seconds === null || seconds === undefined) return '—';
    const mins = Math.floor(seconds / 60);
    const secs = seconds % 60;
    return `${mins}:${secs.toString().padStart(2, '0')}`;
  }
}
