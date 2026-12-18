export interface PageableResponse<T> {
  offset: number;
  size: number;
  totalItems: number;
  content: T[];
}
