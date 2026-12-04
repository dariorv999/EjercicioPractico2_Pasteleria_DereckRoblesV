# EjercicioPractico2_Pasteleria_DereckRoblesV
Caso practico 2, pasteleria

## Paquete base

`com.robles.pasteleria`

## Credenciales de prueba

| Usuario | Clave | Rol |

| `admin` | `Admin123*` | ADMIN |
| `cliente` | `Cliente123*` | CLIENTE |

## Configuración

| Elemento | Valor |

| Java / Spring Boot | Java 21 · Spring Boot 4.2.0 |
| Puerto | `8087` → http://localhost:8087 |
| Base de datos | MySQL `pasteleria_ventas` |
| Usuario de BD | `usuario_caso_practico_02` / `123456` |
| Script de BD | `EjercicioPractico2_Pasteleria_DereckRoblesV/sql/pasteleria_ventas.sql` |
| Correo | Variables de entorno `MAIL_USUARIO` y `MAIL_CLAVE` |

## Cómo ejecutar

1. Ejecutar el script `sql/pasteleria_ventas.sql` en MySQL.
2. Definir las variables de entorno `MAIL_USUARIO` (correo de Gmail) y `MAIL_CLAVE` (contraseña de aplicación).
3. Abrir el proyecto en NetBeans y ejecutar `PasteleriaApplication`.
4. Entrar a http://localhost:8087
