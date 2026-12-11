# Parqueadero El Parque: refactorización con SOLID

Trabajo final de Diseño de software. El sistema registra la entrada y salida de vehículos, calcula el valor a pagar, recibe pagos, imprime tiquetes, notifica por correo, cierra la caja y genera un reporte. El objetivo es corregir las violaciones a los principios SOLID **sin cambiar el comportamiento**: la salida del programa debe ser idéntica a `salida-esperada.txt`.

## Parte 1. Análisis

Violaciones encontradas en el código base (primer commit del repositorio).

| Principio | Clase y método | Problema identificado | Cambio futuro que se vuelve difícil |
|---|---|---|---|
| **S** Responsabilidad única | `ParqueaderoService` (todos sus métodos: `registrarEntrada`, `registrarSalida`, `cerrarCaja`, `generarReporteMensual`, `enviarCorreoPromocional`) | Una sola clase controla cupos, calcula el tiempo y la tarifa, aplica descuentos, cobra cada medio de pago, acumula los totales de caja, arma el texto de los tiquetes y reportes, da formato a la moneda y decide a quién notificar. La describe una frase con muchas "y". La pueden pedir cambiar operación, contabilidad, tesorería, gerencia y mercadeo. | Agregar el NIT al tiquete o cambiar el formato del reporte obliga a abrir la misma clase que calcula las tarifas y a volver a probar todo el cobro. |
| **S** Responsabilidad única | `Registro` (atributos públicos) y `ParqueaderoService.registrarSalida` | `Registro` es una bolsa de datos sin reglas: cualquier clase puede cambiar su estado, y la regla de las horas cobradas ("hora o fracción"), que solo usa datos del registro, vive en el servicio. | Cambiar la regla de cobro por fracción (por ejemplo, 15 minutos de gracia) obliga a buscarla dentro del servicio; nada impide que otra clase deje un registro en un estado inválido. |
| **O** Abierto/cerrado | `ParqueaderoService.registrarEntrada` (`switch` de cupos), `registrarSalida` (`if/else` de tarifas y `switch` de medios de pago), `generarReporteMensual` (`if/else` por tipo) y `cerrarCaja` (un atributo por medio de pago) | El mismo condicional por tipo de vehículo aparece en tres métodos, y el de medio de pago en dos (cobro y cierre). Los tipos son cadenas de texto. | Recibir **camionetas** obliga a modificar `registrarEntrada`, `registrarSalida` y `generarReporteMensual`; aceptar **Daviplata** obliga a modificar `registrarSalida`, `cerrarCaja` y agregar atributos. Si se olvida uno, el error aparece al ejecutar. |
| **L** Sustitución de Liskov | `Bicicleta.getPlaca()` y `ParqueaderoService.registrarEntrada` | `Bicicleta` hereda `getPlaca()` de `Vehiculo` pero lanza `UnsupportedOperationException`: no se puede usar donde se espera un `Vehiculo`. Por eso el servicio pregunta `instanceof Bicicleta` antes de pedir el identificador. | Cualquier vehículo nuevo sin placa (por ejemplo, patinetas) obliga a agregar otro `instanceof` en el servicio; cualquier código nuevo que llame `getPlaca()` falla al ejecutar con las bicicletas. |
| **L** Sustitución de Liskov | `ClienteMensualidad.pagar()` y `ParqueaderoService.registrarSalida` | `ClienteMensualidad` anula `pagar()` con una excepción (endurece el contrato de `Cliente`). El servicio necesita tres `instanceof ClienteMensualidad` para no fallar y para decidir el valor y el texto del tiquete. El descuento de estudiante es otro condicional (`isEstudiante()`). | Un tipo de cliente nuevo (convenio empresarial, tarifa nocturna) obliga a agregar banderas y `instanceof` en `registrarSalida`; si alguien llama `pagar()` en otro lugar, el programa se cae. |
| **I** Segregación de interfaces | `OperacionesParqueadero`, `Taquillero.cerrarCaja()`, `Taquillero.generarReporteMensual()`, `Taquillero.enviarCorreoPromocional()`, `Administrador.registrarEntrada()`, `Administrador.registrarSalida()` | Una sola interfaz con las operaciones de dos roles. El taquillero implementa métodos de administración (uno lanza excepción y dos quedan vacíos) y el administrador implementa los de taquilla lanzando excepciones. | Agregar una operación de administración (por ejemplo, anular un tiquete) obliga a modificar `Taquillero`; quien recibe un `OperacionesParqueadero` no sabe hasta ejecutar si la operación funciona. |
| **D** Inversión de dependencias | `ParqueaderoService` (atributos `repositorio = new RepositorioMemoria()` y `notificador = new NotificadorCorreo()`, y `System.out` en todos los métodos); `Taquillero` y `Administrador` (constructor) | La regla de negocio crea y depende de detalles técnicos concretos: almacenamiento en memoria, correo y consola. Los roles dependen de la clase concreta del servicio. | Notificar por SMS o WhatsApp, guardar en una base de datos o imprimir en una impresora térmica obliga a modificar el servicio. No se puede probar el cobro sin la consola y el correo. |

