import { Component, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { DatePipe } from '@angular/common';
import { finalize } from 'rxjs';

import { AuthService } from '../../services/auth.service';
import { RequestService } from '../../services/request.service';
import { User } from '../../models/user.model';

import {
  SupportRequest,
  RequestStatus,
  RequestLog,
  REQUEST_STATUS_NAMES
} from '../../models/request.model';

@Component({
  selector: 'app-requests',
  imports: [FormsModule, DatePipe],
  templateUrl: './requests.html',
  styleUrl: './requests.scss'
})
export class Requests implements OnInit {
  private readonly authService = inject(AuthService);
  private readonly requestService = inject(RequestService);

  readonly role = this.authService.getCurrentUser()?.role;
  readonly statusNames = REQUEST_STATUS_NAMES;

  readonly statuses: RequestStatus[] = [
    'PENDING',
    'ASSIGNED',
    'IN_PROGRESS',
    'COMPLETED'
  ];

  requests = signal<SupportRequest[]>([]);
  technicians = signal<User[]>([]);
  logs = signal<RequestLog[]>([]);

  loading = signal(false);
  saving = signal(false);
  loadingLogs = signal(false);
  loadingTechnicians = signal(false);

  errorMessage = signal('');
  successMessage = signal('');
  logError = signal('');

  keyword = '';
  statusFilter = '';

  selectedRequest = signal<SupportRequest | null>(null);

  mode: 'detail' | 'assign' | 'update' = 'detail';

  technicianId: number | null = null;
  newStatus: 'IN_PROGRESS' | 'COMPLETED' = 'IN_PROGRESS';
  note = '';

  ngOnInit(): void {
    this.loadRequests();
  }

  get filteredRequests(): SupportRequest[] {
    const keyword = this.keyword.trim().toLowerCase();

    return this.requests().filter(request => {
      const matchesKeyword = [
        request.requestCode,
        request.title,
        request.deviceCode,
        request.deviceName,
        request.userFullName,
        request.technicianFullName || ''
      ].some(value => value.toLowerCase().includes(keyword));

      const matchesStatus =
        !this.statusFilter || request.status === this.statusFilter;

      return matchesKeyword && matchesStatus;
    });
  }

  loadRequests(): void {
    this.loading.set(true);
    this.errorMessage.set('');

    this.requestService.findAll()
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: requests => this.requests.set(requests),
        error: () => {
          this.errorMessage.set('Không thể tải danh sách yêu cầu.');
        }
      });
  }

  canAssign(request: SupportRequest): boolean {
    return this.role === 'MANAGER'
      && request.status === 'PENDING';
  }

  canUpdate(request: SupportRequest): boolean {
    return this.role === 'TECHNICIAN'
      && (
        request.status === 'ASSIGNED'
        || request.status === 'IN_PROGRESS'
      );
  }

  openDetail(request: SupportRequest): void {
    this.mode = 'detail';
    this.selectedRequest.set(request);
    this.errorMessage.set('');
    this.successMessage.set('');
    this.loadLogs(request.id);
  }

  openAssign(request: SupportRequest): void {
    if (!this.canAssign(request)) return;

    this.mode = 'assign';
    this.selectedRequest.set(request);
    this.technicianId = null;
    this.errorMessage.set('');
    this.successMessage.set('');

    this.technicians.set([]);
    this.loadingTechnicians.set(true);

    this.requestService.findTechnicians()
      .pipe(finalize(() => this.loadingTechnicians.set(false)))
      .subscribe({
        next: technicians => this.technicians.set(technicians),
        error: () => {
          this.errorMessage.set(
            'Không thể tải danh sách nhân viên kỹ thuật.'
          );
        }
      });
  }

  openUpdate(request: SupportRequest): void {
    if (!this.canUpdate(request)) return;

    this.mode = 'update';
    this.selectedRequest.set(request);
    this.newStatus = 'IN_PROGRESS';
    this.note = '';
    this.errorMessage.set('');
    this.successMessage.set('');
  }

  closePanel(): void {
    if (this.saving()) return;

    this.selectedRequest.set(null);
    this.logs.set([]);
    this.logError.set('');
    this.errorMessage.set('');
    this.mode = 'detail';
  }

  loadLogs(id: number): void {
    this.logs.set([]);
    this.logError.set('');
    this.loadingLogs.set(true);

    this.requestService.findLogs(id)
      .pipe(finalize(() => this.loadingLogs.set(false)))
      .subscribe({
        next: logs => {
          if (
            this.selectedRequest()?.id === id
            && this.mode === 'detail'
          ) {
            this.logs.set(logs);
          }
        },
        error: () => {
          if (this.selectedRequest()?.id === id) {
            this.logError.set('Không thể tải lịch sử xử lý.');
          }
        }
      });
  }

  assign(): void {
    const request = this.selectedRequest();

    if (!request || !this.canAssign(request) || this.saving()) {
      return;
    }

    if (!this.technicianId) {
      this.errorMessage.set('Vui lòng chọn nhân viên kỹ thuật.');
      return;
    }

    this.saving.set(true);
    this.errorMessage.set('');

    this.requestService.assign(request.id, {
      technicianId: this.technicianId
    })
    .pipe(finalize(() => this.saving.set(false)))
    .subscribe({
      next: updated => {
        this.afterSave(updated, 'Phân công xử lý thành công.');
      },
      error: error => this.handleError(error.status)
    });
  }

  updateStatus(): void {
    const request = this.selectedRequest();

    if (!request || !this.canUpdate(request) || this.saving()) {
      return;
    }

    if (!this.note.trim()) {
      this.errorMessage.set('Vui lòng nhập nội dung xử lý.');
      return;
    }

    if (
      request.status === 'ASSIGNED'
      && this.newStatus !== 'IN_PROGRESS'
    ) {
      this.errorMessage.set('Cần tiếp nhận yêu cầu trước khi hoàn thành.');
      return;
    }

    this.saving.set(true);
    this.errorMessage.set('');

    this.requestService.updateStatus(request.id, {
      status: this.newStatus,
      note: this.note.trim()
    })
    .pipe(finalize(() => this.saving.set(false)))
    .subscribe({
      next: updated => {
        this.afterSave(updated, 'Cập nhật tiến độ thành công.');
      },
      error: error => this.handleError(error.status)
    });
  }

  private afterSave(
    updated: SupportRequest,
    message: string
  ): void {
    this.requests.update(requests =>
      requests.map(request =>
        request.id === updated.id ? updated : request
      )
    );

    this.selectedRequest.set(null);
    this.mode = 'detail';
    this.errorMessage.set('');
    this.successMessage.set(message);
  }

  private handleError(status: number): void {
    if (status === 403) {
      this.errorMessage.set('Bạn không có quyền thực hiện thao tác này.');
    } else if (status === 400) {
      this.errorMessage.set('Thông tin hoặc trạng thái xử lý không hợp lệ.');
    } else if (status === 404) {
      this.errorMessage.set('Không tìm thấy dữ liệu yêu cầu.');
    } else {
      this.errorMessage.set('Thao tác thất bại. Vui lòng thử lại.');
    }
  }
}