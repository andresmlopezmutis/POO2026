# Movie Rental System

## Integrantes

- Nombre y código: **por completar**

## Descripción

Aplicación interna de consola para el personal de un videoclub. Permite administrar películas del catálogo, controlar cada ejemplar físico, mantener clientes, registrar alquileres y devoluciones, consultar vencimientos, generar reportes por período y recomendar títulos disponibles según su popularidad histórica.

El proyecto separa la interfaz (`ui`), las reglas de negocio (`domain`) y los archivos (`data`). El dominio trabaja con `ArrayList`; el estado completo se conserva mediante serialización Java y se puede exportar a CSV sin dependencias externas.

## Requisitos

- OpenJDK 25.
- No utiliza bases de datos, frameworks ni librerías externas.

## Ejecución

Desde esta carpeta (`Talleres/ProyectoFinal`), compilar y ejecutar en PowerShell:

```powershell
New-Item -ItemType Directory -Force out
javac -d out (Get-ChildItem -Recurse src -Filter *.java | ForEach-Object FullName)
java -cp out ui.Main
```

El sistema carga y guarda automáticamente sus datos en `data/movie-rental-system.ser` al iniciar y al elegir **Save and exit**. La opción de exportación solicita una ruta para el archivo CSV.

## Operaciones y reglas del negocio

- **Películas:** registrar, listar/buscar por coincidencia parcial de título, filtrar por categoría y disponibilidad, actualizar, desactivar o eliminar.
- **Ejemplares:** agregar, listar, localizar por código exacto, retirar o eliminar. Un ejemplar con historial se retira, no se elimina.
- **Clientes:** registrar, listar, actualizar, desactivar o eliminar. Los clientes con historial se desactivan en vez de eliminarse; no se permite desactivar clientes con alquileres activos.
- **Alquileres:** registrar el préstamo de un ejemplar disponible, buscar por identificador exacto, filtrar por cliente, estado y rango de fecha prevista; registrar la devolución una sola vez. No se permite editar ni eliminar operaciones históricas.
- Películas con operaciones históricas se desactivan en lugar de eliminarse. No se puede desactivar una película o ejemplar mientras haya un préstamo activo.
- Cada alquiler conserva las condiciones de tarifa elegidas al crearlo. La tarifa estándar es $3 por día y $2 por cada día de retraso; la premium es $5 por día y $3.50 por día de retraso.
- El recomendador clasifica los títulos activos y disponibles por número de alquileres históricos.
- El reporte presenta alquileres iniciados y devoluciones realizadas en el período, además de los cargos asociados a los alquileres iniciados en ese período.

## Ejemplo de uso

1. Registrar una película y agregar un ejemplar.
2. Registrar un cliente y alquilarle ese ejemplar con fecha de vencimiento.
3. Buscar películas con el filtro **Available copies only**: el título ya no aparece porque su único ejemplar está alquilado.
4. Registrar la devolución y repetir la búsqueda: el título vuelve a aparecer como disponible.

Ejemplo de mensajes:

```text
Created movie MOV-00001
Created copy CPY-00001
Rental RNT-00001 registered. Planned charge: $6.00
Return registered. Final charge: $8.00
```

## Diagrama de clases

```mermaid
classDiagram
    class MovieRentalSystem {
        -ArrayList~Movie~ movies
        -ArrayList~MovieCopy~ copies
        -ArrayList~Customer~ customers
        -ArrayList~Rental~ rentals
        +addMovie(title, category, year) Movie
        +addCopy(movieId) MovieCopy
        +addCustomer(name, phone) Customer
        +rentCopy(copyCode, customerId, rentedOn, dueDate, policy) Rental
        +returnRental(rentalId, returnDate) double
        +searchMovies(title, category, availableOnly) ArrayList
        +searchRentals(customerId, status, dueFrom, dueTo, asOf) ArrayList
    }
    class Movie {
        -String id
        -String title
        -MovieCategory category
        -int releaseYear
        -boolean active
        +setTitle(title) void
        +setCategory(category) void
        +deactivate() void
    }
    class MovieCopy {
        -String code
        -String movieId
        -boolean available
        -boolean active
        +checkOut() void
        +checkIn() void
        +deactivate() void
    }
    class Customer {
        -String id
        -String name
        -String phone
        -boolean active
        +setName(name) void
        +setPhone(phone) void
        +deactivate() void
    }
    class Rental {
        -String id
        -String copyCode
        -String customerId
        -LocalDate rentedOn
        -LocalDate dueDate
        -LocalDate returnedOn
        -String pricingPolicy
        -double lateFeePerDay
        -double rentalFee
        -double finalCharge
        +getStatus(date) RentalStatus
        +recordReturn(returnDate) double
    }
    class RentalPolicy {
        <<abstract>>
        -String name
        -double dailyRate
        -double lateFeePerDay
        +calculateTotal(rentalDays, lateDays)* double
    }
    class StandardRentalPolicy {
        +calculateTotal(rentalDays, lateDays) double
    }
    class PremiumRentalPolicy {
        +calculateTotal(rentalDays, lateDays) double
    }
    class RentalAdvisor {
        +recommend(system, limit) ArrayList
    }
    class RentalReport {
        -int rentalsStarted
        -int returnsCompleted
        -double collectedAmount
        +forPeriod(rentals, from, to) RentalReport
    }
    class MovieCategory {
        <<enumeration>>
        ACTION
        COMEDY
        DRAMA
        HORROR
        SCIENCE_FICTION
        DOCUMENTARY
        OTHER
    }
    class RentalStatus {
        <<enumeration>>
        ACTIVE
        RETURNED
        OVERDUE
    }

    MovieRentalSystem "1" o-- "0..*" Movie : catalog
    MovieRentalSystem "1" o-- "0..*" MovieCopy : inventory
    MovieRentalSystem "1" o-- "0..*" Customer : staff records
    MovieRentalSystem "1" o-- "0..*" Rental : transaction history
    Movie "1" -- "0..*" MovieCopy : movieId
    MovieCopy "1" -- "0..*" Rental : copyCode
    Customer "1" -- "0..*" Rental : customerId
    Movie --> MovieCategory : category
    Rental --> RentalStatus : computed state
    RentalPolicy <|-- StandardRentalPolicy
    RentalPolicy <|-- PremiumRentalPolicy
    MovieRentalSystem --> RentalPolicy : checkout pricing
    RentalAdvisor ..> MovieRentalSystem : analyzes
    RentalReport ..> Rental : summarizes
```
