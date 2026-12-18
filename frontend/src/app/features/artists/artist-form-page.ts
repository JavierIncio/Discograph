import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { ArtistRequest, ArtistType } from './artist.model';
import { ArtistService } from './artist.service';
import { apiErrorMessage } from '../../shared/api-error';

@Component({
  selector: 'app-artist-form-page',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './artist-form-page.html',
  styleUrl: './artist-form-page.css',
})
export class ArtistFormPage {
  private readonly fb = inject(FormBuilder);
  private readonly artistService = inject(ArtistService);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);

  protected readonly artistId = signal<number | null>(this.readId());
  protected readonly loading = signal(this.artistId() !== null);
  protected readonly saving = signal(false);
  protected readonly submitError = signal<string | null>(null);
  protected readonly externalIds = signal<Record<string, string> | null>(null);
  protected readonly artistTypes: ArtistType[] = ['PERSON', 'GROUP', 'ORCHESTRA', 'OTHER'];

  protected readonly form = this.fb.group({
    name: this.fb.nonNullable.control('', [Validators.required, Validators.maxLength(255)]),
    sortName: this.fb.control<string | null>(null, [Validators.maxLength(255)]),
    artistType: this.fb.control<ArtistType>('OTHER'),
    beginDate: this.fb.control<string | null>(null),
    endDate: this.fb.control<string | null>(null),
    countryCode: this.fb.control<string | null>(null, [Validators.pattern(/^[A-Za-z]{2}$/)]),
    biography: this.fb.control<string | null>(null),
    imageUrl: this.fb.control<string | null>(null),
  });

  constructor() {
    const id = this.artistId();
    if (id !== null) {
      this.artistService.getById(id).subscribe({
        next: (artist) => {
          this.form.patchValue({
            name: artist.name,
            sortName: artist.sortName,
            artistType: artist.artistType,
            beginDate: artist.beginDate,
            endDate: artist.endDate,
            countryCode: artist.countryCode,
            biography: artist.biography,
            imageUrl: artist.imageUrl,
          });
          this.externalIds.set(artist.externalIds);
          this.loading.set(false);
        },
        error: () => {
          this.submitError.set('No se pudo cargar el artista.');
          this.loading.set(false);
        },
      });
    }
  }

  protected isEdit(): boolean {
    return this.artistId() !== null;
  }

  protected submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.saving.set(true);
    this.submitError.set(null);

    const value = this.form.getRawValue();
    const request: ArtistRequest = {
      name: value.name.trim(),
      sortName: this.emptyToNull(value.sortName),
      artistType: value.artistType,
      beginDate: this.emptyToNull(value.beginDate),
      endDate: this.emptyToNull(value.endDate),
      countryCode: this.emptyToNull(value.countryCode)?.toUpperCase() ?? null,
      biography: this.emptyToNull(value.biography),
      imageUrl: this.emptyToNull(value.imageUrl),
      externalIds: this.externalIds(),
    };

    const id = this.artistId();
    const request$ =
      id === null ? this.artistService.create(request) : this.artistService.update(id, request);

    request$.subscribe({
      next: () => this.router.navigate(id === null ? ['/artists'] : ['/artists', id]),
      error: (err) => {
        this.submitError.set(
          apiErrorMessage(
            err,
            'No se pudo guardar el artista. Revisa los datos e inténtalo de nuevo.',
          ),
        );
        this.saving.set(false);
      },
    });
  }

  private readId(): number | null {
    const raw = this.route.snapshot.paramMap.get('id');
    if (raw === null) return null;
    const id = Number(raw);
    return Number.isFinite(id) ? id : null;
  }

  private emptyToNull(value: string | null): string | null {
    if (value === null) return null;
    const trimmed = value.trim();
    return trimmed === '' ? null : trimmed;
  }
}
