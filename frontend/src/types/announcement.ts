import type { User } from './user';

export type AnnouncementCategory = 'notice' | 'event' | 'urgent';

export interface Announcement {
  id: number;
  title: string;
  content: string;
  category: AnnouncementCategory;
  publisherId: number;
  publishAt: string;
  top: boolean;
  readCount: number;
  eventCapacity?: number | null;
  eventLocation?: string | null;
  eventStartTime?: string | null;
  registrationDeadline?: string | null;
  registeredCount?: number;
  userRegistered?: boolean;
  publisher?: User;
}

export interface EventRegistration {
  id: number;
  announcementId: number;
  userId: number;
  contactName: string;
  contactPhone: string;
  participants: number;
  checkedIn: boolean;
  checkInAt?: string | null;
  registeredAt: string;
  user?: User;
}
