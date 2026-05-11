import { ComponentFixture, TestBed } from '@angular/core/testing';
import { DateRangeFilterComponent, DateRangeSelection, DateRangeChange } from './date-range-filter.component';
import { DateRangeCalculatorService } from './date-range-calculator.service';

describe('DateRangeFilterComponent', () => {
  let component: DateRangeFilterComponent;
  let fixture: ComponentFixture<DateRangeFilterComponent>;
  let dateRangeCalculator: DateRangeCalculatorService;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [DateRangeFilterComponent],
      providers: [DateRangeCalculatorService]
    }).compileComponents();

    fixture = TestBed.createComponent(DateRangeFilterComponent);
    component = fixture.componentInstance;
    dateRangeCalculator = TestBed.inject(DateRangeCalculatorService);
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('filter buttons', () => {
    it('should have 5 month filter buttons', () => {
      expect(component.monthFilters.length).toBe(5);
    });

    it('should have 3 year filter buttons', () => {
      expect(component.yearFilters.length).toBe(3);
    });

    it('should have correct month filter names', () => {
      const filterNames = component.monthFilters.map(f => f.name);
      expect(filterNames).toEqual(['thisWeek', 'thisMonth', 'lastMonth', 'last3Months', 'custom']);
    });

    it('should have correct year filter names', () => {
      const filterNames = component.yearFilters.map(f => f.name);
      expect(filterNames).toEqual(['thisYear', 'lastYear', 'customYear']);
    });

    it('should have correct month filter labels', () => {
      const filterLabels = component.monthFilters.map(f => f.label);
      expect(filterLabels).toEqual(['This Week', 'This Month', 'Last Month', 'Last 3 Months', 'Custom Date']);
    });

    it('should have correct year filter labels', () => {
      const filterLabels = component.yearFilters.map(f => f.label);
      expect(filterLabels).toEqual(['This Year', 'Last Year', 'Custom Year']);
    });
  });

  describe('selectFilter', () => {
    it('should emit filterSelected event with correct date range for thisWeek', (done) => {
      const mockDateRange = { from: '2025-01-13', to: '2025-01-15' };
      spyOn(dateRangeCalculator, 'getThisWeek').and.returnValue(mockDateRange);
      spyOn(component.filterSelected, 'emit');

      component.selectFilter('thisWeek');

      expect(component.filterSelected.emit).toHaveBeenCalledWith({
        from: '2025-01-13',
        to: '2025-01-15',
        filterName: 'thisWeek'
      });
      done();
    });

    it('should emit filterSelected event with correct date range for thisMonth', (done) => {
      const mockDateRange = { from: '2025-01-01', to: '2025-01-15' };
      spyOn(dateRangeCalculator, 'getThisMonth').and.returnValue(mockDateRange);
      spyOn(component.filterSelected, 'emit');

      component.selectFilter('thisMonth');

      expect(component.filterSelected.emit).toHaveBeenCalledWith({
        from: '2025-01-01',
        to: '2025-01-15',
        filterName: 'thisMonth'
      });
      done();
    });

    it('should emit filterSelected event with correct date range for lastMonth', (done) => {
      const mockDateRange = { from: '2024-12-01', to: '2024-12-31' };
      spyOn(dateRangeCalculator, 'getLastMonth').and.returnValue(mockDateRange);
      spyOn(component.filterSelected, 'emit');

      component.selectFilter('lastMonth');

      expect(component.filterSelected.emit).toHaveBeenCalledWith({
        from: '2024-12-01',
        to: '2024-12-31',
        filterName: 'lastMonth'
      });
      done();
    });

    it('should emit filterSelected event with correct date range for last3Months', (done) => {
      const mockDateRange = { from: '2024-10-01', to: '2025-01-15' };
      spyOn(dateRangeCalculator, 'getLast3Months').and.returnValue(mockDateRange);
      spyOn(component.filterSelected, 'emit');

      component.selectFilter('last3Months');

      expect(component.filterSelected.emit).toHaveBeenCalledWith({
        from: '2024-10-01',
        to: '2025-01-15',
        filterName: 'last3Months'
      });
      done();
    });

    it('should set activeFilter to custom without emitting event', () => {
      spyOn(component.filterSelected, 'emit');

      component.selectFilter('custom');

      expect(component.activeFilter).toBe('custom');
      expect(component.filterSelected.emit).not.toHaveBeenCalled();
    });

    it('should emit filterSelected event with correct date range for thisYear', (done) => {
      const mockDateRange = { from: '2025-01-01', to: '2025-01-15' };
      spyOn(dateRangeCalculator, 'getThisYear').and.returnValue(mockDateRange);
      spyOn(component.filterSelected, 'emit');

      component.selectFilter('thisYear');

      expect(component.filterSelected.emit).toHaveBeenCalledWith({
        from: '2025-01-01',
        to: '2025-01-15',
        filterName: 'thisYear'
      });
      done();
    });

    it('should emit filterSelected event with correct date range for lastYear', (done) => {
      const mockDateRange = { from: '2024-01-01', to: '2024-12-31' };
      spyOn(dateRangeCalculator, 'getLastYear').and.returnValue(mockDateRange);
      spyOn(component.filterSelected, 'emit');

      component.selectFilter('lastYear');

      expect(component.filterSelected.emit).toHaveBeenCalledWith({
        from: '2024-01-01',
        to: '2024-12-31',
        filterName: 'lastYear'
      });
      done();
    });

    it('should set activeFilter to customYear without emitting event', () => {
      spyOn(component.filterSelected, 'emit');

      component.selectFilter('customYear');

      expect(component.activeFilter).toBe('customYear');
      expect(component.filterSelected.emit).not.toHaveBeenCalled();
    });

    it('should set activeFilter for predefined filters', () => {
      spyOn(dateRangeCalculator, 'getThisWeek').and.returnValue({ from: '2025-01-13', to: '2025-01-15' });

      component.selectFilter('thisWeek');

      expect(component.activeFilter).toBe('thisWeek');
    });
  });

  describe('custom date input changes', () => {
    it('should emit datesChanged event when fromDate changes', () => {
      component.fromDate = '2025-01-01';
      component.toDate = '2025-01-31';
      spyOn(component.datesChanged, 'emit');

      const event = new Event('change');
      const input = document.createElement('input');
      input.value = '2025-01-15';
      Object.defineProperty(event, 'target', { value: input, enumerable: true });

      component.onFromDateChange(event);

      expect(component.datesChanged.emit).toHaveBeenCalledWith({
        from: '2025-01-15',
        to: '2025-01-31'
      });
    });

    it('should emit datesChanged event when toDate changes', () => {
      component.fromDate = '2025-01-01';
      component.toDate = '2025-01-31';
      spyOn(component.datesChanged, 'emit');

      const event = new Event('change');
      const input = document.createElement('input');
      input.value = '2025-01-20';
      Object.defineProperty(event, 'target', { value: input, enumerable: true });

      component.onToDateChange(event);

      expect(component.datesChanged.emit).toHaveBeenCalledWith({
        from: '2025-01-01',
        to: '2025-01-20'
      });
    });

    it('should deselect active filter when fromDate changes', () => {
      component.activeFilter = 'thisMonth';
      component.fromDate = '2025-01-01';
      component.toDate = '2025-01-31';

      const event = new Event('change');
      const input = document.createElement('input');
      input.value = '2025-01-15';
      Object.defineProperty(event, 'target', { value: input, enumerable: true });

      component.onFromDateChange(event);

      expect(component.activeFilter).toBeNull();
    });

    it('should deselect active filter when toDate changes', () => {
      component.activeFilter = 'thisMonth';
      component.fromDate = '2025-01-01';
      component.toDate = '2025-01-31';

      const event = new Event('change');
      const input = document.createElement('input');
      input.value = '2025-01-20';
      Object.defineProperty(event, 'target', { value: input, enumerable: true });

      component.onToDateChange(event);

      expect(component.activeFilter).toBeNull();
    });
  });

  describe('custom year input changes', () => {
    it('should emit yearSelected event when year changes', () => {
      spyOn(component.yearSelected, 'emit');
      spyOn(dateRangeCalculator, 'getCustomYear').and.returnValue({ from: '2023-01-01', to: '2023-12-31' });

      const event = new Event('change');
      const input = document.createElement('input');
      input.value = '2023';
      Object.defineProperty(event, 'target', { value: input, enumerable: true });

      component.onYearChange(event);

      expect(component.yearSelected.emit).toHaveBeenCalledWith(2023);
    });

    it('should emit filterSelected event when year changes', () => {
      spyOn(component.filterSelected, 'emit');
      spyOn(dateRangeCalculator, 'getCustomYear').and.returnValue({ from: '2023-01-01', to: '2023-12-31' });

      const event = new Event('change');
      const input = document.createElement('input');
      input.value = '2023';
      Object.defineProperty(event, 'target', { value: input, enumerable: true });

      component.onYearChange(event);

      expect(component.filterSelected.emit).toHaveBeenCalledWith({
        from: '2023-01-01',
        to: '2023-12-31',
        filterName: 'customYear'
      });
    });

    it('should set activeFilter to customYear when year changes', () => {
      spyOn(dateRangeCalculator, 'getCustomYear').and.returnValue({ from: '2023-01-01', to: '2023-12-31' });

      const event = new Event('change');
      const input = document.createElement('input');
      input.value = '2023';
      Object.defineProperty(event, 'target', { value: input, enumerable: true });

      component.onYearChange(event);

      expect(component.activeFilter).toBe('customYear');
    });

    it('should update selectedYear when year changes', () => {
      spyOn(dateRangeCalculator, 'getCustomYear').and.returnValue({ from: '2023-01-01', to: '2023-12-31' });

      const event = new Event('change');
      const input = document.createElement('input');
      input.value = '2023';
      Object.defineProperty(event, 'target', { value: input, enumerable: true });

      component.onYearChange(event);

      expect(component.selectedYear).toBe(2023);
    });

    it('should not emit events for invalid year input', () => {
      spyOn(component.yearSelected, 'emit');
      spyOn(component.filterSelected, 'emit');

      const event = new Event('change');
      const input = document.createElement('input');
      input.value = 'invalid';
      Object.defineProperty(event, 'target', { value: input, enumerable: true });

      component.onYearChange(event);

      expect(component.yearSelected.emit).not.toHaveBeenCalled();
      expect(component.filterSelected.emit).not.toHaveBeenCalled();
    });
  });

  describe('active filter highlighting', () => {
    it('should have activeFilter set to null initially', () => {
      expect(component.activeFilter).toBeNull();
    });

    it('should update activeFilter when filter is selected', () => {
      spyOn(dateRangeCalculator, 'getThisWeek').and.returnValue({ from: '2025-01-13', to: '2025-01-15' });

      component.selectFilter('thisWeek');

      expect(component.activeFilter).toBe('thisWeek');
    });

    it('should switch activeFilter when different filter is selected', () => {
      spyOn(dateRangeCalculator, 'getThisWeek').and.returnValue({ from: '2025-01-13', to: '2025-01-15' });
      spyOn(dateRangeCalculator, 'getThisMonth').and.returnValue({ from: '2025-01-01', to: '2025-01-15' });

      component.selectFilter('thisWeek');
      expect(component.activeFilter).toBe('thisWeek');

      component.selectFilter('thisMonth');
      expect(component.activeFilter).toBe('thisMonth');
    });

    it('should set activeFilter to null when custom dates are changed', () => {
      component.activeFilter = 'thisMonth';
      component.fromDate = '2025-01-01';
      component.toDate = '2025-01-31';

      const event = new Event('change');
      const input = document.createElement('input');
      input.value = '2025-01-15';
      Object.defineProperty(event, 'target', { value: input, enumerable: true });

      component.onFromDateChange(event);

      expect(component.activeFilter).toBeNull();
    });
  });

  describe('input bindings', () => {
    it('should accept activeFilter input', () => {
      component.activeFilter = 'thisMonth';
      expect(component.activeFilter).toBe('thisMonth');
    });

    it('should accept fromDate input', () => {
      component.fromDate = '2025-01-01';
      expect(component.fromDate).toBe('2025-01-01');
    });

    it('should accept toDate input', () => {
      component.toDate = '2025-01-31';
      expect(component.toDate).toBe('2025-01-31');
    });

    it('should accept selectedYear input', () => {
      component.selectedYear = 2023;
      expect(component.selectedYear).toBe(2023);
    });

    it('should default selectedYear to current year', () => {
      const currentYear = new Date().getFullYear();
      expect(component.selectedYear).toBe(currentYear);
    });
  });

  describe('output events', () => {
    it('should have filterSelected output', () => {
      expect(component.filterSelected).toBeDefined();
    });

    it('should have datesChanged output', () => {
      expect(component.datesChanged).toBeDefined();
    });

    it('should have yearSelected output', () => {
      expect(component.yearSelected).toBeDefined();
    });
  });
});
