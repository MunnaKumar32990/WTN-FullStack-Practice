# Day 19 - Output Screenshots

Output cards for the Context API and React Router exercises,
in order:

1. Routes and navigation - Home, Students, Courses, About,
   Login and NotFound inside the Layout route, NavLink
   highlighting the current page

   ![Routes and navigation](01-routes-and-navigation.svg)

2. Auth context - useAuth() shares the logged-in user with the
   header and every page, demo login with name/email/role

   ![Auth context](02-auth-context.svg)

3. Protected route - guests opening /students are redirected
   to /login and brought back after signing in

   ![Protected route](03-protected-route.svg)

4. Login validation - name, email and role rules from
   utils/auth.js

   ![Login validation](04-login-validation.svg)

5. Dev server, production build and lint results, including
   every route answering 200

   ![Dev server and build](05-dev-server-and-build.svg)

The plain text run log is in [output-log.txt](output-log.txt).
