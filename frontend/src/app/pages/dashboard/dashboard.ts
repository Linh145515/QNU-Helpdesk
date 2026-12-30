import { AuthService } from '../../services/auth.service';
import { Component, inject, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { LoginResponse, UserRole } from '../../models/auth.model';
import { Users } from '../users/users';
import { Devices } from '../devices/devices';
import { CreateRequest } from '../create-request/create-request';
import { Requests } from '../requests/requests';
import { Maintenances } from '../maintenances/maintenances';
import { Statistics } from '../statistics/statistics';

interface MenuItem {
  id: string;
  label: string;
  icon: string;
  description: string;
}

@Component({
  selector: 'app-dashboard',
  imports: [Users, Devices, CreateRequest, Requests, Maintenances,Statistics],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.scss'
})
export class Dashboard implements OnInit {
  private readonly router = inject(Router);
  private readonly authService = inject(AuthService);

  currentUser: LoginResponse | null = null;
  activeMenu = 'overview';
  sidebarCollapsed = false;

  logout(): void {
  this.authService.logout();
  this.router.navigate(['/login']);
}

  private readonly roleNames: Record<UserRole, string> = {
    USER: 'Người sử dụng thiết bị',
    TECHNICIAN: 'Nhân viên kỹ thuật',
    MANAGER: 'Người quản lý'
  };

  private readonly roleMenus: Record<UserRole, MenuItem[]> = {
    USER: [
      {
        id: 'create-request',
        label: 'Gửi yêu cầu hỗ trợ',
        icon: 'bi-plus-circle',
        description: 'Gửi yêu cầu hỗ trợ khi thiết bị gặp sự cố.'
      },
      {
        id: 'my-requests',
        label: 'Yêu cầu của tôi',
        icon: 'bi-clipboard-check',
        description: 'Theo dõi các yêu cầu hỗ trợ đã gửi.'
      }
    ],

TECHNICIAN: [
  {
    id: 'assigned-requests',
    label: 'Yêu cầu được phân công',
    icon: 'bi-tools',
    description: 'Tiếp nhận và cập nhật tiến độ xử lý yêu cầu.'
  },
  {
    id: 'assigned-maintenances',
    label: 'Bảo trì được giao',
    icon: 'bi-calendar-check',
    description: 'Tiếp nhận và cập nhật kết quả công việc bảo trì.'
  }
],

    MANAGER: [
      {
        id: 'users',
        label: 'Quản lý người dùng',
        icon: 'bi-people',
        description: 'Quản lý thông tin tài khoản và vai trò.'
      },
      {
        id: 'devices',
        label: 'Quản lý thiết bị',
        icon: 'bi-pc-display',
        description: 'Quản lý thông tin và tình trạng thiết bị.'
      },
      {
        id: 'requests',
        label: 'Yêu cầu hỗ trợ',
        icon: 'bi-ticket-perforated',
        description: 'Theo dõi và phân công xử lý yêu cầu.'
      },
      {
        id: 'maintenances',
        label: 'Kế hoạch bảo trì',
        icon: 'bi-calendar-check',
        description: 'Lập và quản lý kế hoạch bảo trì.'
      },
      {
        id: 'reports',
        label: 'Thống kê, báo cáo',
        icon: 'bi-bar-chart',
        description: 'Tổng hợp hoạt động của hệ thống.'
      }
    ]
  };

ngOnInit(): void {
  this.currentUser = this.authService.getCurrentUser();

  if (!this.currentUser) {
    this.router.navigate(['/login']);
  }
}

  get roleName(): string {
    return this.currentUser
      ? this.roleNames[this.currentUser.role]
      : '';
  }

  get menuItems(): MenuItem[] {
    return this.currentUser
      ? this.roleMenus[this.currentUser.role]
      : [];
  }

  get activeItem(): MenuItem | undefined {
    return this.menuItems.find(
      item => item.id === this.activeMenu
    );
  }

  selectMenu(menuId: string): void {
    if (
      menuId === 'overview' ||
      this.menuItems.some(item => item.id === menuId)
    ) {
      this.activeMenu = menuId;
    }
  }

  toggleSidebar(): void {
    this.sidebarCollapsed = !this.sidebarCollapsed;
  }
}
