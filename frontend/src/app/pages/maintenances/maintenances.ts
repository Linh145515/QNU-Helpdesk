
import {
  Component, inject, OnInit, signal
} from '@angular/core';
import { FormsModule } from '@angular/forms';
import { DatePipe } from '@angular/common';
import { finalize, forkJoin, Observable } from 'rxjs';

import {
  Maintenance,
  MaintenanceRequest,
  MAINTENANCE_STATUS_NAMES
} from '../../models/maintenance.model';

import { Device } from '../../models/device.model';
import { User } from '../../models/user.model';

import { DeviceService } from '../../services/device.service';
import { MaintenanceService } from '../../services/maintenance';
import { AuthService } from '../../services/auth.service';
import { RequestService } from '../../services/request.service';

@Component({
  selector: 'app-maintenances',
  imports: [FormsModule, DatePipe],
  templateUrl: './maintenances.html',
  styleUrl: './maintenances.scss'
})
export class Maintenances implements OnInit {
  private readonly maintenanceService = inject(MaintenanceService);
  private readonly deviceService = inject(DeviceService);
  private readonly authService = inject(AuthService);
  private readonly requestService = inject(RequestService);

  readonly role = this.authService.getCurrentUser()?.role;
  readonly statusNames = MAINTENANCE_STATUS_NAMES;

  maintenances = signal<Maintenance[]>([]);
  devices = signal<Device[]>([]);
  technicians = signal<User[]>([]);

  loading = signal(false);
  saving = signal(false);
  error = signal('');
  success = signal('');

  showForm = false;
  editingId: number | null = null;

  assigningItem: Maintenance | null = null;
  selectedTechnicianId: number | null = null;

  completingItem: Maintenance | null = null;
  resultNote = '';

  form: MaintenanceRequest = this.emptyForm();

  get isManager(): boolean {
    return this.role === 'MANAGER';
  }

  get isTechnician(): boolean {
    return this.role === 'TECHNICIAN';
  }

  ngOnInit(): void {
    this.loadData();
  }

  private emptyForm(): MaintenanceRequest {
    return {
      deviceId: null,
      title: '',
      maintenanceDate: '',
      description: ''
    };
  }

  loadData(): void {
    this.loading.set(true);
    this.error.set('');

    if (this.isManager) {
      forkJoin({
        maintenances: this.maintenanceService.findAll(),
        devices: this.deviceService.findAll(),
        technicians: this.requestService.findTechnicians()
      })
        .pipe(finalize(() => this.loading.set(false)))
        .subscribe({
          next: data => {
            this.maintenances.set(data.maintenances);
            this.devices.set(data.devices);
            this.technicians.set(data.technicians);
          },
          error: () => {
            this.error.set('Không thể tải dữ liệu bảo trì.');
          }
        });
    } else if (this.isTechnician) {
      this.maintenanceService.findAll()
        .pipe(finalize(() => this.loading.set(false)))
        .subscribe({
          next: data => this.maintenances.set(data),
          error: () => {
            this.error.set('Không thể tải công việc bảo trì.');
          }
        });
    } else {
      this.loading.set(false);
      this.error.set('Bạn không có quyền truy cập chức năng này.');
    }
  }

  closePanels(): void {
    this.showForm = false;
    this.editingId = null;
    this.form = this.emptyForm();

    this.assigningItem = null;
    this.selectedTechnicianId = null;

    this.completingItem = null;
    this.resultNote = '';

    this.error.set('');
  }

  openCreate(): void {
    if (!this.isManager || this.saving()) return;

    this.closePanels();
    this.success.set('');
    this.showForm = true;
  }

  openEdit(item: Maintenance): void {
    if (
      !this.isManager ||
      this.saving() ||
      item.status !== 'PLANNED'
    ) return;

    this.closePanels();

    this.editingId = item.id;
    this.form = {
      deviceId: item.deviceId,
      title: item.title,
      maintenanceDate: item.maintenanceDate,
      description: item.description ?? ''
    };

    this.success.set('');
    this.showForm = true;
  }

  save(): void {
    if (!this.isManager || this.saving()) return;

    if (
      !this.form.deviceId ||
      !this.form.title.trim() ||
      !this.form.maintenanceDate
    ) {
      this.error.set(
        'Vui lòng chọn thiết bị, nhập tiêu đề và ngày bảo trì.'
      );
      return;
    }

    const data: MaintenanceRequest = {
      ...this.form,
      title: this.form.title.trim(),
      description: this.form.description.trim()
    };

    const request = this.editingId === null
      ? this.maintenanceService.create(data)
      : this.maintenanceService.update(this.editingId, data);

    this.execute(
      request,
      'Lưu kế hoạch bảo trì thành công.'
    );
  }

  openAssign(item: Maintenance): void {
    if (
      !this.isManager ||
      this.saving() ||
      item.status !== 'PLANNED'
    ) return;

    this.closePanels();
    this.success.set('');
    this.assigningItem = item;
  }

  assign(): void {
    if (
      !this.isManager ||
      !this.assigningItem ||
      this.saving()
    ) return;

    if (!this.selectedTechnicianId) {
      this.error.set('Vui lòng chọn kỹ thuật viên.');
      return;
    }

    this.execute(
      this.maintenanceService.assign(
        this.assigningItem.id,
        { technicianId: this.selectedTechnicianId }
      ),
      'Phân công kỹ thuật viên thành công.'
    );
  }

  accept(item: Maintenance): void {
    if (
      !this.isTechnician ||
      this.saving() ||
      item.status !== 'ASSIGNED'
    ) return;

    this.execute(
      this.maintenanceService.updateStatus(
        item.id,
        { status: 'IN_PROGRESS' }
      ),
      'Tiếp nhận công việc bảo trì thành công.'
    );
  }

  openComplete(item: Maintenance): void {
    if (
      !this.isTechnician ||
      this.saving() ||
      item.status !== 'IN_PROGRESS'
    ) return;

    this.closePanels();
    this.success.set('');
    this.completingItem = item;
  }

  complete(): void {
    if (
      !this.isTechnician ||
      !this.completingItem ||
      this.saving()
    ) return;

    if (!this.resultNote.trim()) {
      this.error.set('Vui lòng nhập kết quả bảo trì.');
      return;
    }

    this.execute(
      this.maintenanceService.updateStatus(
        this.completingItem.id,
        {
          status: 'COMPLETED',
          resultNote: this.resultNote.trim()
        }
      ),
      'Hoàn thành công việc bảo trì thành công.'
    );
  }

  private execute(
    request: Observable<Maintenance>,
    message: string
  ): void {
    this.saving.set(true);
    this.error.set('');
    this.success.set('');

    request
      .pipe(finalize(() => this.saving.set(false)))
      .subscribe({
        next: () => {
          this.closePanels();
          this.success.set(message);
          this.loadData();
        },
        error: err => {
          if (err.status === 400) {
            this.error.set(
              'Thông tin không hợp lệ hoặc trạng thái không cho phép thao tác.'
            );
          } else if (err.status === 403) {
            this.error.set(
              'Bạn không có quyền thực hiện thao tác này.'
            );
          } else if (err.status === 404) {
            this.error.set('Không tìm thấy dữ liệu yêu cầu.');
          } else {
            this.error.set(
              'Không thể thực hiện thao tác bảo trì.'
            );
          }
        }
      });
  }
}
