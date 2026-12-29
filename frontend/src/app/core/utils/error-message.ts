import { HttpErrorResponse } from '@angular/common/http';
import { ErrorResponse } from '../models/error-response.model';

export function getErrorMessage(error: unknown): string {
  if (error instanceof HttpErrorResponse) {
    const body = error.error as ErrorResponse | null;

    if (body?.message) {
      return body.message;
    }

    return `Request failed with status ${error.status}`;
  }

  return 'An unexpected error occurred';
}