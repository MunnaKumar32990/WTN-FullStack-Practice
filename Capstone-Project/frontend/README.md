# Folio web client

The browser loads public/index.html, public/style.css and public/app.js. React, React DOM and HTM are bundled with their licenses under public/vendor. No npm build is needed.

Use the gateway at http://127.0.0.1:8081. Opening the HTML file directly bypasses the API routes. The Windows BookService reads public/ directly, so refresh the browser after editing a web file. Maven also packages public/ into the service JAR for Docker and standalone launches.

The tests directory contains the read-only UI check, full browser workflow and example screenshots. Run test commands from the repository root as documented in the main README.
