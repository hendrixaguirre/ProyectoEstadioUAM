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

La aplicación permite gestionar los encuentros deportivos desde su programación hasta su cancelación o finalización, conservando la información de las operaciones realizadas.

Su propósito es centralizar la información relacionada con las actividades del estadio, facilitando los procesos administrativos y operativos mediante una aplicación organizada, segura y fácil de utilizar.

Este proyecto forma parte de la asignatura de **Programación de Aplicaciones de Escritorio**, en la cual se ponen en práctica los conocimientos adquiridos durante el semestre.

---

## Objetivos

### Objetivo general

Desarrollar una aplicación de escritorio que permita gestionar la venta de boletos y el control de acceso al estadio de béisbol UAM, contribuyendo a la organización, seguridad e integridad de la información.

### Objetivos específicos

- Administrar los encuentros deportivos, sus estados y la disponibilidad de entradas.
- Automatizar el registro de ventas y la generación de boletos.
- Controlar el ingreso de los asistentes y evitar el uso duplicado de entradas.
- Gestionar la autenticación y los permisos de los usuarios.
- Facilitar la consulta de ventas, asistencia y recaudación mediante reportes y estadísticas.
- Conservar el historial de las operaciones realizadas en cada encuentro deportivo.

---

## Funcionalidades

| Módulo | Descripción |
| :--- | :--- |
| Gestión de partidos | Registro, modificación, consulta, cancelación y finalización de encuentros deportivos. |
| Venta de boletos | Registro de compras, generación de códigos únicos y control de disponibilidad de entradas. |
| Control de acceso | Validación de boletos, registro de ingresos y prevención de accesos duplicados. |
| Inicio de sesión | Autenticación de usuarios y asignación de permisos según su rol. |
| Historial de ventas | Consulta de ventas realizadas mediante filtros por fechas y partidos. |
| Boletos PDF | Generación de entradas imprimibles con la información del encuentro y su código único. |
| Reportes | Generación y exportación de reportes de ventas y asistencia mediante JasperReports. |
| Estadísticas | Visualización de indicadores generales de partidos, ventas, asistencia, disponibilidad y recaudación histórica. |
| Información climática | Consulta de las condiciones climáticas de Managua mediante una API REST. |

### Estados de los partidos

El sistema contempla tres estados para administrar el ciclo de vida de los encuentros deportivos.

| Estado | Descripción |
| :--- | :--- |
| `PROGRAMADO` | Encuentro activo que permite registrar ventas, generar boletos PDF y validar ingresos. |
| `CANCELADO` | Encuentro cancelado definitivamente, sin posibilidad de realizar nuevas ventas o registrar ingresos. |
| `FINALIZADO` | Encuentro cerrado definitivamente, conservando la información de las operaciones realizadas. |

```mermaid
stateDiagram-v2
    [*] --> PROGRAMADO
    PROGRAMADO --> CANCELADO
    PROGRAMADO --> FINALIZADO
    CANCELADO --> [*]
    FINALIZADO --> [*]
```

La cancelación y finalización de partidos son operaciones exclusivas del administrador y requieren una confirmación antes de ejecutarse.

Los encuentros únicamente pueden finalizarse a partir de su fecha programada. En caso de cancelación, se debe registrar el motivo correspondiente.

El sistema almacena la fecha de cierre y el usuario responsable de la operación. Las ventas y los ingresos registrados anteriormente se conservan para su consulta en el historial, las estadísticas y los reportes.

La recaudación histórica representa los importes registrados por las ventas realizadas y no contempla devoluciones automáticas.

---

## Tecnologías utilizadas

| Tecnología | Aplicación dentro del proyecto |
| :--- | :--- |
| Java 21 | Desarrollo de la lógica y las funcionalidades del sistema. |
| JavaFX 21.0.6 | Construcción de las interfaces gráficas. |
| FXML | Definición y organización de las vistas. |
| CSS | Personalización de los estilos visuales de la aplicación. |
| PostgreSQL | Almacenamiento y administración de la información. |
| Hibernate y JPA | Persistencia de objetos y comunicación con la base de datos. |
| JPQL | Consultas sobre las entidades y sus relaciones. |
| JasperReports 7.0.8 | Generación de reportes y documentos PDF. |
| Maven | Administración de dependencias y compilación del proyecto. |
| Jackson | Procesamiento de información en formato JSON. |
| Git y GitHub | Control de versiones y desarrollo colaborativo. |
| IntelliJ IDEA | Entorno de desarrollo. |

---

## Arquitectura del sistema

El proyecto utiliza una arquitectura organizada por capas, separando las interfaces gráficas, la lógica de negocio y el acceso a los datos.

