export type RequestStatus =
  | 'PENDING'
  | 'ASSIGNED'
  | 'IN_PROGRESS'
  | 'COMPLETED';

export interface SupportRequest {
  id: number;
  requestCode: string;
  userId: number;
  userFullName: string;
  deviceId: number;
  deviceCode: string;
  deviceName: string;
  technicianId: number | null;
  technicianFullName: string | null;
  title: string;
  description: string;
  status: RequestStatus;
  createdAt: string;
  updatedAt: string;
}

export interface CreateRequestDto {
  deviceId: number;
  title: string;
  description: string;
}

export interface AssignRequestDto {
  technicianId: number;
}

export interface UpdateRequestStatusDto {
  status: 'IN_PROGRESS' | 'COMPLETED';
  note: string;
}

export interface RequestLog {
  id: number;
  requestId: number;
  updatedById: number;
  updatedByName: string;
  status: RequestStatus;
  note: string | null;
  createdAt: string;
}

export const REQUEST_STATUS_NAMES: Record<RequestStatus, string> = {
  PENDING: 'Chờ xử lý',
  ASSIGNED: 'Đã phân công',
  IN_PROGRESS: 'Đang xử lý',
  COMPLETED: 'Hoàn thành'
};