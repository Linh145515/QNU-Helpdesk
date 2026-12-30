
export type MaintenanceStatus =
  | 'PLANNED'
  | 'ASSIGNED'
  | 'IN_PROGRESS'
  | 'COMPLETED';

export interface Maintenance {
  id: number;
  deviceId: number;
  deviceCode: string;
  deviceName: string;
  title: string;
  maintenanceDate: string;
  status: MaintenanceStatus;
  description: string | null;
  createdAt: string;
  technicianId: number | null;
  technicianFullName: string | null;
  resultNote: string | null;
  completedAt: string | null;
}

export interface MaintenanceRequest {
  deviceId: number | null;
  title: string;
  maintenanceDate: string;
  description: string;
}

export interface AssignMaintenanceDto {
  technicianId: number;
}

export interface UpdateMaintenanceStatusDto {
  status: 'IN_PROGRESS' | 'COMPLETED';
  resultNote?: string;
}

export const MAINTENANCE_STATUS_NAMES:
  Record<MaintenanceStatus, string> = {
    PLANNED: 'Chưa phân công',
    ASSIGNED: 'Đã phân công',
    IN_PROGRESS: 'Đang thực hiện',
    COMPLETED: 'Hoàn thành'
  };