Esta estructura facilita la organización del código, su mantenimiento y la comunicación entre los diferentes módulos del sistema.

```mermaid
flowchart TD
    A["Interfaz gráfica<br/>JavaFX · FXML · CSS"]
    B["Controladores"]
    C["DAO"]
    D["JPAUtil"]
    E["Hibernate · JPA"]
    F[("PostgreSQL")]

    A --> B
    B --> C
    C --> D
    D --> E
    E --> F
```

### Estructura del proyecto

```text
ProyectoEstadioUAM/
├── database/
│   └── esquema.sql
├── src/
│   └── main/
│       ├── java/
│       │   └── ni/edu/uam/proyectoestadiouam/
│       │       ├── clima/
│       │       ├── controller/
│       │       ├── dao/
│       │       ├── database/
│       │       ├── model/
│       │       ├── reportes/
│       │       ├── seguridad/
│       │       └── Launcher.java
│       └── resources/
│           ├── META-INF/
│           │   └── persistence.xml
│           └── ni/edu/uam/proyectoestadiouam/
│               ├── reportes/
│               │   ├── boleto.jrxml
│               │   ├── reporte_ventas.jrxml
│               │   └── reporte_asistencia.jrxml
│               ├── acceso.fxml
│               ├── boletos.fxml
│               ├── estadisticas.fxml
│               ├── historial.fxml
│               ├── login.fxml
│               ├── partidos.fxml
│               ├── reportes.fxml
│               └── estadio.css
├── pom.xml
└── README.md
```

### Organización de paquetes

| Paquete | Responsabilidad |
| :--- | :--- |
| `model` | Entidades y clases que representan la información del sistema. |
| `dao` | Consultas, transacciones y operaciones relacionadas con la base de datos. |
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
| `partidos` | Almacena los encuentros deportivos, fechas, capacidad, precios, estados e información de cierre. |
| `usuarios` | Contiene la información de los usuarios, credenciales protegidas y roles. |
| `ventas` | Registra las compras realizadas, el vendedor, la fecha, la cantidad de entradas y el importe total. |
| `boletos` | Almacena las entradas generadas, sus códigos únicos y los registros de ingreso al estadio. |

### Modelo relacional

```mermaid
erDiagram
    USUARIOS ||--o{ VENTAS : realiza
    USUARIOS o|--o{ PARTIDOS : cierra
    PARTIDOS ||--o{ VENTAS : registra
    PARTIDOS ||--o{ BOLETOS : dispone
    VENTAS o|--o{ BOLETOS : contiene

    USUARIOS {
        bigint id PK
        varchar usuario UK
        varchar nombre
        varchar clave_hash
        varchar sal
        varchar rol
    }

    PARTIDOS {
        bigint id PK
        varchar equipo_local
        varchar equipo_visitante
        timestamp fecha_hora
        integer capacidad
        numeric precio
        varchar estado
        timestamp fecha_cierre
        bigint usuario_cierre_id FK
        varchar motivo_cancelacion
    }

    VENTAS {
        bigint id PK
        bigint partido_id FK
        bigint usuario_id FK
        timestamp fecha_venta
        integer cantidad
        numeric total
    }

    BOLETOS {
        bigint id PK
        bigint partido_id FK
        bigint venta_id FK
        varchar codigo UK
        numeric precio
        timestamp fecha_venta
        timestamp fecha_ingreso
    }
```

La comunicación entre Java y PostgreSQL se realiza mediante Hibernate y JPA, utilizando entidades, consultas parametrizadas y transacciones.

Asimismo, se emplean llaves primarias, llaves foráneas, índices y restricciones para mantener la integridad y consistencia de los datos.

El archivo `database/esquema.sql` contiene la estructura necesaria para crear la base de datos del proyecto.

---

## Seguridad y control de roles

El sistema contempla tres roles de usuario, con diferentes permisos según las responsabilidades de cada uno.

| Funcionalidad | ADMIN | VENTA | ACCESO |
| :--- | :---: | :---: | :---: |
| Gestión de partidos | Sí | No | No |
| Cancelación de partidos | Sí | No | No |
| Finalización de partidos | Sí | No | No |
| Venta de boletos | Sí | Sí | No |
| Generación de boletos PDF | Sí | Sí | No |
| Historial de ventas | Todas | Propias | No |
| Control de acceso | Sí | No | Sí |
| Generación de reportes | Sí | No | No |
| Estadísticas generales | Sí | No | No |

### Protección de contraseñas

Las contraseñas se protegen mediante el algoritmo **PBKDF2 con SHA-256**, utilizando un salt individual para cada usuario. De esta manera, las contraseñas originales no se almacenan directamente en la base de datos.

