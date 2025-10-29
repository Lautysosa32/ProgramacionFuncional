import Entidades.*; // Asumimos que tus clases Alumno, Producto, Libro, Empleado están en este paquete

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class Main {
    public static void main(String[] args) {

        // ==========================
        // SECCIÓN ALUMNOS
        // ==========================
        // Simulación de actas de parcial de distintos cursos
        Alumno alu1 = new Alumno("Facundo Rodriguez", 7, "2W50"); // Usando tus sugerencias
        Alumno alu2 = new Alumno("Nicolas Diaz", 10, "2W50");
        Alumno alu3 = new Alumno("Luciano Romero", 6, "2W51"); // Nota < 7 para probar el filtro
        Alumno alu4 = new Alumno("Alejandro Cortez", 9, "2W51");
        Alumno alu5 = new Alumno("Franco Siccatto", 8, "2W50"); // Agregué el quinto

        List<Alumno> alumnos = List.of(alu1, alu2, alu3, alu4, alu5);

        // Aprobados = nota >=7, me guardo solo el nombre en MAYÚSCULA y ordenado alfabéticamente
        List<String> aprobados = alumnos.stream()
                .filter(a -> a.getNota() >= 7)
                .map(a -> a.getNombre().toUpperCase())
                .sorted()
                .collect(Collectors.toList());

        System.out.println("Aprobados del parcial: " + aprobados);
        System.out.println();

        // promedio general de notas (double porque average() devuelve double)
        double promedioNotas = alumnos.stream()
                .mapToDouble(Alumno::getNota)
                .average()
                .orElse(0.0);

        System.out.println("Promedio general de notas: " + promedioNotas);
        System.out.println();

        // Agrupar alumnos por curso (2W50, 2W51, etc.)
        Map<String, List<Alumno>> alumnosPorCurso = alumnos.stream()
                .collect(Collectors.groupingBy(Alumno::getCurso));

        System.out.println("Listado por curso:");
        alumnosPorCurso.forEach((curso, listaAlumnos) -> {
            System.out.println("Curso " + curso + ": ");
            listaAlumnos.forEach(System.out::println);
        });
        System.out.println();

        // NUEVO (Punto 1.4): Obtener los 3 mejores promedios (notas)
        List<Integer> top3Notas = alumnos.stream()
                .map(Alumno::getNota)
                .sorted(Comparator.reverseOrder()) // Ordena de mayor a menor
                .limit(3)
                .collect(Collectors.toList());

        System.out.println("Top 3 notas del curso: " + top3Notas);


        System.out.println("--------------------------------------------------");
        System.out.println();

        // ==========================
        // SECCIÓN PRODUCTOS
        // ==========================
        // Mini inventario de una tienda de hardware
        Producto pr1 = new Producto("Monitor 27\" 144Hz", "Perifericos", 450000.00, 10);
        Producto pr2 = new Producto("Teclado Mecánico RGB", "Perifericos", 95000.50, 25); // Tu "teclado gamer"
        Producto pr3 = new Producto("Procesador Ryzen 7", "Componentes", 620000.00, 7);
        Producto pr4 = new Producto("Fuente 850W Gold", "Componentes", 210000.00, 15);

        List<Producto> productos = List.of(pr1, pr2, pr3, pr4);

        // Productos que salen más de $100.000, ordenados de más caro a más barato
        // (Cambié el filtro de 5000 a 100000 para que coincida con los nuevos precios)
        List<Producto> premium = productos.stream()
                .filter(p -> p.getPrecio() > 100000.00)
                .sorted(Comparator.comparingDouble(Producto::getPrecio).reversed())
                .collect(Collectors.toUnmodifiableList());

        System.out.println("Productos de ticket alto (> $100.000): " + premium);
        System.out.println();

        // Agrupar por categoría (Perifericos, Componentes, etc.)
        Map<String, List<Producto>> productosPorCategoria = productos.stream()
                .collect(Collectors.groupingBy(Producto::getCategoria));

        System.out.println("Inventario agrupado por categoría:");
        productosPorCategoria.forEach((cat, listaCat) -> {
            System.out.println("Categoría: " + cat);
            listaCat.forEach(System.out::println);
        });

        System.out.println();

        // Calcular stock total disponible (sumo los stocks)
        double stockTotal = productos.stream()
                .mapToDouble(Producto::getStock)
                .sum();
        System.out.println("Stock total en depósito: " + stockTotal);

        System.out.println();

        // Armar un string tipo "Monitor 27" $450000.0; Teclado Mecánico $95000.5; ..."
        String resumenCatalogo = productos.stream()
                .map(p -> p.getNombre() + " $" + p.getPrecio())
                .collect(Collectors.joining("; "));
        System.out.println("Catálogo resumido: " + resumenCatalogo);

        // Precio promedio de los productos
        double precioPromedio = productos.stream()
                .mapToDouble(Producto::getPrecio)
                .average()
                .orElse(0.0);
        System.out.println("Precio promedio de venta: $" + precioPromedio);

        System.out.println();

        // Precio promedio POR categoría
        Map<String, Double> promedioPorCategoria = productos.stream()
                .collect(Collectors.groupingBy(
                        Producto::getCategoria,
                        Collectors.averagingDouble(Producto::getPrecio)
                ));

        System.out.println("Precio promedio por categoría:");
        promedioPorCategoria.forEach((cat, prom) ->
                System.out.println(" - " + cat + " => $" + prom)
        );
        System.out.println();

        // NUEVO (Punto 2.2): Agrupar productos por categoría y calcular el stock total
        Map<String, Double> stockPorCategoria = productos.stream()
                .collect(Collectors.groupingBy(
                        Producto::getCategoria,
                        Collectors.summingDouble(Producto::getStock) // Downstream collector
                ));

        System.out.println("Stock total por categoría:");
        stockPorCategoria.forEach((cat, stock) ->
                System.out.println(" - " + cat + " => " + stock + " unidades")
        );

        System.out.println("--------------------------------------------------");
        System.out.println();

        // ==========================
        // SECCIÓN LIBROS
        // ==========================
        // Mini base de datos de una biblioteca de ciencia ficción
        Libro lb1 = new Libro("Duna", "Frank Herbert", 510, 48000.0);
        Libro lb2 = new Libro("Fundación", "Isaac Asimov", 280, 35000.0);
        Libro lb3 = new Libro("El Fin de la Eternidad", "Isaac Asimov", 310, 39000.0);
        Libro lb4 = new Libro("Crónicas Marcianas", "Ray Bradbury", 220, 31500.0);

        List<Libro> libros = List.of(lb1, lb2, lb3, lb4);

        // Títulos con +300 páginas
        List<String> librosLargos = libros.stream()
                .filter(l -> l.getPaginas() >= 300)
                .map(Libro::getTitulo)
                .sorted()
                .collect(Collectors.toList());

        System.out.println("Libros de lectura larga (+300 págs): " + librosLargos);
        System.out.println();

        // Promedio de páginas
        double promedioPaginas = libros.stream()
                .mapToInt(Libro::getPaginas)
                .average()
                .orElse(0.0);
        System.out.println("Promedio de páginas por libro: " + promedioPaginas);
        System.out.println();

        // Agrupar libros por autor (Ahora Asimov tiene 2)
        Map<String, List<Libro>> librosPorAutor = libros.stream()
                .collect(Collectors.groupingBy(Libro::getAutor));

        System.out.println("Catálogo agrupado por autor:");
        librosPorAutor.forEach((autor, listaLibros) -> {
            System.out.println("Autor: " + autor);
            listaLibros.forEach(System.out::println);
        });

        System.out.println();

        // Buscar el libro más caro
        Optional<Libro> masCaro = libros.stream()
                .max(Comparator.comparingDouble(Libro::getPrecio));

        masCaro.ifPresent(l ->
                System.out.println("Libro más caro del catálogo: " + l.getTitulo() +
                        " ($" + l.getPrecio() + ")")
        );
        System.out.println();

        // NUEVO (Punto 3.3): Agrupar libros por autor y CONTAR cuántos tiene
        Map<String, Long> conteoLibrosPorAutor = libros.stream()
                .collect(Collectors.groupingBy(
                        Libro::getAutor,
                        Collectors.counting() // Downstream collector
                ));

        System.out.println("Conteo de libros por autor:");
        conteoLibrosPorAutor.forEach((autor, cantidad) ->
                System.out.println(" - " + autor + ": " + cantidad + " libro(s)")
        );

        System.out.println("--------------------------------------------------");
        System.out.println();

        // ==========================
        // SECCIÓN EMPLEADOS
        // ==========================
        // Simulación de áreas de una consultora de software
        Empleado e1 = new Empleado("Marina", "Recursos Humanos", 850_000.0, 34);
        Empleado e2 = new Empleado("David", "Comercial", 980_000.0, 40);
        Empleado e3 = new Empleado("Valeria", "Comercial", 1_050_000.0, 38);
        Empleado e4 = new Empleado("Javier", "Recursos Humanos", 890_000.0, 29);

        List<Empleado> empleados = List.of(e1, e2, e3, e4);

        // Empleados con salario >= 1 millón, ordenados de mayor a menor
        List<Empleado> topPagos = empleados.stream()
                .filter(emp -> emp.getSalario() >= 1_000_000.0)
                .sorted(Comparator.comparingDouble(Empleado::getSalario).reversed())
                .collect(Collectors.toList());

        System.out.println("Personal mejor pago (>= $1.000.000): " + topPagos);
        System.out.println();

        // Salario promedio general
        double salarioPromedio = empleados.stream()
                .mapToDouble(Empleado::getSalario)
                .average()
                .orElse(0.0);
        System.out.println("Salario promedio general: $" + salarioPromedio);
        System.out.println();

        // Agrupar empleados por departamento
        Map<String, List<Empleado>> empleadosPorDepto = empleados.stream()
                .collect(Collectors.groupingBy(Empleado::getDepartamento));

        System.out.println("Empleados agrupados por área:");
        empleadosPorDepto.forEach((depto, listaEmp) -> {
            System.out.println("Departamento: " + depto);
            listaEmp.forEach(System.out::println);
        });
        System.out.println();

        // Suma total de lo que paga la empresa en sueldos
        double nominaTotal = empleados.stream()
                .mapToDouble(Empleado::getSalario)
                .sum();
        System.out.println("Costo total de nómina: $" + nominaTotal);
        System.out.println();

        // Gasto salarial por departamento
        Map<String, Double> gastoPorDepto = empleados.stream()
                .collect(Collectors.groupingBy(
                        Empleado::getDepartamento,
                        Collectors.summingDouble(Empleado::getSalario)
                ));

        System.out.println("Sueldos por departamento:");
        gastoPorDepto.forEach((depto, totalDepto) ->
                System.out.println(" - " + depto + " => $" + totalDepto)
        );

        System.out.println();

        // MODIFICADO (Punto 4.4): Los *nombres* de los 2 empleados más jóvenes
        List<String> juniorTalentNombres = empleados.stream()
                .sorted(Comparator.comparingInt(Empleado::getEdad))
                .limit(2)
                .map(Empleado::getNombre) // <-- Se agregó este map
                .collect(Collectors.toList());

        System.out.println("Nombres del talento más joven (top 2): " + juniorTalentNombres);
        System.out.println();
    }
}