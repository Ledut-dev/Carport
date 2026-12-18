package app.entities;

public class PartLine {
    private String purpose;
    private Material material;
    private int quantity;
    private String helpText;
    private double intendedLength;
    private String description;

    public PartLine(String purpose, Material material, int quantity, String helpText, double intendedLength) {
        this.purpose = purpose;
        this.material = material;
        this.quantity = quantity;
        this.helpText = helpText;
        this.intendedLength = intendedLength;
        // Description is what is shown in the parts-list under "Varebeskrivelse"
        this.description = buildDescription();
    }

    public PartLine(String purpose, Material material, int quantity) {
        this.purpose = purpose;
        this.material = material;
        this.quantity = quantity;
        // Description is what is shown in the parts-list under "Varebeskrivelse"
        this.description = buildDescription();
    }

    // === Methods ===
    public double getTotalCost() {
        return material.getCost() * quantity;
    }

    private String buildDescription() {
        return ((int) (material.getWidth() * 10)) + "x" + ((int) (material.getHeight() * 10)) + " mm. " + material.getType();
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

    public String getDescription() {
        return description;
    }
}
