export interface Statistics {
  totalRequests: number;
  pendingRequests: number;
  assignedRequests: number;
  inProgressRequests: number;
  completedRequests: number;

  totalDevices: number;
  activeDevices: number;
  brokenDevices: number;
  maintenanceDevices: number;
}