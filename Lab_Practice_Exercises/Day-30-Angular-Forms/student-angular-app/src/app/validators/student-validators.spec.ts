import { FormControl } from '@angular/forms';
import { marksRange } from './student-validators';
describe('marksRange validator', () => {
  it('accepts marks between 0 and 100', () => {
    expect(marksRange(new FormControl(0))).toBeNull();
    expect(marksRange(new FormControl(85))).toBeNull();
    expect(marksRange(new FormControl(100))).toBeNull();
    expect(marksRange(new FormControl(''))).toBeNull();
  });
  it('rejects out-of-range and non-numeric marks', () => {
    expect(marksRange(new FormControl(150))).toEqual({ marksRange: { actual: 150 } });
    expect(marksRange(new FormControl(-1))).toEqual({ marksRange: { actual: -1 } });
    expect(marksRange(new FormControl('abc'))).toEqual({ marksNumber: true });
  });
});
