import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Admin, DashboardStatsDto } from '../../admin';
import { Auth } from '../../auth';


@Component({
  selector: 'app-admin-dashboard',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './admin-dashboard.html',
  styleUrls: ['./admin-dashboard.scss']
})
export class AdminDashboard implements OnInit {

  stats: DashboardStatsDto | null = null;
  isLoading = true;
  currentUserRole: string = '';
   particles = Array(15).fill(0);

  constructor(private adminService: Admin, private auth: Auth) {
    this.currentUserRole = this.auth.currentUserValue?.role || '';
  }

  ngOnInit(): void {
    this.loadStats();
  }

  loadStats(): void {
    this.isLoading = true;
    this.adminService.getDashboardStats().subscribe({
      next: (data) => {
        this.stats = data;
        this.isLoading = false;
      },
      error: (err) => {
        console.error("Failed to load stats", err);
        this.isLoading = false;
      }
    });
  }
}