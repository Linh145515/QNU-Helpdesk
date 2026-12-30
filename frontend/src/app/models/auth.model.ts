export type UserRole = 'USER' | 'TECHNICIAN' | 'MANAGER';

export interface LoginRequest {
  username: string;
  password: string;
}

export interface LoginResponse {
  token: string;
  tokenType: string;
  userId: number;
  username: string;
  fullName: string;
  role: UserRole;
}
