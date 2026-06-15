import { request } from '../utils/request';
import type { Announcement, EventRegistration } from '../types/announcement';

export const listAnnouncements = () => request.get<never, Announcement[]>('/announcements');
export const publishAnnouncement = (
  data: Pick<
    Announcement,
    'title' | 'content' | 'category' | 'top' | 'eventCapacity' | 'eventLocation' | 'eventStartTime' | 'registrationDeadline'
  >,
) => request.post<never, Announcement>('/announcements', data);
export const markAnnouncementRead = (id: number) => request.post<never, Announcement>(`/announcements/${id}/read`, {});

export const registerEvent = (announcementId: number, data: { contactName?: string; contactPhone?: string; participants?: number }) =>
  request.post<never, EventRegistration>(`/events/${announcementId}/register`, data);
export const cancelEventRegistration = (announcementId: number) =>
  request.delete<never, void>(`/events/${announcementId}/register`);
export const listEventRegistrations = (announcementId: number) =>
  request.get<never, EventRegistration[]>(`/events/${announcementId}/registrations`);
export const checkInEvent = (registrationId: number) =>
  request.put<never, EventRegistration>(`/events/registrations/${registrationId}/check-in`, {});
export const exportEventSignInSheet = (announcementId: number) =>
  request.get<never, Blob>(`/events/${announcementId}/export`, { responseType: 'blob' });
