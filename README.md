# PETSALUD - Evaluación Final Transversal Semana 9

## Descripción del proyecto

Sistema backend para la gestión de una clínica veterinaria,
desarrollado con Java 17 y Spring Boot.

Proyecto académico correspondiente a la Evaluación Final
Transversal de Duoc UC.

## Tecnologías utilizadas

- Java 17
- Spring Boot
- Spring Security
- JWT
- BCrypt
- Maven
- H2 Database
- JUnit 5
- Mockito
- MockMvc
- JaCoCo
- Postman
- Swagger / OpenAPI
- Git y GitHub

## Funcionalidades implementadas

- Registro y autenticación de usuarios.
- Seguridad mediante JWT.
- Control de acceso por roles.
- Gestión de mascotas.
- Gestión de citas veterinarias.
- Gestión de expedientes médicos.
- Gestión de productos y ventas.
- Gestión de recompensas.
- Gestión de notificaciones.
- Validaciones y manejo de errores.
- Cancelación lógica de citas.

## Roles del sistema

- CLIENTE
- VETERINARIO
- ADMIN

## Ejecución del proyecto

Abrir el proyecto en Visual Studio Code y ejecutar
los siguientes comandos en PowerShell.

### Ejecutar pruebas automatizadas

```powershell
.\mvnw.cmd clean test
```

### Configurar credenciales locales

```powershell
$env:PETSALUD_VET_PASSWORD = Read-Host "Clave veterinario"
$env:PETSALUD_ADMIN_PASSWORD = Read-Host "Clave administrador"
```

Utilizar contraseñas exclusivas para el entorno de pruebas.
No publicar credenciales reales en GitHub.

### Iniciar la aplicación

```powershell
.\mvnw.cmd spring-boot:run '-Dspring-boot.run.profiles=pruebas'
```

## Documentación de la API

Swagger UI:

http://localhost:8080/swagger-ui/index.html

OpenAPI:

http://localhost:8080/v3/api-docs

## Pruebas automatizadas

Resultados obtenidos mediante Maven:

- Pruebas ejecutadas: 233
- Fallos: 0
- Errores: 0
- Pruebas omitidas: 0
- Resultado: BUILD SUCCESS

## Cobertura de código

La cobertura se genera mediante JaCoCo.

Para consultar el informe:

```powershell
start .\target\site\jacoco\index.html
```

## Pruebas de API

El repositorio incluye colecciones de Postman para
realizar pruebas funcionales y de seguridad.

Las contraseñas y los tokens deben configurarse
localmente antes de ejecutar las solicitudes.

## Seguridad

- Autenticación mediante JWT.
- Contraseñas cifradas mediante BCrypt.
- Autorización basada en roles.
- Sesiones sin estado.
- Configuración de secretos mediante variables de entorno.
- Validación de datos de entrada.

## Base de datos

Se utiliza H2 en memoria para el entorno de pruebas.
Los datos se pierden al reiniciar la aplicación.

## Arquitectura y alcance

La solución utiliza una arquitectura modular organizada
en controladores, servicios, repositorios y entidades.

Actualmente corresponde a una aplicación Spring Boot
modular, no a microservicios desplegados independientemente.

## Autor

Diego Covarrubias Candia

Duoc UC - EFT Semana 9