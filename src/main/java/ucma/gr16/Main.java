package ucma.gr16;


import ucma.gr16.domain.model.Expedicionario;
import ucma.gr16.domain.repository.ExpedicionRepository;
import ucma.gr16.domain.repository.ExpedicionarioRepository;
import ucma.gr16.domain.repository.MontaniaRepository;
import ucma.gr16.infrastructure.repository.ExpedicionRepositoryJson;
import ucma.gr16.infrastructure.repository.ExpedicionarioRepositoryJson;
import ucma.gr16.infrastructure.repository.MontaniaRepositoryJson;

import java.util.List;
import java.util.Scanner;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {

        // Repositorios JSON
        MontaniaRepository montaniaRepo = new MontaniaRepositoryJson();
        ExpedicionarioRepository expedicionarioRepo = new ExpedicionarioRepositoryJson();
        ExpedicionRepository expedicionRepo = new ExpedicionRepositoryJson();

        boolean salir = false;

        while (!salir) {
            mostrarMenu();
            int opcion = leerEntero("Selecciona una opción: ");

            switch (opcion) {
                case 1 -> listarMontanias(montaniaRepo);
                case 2 -> listarExpediciones(expedicionRepo);
                case 3 -> consultarAlpinistasCima(expedicionRepo);
                case 4 -> consultarParticipantesExpedicion(expedicionRepo);
                case 0 -> salir = true;
                default -> System.out.println("Opción no válida.");
            }
        }

        System.out.println("Hasta pronto, aventurero.");
    }

    private static void mostrarMenu() {
        System.out.println("\n=== MENÚ PRINCIPAL ===");
        System.out.println("1. Listar montañas");
        System.out.println("2. Listar expediciones");
        System.out.println("3. Consultar alpinistas que alcanzaron la cima");
        System.out.println("4. Consultar participantes por expedición");
        System.out.println("0. Salir");
    }

    private static int leerEntero(String mensaje) {
        System.out.print(mensaje);
        return Integer.parseInt(scanner.nextLine());
    }

    private static String leerTexto(String mensaje) {
        System.out.print(mensaje);
        return scanner.nextLine();
    }

    // ============================
    // OPCIÓN 1: Listar montañas
    // ============================

    private static void listarMontanias(MontaniaRepository repo) {
        System.out.println("\n--- Montañas disponibles ---");
        repo.findAll().forEach(m ->
                System.out.println("- " + m.getNombre() + " (" + m.getAltitud() + " m)")
        );
    }

    // ============================
    // OPCIÓN 2: Listar expediciones
    // ============================

    private static void listarExpediciones(ExpedicionRepository repo) {
        System.out.println("\n--- Expediciones ---");
        repo.findAll().forEach(e ->
                System.out.println("- " + e.getIdExpedicion() +
                        " | Montaña: " + e.getMontania().getNombre() +
                        " | Participantes: " + e.getExpedicionarios().size())
        );
    }

    // ============================
    // OPCIÓN 3: Alpinistas que hicieron cima
    // ============================

    private static void consultarAlpinistasCima(ExpedicionRepository repo) {
        String nombreMontania = leerTexto("Nombre de la montaña: ");

        List<Expedicionario> alpinistas =
                repo.findAlpinistasQueAlcanzaronCima(nombreMontania);

        System.out.println("\n--- Alpinistas que alcanzaron la cima ---");

        if (alpinistas.isEmpty()) {
            System.out.println("No hay registros.");
            return;
        }

        alpinistas.forEach(a ->
                System.out.println("- " + a.getNombre() + " " + a.getApellidos())
        );
    }

    // ============================
    // OPCIÓN 4: Participantes por expedición
    // ============================

    private static void consultarParticipantesExpedicion(ExpedicionRepository repo) {
        String id = leerTexto("ID de la expedición: ");

        List<Expedicionario> participantes =
                repo.findParticipantesByExpedicionId(id);

        System.out.println("\n--- Participantes ---");

        if (participantes.isEmpty()) {
            System.out.println("No hay participantes o la expedición no existe.");
            return;
        }

        participantes.forEach(p ->
                System.out.println("- " + p.getNombre() + " " + p.getApellidos())
        );
    }
}