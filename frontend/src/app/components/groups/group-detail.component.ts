import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { 
  ApiService, 
  GroupDto, 
  GroupMembershipDto, 
  SiteDto, 
  ProjectDto,
  AddMemberRequest,
  UpdateMemberRoleRequest,
  CreateSiteRequest,
  CreateProjectRequest
} from '../../services/api.service';
import { ToastService } from '../../services/toast.service';
import { AuthService } from '../../services/auth.service';

type TabType = 'members' | 'sites' | 'projects';

@Component({
  selector: 'app-group-detail',
  standalone: true,
  imports: [CommonModule, RouterLink, FormsModule],
  templateUrl: './group-detail.component.html',
  styleUrls: ['./group-detail.component.scss']
})
export class GroupDetailComponent implements OnInit {
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private apiService = inject(ApiService);
  private toastService = inject(ToastService);
  private authService = inject(AuthService);

  groupId: string = '';
  group: GroupDto | null = null;
  members: GroupMembershipDto[] = [];
  sites: SiteDto[] = [];
  projects: ProjectDto[] = [];

  loading = true;
  error: string | null = null;
  activeTab: TabType = 'members';

  // Current user info
  currentUserId: string = '';
  isAdmin = false;
  isReviewer = false;

  // Add member modal
  showAddMemberModal = false;
  addingMember = false;
  newMember: AddMemberRequest = { email: '', role: 'MEMBER' };

  // Add site modal
  showAddSiteModal = false;
  addingSite = false;
  newSite: CreateSiteRequest = { name: '', description: '' };

  // Add project modal
  showAddProjectModal = false;
  addingProject = false;
  newProject: CreateProjectRequest = { name: '', description: '' };

  // Leave/remove confirmation
  showLeaveConfirm = false;
  leaving = false;
  memberToRemove: GroupMembershipDto | null = null;
  showRemoveMemberConfirm = false;
  removingMember = false;

  // Role update
  updatingRole: string | null = null;

  ngOnInit(): void {
    this.groupId = this.route.snapshot.paramMap.get('id') || '';
    this.currentUserId = this.authService.currentUser()?.userId || '';
    
    if (this.groupId) {
      this.loadGroup();
    } else {
      this.error = 'Group ID not provided';
      this.loading = false;
    }
  }

  loadGroup(): void {
    this.loading = true;
    this.error = null;

    this.apiService.getGroup(this.groupId).subscribe({
      next: (group) => {
        this.group = group;
        this.isAdmin = group.currentUserRole === 'ADMIN';
        this.isReviewer = group.currentUserRole === 'REVIEWER' || this.isAdmin;
        this.loading = false;
        this.loadTabData();
      },
      error: (err) => {
        this.error = err.message || 'Failed to load group';
        this.loading = false;
      }
    });
  }

  setActiveTab(tab: TabType): void {
    this.activeTab = tab;
    this.loadTabData();
  }

  loadTabData(): void {
    switch (this.activeTab) {
      case 'members':
        this.loadMembers();
        break;
      case 'sites':
        this.loadSites();
        break;
      case 'projects':
        this.loadProjects();
        break;
    }
  }

  loadMembers(): void {
    this.apiService.getGroupMembers(this.groupId).subscribe({
      next: (members) => {
        this.members = members.sort((a, b) => {
          const roleOrder: Record<string, number> = { 'ADMIN': 0, 'REVIEWER': 1, 'MEMBER': 2 };
          return (roleOrder[a.role] || 3) - (roleOrder[b.role] || 3);
        });
      },
      error: (err) => this.toastService.error('Failed to load members')
    });
  }

  loadSites(): void {
    this.apiService.getGroupSites(this.groupId).subscribe({
      next: (sites) => this.sites = sites,
      error: (err) => this.toastService.error('Failed to load sites')
    });
  }

  loadProjects(): void {
    this.apiService.getGroupProjects(this.groupId).subscribe({
      next: (projects) => this.projects = projects,
      error: (err) => this.toastService.error('Failed to load projects')
    });
  }

  // ========== Member Management ==========

  openAddMemberModal(): void {
    this.newMember = { email: '', role: 'MEMBER' };
    this.showAddMemberModal = true;
  }

  closeAddMemberModal(): void {
    this.showAddMemberModal = false;
  }

