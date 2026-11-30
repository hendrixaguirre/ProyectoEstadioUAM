# Estadio UAM
### Sistema de Gestión de Boletos y Control de Acceso

![Java](https://img.shields.io/badge/Java-21-ED8B00?style=flat-square&logo=openjdk)
![JavaFX](https://img.shields.io/badge/JavaFX-21.0.6-174C48?style=flat-square)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-Database-4169E1?style=flat-square&logo=postgresql&logoColor=white)
![Hibernate](https://img.shields.io/badge/Hibernate-ORM-59666C?style=flat-square&logo=hibernate)
![Maven](https://img.shields.io/badge/Maven-Build-C71A36?style=flat-square&logo=apachemaven)
![JasperReports](https://img.shields.io/badge/JasperReports-7.0.8-24694C?style=flat-square)

## Descripción del proyecto

Estadio UAM es una aplicación de escritorio orientada a la gestión de boletos y al control de acceso a los partidos de béisbol de la Universidad Americana (UAM).

El sistema permite administrar los encuentros deportivos, registrar ventas, controlar la disponibilidad de entradas y validar el ingreso de los asistentes al estadio. Además, cuenta con un sistema de autenticación, consultas del historial de ventas, generación de reportes y visualización de estadísticas.

Su propósito es centralizar la información relacionada con las actividades del estadio, facilitando los procesos administrativos y operativos mediante una aplicación organizada, segura y fácil de utilizar.

Este proyecto forma parte de la asignatura de **Programación de Aplicaciones de Escritorio**, en la cual se ponen en práctica los conocimientos adquiridos durante el semestre.

---

## Objetivos

### Objetivo general

Desarrollar una aplicación de escritorio que permita gestionar la venta de boletos y el control de acceso al estadio de béisbol UAM, garantizando la organización, seguridad e integridad de la información.

### Objetivos específicos

- Administrar los encuentros deportivos y la disponibilidad de entradas.
- Automatizar el registro de ventas y la generación de boletos.
- Controlar el ingreso de los asistentes y evitar el uso duplicado de entradas.
- Gestionar la autenticación y los permisos de los usuarios.
- Facilitar la consulta de ventas, asistencia y recaudación mediante reportes y estadísticas.

---

## Funcionalidades

| Módulo | Descripción |
| :--- | :--- |
| Gestión de partidos | Registro, modificación y consulta de encuentros deportivos, fechas, precios y capacidad. |
| Venta de boletos | Registro de compras, generación de códigos únicos y control de disponibilidad de entradas. |
| Control de acceso | Validación de boletos, registro de ingresos y prevención de accesos duplicados. |
| Inicio de sesión | Autenticación de usuarios y asignación de permisos según su rol. |
| Historial de ventas | Consulta de ventas realizadas mediante filtros por fechas y partidos. |
| Boletos PDF | Generación de entradas imprimibles con la información correspondiente al encuentro. |
| Reportes | Generación de reportes de ventas y asistencia mediante JasperReports. |
| Estadísticas | Visualización de indicadores generales de ventas, asistencia y recaudación. |
| Información climática | Consulta de las condiciones climáticas de Managua mediante una API REST. |

---

## Tecnologías utilizadas

| Tecnología | Aplicación dentro del proyecto |
| :--- | :--- |
| Java 21 | Desarrollo de la lógica y las funcionalidades del sistema. |
| JavaFX | Construcción de las interfaces gráficas. |
| FXML | Definición y organización de las vistas. |
| CSS | Personalización de los estilos visuales de la aplicación. |
| PostgreSQL | Almacenamiento y administración de la información. |
| Hibernate y JPA | Persistencia de objetos y comunicación con la base de datos. |
| JasperReports | Generación de reportes y documentos PDF. |
| Maven | Administración de dependencias y compilación del proyecto. |
| Jackson | Procesamiento de información en formato JSON. |
| Git y GitHub | Control de versiones y desarrollo colaborativo. |
| IntelliJ IDEA | Entorno de desarrollo. |

---

## Arquitectura del sistema

El proyecto utiliza una arquitectura organizada por capas, separando las interfaces gráficas, la lógica de negocio y el acceso a los datos. Esta estructura facilita la organización del código, su mantenimiento y la comunicación entre los diferentes módulos.

```text
ProyectoEstadioUAM/
├── src/
│   └── main/
│       ├── java/
│       │   └── ni.edu.uam.proyectoestadiouam/
│       │       ├── clima/
│       │       ├── controller/
│       │       ├── dao/
│       │       ├── database/
│       │       ├── model/
│       │       ├── reportes/
│       │       └── seguridad/
│       └── resources/
│           ├── META-INF/
│           │   └── persistence.xml
│           └── ni/edu/uam/proyectoestadiouam/
│               ├── Vistas FXML
│               ├── Plantillas de reportes
│               └── estadio.css
├── pom.xml
└── README.md
```

### Organización de paquetes

| Paquete | Responsabilidad |
| :--- | :--- |
| `model` | Entidades y clases que representan la información del sistema. |
| `dao` | Consultas y operaciones relacionadas con la base de datos. |
| `controller` | Comunicación entre las interfaces gráficas y la lógica del sistema. |
| `database` | Configuración y administración de la persistencia. |
| `seguridad` | Autenticación, protección de contraseñas y manejo de sesiones. |
| `reportes` | Generación de reportes y documentos PDF. |
| `clima` | Consumo y procesamiento de información de una API REST. |

---

## Base de datos

El sistema utiliza PostgreSQL como gestor de base de datos, permitiendo almacenar de manera organizada la información necesaria para el funcionamiento de la aplicación.

La estructura principal está conformada por cuatro tablas relacionadas:

| Tabla | Descripción |
| :--- | :--- |
| `partidos` | Almacena los encuentros deportivos, fechas, capacidad, precios y estado. |
| `usuarios` | Contiene la información de los usuarios, credenciales protegidas y roles. |
| `ventas` | Registra las compras realizadas, el vendedor, la fecha, la cantidad de entradas y el importe total. |
| `boletos` | Almacena las entradas generadas, sus códigos únicos y los registros de ingreso al estadio. |

### Modelo relacional

```mermaid
erDiagram
    USUARIOS ||--o{ VENTAS : realiza
    PARTIDOS ||--o{ VENTAS : registra
    PARTIDOS ||--o{ BOLETOS : dispone
    VENTAS o|--o{ BOLETOS : contiene
```

La comunicación entre Java y PostgreSQL se realiza mediante Hibernate y JPA, utilizando entidades, consultas parametrizadas y transacciones.

Asimismo, se emplean llaves primarias, llaves foráneas y restricciones para mantener la integridad y consistencia de los datos.

---

## Seguridad y control de roles

El sistema contempla tres roles de usuario, con diferentes permisos según las responsabilidades de cada uno.

| Funcionalidad | ADMIN | VENTA | ACCESO |
| :--- | :---: | :---: | :---: |
| Gestión de partidos | Sí | No | No |
| Venta de boletos | Sí | Sí | No |
| Historial de ventas | Todas | Propias | No |
| Control de acceso | Sí | No | Sí |
| Generación de reportes | Sí | No | No |
| Estadísticas generales | Sí | No | No |

### Protección de contraseñas

Las contraseñas se protegen mediante el algoritmo **PBKDF2 con SHA-256**, utilizando un salt individual para cada usuario. De esta manera, las contraseñas originales no se almacenan directamente en la base de datos.

### Validaciones del sistema

- Verificación de credenciales de acceso.
- Restricción de funcionalidades según el rol del usuario.
- Validación de campos obligatorios.
- Control de capacidad y disponibilidad de entradas.
- Prevención de códigos de boletos duplicados.
- Prevención de ingresos duplicados al estadio.
- Validación de rangos de fechas.
- Manejo de transacciones y control de ventas concurrentes.

---

## Instalación y ejecución

### Requisitos

- Java Development Kit (JDK) 21.
- IntelliJ IDEA.
- PostgreSQL.
- Maven.
- Git.

### 1. Clonar el repositorio

```bash
git clone https://github.com/hendrixaguirre/ProyectoEstadioUAM.git
```

### 2. Abrir el proyecto

Abrir la carpeta del proyecto desde IntelliJ IDEA y cargar las dependencias establecidas en el archivo `pom.xml` mediante Maven.

### 3. Configurar la base de datos

Crear una base de datos en PostgreSQL:

```sql
CREATE DATABASE bd_estadio_uam;
```

Conéctate a `bd_estadio_uam` con el usuario administrador y ejecuta `database/esquema.sql`. El script crea las tablas de usuarios, partidos, ventas y boletos.

### 4. Configurar las variables de entorno

Establecer las siguientes variables en la configuración de ejecución de IntelliJ IDEA:

| Variable | Valor |
| :--- | :--- |
| `DB_URL` | `jdbc:postgresql://localhost:5432/bd_estadio_uam` |
| `DB_USER` | Usuario de PostgreSQL |
| `DB_PASSWORD` | Contraseña de PostgreSQL |
| `DEMO_ADMIN_PASSWORD` | Contraseña inicial del administrador |
| `DEMO_VENTA_PASSWORD` | Contraseña inicial del operador de ventas |
| `DEMO_ACCESO_PASSWORD` | Contraseña inicial del operador de acceso |

Las contraseñas iniciales de los usuarios deben contener al menos diez caracteres. Las credenciales se configuran de manera local y no deben incluirse en el repositorio.

### 5. Ejecutar la aplicación

Una vez configurada la base de datos y cargadas las dependencias, ejecutar la clase `Launcher.java` desde IntelliJ IDEA.

---

## Integrantes

| Nombre |
| :--- |
| Avril Denisse Quezada Moncada |
| Fanor Alexander Velásquez Sarabia |
| Hendrix Devadip Aguirre Zamora |
| Jarold José Montealto Cantillano |

---

## Información académica

| | |
| :--- | :--- |
| **Universidad** | Universidad Americana (UAM) |
| **Facultad** | Ingeniería y Arquitectura |
| **Carrera** | Ingeniería de Sistemas |
| **Asignatura** | Programación de Aplicaciones de Escritorio |
| **Actividad** | Proyecto final |
| **Año** | 2026 |

---

<p align="center">
    <strong>ESTADIO UAM</strong><br>
    Sistema de Gestión de Boletos y Control de Acceso<br><br>
    Universidad Americana · Managua, Nicaragua
</p>
