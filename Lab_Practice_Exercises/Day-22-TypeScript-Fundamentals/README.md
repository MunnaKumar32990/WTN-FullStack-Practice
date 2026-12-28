# Day 22 - TypeScript Fundamentals

TypeScript fundamentals practised on the same Student Management System
theme as the earlier days: basic types, typed functions, interfaces,
classes, generics and advanced types. This is the foundation for the
Angular section that follows, since Angular is written in TypeScript.

## Project structure

```text
Day-22-TypeScript-Fundamentals/
├── typescript-exercises/
│   ├── package.json
│   ├── tsconfig.json        strict mode compiler settings
│   ├── src/
│   │   ├── 01-types.ts       basic types, any/unknown, void/never
│   │   ├── 02-functions.ts   typed functions, optional/default/rest, overloads
│   │   ├── 03-interfaces.ts  Student and Course interfaces
│   │   ├── 04-classes.ts     classes, access modifiers, inheritance
│   │   ├── 05-generics.ts    generic function, ApiResponse<T>, Repository<T>
│   │   ├── 06-advanced.ts    unions, enums, tuples, guards, utility types
│   │   └── main.ts           runs every exercise in order
│   └── examples/
│       └── type-error-demo.md  mistakes the compiler catches
├── screenshots/
└── README.md
```

## Setup and run

Requires Node.js and npm.

```bash
cd typescript-exercises
npm install
npm run typecheck   # tsc --noEmit, strict mode, no errors expected
npm run build       # compiles src/*.ts to dist/*.js
npm start           # node dist/main.js
```

`npm run dev` does the build and run in one step. The dev dependencies are
`typescript` (the compiler) and `@types/node` (type definitions for Node
globals such as `console`).

## What each file covers

### 01-types.ts - basic types

`string`, `number`, `boolean`, arrays (`string[]` and `Array<number>`),
type inference, `any` versus the safer `unknown` (which must be narrowed
with `typeof` before use), `string | null`, and the `void` and `never`
return types. `gradeFor` validates the 0-100 range and throws through a
`never` function for invalid marks.

### 02-functions.ts - functions

Parameter and return type annotations, optional parameters (`department?`),
default values, rest parameters (`...values: number[]`), arrow functions,
a function type for callbacks (`MarksFormatter`), and function overloads
where `findStudent` accepts either an id or a name with separate call
signatures.

### 03-interfaces.ts - interfaces

`Student` and `Course` interfaces with optional (`phone?`) and `readonly`
properties, interface extension (`EnrolledStudent extends Student`), and
an interface describing a function signature. The five student records
match the data used in the React days, and `topperOf` returns
`Student | undefined` because an empty list has no topper.

### 04-classes.ts - classes

`StudentRecord` implements a `Reportable` interface and shows parameter
properties, `public` / `private` / `protected` access modifiers, a getter
and setter that validate marks (setting 150 is rejected), a static member
(`passMarks`), and a static factory method. `GraduateStudent` extends it
and overrides `report()` with `super`, and an abstract `Person` class is
completed by `Teacher`.

### 05-generics.ts - generics

A generic `first<T>` function, an `ApiResponse<T>` interface like the
backend responses from the Spring Boot days, and a generic
`Repository<T extends { id: number }>` class with add / findById /
findAll / remove - the same idea as the Spring Data JPA repositories, but
type-safe for any entity. `pick<T, K extends keyof T>` shows two type
parameters with a `keyof` constraint.

### 06-advanced.ts - advanced types

String and numeric enums (`Department`, `Grade`), union types
(`number | string`), literal types (`"Pass" | "Fail"`), tuples, a
discriminated union for API success/error results, a type guard
(`value is Student`), and the utility types `Partial`, `Pick`, `Omit`,
`Record` and `Readonly` applied to the `Student` interface.

### examples/type-error-demo.md

Four deliberate mistakes (wrong assignment types, a missing interface
property, a wrong argument type) with the actual compiler errors they
produce. The snippet lives outside `src/` so the project compiles cleanly.

## JavaScript vs TypeScript

| Aspect | JavaScript | TypeScript |
| --- | --- | --- |
| Typing | Dynamic, checked at runtime | Static, checked at compile time |
| Errors | Found when the code runs | Found while writing/compiling |
| Interfaces, enums, generics | Not available | Built in |
| Tooling | Basic autocomplete | Precise autocomplete and refactoring |
| Output | Runs directly | Compiles to plain JavaScript |
| Learning curve | Smaller | Types and configuration to learn |

TypeScript is a superset of JavaScript: every JavaScript file is valid
TypeScript, and the compiler output in `dist/` is ordinary JavaScript
that Node runs. Interfaces and type annotations disappear in the output;
classes and enums remain because they exist at runtime.

## tsconfig highlights

- `"strict": true` turns on the full set of strict checks, including
  `strictNullChecks`, so `null` and `undefined` must be handled.
- `"target": "ES2022"` and `"module": "CommonJS"` match what Node runs.
- `"outDir": "dist"` and `"rootDir": "src"` keep source and output apart.
- `"noUncheckedIndexedAccess": true` makes array indexing return
  `T | undefined`, which is why the code uses `students[0]!` or optional
  chaining where a value is known to exist.

## Explanation points

- Type annotations are checked by the compiler and erased in the output,
  so TypeScript adds safety without changing runtime behaviour.
- `unknown` is preferred over `any` for values from outside the program
  because it forces a type check before use.
- Interfaces describe object shapes and cost nothing at runtime; classes
  describe shapes plus behaviour and do exist at runtime.
- Access modifiers (`private`, `protected`) are compile-time rules in
  TypeScript; they guide correct use rather than hiding data at runtime.
- Generics keep one implementation reusable for many types without giving
  up type checking - `Repository<StudentRow>` rejects wrong shapes.
- Utility types derive new types from existing ones, so `StudentUpdate`
  stays in step with `Student` automatically.
- Strict mode is worth keeping on: most real bugs it reports are genuine
  null/undefined and type-mismatch mistakes.
