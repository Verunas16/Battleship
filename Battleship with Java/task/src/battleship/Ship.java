package battleship;

public abstract class Ship {
    private final String shipName;
    private final int shipLength;

    protected Ship(String name, int length) {
        this.shipName = name;
        this.shipLength = length;
    }

    public String getName() {
        return this.shipName;
    }

    public int getLength() {
        return this.shipLength;
    }
}

class AircraftCarrier extends Ship {
    public AircraftCarrier() {
        super("Aircraft Carrier", 5);
    }
}

class Battleship extends Ship {
    public Battleship() {
        super("Battleship", 4);
    }
}

class Submarine extends Ship {
    public Submarine() {
        super("Submarine", 3);
    }
}

class Cruiser extends Ship {
    public Cruiser() {
        super("Cruiser", 3);
    }
}

class Destroyer extends Ship {
    public Destroyer() {
        super("Destroyer", 2);
    }
}
