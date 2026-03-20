// src/app/models/user.model.ts
export interface UserDto {
  userId?: number;
  name: string;
  email: string;
  phone: string;
  role: string;
  password?: string; // Only used for registration
}

export interface LoginRequest {
  email: string;
  password: string;
}