import http from './http'
import type {
  Book,
  BookPayload,
  BorrowPayload,
  BorrowRecord,
  Category,
  CategoryPayload,
  DashboardStats,
  LoginResponse,
  NotificationItem,
  PageResponse,
  Reader,
  ReaderPayload,
  UserInfo,
} from './types'

interface ApiEnvelope<T> {
  code: number
  message: string
  data: T
}

export const authApi = {
  login: (username: string, password: string) =>
    http.post<ApiEnvelope<LoginResponse>>('/auth/login', { username, password }).then((r) => r.data.data),
  me: () => http.get<ApiEnvelope<UserInfo>>('/auth/me').then((r) => r.data.data),
}

export const categoryApi = {
  list: () => http.get<ApiEnvelope<Category[]>>('/categories').then((r) => r.data.data),
  create: (payload: CategoryPayload) =>
    http.post<ApiEnvelope<Category>>('/categories', payload).then((r) => r.data.data),
  update: (id: number, payload: CategoryPayload) =>
    http.put<ApiEnvelope<Category>>(`/categories/${id}`, payload).then((r) => r.data.data),
  remove: (id: number) => http.delete<ApiEnvelope<void>>(`/categories/${id}`).then((r) => r.data),
}

export const bookApi = {
  page: (params: { keyword?: string; categoryId?: number; onlyAvailable?: boolean; page: number; size: number }) =>
    http.get<ApiEnvelope<PageResponse<Book>>>('/books', { params }).then((r) => r.data.data),
  available: (limit = 100) =>
    http.get<ApiEnvelope<Book[]>>('/books/available', { params: { limit } }).then((r) => r.data.data),
  get: (id: number) => http.get<ApiEnvelope<Book>>(`/books/${id}`).then((r) => r.data.data),
  create: (payload: BookPayload) =>
    http.post<ApiEnvelope<Book>>('/books', payload).then((r) => r.data.data),
  update: (id: number, payload: BookPayload) =>
    http.put<ApiEnvelope<Book>>(`/books/${id}`, payload).then((r) => r.data.data),
  remove: (id: number) => http.delete<ApiEnvelope<void>>(`/books/${id}`).then((r) => r.data),
}

export const readerApi = {
  page: (params: { keyword?: string; page: number; size: number }) =>
    http.get<ApiEnvelope<PageResponse<Reader>>>('/readers', { params }).then((r) => r.data.data),
  all: () => http.get<ApiEnvelope<Reader[]>>('/readers/all').then((r) => r.data.data),
  create: (payload: ReaderPayload) =>
    http.post<ApiEnvelope<Reader>>('/readers', payload).then((r) => r.data.data),
  update: (id: number, payload: ReaderPayload) =>
    http.put<ApiEnvelope<Reader>>(`/readers/${id}`, payload).then((r) => r.data.data),
  remove: (id: number) => http.delete<ApiEnvelope<void>>(`/readers/${id}`).then((r) => r.data),
}

export const borrowApi = {
  page: (params: { keyword?: string; status?: string; readerId?: number; page: number; size: number }) =>
    http.get<ApiEnvelope<PageResponse<BorrowRecord>>>('/borrows', { params }).then((r) => r.data.data),
  borrow: (payload: BorrowPayload) =>
    http.post<ApiEnvelope<BorrowRecord>>('/borrows', payload).then((r) => r.data.data),
  returnBook: (id: number) =>
    http.post<ApiEnvelope<BorrowRecord>>(`/borrows/${id}/return`).then((r) => r.data.data),
}

export const dashboardApi = {
  stats: () => http.get<ApiEnvelope<DashboardStats>>('/dashboard/stats').then((r) => r.data.data),
}

export const notificationApi = {
  page: (params: { onlyUnread?: boolean; page: number; size: number }) =>
    http.get<ApiEnvelope<PageResponse<NotificationItem>>>('/notifications', { params }).then((r) => r.data.data),
  unreadCount: () =>
    http.get<ApiEnvelope<{ count: number }>>('/notifications/unread-count').then((r) => r.data.data.count),
  markRead: (id: number) => http.post<ApiEnvelope<void>>(`/notifications/${id}/read`).then((r) => r.data),
  markAllRead: () => http.post<ApiEnvelope<void>>('/notifications/read-all').then((r) => r.data),
}
