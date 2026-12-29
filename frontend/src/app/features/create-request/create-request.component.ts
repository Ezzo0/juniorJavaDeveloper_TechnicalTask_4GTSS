import { HttpErrorResponse } from '@angular/common/http';
import { Component, signal } from '@angular/core';
import { FormControl, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';

import { MnpApiService } from '../../core/services/mnp-api.service';
import { getErrorMessage } from '../../core/utils/error-message';

@Component({
  standalone: true,
  imports: [FormsModule, ReactiveFormsModule],
  templateUrl: './create-request.component.html'
})
export class CreateRequestComponent {
  readonly error = signal('');
  readonly success = signal('');
  readonly submitting = signal(false);

  readonly phoneNumber = new FormControl('', {
    nonNullable: true,
    validators: [
      Validators.required,
      Validators.pattern(/^01[012][0-9]{8}$/)
    ]
  });

  constructor(private readonly api: MnpApiService) {}

  submit(): void {
    this.error.set('');
    this.success.set('');
    this.submitting.set(true);

    if (this.phoneNumber.invalid) {
      this.phoneNumber.markAllAsTouched();
      this.submitting.set(false);
      return;
    }

    this.api.createRequest(this.phoneNumber.value).subscribe({
      next: request => {
        this.success.set(`Request ${request.id} was created successfully`);
        this.phoneNumber.reset('');
        this.submitting.set(false);
      },
      error: (error: HttpErrorResponse) => {
        this.error.set(getErrorMessage(error));
        this.submitting.set(false);
      }
    });
  }
}
