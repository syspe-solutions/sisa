// Mirrors br.com.sisa.adapters.inbound.dto.v1.PageResponse on the backend.

export interface Page<T> {
  items: T[];
  /** Zero-based page index. */
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}
