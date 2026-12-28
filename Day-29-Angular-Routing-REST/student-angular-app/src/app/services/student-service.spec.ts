import { TestBed } from '@angular/core/testing';
import { StudentService } from './student-service';
describe('StudentService', () => {
  let service: StudentService;
  beforeEach(() => { TestBed.configureTestingModule({}); service = TestBed.inject(StudentService); });
  it('starts with 5 students and searches', () => {
    expect(service.snapshot().length).toBe(5);
    expect(service.search('pri').map(s => s.name)).toEqual(['Priya Nair']);
    expect(service.search('cse').length).toBe(3);
  });
  it('adds, removes and restores students', () => {
    const created = service.addStudent({ name: 'Kavya Iyer', department: 'CSE',
      email: 'kavya@example.com', marks: 85, enrolledOn: '2026-07-06', courseFee: 45000 });
    expect(created.id).toBe(6);
    expect(service.snapshot().length).toBe(6);
    service.removeStudent(6);
    expect(service.snapshot().length).toBe(5);
    service.removeStudent(1);
    service.restore();
    expect(service.snapshot().length).toBe(5);
  });
});
