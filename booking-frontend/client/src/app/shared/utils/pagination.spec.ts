import { describe, expect, it } from 'vitest';
import { of } from 'rxjs';
import { PageableResponse } from '../models/pageable-response.model';
import { fetchAllPages } from './pagination';

describe('fetchAllPages', () => {
  it('loads each page and returns the combined content', () => {
    const offsets: number[] = [];
    const fetchPage = (offset: number, size: number) => {
      offsets.push(offset);
      const content = offset === 0 ? ['first', 'second'] : ['third'];
      const page: PageableResponse<string> = { offset, size, totalItems: 3, content };
      return of(page);
    };
    let result: string[] = [];

    fetchAllPages(fetchPage, 2).subscribe(items => result = items);

    expect(offsets).toEqual([0, 1]);
    expect(result).toEqual(['first', 'second', 'third']);
  });
});
