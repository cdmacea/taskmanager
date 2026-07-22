export type ProjectRole = 'OWNER' | 'MEMBER';

export interface Project {
  id: string;
  name: string;
  description: string | null;
  ownerId: string;
  ownerName: string;
  currentUserRole: ProjectRole;
  createdAt: string;
}

export interface ProjectRequest {
  name: string;
  description: string | null;
}

export interface MemberRequest {
  email: string;
  role: ProjectRole;
}
