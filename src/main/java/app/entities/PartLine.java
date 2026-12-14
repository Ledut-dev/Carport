package app.entities;

public class PartLine {
    private String purpose;
    private Material material;
    private int quantity;
    private String helpText;
    private double intendedLength;

    public PartLine(String purpose, Material material, int quantity, String helpText, double intendedLength) {
        this.purpose = purpose;
        this.material = material;
        this.quantity = quantity;
        this.helpText = helpText;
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

    public String getHelpText() {
        return helpText;
    }

    public int getQuantity(){
        return this.quantity;
    }

    public double getIntendedLength(){
        return  this.intendedLength;
    }

    public String getPurpose(){
        return this.purpose;
    }


}
