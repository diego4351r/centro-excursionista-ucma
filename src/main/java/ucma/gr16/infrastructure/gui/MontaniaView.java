package ucma.gr16.infrastructure.gui;

import ucma.gr16.application.service.MontaniaService;
import ucma.gr16.domain.model.Montania;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class MontaniaView {

    private final Scanner scanner;
    private final MontaniaService service;

    public MontaniaView(Scanner scanner, MontaniaService service) {
        this.scanner = scanner;
        this.service = service;
    }

    public void mostrarMenu() {
        boolean salir = false;

        while (!salir) {
            System.out.println("\n=== GESTIÓN DE MONTAÑAS ===");
            System.out.println("1. Listar montañas");
            System.out.println("2. Consultar montaña por nombre");
            System.out.println("3. Crear nueva montaña");
            System.out.println("4. Actualizar montaña existente");
            System.out.println("5. Eliminar montaña");
            System.out.println("0. Volver al menú principal");

            int opcion = leerEntero("Selecciona una opción: ");

            switch (opcion) {
                case 1 -> listarMontanias();
                case 2 -> consultarMontania();
                case 3 -> crearMontania();
                case 4 -> actualizarMontania();
                case 5 -> eliminarMontania();
                case 0 -> salir = true;
                default -> System.out.println("Opción no válida.");
            }
        }
    }

    // ============================================================
    // 1. LISTAR
    // ============================================================

    private void listarMontanias() {
        System.out.println("\n--- Montañas registradas ---");

        List<Montania> montanias = service.findAll();

        if (montanias.isEmpty()) {
            System.out.println("No hay montañas registradas.");
            return;
        }

        montanias.forEach(m ->
                System.out.println("- " + m.getNombre() + " (" + m.getAltitud() + " m) | " + m.getDescripcion())
        );
    }

    // ============================================================
    // 2. CONSULTAR
    // ============================================================

    private void consultarMontania() {
        String nombre = leerTexto("Nombre de la montaña: ");

        Optional<Montania> opt = service.findByNombre(nombre);

        if (opt.isEmpty()) {
            System.out.println("No existe una montaña con ese nombre.");
            return;
        }

        Montania m = opt.get();
        System.out.println("\n--- Detalles ---");
        System.out.println("Nombre: " + m.getNombre());
        System.out.println("Altitud: " + m.getAltitud() + " m");
        System.out.println("Descripción: " + m.getDescripcion());
    }

    // ============================================================
    // 3. CREAR
    // ============================================================

    private void crearMontania() {
        System.out.println("\n--- Crear nueva montaña ---");

        String nombre = leerTexto("Nombre: ");
        int altitud = leerEntero("Altitud (m): ");
        String descripcion = leerTexto("Descripción: ");

        Montania nueva = new Montania(nombre, altitud, descripcion);

        service.create(nueva);

        System.out.println("✔ Montaña creada correctamente.");
    }

    // ============================================================
    // 4. ACTUALIZAR
    // ============================================================

    private void actualizarMontania() {
        System.out.println("\n--- Actualizar montaña ---");

        String nombre = leerTexto("Nombre de la montaña a actualizar: ");

        Optional<Montania> opt = service.findByNombre(nombre);

        if (opt.isEmpty()) {
            System.out.println("No existe una montaña con ese nombre.");
            return;
        }

        Montania existente = opt.get();
        String nombreOriginal = existente.getNombre();   // ← guardamos el original

        System.out.println("Datos actuales:");
        System.out.println("Nombre: " + existente.getNombre());
        System.out.println("Altitud: " + existente.getAltitud());
        System.out.println("Descripción: " + existente.getDescripcion());

        String nuevoNombre = leerTexto("Nuevo nombre (enter para mantener): ");
        String altitudStr = leerTexto("Nueva altitud (enter para mantener): ");
        String nuevaDescripcion = leerTexto("Nueva descripción (enter para mantener): ");

        if (!nuevoNombre.isBlank()) existente.setNombre(nuevoNombre);
        if (!altitudStr.isBlank()) {
            try {
                existente.setAltitud(Integer.parseInt(altitudStr));
            } catch (NumberFormatException e) {
                System.out.println("Altitud no válida. Se mantiene la anterior.");
            }
        }
        if (!nuevaDescripcion.isBlank()) existente.setDescripcion(nuevaDescripcion);

        // Usamos el nombre ORIGINAL para borrar y sustituir
        service.update(nombreOriginal, existente);

        System.out.println("✔ Montaña actualizada correctamente.");
    }

    // ============================================================
    // 5. ELIMINAR
    // ============================================================

    private void eliminarMontania() {
        System.out.println("\n--- Eliminar montaña ---");

        String nombre = leerTexto("Nombre: ");

        boolean ok = service.delete(nombre);

        if (ok) {
            System.out.println("✔ Montaña eliminada.");
        } else {
            System.out.println("No existe una montaña con ese nombre.");
        }
    }

    // ============================================================
    // MÉTODOS AUXILIARES
    // ============================================================

    private int leerEntero(String mensaje) {
        System.out.print(mensaje);
        try {
            return Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("Valor no válido.");
            return leerEntero(mensaje);
        }
    }

    private String leerTexto(String mensaje) {
        System.out.print(mensaje);
        return scanner.nextLine();
    }
}