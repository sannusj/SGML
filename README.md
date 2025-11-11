# Sistema de Gestión de Mantenimiento Locativo (SGML)

## Visión General
Sistema web para centralizar la solicitud, validación, asignación, ejecución, cierre y reporte de mantenimientos locativos (correctivos y preventivos) de la Universidad Surcolombiana. Cubre infraestructura física como aires acondicionados, redes eléctricas, luminarias y otros activos. Proporciona trazabilidad completa del ciclo de vida de cada ticket, planificación de preventivos y notificaciones clave.

## Arquitectura
- Backend: Spring Boot (Java) + Spring Data JPA + Spring Security.
- Frontend: Thymeleaf + HTML5 + CSS (posible integración futura con framework JS si se requiere).
- Base de datos: MySQL 8.x.
- Construcción: Maven.
- Seguridad: Roles basados en entidades persistidas (User / Role) y carga inicial automática.

## Roles del Sistema
| Rol | Descripción | Usuario demo | Contraseña demo |
|-----|-------------|--------------|-----------------|
| ADMIN | Administración general del sistema | admin | Admin123! |
| SOLICITANTE | Registra requerimientos y adjunta evidencias | user | User123! |
| OFICINA_MANTENIMIENTO | Valida, clasifica, prioriza flujo | oficina | oficina123 |
| JEFE_PROGRAMADOR | Planifica y asigna operario | programador | prog123 |
| OPERARIO | Ejecuta orden, checklist, evidencias | operario | oper123 |
| (Extra) SOLICITANTE alternativo | Otro solicitante para pruebas | solicitante | sol123 |

Notas:
- Las contraseñas se encriptan con BCrypt al inicializar.
- Si se ejecuta múltiples veces contra la misma BD, no se duplican usuarios.

## Flujo Funcional (Resumido)
1. Creación de Ticket (Solicitante): ingresa categoría, descripción, ubicación (Sede/Bloque/Piso/Espacio), dependencia y adjunta evidencias. El sistema genera código único: T-YYYY-NNNNN.
2. Validación y Priorización (Oficina de Mantenimiento): revisa datos, asigna prioridad (Crítica/Alta/Media/Baja), estado pasa a EN_VALIDACION o ASIGNADO.
3. Asignación (Automática o Manual): Jefe Programador asigna operario según perfil (habilidades / carga / cercanía) o se usa estrategia automática.
4. Ejecución (Operario): registra inicio, avances, checklist correctivo/preventivo, insumos consumidos y evidencias.
5. Cierre Operativo: Operario marca como SOLUCIONADO (solo si checklist completo y evidencia presente).
6. Verificación / Encuesta: Oficina o solicitante confirma solución; estado pasa a CERRADO o REABIERTO.
7. Preventivos: Planificación basada en frecuencia; notificación de aviso (ej: 3 días antes). Reagendamiento registrado con motivo.
8. Reportes: Consultas por operario, periodo, prioridad, preventivos programados vs ejecutados.
9. Auditoría y Notificaciones: Registro de transiciones y eventos clave (creación, asignación, cambio de estado, reapertura, aviso preventivo, solicitud de validación/cierre).

## Estados del Ticket
- NUEVO
- EN_VALIDACION
- ASIGNADO
- EN_EJECUCION
- EN_ESPERA (motivos: USUARIO / INSUMOS / TERCERO)
- SOLUCIONADO
- CERRADO
- REABIERTO

Transiciones validadas por rol y reglas de negocio en el servicio de tickets.

## Generación de Código de Ticket
Formato: T-YYYY-NNNNN (ej: T-2025-00001). Correlativo por año gestionado mediante tabla de secuencia con bloqueo transaccional que evita duplicados en concurrencia. El cliente no envía el código; se asigna al persistir.

## Estructura de Datos (Resumen Principal)
- Ubicación: Sede -> Bloque -> Piso -> Espacio.
- Ticket: referencia a Espacio, Dependencia, Activo, Creador, Código, Estado, Prioridad, Categoría.
- OrdenTrabajo: asociada a Ticket, responsable (Operario), tiempos y checklist.
- PerfilOperario / OperarioCarga: soporte para asignación automática.
- TicketHistory / Audit: trazabilidad y auditoría.
- Evidencia, InsumoConsumido, Feedback, PlanPreventivo.

## Requisitos Previos
- JDK 17+
- Maven 3.9+
- MySQL 8.x en ejecución

## Configuración de la Base de Datos
Crear base de datos (si no existe):
CREATE DATABASE sgml CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

Configurar credenciales en src/main/resources/application.properties (URL, usuario, contraseña). Al iniciar la aplicación se crearán tablas (si se usan estrategias auto DDL) y datos iniciales.

## Ejecución del Backend
Compilar y ejecutar:
1. mvn clean package
2. mvn spring-boot:run

Acceso en: http://localhost:8080/

Si el puerto 8080 está ocupado, ajustar server.port en application.properties.

## Autenticación
Ir a /login y usar una de las credenciales de la tabla de roles. Tras autenticación, navegar a las vistas disponibles (dashboard, gestión de tickets, etc.) según permisos.

## Frontend (Thymeleaf)
Plantillas en src/main/resources/templates. Recursos estáticos en src/main/resources/static. Formularios protegen acciones que requieren autenticación. Se puede extender fácilmente para incorporar Bootstrap u otro framework UI.

## Flujo de Prueba Recomendado
1. Iniciar MySQL y crear la base.
2. Arrancar la aplicación con mvn spring-boot:run.
3. Autenticarse como admin (admin / Admin123!).
4. Crear un ticket (vista o endpoint) y verificar el código generado T-YYYY-00001.
5. Crear múltiples tickets para confirmar incremento correlativo.
6. Cambiar de rol: cerrar sesión e ingresar como oficina / programador / operario para verificar restricciones y opciones mostradas.
7. Simular ejecución: asignar ticket, registrar checklist, evidencias y marcar SOLUCIONADO; verificar que sin checklist completo no se permite.
8. Cerrar ticket y reabrir para ver registro en auditoría / historial.
9. Revisar preventivos y notificaciones (si el scheduler está activo) o forzar ejecución manual del servicio de planificación.
10. Consultar reportes (si los endpoints están habilitados) por operario / prioridad.

## Auditoría y Notificaciones
Los eventos relevantes (creación, asignación, cambios de estado, reapertura, avisos preventivos, solicitudes de validación/cierre) se registran mediante entidades de historial y/o tabla audit_log. Notificaciones pueden emitirse de forma síncrona o asíncrona (según configuración de eventos y @Async).

## Seguridad por Transición
Además de las restricciones de endpoints, el servicio de dominio valida que solo el rol permitido ejecute cada transición de estado. Cualquier intento no autorizado se rechaza con excepción de negocio.

## Resolución de Problemas
- Puerto en uso: Cambiar server.port.
- Conexión MySQL fallida: Verificar credenciales, host, puerto y que el servicio esté activo.
- Usuarios inexistentes: Confirmar que el DataInitializer se ejecutó (ver logs de arranque) o crear usuarios manualmente.
- Código duplicado: Revisar tabla de secuencia y que no haya manipulación externa concurrente fuera del servicio.

## Próximas Mejores Prácticas / Extensiones
- Implementar caché para catálogos estáticos.
- WebSocket o SSE para notificaciones en tiempo real.
- Integración con sistema de inventario de activos institucional.
- Métricas y trazas con Actuator + Prometheus/Grafana.

## Licencia
Uso académico / institucional interno. Ajustar a la política de la Universidad antes de despliegue productivo.

