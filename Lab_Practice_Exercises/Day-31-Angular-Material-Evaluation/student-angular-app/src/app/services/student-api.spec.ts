import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { StudentApi } from './student-api';

describe('StudentApi', () => {
  let api: StudentApi;
  let httpMock: HttpTestingController;
  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    api = TestBed.inject(StudentApi);
    httpMock = TestBed.inject(HttpTestingController);
  });
  afterEach(() => httpMock.verify());

  it('gets students from the gateway and maps field names', () => {
    api.getStudents().subscribe(list => {
      expect(list.length).toBe(1);
      expect(list[0].id).toBe(3);
      expect(list[0].name).toBe('Priya Nair');
    });
    const req = httpMock.expectOne('http://localhost:8080/api/students');
    expect(req.request.method).toBe('GET');
    req.flush([{ studentId: 3, studentName: 'Priya Nair', department: 'CSE',
                 email: 'priya@example.com', marks: 95 }]);
  });
  it('creates a student with backend field names', () => {
    api.createStudent({ name: 'Kavya Iyer', department: 'CSE',
      email: 'kavya@example.com', marks: 85 }).subscribe(s => expect(s.id).toBe(6));
    const req = httpMock.expectOne('http://localhost:8080/api/students');
    expect(req.request.method).toBe('POST');
    expect(req.request.body.studentName).toBe('Kavya Iyer');
    req.flush({ studentId: 6, studentName: 'Kavya Iyer', department: 'CSE',
                email: 'kavya@example.com', marks: 85 });
  });
  it('deletes a student by id', () => {
    api.deleteStudent(6).subscribe();
    const req = httpMock.expectOne('http://localhost:8080/api/students/6');
    expect(req.request.method).toBe('DELETE');
    req.flush(null);
  });
});
