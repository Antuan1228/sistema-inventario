# Sistema de gestión de inventarios con polimorfismo (Java)

**Actividad formativa – Programación orientada a objetos**
Autor: _[Nombre del estudiante]_

## Objetivo

Sistema de inventario que maneja distintos tipos de productos (electrónicos, alimentos y ropa) mediante
**herencia, clases abstractas, interfaces y polimorfismo**. La clase `Inventario` trabaja solo con el tipo
base `Producto` y con las interfaces, sin conocer las subclases concretas: agregar un nuevo tipo de producto
no obliga a modificarla.

## Diagrama de clases

![Diagrama de clases](docs/diagrama_clases.png)

```mermaid
classDiagram
    class Producto {
        <<abstract>>
        -String codigo
        -String nombre
        -double precioBase
        -int stock
        +getCategoria()* String
        +calcularPrecioFinal()* double
        +calcularCostoAlmacenamiento()* double
        +obtenerDetalles()* String
        +agregarStock(int)
        +retirarStock(int)
        +calcularValorInventario() double
    }
    class Perecedero {
        <<interface>>
        +getFechaCaducidad() LocalDate
        +estaCaducado() boolean
        +diasParaCaducar() long
    }
    class Garantizable {
        <<interface>>
        +getMesesGarantia() int
        +tieneGarantia() boolean
    }
    class Electronico { -String marca  -int mesesGarantia }
    class Alimento { -LocalDate fechaCaducidad  -boolean requiereRefrigeracion }
    class Ropa { -String talla  -String temporada  -boolean enLiquidacion }
    class Inventario {
        -Map productos
        +agregarProducto(Producto)
        +calcularValorTotal() double
        +vender(String, int) double
    }
    Producto <|-- Electronico
    Producto <|-- Alimento
    Producto <|-- Ropa
    Garantizable <|.. Electronico
    Perecedero <|.. Alimento
    Inventario o-- Producto
```

## Dónde está el polimorfismo

| Concepto | Dónde se ve |
|---|---|
| Clase abstracta | `Producto` declara 4 métodos abstractos y no se puede instanciar |
| Herencia | `Electronico`, `Alimento` y `Ropa` extienden `Producto` |
| Interfaces | `Perecedero` (Alimento) y `Garantizable` (Electronico) |
| Polimorfismo de subclases | `p.calcularPrecioFinal()` da un resultado distinto según el tipo real: IVA 16 % (electrónico), IVA 0 % con 30 % de descuento si está por caducar (alimento), IVA 16 % con 25 % de descuento en liquidación (ropa) |
| Polimorfismo por interfaz | `Inventario.obtenerPerecederos()` y `obtenerConGarantia()` |
| Método plantilla | `Producto.calcularValorInventario()` llama al método polimórfico `calcularPrecioFinal()` |

## Estructura del proyecto

```
sistema-inventario/
├── src/com/inventario/
│   ├── Main.java                         # programa principal (demostración)
│   ├── modelo/
│   │   ├── Producto.java                 # clase abstracta
│   │   ├── Electronico.java
│   │   ├── Alimento.java
│   │   ├── Ropa.java
│   │   ├── Perecedero.java               # interfaz
│   │   └── Garantizable.java             # interfaz
│   ├── servicio/Inventario.java          # gestión del inventario
│   └── excepciones/StockInsuficienteException.java
├── test/PruebasInventario.java           # 31 pruebas automáticas
├── docs/diagrama_clases.png (+ diagrama.dot)
├── compilar_y_ejecutar.sh / .bat
└── README.md
```

## Cómo ejecutar

Requisito: JDK 11 o superior.

```bash
# Linux / macOS
./compilar_y_ejecutar.sh

# Windows
compilar_y_ejecutar.bat
```

En IntelliJ IDEA, Eclipse o NetBeans: abrir la carpeta como proyecto, marcar `src` y `test` como carpetas
de código fuente y ejecutar `com.inventario.Main` o `PruebasInventario`.

## Pruebas

`PruebasInventario` verifica con 31 comprobaciones que: `Producto` es abstracta; cada subclase calcula su precio
y costo de almacenamiento de forma distinta; los descuentos por caducidad y liquidación funcionan; las interfaces
identifican correctamente a los productos; la venta descuenta stock; y se rechazan stock insuficiente,
productos caducados, códigos duplicados, productos inexistentes y datos inválidos.
Resultado actual: **31 correctas, 0 fallidas**.

## Subir el proyecto a GitHub (rama, commit y push)

1. Crea un repositorio vacío en GitHub (por ejemplo `sistema-inventario`), sin README.
2. En una terminal, dentro de la carpeta del proyecto:

```bash
git init
git add .
git commit -m "Versión inicial: sistema de inventario"
git branch -M main
git remote add origin https://github.com/TU-USUARIO/sistema-inventario.git
git push -u origin main

# Crear una rama para los cambios de la actividad
git checkout -b feature/polimorfismo-inventario
# ...si modificas algo...
git add .
git commit -m "Agrega polimorfismo con clase abstracta, interfaces y pruebas"
git push -u origin feature/polimorfismo-inventario
```

Si Git te pide identificarte la primera vez:
`git config --global user.name "Tu Nombre"` y `git config --global user.email "tu@correo.com"`.
