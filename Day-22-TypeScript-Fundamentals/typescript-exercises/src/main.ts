// Entry point: runs every exercise file in order.
// Build with "npm run build", then run "npm start".

import { runTypesDemo } from "./01-types";
import { runFunctionsDemo } from "./02-functions";
import { runInterfacesDemo } from "./03-interfaces";
import { runClassesDemo } from "./04-classes";
import { runGenericsDemo } from "./05-generics";
import { runAdvancedDemo } from "./06-advanced";

console.log("TypeScript Fundamentals - Student Management System");

runTypesDemo();
runFunctionsDemo();
runInterfacesDemo();
runClassesDemo();
runGenericsDemo();
runAdvancedDemo();

console.log("\nAll exercises completed.");
