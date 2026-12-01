package rush.hour.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 6x6-os Rush Hour jataktabla, amelynek jarmuvei a map.txt fajlbol kerulnek betoltesre.
 */
public class Board {

    public static final int SIZE = 6;
    public static final int EXIT_ROW = 2;

    private final List<Vehicle> vehicles;

    /**
     * Ures 6x6-os jataktabla letrehozasa.
     */
    public Board() {
        this.vehicles = new ArrayList<>();
    }

    /**
     * Jarmu hozzaadasa a tablahoz.
     */
    public void addVehicle(final Vehicle vehicle) {
        if (vehicle != null) {
            vehicles.add(vehicle);
        }
    }

    /**
     * A tablan levo jarmuvek nem modolithato listaja.
     */
    public List<Vehicle> getVehicles() {
        return Collections.unmodifiableList(vehicles);
    }

    /**
     * Jarmu keresese azonosito alapjan.
     */
    public Vehicle findVehicleById(final String id) {
        if (id == null) {
            return null;
        }
        for (Vehicle v : vehicles) {
            if (v.getId().equalsIgnoreCase(id)) {
                return v;
            }
        }
        return null;
    }

    /**
     * Megadja, hogy a megadott mezot foglalja-e barmelyik jarmu.
     */
    public boolean isOccupied(final int row, final int col) {
        return getVehicleAt(row, col) != null;
    }

    /**
     * Megadja, hogy a megadott mezot foglalja-e barmelyik jarmu, kiveve a megadott jarmuvet.
     */
    public boolean isOccupiedExcluding(final int row, final int col, final Vehicle excluded) {
        Vehicle found = getVehicleAt(row, col);
        return found != null && found != excluded;
    }

    /**
     * Visszaadja az adott mezot elfoglalo jarmuvet, vagy null-t, ha szabad.
     */
    public Vehicle getVehicleAt(final int row, final int col) {
        for (Vehicle v : vehicles) {
            for (Position pos : v.getOccupiedPositions()) {
                if (pos.getRow() == row && pos.getCol() == col) {
                    return v;
                }
            }
        }
        return null;
    }

    /**
     * Megjelenitendo karakter egy adott cellan:
     * a pozitiv (+) lepes iranyaba eso vegen NAGYBETU, a tobbi cellan kisbetu.
     */
    public String getCellSymbol(final Vehicle vehicle, final int row, final int col) {
        String base = vehicle.getId().toLowerCase();
        boolean isPositiveEnd;
        if (vehicle.getOrientation() == Orientation.HORIZONTAL) {
            isPositiveEnd = (row == vehicle.getRow())
                    && (col == vehicle.getCol() + vehicle.getLength() - 1);
        } else {
            isPositiveEnd = (col == vehicle.getCol())
                    && (row == vehicle.getRow() + vehicle.getLength() - 1);
        }
        if (isPositiveEnd) {
            return base.toUpperCase();
        }
        return base;
    }

    /**
     * Akkor nyert a jatekos, ha az 'X' jarmu elerte a kijarathoz eso jobb szeli oszlopot.
     */
    public boolean isSolved() {
        Vehicle target = findVehicleById("X");
        if (target == null) {
            return false;
        }
        for (Position pos : target.getOccupiedPositions()) {
            if (pos.getRow() == EXIT_ROW && pos.getCol() == SIZE - 1) {
                return true;
            }
        }
        return false;
    }

    /**
     * Konzolos megjelenites az aktualis jarmupoziciokkal.
     */
    public String render() {
        StringBuilder sb = new StringBuilder();
        sb.append("  0 1 2 3 4 5\n");
        for (int r = 0; r < SIZE; r++) {
            sb.append(r).append(" ");
            for (int c = 0; c < SIZE; c++) {
                Vehicle v = getVehicleAt(r, c);
                sb.append(v != null ? getCellSymbol(v, r, c) : ".");
                if (c < SIZE - 1) {
                    sb.append(" ");
                }
            }
            if (r == EXIT_ROW) {
                sb.append(" => KI");
            }
            if (r < SIZE - 1) {
                sb.append("\n");
            }
        }
        return sb.toString();
    }
}