
import { Component, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { DatePipe } from '@angular/common';
import { finalize } from 'rxjs';

import {
  Device,
  DeviceRequest,
  DeviceStatus,
  DeviceHistory
} from '../../models/device.model';

import {
  REQUEST_STATUS_NAMES
} from '../../models/request.model';

import {
  MAINTENANCE_STATUS_NAMES
} from '../../models/maintenance.model';

import { DeviceService } from '../../services/device.service';

@Component({
  selector: 'app-devices',
  imports: [FormsModule, DatePipe],
  templateUrl: './devices.html',
  styleUrl: './devices.scss'
})
export class Devices implements OnInit {
  private readonly deviceService = inject(DeviceService);

  devices = signal<Device[]>([]);
  loading = signal(false);
  saving = signal(false);
  error = signal('');
  success = signal('');

  // FR-13: Lich su thiet bi
  history = signal<DeviceHistory | null>(null);
  historyLoading = signal(false);
  historyError = signal('');
  showHistory = false;

  private historyRequestId = 0;

  readonly requestStatusNames = REQUEST_STATUS_NAMES;
  readonly maintenanceStatusNames = MAINTENANCE_STATUS_NAMES;

  keyword = '';
  showForm = false;
  editingId: number | null = null;

  readonly statusNames: Record<DeviceStatus, string> = {
    ACTIVE: 'Hoạt động',
    BROKEN: 'Hỏng',
    MAINTENANCE: 'Đang bảo trì'
  };

  form: DeviceRequest = this.emptyForm();

  ngOnInit(): void {
    this.loadDevices();
  }

  private emptyForm(): DeviceRequest {
    return {
      deviceCode: '',
      deviceName: '',
      category: '',
      location: '',
      status: 'ACTIVE',
      description: ''
    };
  }

  loadDevices(): void {
    this.loading.set(true);
    this.error.set('');

    this.deviceService.findAll(this.keyword.trim())
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: data => this.devices.set(data),
        error: () => this.error.set(
          'Không thể tải danh sách thiết bị.'
        )
      });
  }

  openCreate(): void {
    this.closeHistory();

    this.editingId = null;
    this.form = this.emptyForm();
    this.error.set('');
    this.success.set('');
    this.showForm = true;
  }

  openEdit(device: Device): void {
    this.closeHistory();

    this.editingId = device.id;

    this.form = {
      deviceCode: device.deviceCode,
      deviceName: device.deviceName,
      category: device.category ?? '',
      location: device.location ?? '',
      status: device.status,
      description: device.description ?? ''
    };

    this.error.set('');
    this.success.set('');
    this.showForm = true;
  }

  closeForm(): void {
    this.showForm = false;
    this.editingId = null;
    this.form = this.emptyForm();
    this.error.set('');
  }

  save(): void {
    if (this.saving()) return;

    if (!this.form.deviceCode.trim() ||
        !this.form.deviceName.trim()) {
      this.error.set('Vui lòng nhập mã và tên thiết bị.');
      return;
    }

    const data: DeviceRequest = {
      ...this.form,
      deviceCode: this.form.deviceCode.trim(),
      deviceName: this.form.deviceName.trim()
    };

    this.saving.set(true);
    this.error.set('');
    this.success.set('');

    const request = this.editingId === null
      ? this.deviceService.create(data)
      : this.deviceService.update(this.editingId, data);

    request
      .pipe(finalize(() => this.saving.set(false)))
      .subscribe({
        next: () => {
          this.closeForm();
          this.success.set('Lưu thông tin thiết bị thành công.');
          this.keyword = '';
          this.loadDevices();
        },
        error: err => {
          if (err.status === 409) {
            this.error.set('Mã thiết bị đã tồn tại.');
          } else if (err.status === 400) {
            this.error.set('Thông tin thiết bị không hợp lệ.');
          } else if (err.status === 403) {
            this.error.set('Bạn không có quyền thực hiện thao tác này.');
          } else {
            this.error.set('Không thể lưu thông tin thiết bị.');
          }
        }
      });
  }

  // FR-13: Tra cuu lich su thiet bi
  openHistory(device: Device): void {
    if (this.saving()) return;

    this.closeForm();
    this.success.set('');

    const requestId = ++this.historyRequestId;

    this.showHistory = true;
    this.history.set(null);
    this.historyError.set('');
    this.historyLoading.set(true);

    this.deviceService.findHistory(device.id)
      .pipe(finalize(() => {
        if (requestId === this.historyRequestId) {
          this.historyLoading.set(false);
        }
      }))
      .subscribe({
        next: data => {
          if (requestId === this.historyRequestId) {
            this.history.set(data);
          }
        },
        error: err => {
          if (requestId !== this.historyRequestId) return;

          if (err.status === 403) {
            this.historyError.set(
              'Bạn không có quyền xem lịch sử thiết bị.'
            );
          } else if (err.status === 404) {
            this.historyError.set(
              'Không tìm thấy thiết bị.'
            );
          } else {
            this.historyError.set(
              'Không thể tải lịch sử thiết bị.'
            );
          }
        }
      });
  }

  closeHistory(): void {
    this.historyRequestId++;

    this.showHistory = false;
    this.history.set(null);
    this.historyError.set('');
    this.historyLoading.set(false);
  }
}
