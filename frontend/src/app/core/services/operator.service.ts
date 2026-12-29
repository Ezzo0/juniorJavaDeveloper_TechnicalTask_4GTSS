import { Injectable, signal } from '@angular/core';

export type OperatorCode =
  | 'vodafone'
  | 'orange'
  | 'etisalat';

@Injectable({ providedIn: 'root' })
export class OperatorService {
  private static readonly STORAGE_KEY = 'organization';
  private static readonly DEFAULT_OPERATOR: OperatorCode = 'vodafone';

  readonly operators: OperatorCode[] = [
    'vodafone',
    'orange',
    'etisalat'
  ];

  readonly selected = signal<OperatorCode>(
    this.readStoredOperator()
  );

  select(operator: OperatorCode): void {
    const normalized = this.normalize(operator);
    this.selected.set(normalized);
    localStorage.setItem(OperatorService.STORAGE_KEY, normalized);
  }

  private readStoredOperator(): OperatorCode {
    const stored = localStorage.getItem(OperatorService.STORAGE_KEY);
    const operator = this.normalize(stored);

    localStorage.setItem(OperatorService.STORAGE_KEY, operator);

    return operator;
  }

  private normalize(value: string | null): OperatorCode {
    return value !== null
      && this.operators.includes(value.trim().toLowerCase() as OperatorCode)
      ? value.trim().toLowerCase() as OperatorCode
      : OperatorService.DEFAULT_OPERATOR;
  }
}