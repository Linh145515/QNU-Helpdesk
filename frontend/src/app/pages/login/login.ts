import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { finalize } from 'rxjs';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-login',
  imports: [FormsModule],
  templateUrl: './login.html',
  styleUrl: './login.scss'
})
export class Login {

  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  username = '';
  password = '';

  errorMessage = signal('');
  isLoading = signal(false);

  onLogin(): void {

    if (this.isLoading()) {
      return;
    }

    this.errorMessage.set('');

    if (!this.username.trim() || !this.password) {
      this.errorMessage.set(
        'Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu.'
      );
      return;
    }

    this.isLoading.set(true);

    this.authService.login({
      username: this.username.trim(),
      password: this.password
    })
    .pipe(
      finalize(() => this.isLoading.set(false))
    )
    .subscribe({
      next: () => {
        this.password = '';
        this.router.navigate(['/dashboard']);
      },
      
      error: (error: HttpErrorResponse) => {

        if (error.status === 401) {
          this.errorMessage.set(
            'Sai tên đăng nhập hoặc mật khẩu.'
          );
        } else if (error.status === 0 || error.status === 502 ||
                   error.status === 503 || error.status === 504) {
          this.errorMessage.set(
            'Không thể kết nối đến máy chủ. Vui lòng thử lại.'
          );
        } else {
          this.errorMessage.set(
            'Đăng nhập thất bại. Vui lòng thử lại sau.'
          );
        }

      }
    });
  }
}
