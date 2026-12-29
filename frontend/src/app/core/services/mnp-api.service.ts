import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { Page } from '../models/porting-request.model';
import { PortingRequest } from '../models/porting-request.model';
import { NumberStatus } from '../models/number-status.model';
import { PortingStatus } from '../models/porting-request.model';

@Injectable({ providedIn: 'root' })
export class MnpApiService {
  private readonly baseUrl = '/api/v1';

  constructor(private readonly http: HttpClient) {}

  createRequest(phoneNumber: string): Observable<PortingRequest> {
    return this.http.post<PortingRequest>(
      `${this.baseUrl}/porting-requests`,
      { phoneNumber }
    );
  }

  getRequests(
    page: number,
    size: number,
    status?: PortingStatus
  ): Observable<Page<PortingRequest>> {
    let params = new HttpParams()
      .set('page', page)
      .set('size', size)
      .set('sort', 'createdAt,desc');

    if (status) {
      params = params.set('status', status);
    }

    return this.http.get<Page<PortingRequest>>(
      `${this.baseUrl}/porting-requests`,
      { params }
    );
  }

  getRequest(id: number): Observable<PortingRequest> {
    return this.http.get<PortingRequest>(
      `${this.baseUrl}/porting-requests/${id}`
    );
  }

  acceptRequest(id: number): Observable<PortingRequest> {
    return this.http.post<PortingRequest>(
      `${this.baseUrl}/porting-requests/${id}/accept`,
      {}
    );
  }

  rejectRequest(id: number): Observable<PortingRequest> {
    return this.http.post<PortingRequest>(
      `${this.baseUrl}/porting-requests/${id}/reject`,
      {}
    );
  }

  getNumberStatus(phoneNumber: string): Observable<NumberStatus> {
    return this.http.get<NumberStatus>(
      `${this.baseUrl}/numbers/${phoneNumber}`
    );
  }
}