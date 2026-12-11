# VytalSlugterra 0.2.0 — Vytal Studios

Base incremental del plugin para Paper 1.21.x / Java 21. Incluye el código base de perfiles, MySQL, especies y duelos de la entrega inicial, más un panel GUI administrativo.

## Panel administrativo
- `/slugadmin` abre el menú principal.
- Menú Babosas lista las especies definidas en `slugs.yml`.
- `/slugadmin create <id>` crea una especie básica y guarda el cambio en `slugs.yml`.
- `/slugadmin reload` recarga configuración y especies.
- Permiso: `vytalslugterra.admin` (OP por defecto).

## Estado de esta versión
La GUI inicial y el registro/creación de especies están implementados a nivel de código. Habilidades, misiones y torneos aparecen como apartados pendientes; todavía faltan captura jugable, colección/progresión completas, blásters, combate real, transformaciones, campaña, regiones, mazmorras, jefes, PvP competitivo y torneos automáticos. Los modelos 3D/animaciones requieren además un resource pack y assets propios.

No se ha compilado ni probado contra un servidor Paper real en este entorno. Verifica el build de GitHub Actions antes de instalarlo en producción.
