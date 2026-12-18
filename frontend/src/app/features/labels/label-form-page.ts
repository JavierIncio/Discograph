import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { LabelRequest } from './label.model';
import { LabelService } from './label.service';
import { apiErrorMessage } from '../../shared/api-error';

@Component({
  selector: 'app-label-form-page',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './label-form-page.html',
  styleUrl: './label-form-page.css',
})
export class LabelFormPage {
  private readonly fb = inject(FormBuilder);
  private readonly labelService = inject(LabelService);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);

  protected readonly labelId = signal<number | null>(this.readId());
  protected readonly loading = signal(this.labelId() !== null);
  protected readonly saving = signal(false);
  protected readonly submitError = signal<string | null>(null);

  protected readonly form = this.fb.group({
    name: this.fb.nonNullable.control('', [Validators.required, Validators.maxLength(255)]),
    countryCode: this.fb.control<string | null>(null, [Validators.pattern(/^[A-Za-z]{2}$/)]),
    website: this.fb.control<string | null>(null),
    description: this.fb.control<string | null>(null),
  });

  constructor() {
    const id = this.labelId();
    if (id !== null) {
      this.labelService.getById(id).subscribe({
        next: (label) => {
          this.form.patchValue({
            name: label.name,
            countryCode: label.countryCode,
            website: label.website,
            description: label.description,
          });
          this.loading.set(false);
        },
        error: () => {
          this.submitError.set('No se pudo cargar el sello.');
          this.loading.set(false);
        },
      });
    }
  }

  protected isEdit(): boolean {
    return this.labelId() !== null;
  }

  protected submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.saving.set(true);
    this.submitError.set(null);

    const value = this.form.getRawValue();
    const request: LabelRequest = {
      name: value.name.trim(),
      countryCode: this.emptyToNull(value.countryCode)?.toUpperCase() ?? null,
      website: this.emptyToNull(value.website),
      description: this.emptyToNull(value.description),
    };

    const id = this.labelId();
    const request$ =
      id === null ? this.labelService.create(request) : this.labelService.update(id, request);

    request$.subscribe({
      next: () => this.router.navigate(id === null ? ['/labels'] : ['/labels', id]),
      error: (err) => {
        this.submitError.set(
          apiErrorMessage(
            err,
            'No se pudo guardar el sello. Revisa los datos e inténtalo de nuevo.',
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
