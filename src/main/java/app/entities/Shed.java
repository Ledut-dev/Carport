package app.entities;

public class Shed {
    private int depth;
    private int width;
    private int height;
    private double widthFactor;
    private int numberOfShedPosts;
    private int numberOfCladding;

    public Shed(int depth, int width, int height) {
        this.depth = depth;
        this.width = width;
        this.height = height;
    }

    // mapper constructor
    public Shed(int depth, double widthFactor) {
        this.depth = depth;
        this.widthFactor = widthFactor;
    }

    // === Getters/Setters ===

    public int getDepth() {
        return depth;
    }

    public void setDepth(int depth) {
        this.depth = depth;
    }

    public int getWidth() {
        return width;
    }

    public void setWidth(int width) {
        this.width = width;
    }

    public int getHeight() {
        return height;
    }

    public void setHeight(int height) {
        this.height = height;
    }

    public double getWidthFactor() {
        return widthFactor;
    }

    public void setWidthFactor(double widthFactor) {
        this.widthFactor = widthFactor;
    }

    public int getNumberOfShedPosts() {
        return numberOfShedPosts;
    }

    public void setNumberOfShedPosts(int numberOfShedPosts) {
        this.numberOfShedPosts = numberOfShedPosts;
    }

    public int getNumberOfCladding() {
        return numberOfCladding;
    }

    public void setNumberOfCladding(int numberOfCladding) {
        this.numberOfCladding = numberOfCladding;
    }
}
