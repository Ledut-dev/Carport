package app.entities;

public class Material {
    private int id; // We forgot this in the class diagram, but I assume we want a "varenummer"
    private String type;
    private String variant;
    private int length;
    private double cost;

    // Mapper constructor
    public Material(int id, String type, String variant, int length, double cost) {
        this.id = id;
        this.type = type;
        this.variant = variant;
        this.length = length;
        this.cost = cost;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getVariant() {
        return variant;
    }

    public void setVariant(String variant) {
        this.variant = variant;
    }

    public int getLength() {
        return length;
    }

    public void setLength(int length) {
        this.length = length;
    }

    public double getCost() {
        return cost;
    }

    public void setCost(double cost) {
        this.cost = cost;
    }
}
