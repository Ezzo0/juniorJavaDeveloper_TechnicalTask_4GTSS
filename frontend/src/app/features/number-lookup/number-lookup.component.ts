import { HttpErrorResponse } from '@angular/common/http';
import { TitleCasePipe } from '@angular/common';
import { ChangeDetectorRef, Component, signal } from '@angular/core';
import { FormControl, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';

import { NumberStatus } from '../../core/models/number-status.model';
import { MnpApiService } from '../../core/services/mnp-api.service';
import { getErrorMessage } from '../../core/utils/error-message';

@Component({
  standalone: true,
  imports: [FormsModule, ReactiveFormsModule, TitleCasePipe],
  templateUrl: './number-lookup.component.html'
})
export class NumberLookupComponent {
  readonly result = signal<NumberStatus | null>(null);
  readonly error = signal('');
  readonly loading = signal(false);

  readonly phoneNumber = new FormControl('', {
    nonNullable: true,
    validators: [
      Validators.required,
      Validators.pattern(/^01[012][0-9]{8}$/)
    ]
  });

  constructor(
    private readonly api: MnpApiService,
    private readonly changeDetectorRef: ChangeDetectorRef
  ) {}

  search(): void {
    this.error.set('');
    this.result.set(null);

    if (this.phoneNumber.invalid) {
      this.phoneNumber.markAllAsTouched();
      return;
    }

    this.loading.set(true);
    this.api.getNumberStatus(this.phoneNumber.value).subscribe({
      next: status => {
        this.result.set(status);
        this.loading.set(false);
        this.changeDetectorRef.markForCheck();
      },
      error: (error: HttpErrorResponse) => {
        this.error.set(getErrorMessage(error));
        this.loading.set(false);
        this.changeDetectorRef.markForCheck();
      }
    });
  }
}
