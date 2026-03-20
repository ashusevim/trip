// src/app/signup/signup.component.ts
import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterModule } from '@angular/router';
import { AuthService } from '../services/auth.service';
import { UserDto } from '../models/user.model';

@Component({
  selector: 'app-signup',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './signup.component.html',
  styleUrls: ['./signup.component.css']
})
export class SignupComponent {
  // Initialize with fields required by your backend UserDto
  userData: UserDto = {
    name: '',
    email: '',
    password: '',
    phone: '',
    role: 'ROLE_USER' // Default role
  };

  constructor(private authService: AuthService, private router: Router) {}

  signup() {
    this.authService.register(this.userData).subscribe({
      next: (res: UserDto) => { // Added : UserDto
        alert('Registration successful! Please login.');
        this.router.navigate(['/login']);
      },
      error: (err: any) => { // Added : any
        console.error('Signup error:', err);
        alert(err.error || 'Registration failed'); 
      }
    });
  }
}