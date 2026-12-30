import { UserRole } from './auth.model';

export interface User {
  id: number;
  username: string;
  fullName: string;
  email: string | null;
  phone: string | null;
  department: string | null;
  role: UserRole;
  createdAt: string;
}

export interface UserRequest {
  username: string;
  password: string | null;
  fullName: string;
  email: string;
  phone: string;
  department: string;
  role: UserRole;
}