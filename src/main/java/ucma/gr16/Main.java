package ucma.gr16;

import ucma.gr16.application.service.ExpedicionService;
import ucma.gr16.application.service.ExpedicionarioService;
import ucma.gr16.application.service.MontaniaService;
import ucma.gr16.domain.repository.ExpedicionRepository;
import ucma.gr16.domain.repository.ExpedicionarioRepository;
import ucma.gr16.domain.repository.MontaniaRepository;
import ucma.gr16.infrastructure.gui.ExpedicionView;
import ucma.gr16.infrastructure.gui.ExpedicionarioView;
import ucma.gr16.infrastructure.gui.MontaniaView;
import ucma.gr16.infrastructure.repository.ExpedicionRepositoryJson;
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
        ExpedicionRepository expedicionRepo = new ExpedicionRepositoryJson();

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

        ExpedicionService expedicionService =
                new ExpedicionService(
                        expedicionRepo,
                        Path.of("src/main/resources/data/expediciones.json")
                );

        // ============================
        // 3. Vistas
        // ============================
        MontaniaView montaniaView = new MontaniaView(scanner, montaniaService);
        ExpedicionarioView expedicionarioView = new ExpedicionarioView(scanner, expedicionarioService);
        ExpedicionView expedicionView = new ExpedicionView(scanner, expedicionService, montaniaService, expedicionarioService);

        // ============================
        // 4. Menú principal
        // ============================
        boolean salir = false;

        while (!salir) {
            System.out.println("\n=== MENÚ PRINCIPAL ===");

            System.out.println("1. Gestión de montañas");
            System.out.println("2. Gestión de expedicionarios");
            System.out.println("3. Gestión de expediciones");

            System.out.print("Selecciona una opción: ");
            String opcion = scanner.nextLine().trim();

            switch (opcion) {
                case "1" -> montaniaView.mostrarMenu();
                case "2" -> expedicionarioView.mostrarMenu();
                case "3" -> expedicionView.mostrarMenu();
                case "0" -> salir = true;
                default -> System.out.println("Opción no válida.");
            }
        }

        System.out.println("Hasta pronto, aventurero.");
    }
}
