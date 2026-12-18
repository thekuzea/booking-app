import { EMPTY, expand, Observable, reduce } from 'rxjs';
import { PageableResponse } from "../models/pageable-response.model";

export function fetchAllPages<T>(
  fetchPage: (offset: number, size: number) => Observable<PageableResponse<T>>,
  pageSize = 100
): Observable<T[]> {
  return fetchPage(0, pageSize).pipe(
    expand(page => {
      const nextOffset = page.offset + 1;
      return nextOffset * page.size < page.totalItems
        ? fetchPage(nextOffset, pageSize)
        : EMPTY;
    }),
    reduce((items, page) => items.concat(page.content), [] as T[])
  );
}
