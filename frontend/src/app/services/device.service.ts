
import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import {
  Device,
  DeviceRequest,
  DeviceHistory
} from '../models/device.model';

@Injectable({
  providedIn: 'root'
})
export class DeviceService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = '/api/devices';

  findAll(keyword = ''): Observable<Device[]> {
    return this.http.get<Device[]>(this.apiUrl, {
      params: { keyword }
    });
  }

  create(data: DeviceRequest): Observable<Device> {
    return this.http.post<Device>(this.apiUrl, data);
  }

  update(
    id: number,
    data: DeviceRequest
  ): Observable<Device> {
    return this.http.put<Device>(
      `${this.apiUrl}/${id}`,
      data
    );
  }

  findHistory(id: number): Observable<DeviceHistory> {
    return this.http.get<DeviceHistory>(
      `${this.apiUrl}/${id}/history`
    );
  }
}
