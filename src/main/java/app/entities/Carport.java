package app.entities;

import java.util.ArrayList;
import java.util.List;

public class Carport {
    private int depth;
    private int width;
    private int height;
    private List<PartLine> partsList;

    public Carport(int depth, int width, int height) {
        this.depth = depth;
        this.width = width;
        this.height = height;
        this.partsList = new ArrayList<>();
    }

    public List<PartLine> getPartsList() {
        return partsList;
    }

    //Setter for when we grab the full saved PartsList from our DB
    public void setPartsList(List<PartLine> partsList){
        this.partsList = partsList;
    }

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
}
