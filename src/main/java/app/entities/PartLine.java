package app.entities;

public class PartLine {
    private String purpose;
    private Material material;
    private int quantity;
    private String description;
    private int intendedLength;

    public PartLine(String purpose, Material material, int quantity, String description, int intendedLength) {
        this.purpose = purpose;
        this.material = material;
        this.quantity = quantity;
        this.description = description;
        this.intendedLength = intendedLength;
    }

    public PartLine(String purpose, Material material, int quantity) {
        this.purpose = purpose;
        this.material = material;
        this.quantity = quantity;
    }

    // === Methods ===
    public double getTotalCost() {
        return material.getCost() * quantity;
    }

    // === Getters/setters ===

    public Material getMaterial(){
        return this.material;
    }

    public String getDescription(){
        return this.description;
    }

    public int getQuantity(){
        return this.quantity;
    }

    public int getIntendedLength(){
        return  this.intendedLength;
    }

    public String getPurpose(){
        return this.purpose;
    }


}
