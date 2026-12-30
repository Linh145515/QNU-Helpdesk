import { Component, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { finalize } from 'rxjs';
import { User, UserRequest } from '../../models/user.model';
import { UserRole } from '../../models/auth.model';
import { UserService } from '../../services/user.service';

@Component({
  selector: 'app-users',
  imports: [FormsModule],
  templateUrl: './users.html',
  styleUrl: './users.scss'
})
export class Users implements OnInit {
  private readonly userService = inject(UserService);

  users = signal<User[]>([]);
  loading = signal(false);
  saving = signal(false);
  error = signal('');
  success = signal('');

  keyword = '';
  showForm = false;
  editingId: number | null = null;

  readonly roleNames: Record<UserRole, string> = {
    USER: 'Người sử dụng thiết bị',
    TECHNICIAN: 'Nhân viên kỹ thuật',
    MANAGER: 'Người quản lý'
  };

  form: UserRequest = this.emptyForm();

  ngOnInit(): void {
    this.loadUsers();
  }

  private emptyForm(): UserRequest {
    return {
      username: '',
      password: '',
      fullName: '',
      email: '',
      phone: '',
      department: '',
      role: 'USER'
    };
  }

  loadUsers(): void {
    this.loading.set(true);
    this.error.set('');

    this.userService.findAll(this.keyword.trim())
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: data => this.users.set(data),
        error: () => this.error.set(
          'Không thể tải danh sách người dùng.'
        )
      });
  }

  openCreate(): void {
    this.editingId = null;
    this.form = this.emptyForm();
    this.error.set('');
    this.success.set('');
    this.showForm = true;
  }

  openEdit(user: User): void {
    this.editingId = user.id;

    this.form = {
      username: user.username,
      password: '',
      fullName: user.fullName,
      email: user.email ?? '',
      phone: user.phone ?? '',
      department: user.department ?? '',
      role: user.role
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

    if (!this.form.username.trim() ||
        !this.form.fullName.trim()) {
      this.error.set('Vui lòng nhập đầy đủ thông tin bắt buộc.');
      return;
    }

    const password = this.form.password ?? '';

    if ((this.editingId === null || password.length > 0)
        && (password.trim().length === 0 ||
            password.length < 8 ||
            new TextEncoder().encode(password).length > 72)) {
      this.error.set('Mật khẩu phải có ít nhất 8 ký tự và tối đa 72 byte.');
      return;
    }

    const data: UserRequest = {
      ...this.form,
      username: this.form.username.trim(),
      fullName: this.form.fullName.trim(),
      password: password || null
    };

    this.saving.set(true);
    this.error.set('');
    this.success.set('');

    const request = this.editingId === null
      ? this.userService.create(data)
      : this.userService.update(this.editingId, data);

    request
      .pipe(finalize(() => this.saving.set(false)))
      .subscribe({
        next: () => {
          this.closeForm();
          this.success.set('Lưu thông tin người dùng thành công.');
          this.keyword = '';
          this.loadUsers();
        },
        error: err => {
          if (err.status === 409) {
            this.error.set('Tên đăng nhập đã tồn tại.');
          } else if (err.status === 400) {
            this.error.set('Thông tin không hợp lệ hoặc không được phép thay đổi.');
          } else if (err.status === 403) {
            this.error.set('Bạn không có quyền thực hiện thao tác này.');
          } else {
            this.error.set('Không thể lưu thông tin người dùng.');
          }
        }
      });
  }
}