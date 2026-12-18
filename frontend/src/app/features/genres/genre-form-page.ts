import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { GenreRequest, GenreResponse } from './genre.model';
import { GenreService } from './genre.service';
import { apiErrorMessage } from '../../shared/api-error';

@Component({
  selector: 'app-genre-form-page',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './genre-form-page.html',
  styleUrl: './genre-form-page.css',
})
export class GenreFormPage {
  private readonly fb = inject(FormBuilder);
  private readonly genreService = inject(GenreService);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);

  protected readonly genreId = signal<number | null>(this.readId());
  protected readonly genres = signal<GenreResponse[]>([]);
  protected readonly loading = signal(this.genreId() !== null);
  protected readonly saving = signal(false);
  protected readonly submitError = signal<string | null>(null);

  protected readonly form = this.fb.group({
    name: this.fb.nonNullable.control('', [Validators.required, Validators.maxLength(120)]),
    description: this.fb.control<string | null>(null),
    parentGenreId: this.fb.control<number | null>(null),
  });

  constructor() {
    this.genreService.list({ size: 100, sort: 'name,asc' }).subscribe({
      next: (response) => this.genres.set(response.content),
      error: () => this.submitError.set('No se pudieron cargar los géneros.'),
    });

    const id = this.genreId();
    if (id !== null) {
      this.genreService.getById(id).subscribe({
        next: (genre) => {
          this.form.patchValue({
            name: genre.name,
            description: genre.description,
            parentGenreId: genre.parentGenreId,
          });
          this.loading.set(false);
        },
        error: () => {
          this.submitError.set('No se pudo cargar el género.');
          this.loading.set(false);
        },
      });
    }
  }

  protected isEdit(): boolean {
    return this.genreId() !== null;
  }

  protected submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const value = this.form.getRawValue();
    const id = this.genreId();

    if (id !== null && value.parentGenreId === id) {
      this.submitError.set('Un género no puede ser su propio padre.');
      return;
    }

    const request: GenreRequest = {
      name: value.name.trim(),
      description: this.emptyToNull(value.description),
      parentGenreId: value.parentGenreId,
    };

    this.saving.set(true);
    this.submitError.set(null);

    const request$ =
      id === null ? this.genreService.create(request) : this.genreService.update(id, request);

    request$.subscribe({
      next: (saved) => this.router.navigate(['/genres', saved.id]),
      error: (err) => {
        this.submitError.set(
          apiErrorMessage(
            err,
            'No se pudo guardar el género. Revisa los datos e inténtalo de nuevo.',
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
