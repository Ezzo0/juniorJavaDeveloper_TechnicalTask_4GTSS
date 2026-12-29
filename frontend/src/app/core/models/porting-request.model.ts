export type PortingStatus =
  | 'PENDING'
  | 'ACCEPTED'
  | 'REJECTED'
  | 'CANCELED';

export interface PortingRequest {
  id: number;
  phoneNumber: string;
  donor: string;
  recipient: string;
  status: PortingStatus;
  createdAt: string;
  updatedAt: string;
  expiresAt?: string;
}

export interface Page<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
  first: boolean;
  last: boolean;
}