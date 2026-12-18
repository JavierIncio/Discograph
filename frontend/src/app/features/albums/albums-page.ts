import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AlbumService } from './album.service';
import { AlbumSummary, ReleaseFormat } from './album.model';
import { LabelService } from '../labels/label.service';
import { LabelResponse } from '../labels/label.model';
import { CollectionService } from '../collections/collection.service';
import { CollectionSummary } from '../collections/collection.model';

@Component({
  selector: 'app-albums-page',
  imports: [RouterLink],
  templateUrl: './albums-page.html',
  styleUrl: './albums-page.css',
})
export class AlbumsPage {
  private readonly albumService = inject(AlbumService);
  private readonly labelService = inject(LabelService);
  private readonly collectionService = inject(CollectionService);

  protected readonly albums = signal<AlbumSummary[]>([]);
  protected readonly labels = signal<LabelResponse[]>([]);
  protected readonly collections = signal<CollectionSummary[]>([]);
  protected readonly loading = signal(true);
  protected readonly error = signal<string | null>(null);

  protected readonly search = signal('');
  protected readonly selectedFormat = signal<ReleaseFormat | ''>('');
  protected readonly selectedLabelId = signal<number | null>(null);
  protected readonly selectedCollectionId = signal<number | null>(null);

  protected readonly formats: ReleaseFormat[] = ['VINYL', 'CD', 'CASSETTE', 'DIGITAL', 'OTHER'];

  constructor() {
    this.load();
    this.labelService.list({ size: 100, sort: 'name,asc' }).subscribe({
      next: (response) => this.labels.set(response.content),
      error: () => this.labels.set([]),
    });
    this.collectionService.list({ size: 100, sort: 'name,asc' }).subscribe({
      next: (response) => this.collections.set(response.content),
      error: () => this.collections.set([]),
    });
  }

  protected load(): void {
    this.loading.set(true);
    this.error.set(null);
    this.albumService
      .list({
        search: this.search().trim() || undefined,
        sort: 'title,asc',
        size: 50,
        format: this.selectedFormat() || undefined,
        labelId: this.selectedLabelId() ?? undefined,
        collectionId: this.selectedCollectionId() ?? undefined,
      })
      .subscribe({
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
    this.search.set(value);
    this.load();
  }

  protected onFormatChange(value: string): void {
    this.selectedFormat.set((value as ReleaseFormat) || '');
    this.load();
  }

  protected onLabelChange(value: string): void {
    this.selectedLabelId.set(value ? Number(value) : null);
    this.load();
  }

  protected onCollectionChange(value: string): void {
    this.selectedCollectionId.set(value ? Number(value) : null);
    this.load();
  }

  protected clearFilters(): void {
    this.search.set('');
    this.selectedFormat.set('');
    this.selectedLabelId.set(null);
    this.selectedCollectionId.set(null);
    this.load();
  }

  protected artistNames(album: AlbumSummary): string {
    return album.artists.map((artist) => artist.name).join(', ') || '-';
  }

  protected genreNames(album: AlbumSummary): string {
    return album.genres.map((genre) => genre.name).join(', ') || '-';
  }
}
