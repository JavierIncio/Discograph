import { Component, inject, signal } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { ArtistResponse } from './artist.model';
import { ArtistService } from './artist.service';
import { KeyValuePipe } from '@angular/common';
import { AlbumSummary } from '../albums/album.model';

@Component({
  selector: 'app-artist-detail-page',
  imports: [RouterLink, KeyValuePipe],
  templateUrl: './artist-detail-page.html',
  styleUrl: './artist-detail-page.css',
})
export class ArtistDetailPage {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly artistService = inject(ArtistService);

  protected readonly artist = signal<ArtistResponse | null>(null);
  protected readonly loading = signal(true);
  protected readonly error = signal<string | null>(null);
  protected readonly deleting = signal(false);

  protected readonly albums = signal<AlbumSummary[]>([]);
  protected readonly albumsLoading = signal(false);
  protected readonly albumsError = signal<string | null>(null);

  constructor() {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    if (!Number.isFinite(id)) {
      this.error.set('Identificador de artista no válido.');
      this.loading.set(false);
      return;
    }

    this.artistService.getById(id).subscribe({
      next: (artist) => {
        this.artist.set(artist);
        this.loading.set(false);
        this.loadAlbums(id);
      },
      error: () => {
        this.error.set('No se pudo cargar el artista.');
        this.loading.set(false);
      },
    });
  }

  protected deleteArtist(): void {
    const artist = this.artist();
    if (!artist) return;
    if (!window.confirm(`¿Eliminar a "${artist.name}"? Esta acción no se puede deshacer.`)) return;

    this.deleting.set(true);
    this.error.set(null);
    this.artistService.delete(artist.id).subscribe({
      next: () => this.router.navigate(['/artists']),
      error: () => {
        this.error.set(
          'No se pudo eliminar el artista. Puede que tenga álbumes o pistas asociados.',
        );
        this.deleting.set(false);
      },
    });
  }

  private loadAlbums(artistId: number): void {
    this.albumsLoading.set(true);
    this.albumsError.set(null);
    this.artistService
      .listAlbums(artistId, { sort: 'originalReleaseDate,asc', size: 100 })
      .subscribe({
        next: (response) => {
          this.albums.set(response.content);
          this.albumsLoading.set(false);
        },
        error: () => {
          this.albumsError.set('No se pudieron cargar los álbumes del artista.');
          this.albumsLoading.set(false);
        },
      });
  }
}