## Parte 2. Refactorización

Se trabajó en pasos pequeños. Después de cada paso se compiló, se ejecutó `Main` y se comparó la salida con `salida-esperada.txt`, byte a byte, antes de hacer el commit. Cada fila de la tabla corresponde a un commit del historial.

| Principio | Commit | Cambio realizado |
|---|---|---|
| S | `refactor(srp): encapsular Registro…` | `Registro` deja de tener atributos públicos: recibe sus datos por constructor, cambia de estado solo con `registrarSalida()` y calcula sus propias horas cobradas (hora o fracción), porque esa regla solo usa sus datos. |
| S | `refactor(srp): extraer la impresión…` | El formato de los tiquetes pasa a `ImpresoraTiquetes`, el del cierre y el reporte a `ImpresoraReportes` y el de la moneda a `FormatoMoneda`. Cambiar el diseño del tiquete ya no toca la clase que cobra. |
| S | `refactor(srp): separar la caja…` | `Caja` acumula lo recaudado. `ParqueaderoService` se divide en `ServicioTaquilla` (entradas y salidas: lo pide la operación) y `ServicioAdministracion` (cierre, reporte y promociones: lo pide la administración). |
| O | `refactor(ocp): … TipoVehiculo` | Los tres condicionales por tipo de vehículo (cupos, tarifa y reporte) se reemplazan por objetos `TipoVehiculo` que conocen su tarifa, sus cupos y su nombre en el reporte. `Carro` y `Moto` solo se diferenciaban por datos y se eliminan. El reporte recorre la lista de tipos en lugar de tener un contador por tipo. |
| O | `refactor(ocp): … MedioPago` | El `switch` de medios de pago se reemplaza por la interfaz `MedioPago` con `PagoEfectivo`, `PagoTarjeta` (recargo) y `PagoBilleteraDigital` (referencia con consecutivo). Cobrar devuelve un `Pago` con el valor final y la referencia opcional. La caja guarda un total por cada medio aceptado y el cierre los recorre. Los medios llegan como objetos y no como texto, así que ya no puede llegar un medio inválido. |
| L | `refactor(lsp): eliminar getPlaca() de Bicicleta…` | `Vehiculo` pasa a ser abstracta y solo promete lo que todos cumplen: un tipo y un identificador. `VehiculoConPlaca` devuelve la placa y `Bicicleta` el código de la ficha. Desaparecen la excepción de `Bicicleta` y el `instanceof Bicicleta`. |
| L | `refactor(lsp): reemplazar ClienteMensualidad…` | `ClienteMensualidad` (que anulaba `pagar()` con una excepción) y la bandera `estudiante` se reemplazan por la interfaz `PlanCobro` con `TarifaPlena`, `DescuentoEstudiante` y `Mensualidad`. Todo `Cliente` puede pagar y delega en su plan cuánto se cobra y cómo se muestra el valor ("Mensualidad" o el monto). Desaparecen los tres `instanceof ClienteMensualidad`. |
| I | `refactor(isp): dividir OperacionesParqueadero…` | La interfaz única se divide en `OperacionesTaquilla` y `OperacionesAdministracion`. `Taquillero` y `Administrador` implementan solo lo que pueden hacer: no quedan métodos vacíos ni excepciones en los roles. |
| D | `refactor(dip): depender de abstracciones…` | Se crean `RepositorioRegistros`, `Notificador`, `ImpresoraTiquetes` e `ImpresoraReportes`, diseñadas según lo que necesitan los servicios (por ejemplo, `notificar(cliente, asunto, mensaje)` y no `enviarCorreo`). `RepositorioMemoria`, `NotificadorCorreo` y las impresoras de consola las implementan. Los servicios las reciben por constructor e implementan las interfaces de rol, y los roles dependen de esas interfaces. `Main` es el punto de ensamblaje: el único lugar que crea las clases concretas. |

