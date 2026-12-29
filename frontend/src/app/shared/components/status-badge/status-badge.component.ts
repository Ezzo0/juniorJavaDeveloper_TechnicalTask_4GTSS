import { Component, input } from '@angular/core';

import { PortingStatus } from '../../../core/models/porting-request.model';

@Component({
  selector: 'app-status-badge',
  standalone: true,
  template: `
    <span class="badge" [class]="status().toLowerCase()">
      {{ label() }}
    </span>
  `,
  styles: [`
    .badge {
      display: inline-flex;
      align-items: center;
      border-radius: 999px;
      padding: 3px 9px;
      font-size: 12px;
      font-weight: 700;
    }
    .pending { color: #93370d; background: #fef0c7; }
    .accepted { color: #067647; background: #dcfae6; }
    .rejected, .canceled { color: #b42318; background: #fee4e2; }
  `]
})
export class StatusBadgeComponent {
  readonly status = input.required<PortingStatus>();

  label(): string {
    return this.status().charAt(0)
      + this.status().slice(1).toLowerCase();
  }
}
