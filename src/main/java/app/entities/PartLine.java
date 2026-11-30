package app.entities;

public class PartLine {
    private Material material;
    private int quantity;
    private double totalCost;
    private String description;

    public PartLine(Material material, int quantity) { // Ignoring cost and description for now
        this.material = material;
        this.quantity = quantity;
    }
}
