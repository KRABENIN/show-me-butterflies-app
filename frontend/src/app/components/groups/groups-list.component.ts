import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { ApiService, GroupDto, CreateGroupRequest } from '../../services/api.service';
import { ToastService } from '../../services/toast.service';

@Component({
  selector: 'app-groups-list',
  standalone: true,
  imports: [CommonModule, RouterLink, FormsModule],
  templateUrl: './groups-list.component.html',
  styleUrls: ['./groups-list.component.scss']
})
export class GroupsListComponent implements OnInit {
  private apiService = inject(ApiService);
  private toastService = inject(ToastService);

  groups: GroupDto[] = [];
  loading = true;
  error: string | null = null;

  // Create group modal
  showCreateModal = false;
  creating = false;
  newGroup: CreateGroupRequest = {
    name: '',
    description: ''
  };

  ngOnInit(): void {
    this.loadGroups();
  }

  loadGroups(): void {
    this.loading = true;
    this.error = null;

    this.apiService.getMyGroups().subscribe({
      next: (groups) => {
        this.groups = groups;
        this.loading = false;
      },
      error: (err) => {
        this.error = err.message || 'Failed to load groups';
        this.loading = false;
        this.toastService.error(this.error || 'An error occurred');
      }
    });
  }

  openCreateModal(): void {
    this.newGroup = { name: '', description: '' };
    this.showCreateModal = true;
  }

  closeCreateModal(): void {
    this.showCreateModal = false;
    this.newGroup = { name: '', description: '' };
  }

  createGroup(): void {
    if (!this.newGroup.name.trim()) {
      this.toastService.warning('Please enter a group name');
      return;
    }

    this.creating = true;

    this.apiService.createGroup(this.newGroup).subscribe({
      next: (group) => {
        this.groups.unshift(group);
        this.toastService.success(`Group "${group.name}" created successfully`);
        this.closeCreateModal();
        this.creating = false;
      },
      error: (err) => {
        this.toastService.error(err.message || 'Failed to create group');
        this.creating = false;
      }
    });
  }

  getRoleBadgeClass(role: string | undefined): string {
    switch (role) {
      case 'ADMIN': return 'bg-danger';
      case 'REVIEWER': return 'bg-warning text-dark';
      case 'MEMBER': return 'bg-info';
      default: return 'bg-secondary';
    }
  }

  getRoleIcon(role: string | undefined): string {
    switch (role) {
      case 'ADMIN': return '👑';
      case 'REVIEWER': return '✓';
      case 'MEMBER': return '👤';
      default: return '👤';
    }
  }

  formatDate(dateString: string | null | undefined): string {
    if (!dateString) return '';
    const date = new Date(dateString);
    return date.toLocaleDateString('en-US', {
      year: 'numeric',
      month: 'short',
      day: 'numeric'
    });
  }
}
