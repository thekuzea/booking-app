import { TestBed } from '@angular/core/testing';
import { ReactiveFormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { Subject } from 'rxjs';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { PlaneService } from '../../shared/services/plane.service';
import { AddPlaneComponent } from './add-plane.component';

describe('AddPlaneComponent', () => {
  let response: Subject<unknown>;
  let planeService: { save: ReturnType<typeof vi.fn> };
  let router: { navigate: ReturnType<typeof vi.fn> };

  beforeEach(() => {
    response = new Subject<unknown>();
    planeService = { save: vi.fn(() => response.asObservable()) };
    router = { navigate: vi.fn(() => Promise.resolve(true)) };
    TestBed.configureTestingModule({
      imports: [ReactiveFormsModule],
      providers: [
        { provide: PlaneService, useValue: planeService },
        { provide: Router, useValue: router }
      ]
    });
  });

  afterEach(() => TestBed.resetTestingModule());

  it('validates and saves plane details', () => {
    const component = TestBed.runInInjectionContext(() => new AddPlaneComponent());
    component.submit();
    expect(component.planeForm.touched).toBe(true);
    expect(planeService.save).not.toHaveBeenCalled();

    component.planeForm.setValue({ name: 'Plane A', numberOfRows: 10, numberOfColumns: 6 });
    component.submit();
    expect(planeService.save).toHaveBeenCalledWith({
      name: 'Plane A',
      numberOfRows: 10,
      numberOfColumns: 6
    });
    response.next({});
    expect(router.navigate).toHaveBeenCalledWith(['/add-trip']);
  });

  it('shows a save error', () => {
    const component = TestBed.runInInjectionContext(() => new AddPlaneComponent());
    component.planeForm.setValue({ name: 'Plane A', numberOfRows: 10, numberOfColumns: 6 });
    component.submit();
    response.error({ error: { details: 'Plane name already exists' } });
    expect(component.errorMessage).toBe('Plane name already exists');
    expect(component.submitting).toBe(false);
  });
});