### Estructura final

```
src/parqueadero
├── app          Main: punto de ensamblaje y escenario
├── caja         Caja: totales por medio de pago
├── cobro        PlanCobro, TarifaPlena, DescuentoEstudiante, Mensualidad
├── impresion    ImpresoraTiquetes, ImpresoraReportes (+ implementaciones de consola), FormatoMoneda
├── modelo       Vehiculo, VehiculoConPlaca, Bicicleta, TipoVehiculo, Cliente, Registro
├── notificacion Notificador, NotificadorCorreo
├── pago         MedioPago, Pago, PagoEfectivo, PagoTarjeta, PagoBilleteraDigital
├── repositorio  RepositorioRegistros, RepositorioMemoria
├── roles        OperacionesTaquilla, OperacionesAdministracion, Taquillero, Administrador
└── servicio     ServicioTaquilla, ServicioAdministracion
```

```mermaid
classDiagram
    class OperacionesTaquilla { <<interface>> }
    class OperacionesAdministracion { <<interface>> }
    class RepositorioRegistros { <<interface>> }
    class Notificador { <<interface>> }
    class ImpresoraTiquetes { <<interface>> }
    class ImpresoraReportes { <<interface>> }
    class MedioPago { <<interface>> +cobrar(valor) Pago }
    class PlanCobro { <<interface>> +calcularValor(valorTarifa) double }
    class Vehiculo { <<abstract>> +getIdentificador() String }

    OperacionesTaquilla <|.. ServicioTaquilla
    OperacionesTaquilla <|.. Taquillero
    OperacionesAdministracion <|.. ServicioAdministracion
    OperacionesAdministracion <|.. Administrador
    Taquillero --> OperacionesTaquilla
    Administrador --> OperacionesAdministracion

    ServicioTaquilla --> RepositorioRegistros
    ServicioTaquilla --> Notificador
    ServicioTaquilla --> ImpresoraTiquetes
    ServicioTaquilla --> Caja
    ServicioAdministracion --> RepositorioRegistros
    ServicioAdministracion --> Notificador
    ServicioAdministracion --> ImpresoraReportes
    ServicioAdministracion --> Caja

    RepositorioRegistros <|.. RepositorioMemoria
    Notificador <|.. NotificadorCorreo
    ImpresoraTiquetes <|.. ImpresoraTiquetesConsola
    ImpresoraReportes <|.. ImpresoraReportesConsola

    MedioPago <|.. PagoEfectivo
    MedioPago <|.. PagoTarjeta
    MedioPago <|.. PagoBilleteraDigital
    PlanCobro <|.. TarifaPlena
    PlanCobro <|.. DescuentoEstudiante
    PlanCobro <|.. Mensualidad
    Vehiculo <|-- VehiculoConPlaca
    Vehiculo <|-- Bicicleta
    Vehiculo --> TipoVehiculo
    Cliente --> PlanCobro
    Registro --> Vehiculo
    Registro --> Cliente
    Registro --> Pago
```

