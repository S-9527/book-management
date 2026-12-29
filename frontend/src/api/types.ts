export interface UserInfo {
  id: number
  username: string
  nickname: string
  role: 'ADMIN' | 'LIBRARIAN' | 'READER'
}

export interface LoginResponse {
  token: string
  user: UserInfo
}

export interface PageResponse<T> {
  content: T[]
  totalElements: number
  totalPages: number
  page: number
  size: number
}

export interface Category {
  id: number
  name: string
  description?: string
  bookCount: number
  createdAt: string
}

export interface CategoryPayload {
  name: string
  description?: string
}

export interface Book {
  id: number
  isbn: string
  title: string
  author: string
  publisher?: string
  publishDate?: string
  categoryId: number
  categoryName?: string
  price: number
  totalCopies: number
  availableCopies: number
  description?: string
  coverColor?: string
  createdAt?: string
  updatedAt?: string
}

export interface BookPayload {
  isbn: string
  title: string
  author: string
  publisher?: string
  publishDate?: string
  categoryId: number
  price: number
  totalCopies: number
  description?: string
  coverColor?: string
}

export interface Reader {
  id: number
  cardNo: string
  name: string
  phone?: string
  email?: string
  status: boolean
  activeBorrowCount: number
  createdAt?: string
}

export interface ReaderPayload {
  cardNo: string
  name: string
  phone?: string
  email?: string
  status?: boolean
}

export interface BorrowRecord {
  id: number
  bookId: number
  bookTitle: string
  bookIsbn: string
  readerId: number
  readerName: string
  readerCardNo: string
  borrowDate: string
  dueDate: string
  returnDate?: string
  status: 'BORROWED' | 'RETURNED'
  overdue: boolean
  operatorName?: string
  remark?: string
}

export interface BorrowPayload {
  bookId: number
  readerId: number
  borrowDays: number
  remark?: string
}

export interface NameValue {
  name: string
  value: number
}

export interface TopBook {
  title: string
  count: number
}

export interface DashboardStats {
  totalTitles: number
  totalCopies: number
  availableCopies: number
  totalReaders: number
  activeBorrows: number
  overdueBorrows: number
  categoryDistribution: NameValue[]
  topBooks: TopBook[]
  recentRecords: BorrowRecord[]
}

export interface NotificationItem {
  id: number
  type: 'BORROW' | 'RETURN' | 'OVERDUE' | 'SYSTEM'
  title: string
  content: string
  refId?: number
  read: boolean
  createdAt: string
}
