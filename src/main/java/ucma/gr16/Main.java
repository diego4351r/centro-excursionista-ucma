package ucma.gr16;

import ucma.gr16.application.service.ExpedicionarioService;
import ucma.gr16.application.service.MontaniaService;
import ucma.gr16.domain.repository.ExpedicionarioRepository;
import ucma.gr16.domain.repository.MontaniaRepository;
import ucma.gr16.infrastructure.gui.ExpedicionarioView;
import ucma.gr16.infrastructure.gui.MontaniaView;
import ucma.gr16.infrastructure.repository.ExpedicionarioRepositoryJson;
import ucma.gr16.infrastructure.repository.MontaniaRepositoryJson;

import java.nio.file.Path;
import java.util.Scanner;


public class Main {

    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {

        // ============================
        // 1. Repositorios
        // ============================
        MontaniaRepository montaniaRepo = new MontaniaRepositoryJson();
        ExpedicionarioRepository expedicionarioRepo = new ExpedicionarioRepositoryJson();

        // ============================
        // 2. Servicios
        // ============================
        MontaniaService montaniaService =
                new MontaniaService(
                        montaniaRepo,
                        Path.of("src/main/resources/data/montanias.json")
                );

        ExpedicionarioService expedicionarioService =
                new ExpedicionarioService(
                        expedicionarioRepo,
                        Path.of("src/main/resources/data/expedicionarios.json")
                );

        // ============================
        // 3. Vistas
        // ============================
        MontaniaView montaniaView = new MontaniaView(scanner, montaniaService);
        ExpedicionarioView expedicionarioView = new ExpedicionarioView(scanner, expedicionarioService);

        // ============================
        // 4. Menú principal
        // ============================
        boolean salir = false;

        while (!salir) {
            System.out.println("\n=== MENÚ PRINCIPAL ===");
            System.out.println("1. Gestión de montañas");
            System.out.println("2. Gestión de expedicionarios");
            System.out.println("0. Salir");

            System.out.print("Selecciona una opción: ");
            String opcion = scanner.nextLine();

            switch (opcion) {
                case "1" -> montaniaView.mostrarMenu();
                case "2" -> expedicionarioView.mostrarMenu();
                case "0" -> salir = true;
                default -> System.out.println("Opción no válida.");
            }
        }

        System.out.println("Hasta pronto, aventurero.");
    }
}
