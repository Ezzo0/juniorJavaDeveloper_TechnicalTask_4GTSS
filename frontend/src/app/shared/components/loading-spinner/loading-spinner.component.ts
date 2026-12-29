import { Component, input } from '@angular/core';

@Component({
  selector: 'app-loading-spinner',
  standalone: true,
  template: `
    <div class="loading" role="status" aria-live="polite">
      <span class="spinner"></span>
      @if (label()) {
        <span>{{ label() }}</span>
      }
    </div>
  `,
  styles: [`
    .loading {
      display: flex;
      align-items: center;
      justify-content: center;
      gap: 10px;
      min-height: 90px;
      color: #475467;
    }
    .spinner {
      width: 18px;
      height: 18px;
      border: 2px solid #d0d5dd;
      border-top-color: #1d4ed8;
      border-radius: 50%;
      animation: spin 0.7s linear infinite;
    }
    @keyframes spin {
      to { transform: rotate(360deg); }
    }
  `]
})
export class LoadingSpinnerComponent {
  readonly label = input('');
}
