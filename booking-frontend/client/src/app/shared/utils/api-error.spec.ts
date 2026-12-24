import { describe, expect, it } from 'vitest';
import { apiErrorMessage } from './api-error';

describe('apiErrorMessage', () => {
  it('uses details, description, validation errors, and the fallback', () => {
    expect(apiErrorMessage({ error: { details: 'Details message' } }, 'Fallback')).toBe('Details message');
    expect(apiErrorMessage({ error: { description: 'Description message' } }, 'Fallback')).toBe('Description message');
    expect(apiErrorMessage({
      error: {
        errors: [
          { source: 'email', details: 'is invalid' },
          { source: 'ignored' }
        ]
      }
    }, 'Fallback')).toBe('email: is invalid');
    expect(apiErrorMessage({}, 'Fallback')).toBe('Fallback');
  });
});
