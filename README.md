# Biblioteca Pública

Sistema de consola en Java para gestionar el catálogo, los préstamos, las devoluciones, las multas por atraso y las reservas de ejemplares.

[![Descargar proyecto ZIP](https://img.shields.io/badge/Descargar%20proyecto-ZIP-1a7f37?style=for-the-badge&logo=github&logoColor=white)](https://github.com/gustavomiguelcastillo87-design/BibliotecaPublica/archive/refs/heads/main.zip)

## Ejecutar en NetBeans

1. Descarga y descomprime el ZIP. Usa **JDK 23** con NetBeans.
2. En **Archivo → Abrir proyecto**, selecciona la carpeta descomprimida que contiene `build.xml`.
3. Presiona **F6** y escribe las opciones del menú en la ventana **Salida**.

## Patrones de diseño

| Tipo | Patrón | Aplicación |
| --- | --- | --- |
| Creacional | [Factory Method](src/biblioteca/Usuario.java) | Cada tipo de usuario (estudiante, docente o externo) crea su política de plazo y multa. |
| Estructural | [Decorator](src/biblioteca/Prestamo.java) | Agrega al préstamo renovación prioritaria, envío a domicilio o ambos. |
| Estructural | [Composite](src/biblioteca/ComponenteCatalogo.java) | Cada categoría agrupa ejemplares y delega en ellos la impresión de sus fichas mediante `listar()`. |
| Comportamiento | [State](src/biblioteca/Ejemplar.java) | El ejemplar puede estar disponible, reservado, prestado o vencido. Su estado determina las operaciones permitidas. |
| Comportamiento | [Observer](src/biblioteca/ReservasEjemplar.java) | Cuando se devuelve un ejemplar con reservas, la primera de la cola pasa a **Listo para retirar**. |

## Demostración rápida

1. En **Reservar ejemplar**, elige `E3`, introduce el DNI de prueba `00123456` y selecciona **Docente**.
2. En **Registrar devolución y calcular multa**, devuelve `E3`. El préstamo de ejemplo tiene un día de atraso y muestra una multa de **S/ 1.00**.
3. En **Consultar avisos de reserva**, comprueba que `E3` figura como **Listo para retirar** para el DNI de prueba.

El programa carga datos de ejemplo al iniciar y guarda los cambios en memoria durante la sesión.