### Decisiones de diseño

- **Tipos de vehículo como objetos y no como subclases.** Carro, moto y camioneta se comportan igual (se identifican por placa) y solo cambian tarifa, cupos y nombre. Una subclase por tipo repetiría código; un `TipoVehiculo` configurado en `Main` basta. La herencia se deja para lo que sí cambia el comportamiento: cómo se identifica el vehículo (`VehiculoConPlaca` o `Bicicleta`).
- **Nequi y Daviplata comparten clase.** Las dos billeteras cobran sin recargo y generan una referencia `NOMBRE-consecutivo`; solo cambian el nombre y el primer consecutivo. `PagoBilleteraDigital` evita duplicar esa lógica.
- **Qué no se convirtió en interfaz.** `Caja`, `TipoVehiculo` y `FormatoMoneda` son reglas o utilidades del propio dominio, no detalles técnicos que puedan cambiar, así que los servicios dependen de ellas directamente. Se invirtieron solo las dependencias hacia almacenamiento, correo y consola.
- **Cambios que no alteran la salida.** Desaparecen los mensajes "Tipo de vehiculo no soportado" y "Medio de pago no valido": eran inalcanzables en el escenario y ahora el compilador impide que ocurran, porque el tipo y el medio de pago son objetos y no texto.

## Parte 3. Extensión

| Cambio | Commit | Qué se hizo |
|---|---|---|
| Daviplata | `feat: aceptar pagos por Daviplata` | Un `PagoBilleteraDigital("DAVIPLATA", "Daviplata", 2001)` más en `Main`, agregado a los medios que acepta la caja. |
| Camioneta | `feat: recibir camionetas en el parqueadero` | Un `TipoVehiculo("CAMIONETA", "Camionetas", 5000, 1)` más en `Main`, agregado a la lista del reporte, y la entrada y salida de la camioneta `JKL321` de Jorge Perez en el escenario. |

Las dos extensiones modificaron **solo `Main.java`**, que es el punto de ensamblaje: no se agregó ningún condicional ni se modificó ningún método que ya funcionaba (se puede comprobar con `git diff --stat 1b39139 HEAD -- src`). La salida completa con la extensión está en `salida-extension.txt`.

## Verificación

| # | Comprobación | Resultado |
|---|---|---|
| 1 | Al terminar la Parte 2 la salida es idéntica a `salida-esperada.txt` | Sin diferencias, byte a byte, en cada commit de refactorización (hasta `1b39139`). |
| 2 | Ninguna clase lanza `UnsupportedOperationException` | `grep -rn UnsupportedOperationException src` no encuentra nada. |
| 3 | No hay `instanceof` para decidir cómo tratar un vehículo o un cliente | `grep -rn instanceof src` no encuentra nada. |
| 4 | Ninguna clase crea con `new` los objetos de los que depende, salvo `Main` | Fuera de `Main` solo se crean colecciones, el `Registro` de cada entrada y el `Pago` que devuelve cada cobro: son resultados de la operación, no dependencias. |
| 5 | Camioneta: valor $15.000 y referencia `DAVIPLATA-2001`; cierre con `Daviplata: $15.000` y total $30.654; reporte con `Camionetas: 1` e ingresos $30.654 | Se cumple (ver `salida-extension.txt`). |

## Cómo ejecutar

Requiere Java 17 o superior, sin Maven ni Gradle. Desde la carpeta del proyecto, en PowerShell:

```powershell
javac -d out (Get-ChildItem -Recurse -Filter *.java src).FullName
java -cp out parqueadero.app.Main
```

También se puede abrir la carpeta en IntelliJ IDEA o VS Code y ejecutar la clase `parqueadero.app.Main`.
