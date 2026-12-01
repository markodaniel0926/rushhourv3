package rush.hour.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * A palyan szereplo jarmuvek reprezentacioja.
 */
public class Vehicle {

    private final String id;
    private int row;
    private int col;
    private final int length;
    private final Orientation orientation;

    /**
     * Jarmu letrehozasa.
     */
    public Vehicle(
            final String id,
            final int row,
            final int col,
            final int length,
            final Orientation orientation) {
        this.id = Objects.requireNonNull(id, "id nem lehet null");
        this.row = row;
        this.col = col;
        this.length = length;
        this.orientation = Objects.requireNonNull(orientation, "orientation nem lehet null");
    }

    public String getId() {
        return id;
    }

    public int getRow() {
        return row;
    }

    public void setRow(final int row) {
        this.row = row;
    }

    public int getCol() {
        return col;
    }

    public void setCol(final int col) {
        this.col = col;
    }

    public int getLength() {
        return length;
    }

    public Orientation getOrientation() {
        return orientation;
    }

    /**
     * A jarmu altal elfoglalt mezok listaja.
     */
    public List<Position> getOccupiedPositions() {
        List<Position> positions = new ArrayList<>();
        for (int i = 0; i < length; i++) {
            if (orientation == Orientation.HORIZONTAL) {
                positions.add(new Position(row, col + i));
            } else {
                positions.add(new Position(row + i, col));
            }
        }
        return positions;
    }
}