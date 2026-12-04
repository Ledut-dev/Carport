package app.entities;

import java.util.ArrayList;
import java.util.List;

public class Carport {
	private int depth;
	private int width;
	private int height;
	private List<PartLine> partsList;
	// Illustration in future
	private final int maxPostDistanceWidth = 550;
	private final int maxPostDistanceDepth = 310;
	private final int maxRafterDistance = 60;
	private final int overhangFront = 100;
	private final int overhangBack = 30;
	private final int overhangSides = 70;

	// === Material Specifications ===
	private double postSideLength = 9.7; // Posts are 97x97 mm
	private double[] sternDimensions = {2.5, 20}; // Smallest number first. Stern boards are 25x200 mm.
	private double[] rafterDimensions = {4.5, 19.5}; // Smallest number first. Rafter boards are 45x195 mm.
	private double[] purlinDimensions = {4.5, 19.5}; // Smallest number first. Purlin boards are 45x195 mm.

	// === Material quantities ===
	private int postQuantity;
	private int purlinQuantity;
	private int rafterQuantity;
	private int sideSternQuantity = 2; // Maybe 2 per side? Maybe that's in the parts list
	private int frontSternQuantity = 1;
	private int backSternQuantity = 1;

	// === Material intended lengths ===
	private double postLength;
	private int purlinLength; // Depth - 2 * sternDimensions[0]
	private int rafterLength; // Width - 2 * sternDimensions[0]
	private double sideSternLength; // Depth - 1 * sternDimensions[0]
	private int frontSternLength; // Same as width
	private int backSternLength; // Width - 2 * sternDimensions[0]

	// === Constructors ===
	public Carport(int depth, int width, int height) {
		this.width = width;
		this.depth = depth;
		this.height = height;
		partsList = new ArrayList<>();
	}

	public Carport() {
		partsList = new ArrayList<>();
	}

	// === Methods ===

	public double getArea() {
		return (double) (this.width * this.depth) / 10000;
	} //returns as sqm

	public double getTotalCostPrice() {
		double totalCostPrice = 0;

		for (PartLine pl : partsList) {
			totalCostPrice += pl.getMaterial().getCost();
		}

		return totalCostPrice;
	}
	// === Getters/Setters ===

	public int getWidth() {
		return width;
	}

	public void setWidth(int width) {
		this.width = width;
	}

	public int getDepth() {
		return depth;
	}

	public void setDepth(int depth) {
		this.depth = depth;
	}

	public int getHeight() {
		return height;
	}

	public void setHeight(int height) {
		this.height = height;
	}

	public List<PartLine> getPartsList() {
		return partsList;
	}

	public void setPartsList(List<PartLine> partsList) {
		this.partsList = partsList;
	}

	public int getMaxPostDistanceWidth() {
		return maxPostDistanceWidth;
	}

	public int getMaxPostDistanceDepth() {
		return maxPostDistanceDepth;
	}

	public int getMaxRafterDistance() {
		return maxRafterDistance;
	}

	public int getOverhangFront() {
		return overhangFront;
	}

	public int getOverhangBack() {
		return overhangBack;
	}

	public int getOverhangSides() {
		return overhangSides;
	}

	public double getPostSideLength() {
		return postSideLength;
	}

	public void setPostSideLength(double postSideLength) {
		this.postSideLength = postSideLength;
	}

	public double[] getSternDimensions() {
		return sternDimensions;
	}

	public void setSternDimensions(double[] sternDimensions) {
		this.sternDimensions = sternDimensions;
	}

	public double[] getRafterDimensions() {
		return rafterDimensions;
	}

	public void setRafterDimensions(double[] rafterDimensions) {
		this.rafterDimensions = rafterDimensions;
	}

	public double[] getPurlinDimensions() {
		return purlinDimensions;
	}

	public void setPurlinDimensions(double[] purlinDimensions) {
		this.purlinDimensions = purlinDimensions;
	}

	public int getPostQuantity() {
		return postQuantity;
	}

	public void setPostQuantity(int postQuantity) {
		this.postQuantity = postQuantity;
	}

	public double getPostLength() {
		return postLength;
	}

	public void setPostLength(double postLength) {
		this.postLength = postLength;
	}

	public int getSideSternQuantity() {
		return sideSternQuantity;
	}

	public void setSideSternQuantity(int sideSternQuantity) {
		this.sideSternQuantity = sideSternQuantity;
	}

	public double getSideSternLength() {
		return sideSternLength;
	}

	public void setSideSternLength(double sideSternLength) {
		this.sideSternLength = sideSternLength;
	}

	public int getFrontSternQuantity() {
		return frontSternQuantity;
	}

	public void setFrontSternQuantity(int frontSternQuantity) {
		this.frontSternQuantity = frontSternQuantity;
	}

	public int getFrontSternLength() {
		return frontSternLength;
	}

	public void setFrontSternLength(int frontSternLength) {
		this.frontSternLength = frontSternLength;
	}

	public int getBackSternQuantity() {
		return backSternQuantity;
	}

	public void setBackSternQuantity(int backSternQuantity) {
		this.backSternQuantity = backSternQuantity;
	}

	public int getBackSternLength() {
		return backSternLength;
	}

	public void setBackSternLength(int backSternLength) {
		this.backSternLength = backSternLength;
	}

	public int getRafterQuantity() {
		return rafterQuantity;
	}

	public void setRafterQuantity(int rafterQuantity) {
		this.rafterQuantity = rafterQuantity;
	}

	public int getRafterLength() {
		return rafterLength;
	}

	public void setRafterLength(int rafterLength) {
		this.rafterLength = rafterLength;
	}

	public int getPurlinQuantity() {
		return purlinQuantity;
	}

	public void setPurlinQuantity(int purlinQuantity) {
		this.purlinQuantity = purlinQuantity;
	}

	public int getPurlinLength() {
		return purlinLength;
	}

	public void setPurlinLength(int purlinLength) {
		this.purlinLength = purlinLength;
	}

}
