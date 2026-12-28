# Type errors caught at compile time

This is the main reason to use TypeScript: mistakes that JavaScript would
only show at runtime are reported by the compiler before the program runs.
The snippet below is kept outside `src/` on purpose, so the project itself
still compiles cleanly.

```ts
const marks: number = "ninety-five";
const studentName: string = 42;

interface Student {
  studentId: number;
  studentName: string;
  marks: number;
}

const student: Student = {
  studentId: 1,
  studentName: "Munna Kumar",
  // marks is missing
};

function calculatePercentage(obtained: number, maximum: number): number {
  return (obtained / maximum) * 100;
}

const percentage = calculatePercentage("277", 300);
```

Running `npx tsc --noEmit --strict type-error.ts` on it reports:

```text
type-error.ts(1,7): error TS2322: Type 'string' is not assignable to type 'number'.
type-error.ts(2,7): error TS2322: Type 'number' is not assignable to type 'string'.
type-error.ts(10,7): error TS2741: Property 'marks' is missing in type '{ studentId: number; studentName: string; }' but required in type 'Student'.
type-error.ts(20,40): error TS2345: Argument of type 'string' is not assignable to parameter of type 'number'.
```

Each error names the file, line, column and the exact mismatch, so the fix
is obvious: give `marks` a number, give `studentName` a string, add the
missing `marks` property, and pass `277` instead of `"277"`. In plain
JavaScript all four mistakes would have been accepted silently and would
have produced wrong results or runtime failures later.
