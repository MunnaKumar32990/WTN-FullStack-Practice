import { GradePipe } from './grade-pipe';
describe('GradePipe', () => {
  const pipe = new GradePipe();
  it('maps marks to grade labels', () => {
    expect(pipe.transform(95)).toBe('A (Excellent)');
    expect(pipe.transform(88)).toBe('B (Very good)');
    expect(pipe.transform(76.5)).toBe('C (Good)');
    expect(pipe.transform(40)).toBe('F (Needs improvement)');
  });
});