  addMember(): void {
    if (!this.newMember.email.trim()) {
      this.toastService.warning('Please enter an email address');
      return;
    }

    this.addingMember = true;

    this.apiService.addGroupMember(this.groupId, this.newMember).subscribe({
      next: (member) => {
        this.members.push(member);
        this.toastService.success(`${member.userEmail} added to group`);
        this.closeAddMemberModal();
        this.addingMember = false;
      },
      error: (err) => {
        this.toastService.error(err.message || 'Failed to add member');
        this.addingMember = false;
      }
    });
  }

  updateMemberRole(member: GroupMembershipDto, newRole: string): void {
    if (member.role === newRole) return;

    this.updatingRole = member.userId;

    this.apiService.updateMemberRole(this.groupId, member.userId, { role: newRole }).subscribe({
      next: (updated) => {
        member.role = updated.role;
        this.toastService.success(`Role updated to ${newRole}`);
        this.updatingRole = null;
      },
      error: (err) => {
        this.toastService.error(err.message || 'Failed to update role');
        this.updatingRole = null;
      }
    });
  }

  confirmRemoveMember(member: GroupMembershipDto): void {
    this.memberToRemove = member;
    this.showRemoveMemberConfirm = true;
  }

  cancelRemoveMember(): void {
    this.memberToRemove = null;
    this.showRemoveMemberConfirm = false;
  }

  removeMember(): void {
    if (!this.memberToRemove) return;

    this.removingMember = true;

    this.apiService.removeMember(this.groupId, this.memberToRemove.userId).subscribe({
      next: () => {
        this.members = this.members.filter(m => m.userId !== this.memberToRemove!.userId);
        this.toastService.success('Member removed from group');
        this.cancelRemoveMember();
        this.removingMember = false;
      },
      error: (err) => {
        this.toastService.error(err.message || 'Failed to remove member');
        this.removingMember = false;
      }
    });
  }

  // ========== Leave Group ==========

  confirmLeaveGroup(): void {
    this.showLeaveConfirm = true;
  }

  cancelLeaveGroup(): void {
    this.showLeaveConfirm = false;
  }

  leaveGroup(): void {
    this.leaving = true;

    this.apiService.leaveGroup(this.groupId).subscribe({
      next: () => {
        this.toastService.success('You have left the group');
        this.router.navigate(['/groups']);
      },
      error: (err) => {
        this.toastService.error(err.message || 'Failed to leave group');
        this.leaving = false;
        this.showLeaveConfirm = false;
      }
    });
  }

  // ========== Site Management ==========

  openAddSiteModal(): void {
    this.newSite = { name: '', description: '', habitatType: null };
    this.showAddSiteModal = true;
  }

  closeAddSiteModal(): void {
    this.showAddSiteModal = false;
  }

  addSite(): void {
    if (!this.newSite.name.trim()) {
      this.toastService.warning('Please enter a site name');
      return;
    }

    this.addingSite = true;

    this.apiService.createSite(this.groupId, this.newSite).subscribe({
      next: (site) => {
        this.sites.push(site);
        this.toastService.success(`Site "${site.name}" created`);
        this.closeAddSiteModal();
        this.addingSite = false;
      },
      error: (err) => {
        this.toastService.error(err.message || 'Failed to create site');
        this.addingSite = false;
      }
    });
  }

  // ========== Project Management ==========

  openAddProjectModal(): void {
    this.newProject = { name: '', description: '' };
    this.showAddProjectModal = true;
  }

  closeAddProjectModal(): void {
    this.showAddProjectModal = false;
  }

  addProject(): void {
    if (!this.newProject.name.trim()) {
      this.toastService.warning('Please enter a project name');
      return;
    }

    this.addingProject = true;

    this.apiService.createProject(this.groupId, this.newProject).subscribe({
      next: (project) => {
        this.projects.push(project);
        this.toastService.success(`Project "${project.name}" created`);
        this.closeAddProjectModal();
        this.addingProject = false;
      },
      error: (err) => {
        this.toastService.error(err.message || 'Failed to create project');
        this.addingProject = false;
      }
    });
  }

  // ========== Helpers ==========

  getRoleBadgeClass(role: string): string {
    switch (role) {
      case 'ADMIN': return 'bg-danger';
      case 'REVIEWER': return 'bg-warning text-dark';
      case 'MEMBER': return 'bg-info';
      default: return 'bg-secondary';
    }
  }

  getRoleIcon(role: string): string {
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

  isCurrentUser(userId: string): boolean {
    return userId === this.currentUserId;
  }
}
