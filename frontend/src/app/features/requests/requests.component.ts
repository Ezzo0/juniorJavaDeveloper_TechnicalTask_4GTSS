import { HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectorRef, Component, effect, OnDestroy, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { interval, Subscription } from 'rxjs';

import { PortingRequest, PortingStatus } from '../../core/models/porting-request.model';
import { MnpApiService } from '../../core/services/mnp-api.service';
import { OperatorService } from '../../core/services/operator.service';
import { getErrorMessage } from '../../core/utils/error-message';
import { StatusBadgeComponent } from '../../shared/components/status-badge/status-badge.component';
import { LoadingSpinnerComponent } from '../../shared/components/loading-spinner/loading-spinner.component';

@Component({
  standalone: true,
  imports: [FormsModule, StatusBadgeComponent, LoadingSpinnerComponent],
  templateUrl: './requests.component.html'
})
export class RequestsComponent implements OnInit, OnDestroy {
  readonly requests = signal<PortingRequest[]>([]);
  readonly status = signal<PortingStatus | ''>('');
  readonly error = signal('');
  readonly loading = signal(false);
  readonly page = signal(0);
  readonly totalPages = signal(0);
  readonly now = signal(Date.now());

  private countdownSubscription?: Subscription;
  private requestSequence = 0;

  constructor(
    private readonly api: MnpApiService,
    readonly operators: OperatorService,
    private readonly changeDetectorRef: ChangeDetectorRef
  ) {
    effect(() => {
      this.operators.selected();
      this.loadRequests();
    });
  }

  ngOnInit(): void {
    this.loadRequests();
    this.countdownSubscription = interval(1000).subscribe(() => {
      this.now.set(Date.now());
    });
  }

  ngOnDestroy(): void {
    this.countdownSubscription?.unsubscribe();
  }

  loadRequests(): void {
    const sequence = ++this.requestSequence;
    this.loading.set(true);
    this.error.set('');

    this.api.getRequests(
      this.page(),
      6,
      this.status() || undefined
    ).subscribe({
      next: response => {
        if (sequence !== this.requestSequence) {
          return;
        }

        this.requests.set(response.content);
        this.totalPages.set(response.totalPages);
        this.loading.set(false);
        this.changeDetectorRef.markForCheck();
      },
      error: (error: HttpErrorResponse) => {
        if (sequence !== this.requestSequence) {
          return;
        }

        this.error.set(getErrorMessage(error));
        this.loading.set(false);
        this.changeDetectorRef.markForCheck();
      }
    });
  }

  accept(request: PortingRequest): void {
    this.api.acceptRequest(request.id).subscribe({
      next: () => this.loadRequests(),
      error: (error: HttpErrorResponse) => {
        this.error.set(getErrorMessage(error));
      }
    });
  }

  reject(request: PortingRequest): void {
    this.api.rejectRequest(request.id).subscribe({
      next: () => this.loadRequests(),
      error: (error: HttpErrorResponse) => {
        this.error.set(getErrorMessage(error));
      }
    });
  }

  canRespond(request: PortingRequest): boolean {
    return request.status === 'PENDING'
      && request.donor === this.operators.selected()
      && this.hasResponseTimeRemaining(request);
  }

  selectStatus(status: PortingStatus | ''): void {
    this.status.set(status);
    this.page.set(0);
    this.loadRequests();
  }

  isRecipient(request: PortingRequest): boolean {
    return request.status === 'PENDING'
      && request.recipient === this.operators.selected()
      && request.donor !== this.operators.selected()
      && this.hasResponseTimeRemaining(request);
  }

  hasResponseTimeRemaining(request: PortingRequest): boolean {
    if (request.status !== 'PENDING') {
      return false;
    }

    const expiresAt = request.expiresAt
      ?? new Date(
          new Date(request.createdAt).getTime() + 2 * 60 * 1000
        ).toISOString();

    return new Date(expiresAt).getTime() > this.now();
  }

  remainingTime(request: PortingRequest): string {
    if (request.status !== 'PENDING') {
      return '';
    }

    const expiresAt = request.expiresAt
      ?? new Date(
          new Date(request.createdAt).getTime() + 2 * 60 * 1000
        ).toISOString();
    const milliseconds = new Date(expiresAt).getTime() - this.now();

    if (milliseconds <= 0) {
      return 'Expired';
    }

    const seconds = Math.ceil(milliseconds / 1000);
    const minutes = Math.floor(seconds / 60);
    const remainingSeconds = seconds % 60;

    return `${minutes}:${remainingSeconds.toString().padStart(2, '0')}`;
  }

  changePage(page: number): void {
    this.page.set(page);
    this.loadRequests();
  }
}
