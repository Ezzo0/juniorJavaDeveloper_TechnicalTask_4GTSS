import { Injectable, signal } from '@angular/core';

export type OperatorCode =
  | 'vodafone'
  | 'orange'
  | 'etisalat';

@Injectable({ providedIn: 'root' })
export class OperatorService {
  readonly operators: OperatorCode[] = [
    'vodafone',
    'orange',
    'etisalat'
  ];

  readonly selected = signal<OperatorCode>(
    this.readStoredOperator()
  );

  select(operator: OperatorCode): void {
    this.selected.set(operator);
    localStorage.setItem('organization', operator);
  }

  private readStoredOperator(): OperatorCode {
    const stored = localStorage.getItem('organization');

    return this.operators.includes(stored as OperatorCode)
      ? stored as OperatorCode
      : 'vodafone';
  }
}