Los permisos se verifican tanto en los controladores como en los DAO, restringiendo las operaciones disponibles dentro de la aplicación según el rol del usuario autenticado.

### Validaciones del sistema

- Verificación de credenciales de acceso.
- Restricción de funcionalidades según el rol del usuario.
- Validación de campos obligatorios.
- Control de capacidad y disponibilidad de entradas.
- Prevención de códigos de boletos duplicados.
- Prevención de ingresos duplicados al estadio.
- Validación de precios, cantidades y rangos de fechas.
- Confirmación de operaciones de cancelación y finalización.
- Restricción de modificaciones y operaciones en partidos cerrados.
- Manejo de transacciones y bloqueos pesimistas para controlar operaciones concurrentes.

---

## Reportes y estadísticas

El sistema permite consultar información relacionada con las operaciones del estadio y generar documentos PDF mediante JasperReports.

### Documentos disponibles

| Documento | Contenido |
| :--- | :--- |
| Boleto de ingreso | Código único, encuentro deportivo, fecha del partido, fecha de venta, precio y estado de utilización. |
| Reporte de ventas y recaudación | Boletos vendidos, partidos, estados, fechas de venta y recaudación histórica. |
| Reporte de asistencia | Boletos utilizados, partidos, estados, fechas de venta, fechas de ingreso y total de asistentes. |

Los reportes de ventas y asistencia pueden visualizarse dentro de la aplicación y exportarse en formato PDF, utilizando filtros por partido y rangos de fechas.

### Indicadores generales

- Total de partidos registrados.
- Partidos programados.
- Partidos cancelados.
- Partidos finalizados.
- Boletos vendidos.
- Espacios disponibles en partidos programados.
- Asistencia registrada.
- Recaudación histórica.

---

## Diseño de la aplicación

Las interfaces gráficas fueron desarrolladas mediante JavaFX y FXML, utilizando una hoja de estilos CSS común para mantener una presentación uniforme en los diferentes módulos.

El diseño emplea una paleta de colores verdes, paneles claros, tablas de información y componentes que facilitan la navegación y el acceso a las funcionalidades del sistema.

Los documentos PDF mantienen una identidad visual acorde con la aplicación.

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

Verificar que el proyecto esté configurado para utilizar Java 21.

### 3. Configurar la base de datos

Para una nueva instalación, crear una base de datos en PostgreSQL:

```sql
CREATE DATABASE bd_estadio;
```

Conectarse a `bd_estadio` y ejecutar el archivo:

```text
database/esquema.sql
```

Este script crea las tablas de usuarios, partidos, ventas y boletos, junto con sus relaciones, índices y restricciones.

> **Nota:** Si se utiliza una base de datos existente con una estructura anterior, se debe realizar un respaldo y actualizar su esquema antes de ejecutar la aplicación. El script de creación no modifica automáticamente las tablas existentes.

### 4. Configurar las variables de entorno

Desde IntelliJ IDEA, acceder a:

```text
Run → Edit Configurations → Launcher → Environment variables
```

Establecer las siguientes variables:

| Variable | Valor |
| :--- | :--- |
| `DB_URL` | `jdbc:postgresql://localhost:5432/bd_estadio` |
| `DB_USER` | Usuario de PostgreSQL |
| `DB_PASSWORD` | Contraseña de PostgreSQL |
| `DEMO_ADMIN_PASSWORD` | Contraseña inicial del administrador |
| `DEMO_VENTA_PASSWORD` | Contraseña inicial del operador de ventas |
| `DEMO_ACCESO_PASSWORD` | Contraseña inicial del operador de acceso |

El nombre de la base de datos, el puerto y las credenciales pueden ajustarse según la configuración local de cada equipo.

Las contraseñas iniciales de los usuarios deben contener al menos diez caracteres. Las variables `DEMO_*_PASSWORD` son necesarias cuando la tabla de usuarios se encuentra completamente vacía.

Las credenciales se configuran de manera local y no deben incluirse en el repositorio.

### 5. Ejecutar la aplicación

Una vez configurada la base de datos y cargadas las dependencias, ejecutar la clase `Launcher.java` desde IntelliJ IDEA.

También puede ejecutarse desde la terminal, con Maven y las variables de entorno previamente configuradas:

```bash
mvn javafx:run
```

### 6. Iniciar sesión

Cuando la tabla de usuarios se encuentra vacía, el sistema genera las siguientes cuentas iniciales:

| Usuario | Rol |
| :--- | :--- |
| `admin` | Administrador |
| `ventas` | Operador de ventas |
| `acceso` | Operador de acceso |

Las contraseñas corresponden a los valores establecidos en las variables de entorno durante la inicialización del sistema.

Cada usuario tendrá acceso a las funcionalidades correspondientes a su rol.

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
