CONTENIDO DE CAPÍTULOS
======================

Cada capítulo cuyo campo `content` en Room sea "asset://chapters/<carpeta>/<n>.txt"
se carga desde esta carpeta (ver ChapterContentLoader.kt).

Para usar los textos reales de una obra de dominio público:
1. Descarga el texto (ej. desde Project Gutenberg o Wikisource).
2. Guarda cada capítulo como un .txt en UTF-8 dentro de la carpeta del libro
   (ej. chapters/cuentos_selva/1.txt, 2.txt, ...).
3. No hace falta recompilar nada más: el lector los mostrará automáticamente.

En el futuro, el backend devolverá el texto directamente en el campo `content`
del endpoint GET /books/{id}/chapters y estos archivos dejarán de usarse.

Los .txt actuales contienen texto de relleno de demostración, no obras reales.
