import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import {
  SupportRequest,
  CreateRequestDto,
  AssignRequestDto,
  UpdateRequestStatusDto,
  RequestLog
} from '../models/request.model';

import { User } from '../models/user.model';

@Injectable({
  providedIn: 'root'
})
export class RequestService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = '/api/requests';

  findAll(): Observable<SupportRequest[]> {
    return this.http.get<SupportRequest[]>(this.apiUrl);
  }

  create(dto: CreateRequestDto): Observable<SupportRequest> {
    return this.http.post<SupportRequest>(this.apiUrl, dto);
  }

  findTechnicians(): Observable<User[]> {
    return this.http.get<User[]>(`${this.apiUrl}/technicians`);
  }

  assign(
    id: number,
    dto: AssignRequestDto
  ): Observable<SupportRequest> {
    return this.http.put<SupportRequest>(
      `${this.apiUrl}/${id}/assign`,
      dto
    );
  }

  updateStatus(
    id: number,
    dto: UpdateRequestStatusDto
  ): Observable<SupportRequest> {
    return this.http.put<SupportRequest>(
      `${this.apiUrl}/${id}/status`,
      dto
    );
  }

  findLogs(id: number): Observable<RequestLog[]> {
    return this.http.get<RequestLog[]>(
      `${this.apiUrl}/${id}/logs`
    );
  }
}