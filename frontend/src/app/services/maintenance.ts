
import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import {
  Maintenance,
  MaintenanceRequest,
  AssignMaintenanceDto,
  UpdateMaintenanceStatusDto
} from '../models/maintenance.model';

@Injectable({
  providedIn: 'root'
})
export class MaintenanceService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = '/api/maintenances';

  findAll(): Observable<Maintenance[]> {
    return this.http.get<Maintenance[]>(this.apiUrl);
  }

  create(data: MaintenanceRequest): Observable<Maintenance> {
    return this.http.post<Maintenance>(this.apiUrl, data);
  }

  update(
    id: number,
    data: MaintenanceRequest
  ): Observable<Maintenance> {
    return this.http.put<Maintenance>(
      `${this.apiUrl}/${id}`,
      data
    );
  }

  assign(
    id: number,
    data: AssignMaintenanceDto
  ): Observable<Maintenance> {
    return this.http.put<Maintenance>(
      `${this.apiUrl}/${id}/assign`,
      data
    );
  }

  updateStatus(
    id: number,
    data: UpdateMaintenanceStatusDto
  ): Observable<Maintenance> {
    return this.http.put<Maintenance>(
      `${this.apiUrl}/${id}/status`,
      data
    );
  }
}
