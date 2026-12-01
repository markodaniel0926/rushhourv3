package rush.hour;

import java.util.Scanner;
import rush.hour.model.Vehicle;
import rush.hour.service.GameManager;

/**
 * Konzolos belepesi pont 1 es 2 jatekos moddal, mentes- es logtamogatassal.
 */
public final class Main {

    private Main() {
    }

    /**
     * Program inditasa.
     */
    public static void main(final String[] args) {
        GameManager manager = new GameManager();
        manager.loadInitialBoardFromResource("/map.txt");

        try (Scanner scanner = new Scanner(System.in)) {
            boolean twoPlayers = askPlayerMode(scanner, manager);

            if (twoPlayers) {
                System.out.print("1. jatekos neve: ");
                String p1 = scanner.nextLine();
                System.out.print("2. jatekos neve: ");
                String p2 = scanner.nextLine();
                manager.configurePlayers(true, p1, p2);
            } else {
                System.out.print("Jatekos neve: ");
                String p1 = scanner.nextLine();
                manager.configurePlayers(false, p1, "");
            }

            System.out.println("Mentesi fajl (aktualis mod): " + manager.buildSaveFileName());
            System.out.println("Parancsok: <jarmu_id> <lepes> (pl. X 1 vagy A -1) | save | load | exit");

            while (true) {
                System.out.println();
                System.out.println(manager.getBoard().render());
                System.out.println("Mod: " + (manager.isTwoPlayerMode() ? "2 jatekos" : "1 jatekos")
                        + " | Kovetkezik: " + manager.getCurrentPlayerName()
                        + " | Lepesek: " + manager.getMoveCount());

                if (manager.getBoard().isSolved()) {
                    System.out.println("Gratulalok, az X jarmu kiert! Nyertes/utolso lepo: "
                            + manager.getCurrentPlayerName());
                    manager.log("Jatek megnyerve | Utolso jatekos: " + manager.getCurrentPlayerName());
                    break;
                }

                System.out.print("Lepes / parancs: ");
                if (!scanner.hasNextLine()) {
                    break;
                }
                String input = scanner.nextLine().trim();
                if (input.isEmpty()) {
                    continue;
                }

                if ("exit".equalsIgnoreCase(input)) {
                    manager.log("Jatekos kilepett (exit).");
                    System.out.println("Kilepes...");
                    break;
                }

                if ("save".equalsIgnoreCase(input)) {
                    String saveFile = manager.buildSaveFileName();
                    manager.saveGame(saveFile);
                    System.out.println("Mentve ide: " + saveFile);
                    continue;
                }

                if ("load".equalsIgnoreCase(input)) {
                    String saveFile = manager.buildSaveFileName();
                    try {
                        manager.loadGame(saveFile);
                        System.out.println("Betoltve innen: " + saveFile);
                    } catch (IllegalArgumentException | IllegalStateException ex) {
                        System.out.println("Betoltes sikertelen: " + ex.getMessage());
                    }
                    continue;
                }

                String[] parts = input.split("\\s+");
                if (parts.length != 2) {
                    System.out.println("Hibas formatum! Hasznalat: <id> <lepes> | save | load | exit");
                    continue;
                }

                String vehicleId = parts[0].toUpperCase();
                Vehicle vehicle = manager.getBoard().findVehicleById(vehicleId);
                if (vehicle == null) {
                    System.out.println("Nincs ilyen jarmu a palyan: " + vehicleId);
                    continue;
                }

                int delta;
                try {
                    delta = Integer.parseInt(parts[1]);
                } catch (NumberFormatException ex) {
                    System.out.println("A lepesnek egesz szamnak kell lennie (pl. 1 vagy -1).");
                    continue;
                }

                boolean moved = manager.applyMove(vehicle, delta);
                if (!moved) {
                    System.out.println("Ervenytelen lepes! Probalkozz masik irannyal vagy lepes-szammal.");
                }
            }
        }
    }

    private static boolean askPlayerMode(final Scanner scanner, final GameManager manager) {
        while (true) {
            System.out.print("Hany jatekos mod? (1 vagy 2): ");
            if (!scanner.hasNextLine()) {
                return false;
            }
            String line = scanner.nextLine().trim();
            if ("1".equals(line)) {
                return false;
            }
            if ("2".equals(line)) {
                return true;
            }
            manager.log("Ervenytelen modvalasztas: " + line);
            System.out.println("Kerlek '1'-et vagy '2'-t adj meg!");
        }
    }
}