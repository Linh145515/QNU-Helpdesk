import { Component, inject, OnInit, signal, output } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { finalize } from 'rxjs';

import { Device } from '../../models/device.model';
import { DeviceService } from '../../services/device.service';
import { RequestService } from '../../services/request.service';

@Component({
  selector: 'app-create-request',
  imports: [FormsModule],
  templateUrl: './create-request.html',
  styleUrl: './create-request.scss'
})
export class CreateRequest implements OnInit {
  private readonly deviceService = inject(DeviceService);
  private readonly requestService = inject(RequestService);

  readonly viewRequests = output<void>();

  devices = signal<Device[]>([]);
  loading = signal(false);
  saving = signal(false);
  errorMessage = signal('');
  successMessage = signal('');

  deviceId: number | null = null;
  title = '';
  description = '';

  ngOnInit(): void {
    this.loadDevices();
  }

  loadDevices(): void {
    this.loading.set(true);
    this.errorMessage.set('');

    this.deviceService.findAll()
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: devices => this.devices.set(devices),
        error: () => {
          this.errorMessage.set('Không thể tải danh sách thiết bị.');
        }
      });
  }

  resetForm(): void {
    this.deviceId = null;
    this.title = '';
    this.description = '';
    this.errorMessage.set('');
    this.successMessage.set('');
  }

  submit(): void {
    if (this.saving()) return;

    this.errorMessage.set('');
    this.successMessage.set('');

    if (!this.deviceId || !this.title.trim() || !this.description.trim()) {
      this.errorMessage.set('Vui lòng nhập đầy đủ thông tin yêu cầu.');
      return;
    }

    this.saving.set(true);

    this.requestService.create({
      deviceId: this.deviceId,
      title: this.title.trim(),
      description: this.description.trim()
    })
    .pipe(finalize(() => this.saving.set(false)))
    .subscribe({
      next: request => {
        this.resetForm();
        this.successMessage.set(
          `Gửi yêu cầu thành công. Mã yêu cầu: ${request.requestCode}`
        );
      },
      error: error => {
        if (error.status === 403) {
          this.errorMessage.set('Bạn không có quyền gửi yêu cầu.');
        } else if (error.status === 404) {
          this.errorMessage.set('Thiết bị không tồn tại.');
        } else if (error.status === 400) {
          this.errorMessage.set('Thông tin yêu cầu không hợp lệ.');
        } else {
          this.errorMessage.set('Không thể gửi yêu cầu. Vui lòng thử lại.');
        }
      }
    });
  }
}