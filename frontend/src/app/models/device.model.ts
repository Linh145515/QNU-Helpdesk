
import type { Maintenance } from './maintenance.model';
import type {
  SupportRequest,
  RequestLog
} from './request.model';

export type DeviceStatus =
  | 'ACTIVE'
  | 'BROKEN'
  | 'MAINTENANCE';

export interface Device {
  id: number;
  deviceCode: string;
  deviceName: string;
  category: string | null;
  location: string | null;
  status: DeviceStatus;
  description: string | null;
  createdAt: string;
}

export interface DeviceRequest {
  deviceCode: string;
  deviceName: string;
  category: string;
  location: string;
  status: DeviceStatus;
  description: string;
}

export interface DeviceRequestHistory {
  request: SupportRequest;
  logs: RequestLog[];
}

export interface DeviceHistory {
  device: Device;
  requests: DeviceRequestHistory[];
  maintenances: Maintenance[];
}
