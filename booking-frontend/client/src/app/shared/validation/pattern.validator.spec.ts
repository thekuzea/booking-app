import { describe, expect, it } from 'vitest';
import { FormControl } from '@angular/forms';
import { patternValidator } from './pattern.validator';

describe('patternValidator', () => {
  it('rejects values that do not match the pattern', () => {
    const control = new FormControl('123');
    expect(patternValidator(/^[A-Za-z]+$/)(control)).toEqual({
      patternInvalid: { regexp: /^[A-Za-z]+$/ }
    });
  });

  it('accepts values that match the pattern', () => {
    const control = new FormControl('valid');
    expect(patternValidator(/^[A-Za-z]+$/)(control)).toBeNull();
  });
});
