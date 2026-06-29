# TitulaDrive System - Versión local


# TitulaDrive System - versión de prueba local

Esta versión está lista para probarse sin configurar Google Drive ni MySQL.

## Requisitos

- JDK 17 o superior
java -version

winget install EclipseAdoptium.Temurin.17.JDK
- Maven
mvn -version

Get-ChildItem "$env:USERPROFILE\Downloads" -Recurse -Filter mvn.cmd | Select-Object FullName
- VS Code con Extension Pack for Java

## Ejecutar

Abre una terminal dentro de la carpeta del proyecto y ejecuta:

```bash
mvn spring-boot:run

"C:\Users\diego\Downloads\apache-maven-3.9.16-bin\bin\mvn.cmd" -version

C:\Users\diego\Downloads\apache-maven-3.9.16\bin\mvn.cmd spring-boot:run
```

Luego abre:

```text
http://localhost:8080
```

Sistema web para control de expedientes de titulación.

## Cambios incluidos

- Roles: `EGRESADO` y `REVISOR`.
- Subida de archivos únicamente en PDF.
- Validación automática básica del PDF.
- Almacenamiento local en carpeta `uploads/`.
- Apartado de método de titulación para el egresado.
- Checklist dinámico: los documentos se muestran según el método de titulación elegido.
- Footer agregado en login, panel de egresado, panel de revisor y revisión de expediente.

## Métodos de titulación disponibles

- Tesis Profesional
- Proyecto
- Seminario de Titulación
- Posgrado
- Promedio General Sobresaliente
- Memoria de Experiencia Profesional
- Examen General para el Egreso de Licenciatura (EGEL)
- Residencia Profesional
- Mérito Escolar
- Intervención en la Gestión Docente
- Memoria de Servicio Social

## Usuarios de prueba

Egresado:

```txt
egresado@umb.edu.mx
1234
```

Revisor:

```txt
revisor@umb.edu.mx
1234
```

## Ejecutar

```bash
mvn spring-boot:run
```

Luego abre:

```txt
http://localhost:8080
```

## Nota

No uses Live Server. Este proyecto debe ejecutarse con Spring Boot para que Thymeleaf, rutas, controladores y subida de PDF funcionen correctamente.
