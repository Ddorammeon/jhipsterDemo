import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, withComponentInputBinding } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';
import { of } from 'rxjs';

import { CountryOfOriginDetailComponent } from './country-of-origin-detail.component';

describe('CountryOfOrigin Management Detail Component', () => {
  let comp: CountryOfOriginDetailComponent;
  let fixture: ComponentFixture<CountryOfOriginDetailComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CountryOfOriginDetailComponent],
      providers: [
        provideRouter(
          [
            {
              path: '**',
              loadComponent: () => import('./country-of-origin-detail.component').then(m => m.CountryOfOriginDetailComponent),
              resolve: { countryOfOrigin: () => of({ id: 6884 }) },
            },
          ],
          withComponentInputBinding(),
        ),
      ],
    })
      .overrideTemplate(CountryOfOriginDetailComponent, '')
      .compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(CountryOfOriginDetailComponent);
    comp = fixture.componentInstance;
  });

  describe('OnInit', () => {
    it('should load countryOfOrigin on init', async () => {
      const harness = await RouterTestingHarness.create();
      const instance = await harness.navigateByUrl('/', CountryOfOriginDetailComponent);

      // THEN
      expect(instance.countryOfOrigin()).toEqual(expect.objectContaining({ id: 6884 }));
    });
  });

  describe('PreviousState', () => {
    it('should navigate to previous state', () => {
      jest.spyOn(window.history, 'back');
      comp.previousState();
      expect(window.history.back).toHaveBeenCalled();
    });
  });
});
