package app.DTO;

import app.entities.Order;

public class OrderWithDimensionsDTO {
    //Setting these FINAL here as we very explicitly are never changing these, as this object is purely for data transfer.
    //Could be omitted, but from what I've seen its common practice.
    private final Order order;
    private final int width;
    private final int height;
    private final int depth;
    private final int shedDepth;
    private final double shedWidthFactor;

    public OrderWithDimensionsDTO(Order order, int depth, int width, int height, int shedDepth, double shedWidthFactor) {
        this.order = order;
        this.depth = depth;
        this.width = width;
        this.height = height;
        this.shedDepth = shedDepth;
        this.shedWidthFactor = shedWidthFactor;
    }

    public Order getOrder() {
        return order;
    }

    public int getDepth() {
        return depth;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public int getShedDepth() {
        return shedDepth;
    }

    public double getShedWidthFactor() {
        return shedWidthFactor;
    }
}
