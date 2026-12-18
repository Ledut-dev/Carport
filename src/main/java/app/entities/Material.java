package app.entities;

public class Material {
    private int id; // We forgot this in the class diagram, but I assume we want a "varenummer"
    private String type;
    private double width;
    private double height;
    private int length;
    private double cost;

    // Mapper constructor
    public Material(int id, String type, double width, double height, int length, double cost) {
        this.id = id;
        this.type = type;
        this.width = width;
        this.height = height;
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

    public double getWidth() {
        return width;
    }

    public void setWidth(double width) {
        this.width = width;
    }

    public double getHeight() {
        return height;
    }

    public void setHeight(double height) {
        this.height = height;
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
