package app.entities;

import app.services.CarportService;

import java.util.ArrayList;
import java.util.List;

public class Carport {

	private CarportService carportService;
	private int width;
	private int depth;
	private int height;
	private List<PartLine> partsList;
	// Illustration in future
	private final int maxPostDistanceWidth = 500;
	private final int maxPostDistanceDepth = 310;
	private final int overhangFront = 100;
	private final int overhangBack = 30;
	private final int overhangSides = 70;

	// === Material Specifications ===
	private double postSideLength = 9.7; // Posts are 97x97 mm
	private double[] sternDimensions = {2.5, 20}; // Smallest number first. Stern boards are 25x200 mm.
	private double[] rafterDimensions = {4.5, 19.5}; // Smallest number first. Rafter boards are 25x200 mm.
	private double[] purlinDimensions = {4.5, 19.5}; // Smallest number first. Purlin boards are 25x200 mm.

	private int postQuantity;
	private int postLength;
	private int depthSternQuantity = 2; // Maybe 2 per side? Maybe that's in the parts list
	private int depthSternLength;
	private int widthSternQuantity = 2;
	private int widthSternLength;
	private int rafterQuantity;
	private int rafterLength;
	private int purlinQuantity = 2;	// I think it'll always be 2
	private int purlinLength;

	// === Constructors ===
	public Carport(int width, int depth, int height) {
		this.width = width;
		this.depth = depth;
		this.height = height;

		partsList = new ArrayList<>();
	}

	public Carport() {
		partsList = new ArrayList<>();
	}

	// === Methods ===
	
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

	public int getPostLength() {
		return postLength;
	}

	public void setPostLength(int postLength) {
		this.postLength = postLength;
	}

	public int getDepthSternQuantity() {
		return depthSternQuantity;
	}

	public void setDepthSternQuantity(int depthSternQuantity) {
		this.depthSternQuantity = depthSternQuantity;
	}

	public int getDepthSternLength() {
		return depthSternLength;
	}

	public void setDepthSternLength(int depthSternLength) {
		this.depthSternLength = depthSternLength;
	}

	public int getWidthSternQuantity() {
		return widthSternQuantity;
	}

	public void setWidthSternQuantity(int widthSternQuantity) {
		this.widthSternQuantity = widthSternQuantity;
	}

	public int getWidthSternLength() {
		return widthSternLength;
	}

	public void setWidthSternLength(int widthSternLength) {
		this.widthSternLength = widthSternLength;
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
