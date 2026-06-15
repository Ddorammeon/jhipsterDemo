import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse, provideHttpClient } from '@angular/common/http';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { Subject, from, of } from 'rxjs';

import { CountryOfOriginService } from '../service/country-of-origin.service';
import { ICountryOfOrigin } from '../country-of-origin.model';
import { CountryOfOriginFormService } from './country-of-origin-form.service';

import { CountryOfOriginUpdateComponent } from './country-of-origin-update.component';

describe('CountryOfOrigin Management Update Component', () => {
  let comp: CountryOfOriginUpdateComponent;
  let fixture: ComponentFixture<CountryOfOriginUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let countryOfOriginFormService: CountryOfOriginFormService;
  let countryOfOriginService: CountryOfOriginService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [CountryOfOriginUpdateComponent],
      providers: [
        provideHttpClient(),
        FormBuilder,
        {
          provide: ActivatedRoute,
          useValue: {
            params: from([{}]),
          },
        },
      ],
    })
      .overrideTemplate(CountryOfOriginUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(CountryOfOriginUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    countryOfOriginFormService = TestBed.inject(CountryOfOriginFormService);
    countryOfOriginService = TestBed.inject(CountryOfOriginService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should update editForm', () => {
      const countryOfOrigin: ICountryOfOrigin = { id: 23533 };

      activatedRoute.data = of({ countryOfOrigin });
      comp.ngOnInit();

      expect(comp.countryOfOrigin).toEqual(countryOfOrigin);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<ICountryOfOrigin>>();
      const countryOfOrigin = { id: 6884 };
      jest.spyOn(countryOfOriginFormService, 'getCountryOfOrigin').mockReturnValue(countryOfOrigin);
      jest.spyOn(countryOfOriginService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ countryOfOrigin });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: countryOfOrigin }));
      saveSubject.complete();

      // THEN
      expect(countryOfOriginFormService.getCountryOfOrigin).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(countryOfOriginService.update).toHaveBeenCalledWith(expect.objectContaining(countryOfOrigin));
      expect(comp.isSaving).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<ICountryOfOrigin>>();
      const countryOfOrigin = { id: 6884 };
      jest.spyOn(countryOfOriginFormService, 'getCountryOfOrigin').mockReturnValue({ id: null });
      jest.spyOn(countryOfOriginService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ countryOfOrigin: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: countryOfOrigin }));
      saveSubject.complete();

      // THEN
      expect(countryOfOriginFormService.getCountryOfOrigin).toHaveBeenCalled();
      expect(countryOfOriginService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<ICountryOfOrigin>>();
      const countryOfOrigin = { id: 6884 };
      jest.spyOn(countryOfOriginService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ countryOfOrigin });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(countryOfOriginService.update).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });
});
