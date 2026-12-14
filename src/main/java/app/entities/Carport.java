package app.entities;

import java.util.ArrayList;
import java.util.List;

public class Carport {
	private int depth;
	private int width;
	private int height;
	private List<PartLine> partsList;

	private Shed shed;

	private String svgString;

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
	private double[] claddingDimensions = {1.6, 10}; // Smallest number first. Cladding boards are 16x100 mm.
	private double claddingOverlay = 2.5;

	// === Material quantities ===
	private int numberOfPosts;
	private int numberOfPostsWidth;
	private int numberOfPostsDepth;
	private int numberOfPurlins;
	private int numberOfRafters;
	private int numberOfSideSterns = 2; // Maybe 2 per side? Maybe that's in the parts list
	private int numberOfFrontSterns = 1;
	private int numberOfBackSterns = 1;

	// === Material intended lengths ===
	private double postLength;
	private double purlinLength; // Depth - 2 * sternDimensions[0]
	private double rafterLength; // Width - 2 * sternDimensions[0]
	private double sideSternLength; // Depth - 1 * sternDimensions[0]
	private double frontSternLength; // Same as width
	private double backSternLength; // Width - 2 * sternDimensions[0]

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

	public double getTotalCost() {
		double totalCostPrice = 0;

		for (PartLine pl : partsList) {
			totalCostPrice += pl.getTotalCost();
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

	public Shed getShed() {
		return shed;
	}

	public void setShed(Shed shed) {
		this.shed = shed;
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

	public double[] getCladdingDimensions() {
		return claddingDimensions;
	}

	public void setCladdingDimensions(double[] claddingDimensions) {
		this.claddingDimensions = claddingDimensions;
	}

	public double getCladdingOverlay() {
		return claddingOverlay;
	}

	public void setCladdingOverlay(double claddingOverlay) {
		this.claddingOverlay = claddingOverlay;
	}

	public int getNumberOfPosts() {
		return numberOfPosts;
	}

	public int getNumberOfPostsWidth() {
		return numberOfPostsWidth;
	}

	public void setNumberOfPostsWidth(int numberOfPostsWidth) {
		this.numberOfPostsWidth = numberOfPostsWidth;
	}

	public int getNumberOfPostsDepth() {
		return numberOfPostsDepth;
	}

	public void setNumberOfPostsDepth(int numberOfPostsDepth) {
		this.numberOfPostsDepth = numberOfPostsDepth;
	}

	public void setNumberOfPosts(int numberOfPosts) {
		this.numberOfPosts = numberOfPosts;
	}

	public double getPostLength() {
		return postLength;
	}

	public void setPostLength(double postLength) {
		this.postLength = postLength;
	}

	public int getNumberOfSideSterns() {
		return numberOfSideSterns;
	}

	public void setNumberOfSideSterns(int numberOfSideSterns) {
		this.numberOfSideSterns = numberOfSideSterns;
	}

	public double getSideSternLength() {
		return sideSternLength;
	}

	public void setSideSternLength(double sideSternLength) {
		this.sideSternLength = sideSternLength;
	}

	public int getNumberOfFrontSterns() {
		return numberOfFrontSterns;
	}

	public void setNumberOfFrontSterns(int numberOfFrontSterns) {
		this.numberOfFrontSterns = numberOfFrontSterns;
	}

	public double getFrontSternLength() {
		return frontSternLength;
	}

	public void setFrontSternLength(double frontSternLength) {
		this.frontSternLength = frontSternLength;
	}

	public int getNumberOfBackSterns() {
		return numberOfBackSterns;
	}

	public void setNumberOfBackSterns(int numberOfBackSterns) {
		this.numberOfBackSterns = numberOfBackSterns;
	}

	public double getBackSternLength() {
		return backSternLength;
	}

	public void setBackSternLength(double backSternLength) {
		this.backSternLength = backSternLength;
	}

	public int getNumberOfRafters() {
		return numberOfRafters;
	}

	public void setNumberOfRafters(int numberOfRafters) {
		this.numberOfRafters = numberOfRafters;
	}

	public double getRafterLength() {
		return rafterLength;
	}

	public void setRafterLength(double rafterLength) {
		this.rafterLength = rafterLength;
	}

	public int getNumberOfPurlins() {
		return numberOfPurlins;
	}

	public void setNumberOfPurlins(int numberOfPurlins) {
		this.numberOfPurlins = numberOfPurlins;
	}

	public double getPurlinLength() {
		return purlinLength;
	}

	public void setPurlinLength(double purlinLength) {
		this.purlinLength = purlinLength;
	}

	// Setters for shed are in the Shed class
	public int getShedDepth() {
		return shed.getDepth();
	}

	public int getShedWidth() {
		return shed.getWidth();
	}

	public int getShedHeight() {
		return shed.getHeight();
	}

	public int getNumberOfCladding() {
		return shed.getNumberOfCladding();
	}

	public int getNumberOfShedPosts() {
		return shed.getNumberOfShedPosts();
	}

	public String getSvgString() {return svgString;}

	public void setSvgString(String svgString) {this.svgString=svgString;}
}
