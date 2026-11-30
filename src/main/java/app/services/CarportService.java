package app.services;

import app.entities.Carport;

public class CarportService {

	// === Constructors ===


	public CarportService() {
	}

	// === Methods ===
	public Carport createCarport(){
		// Do all calculations and instantiate a carport
		return null;
	}

	// There has to be a more elegant solution, but this works for now
	private int calcPostsInLine(int distance, int maxPostDistance) {
		int postsInLine = 2;
		int remainingDistance = distance;

		while (remainingDistance > maxPostDistance) {
			postsInLine += 1;
			remainingDistance -= maxPostDistance;
		}

		return postsInLine;
	}

	public int calcPostsWidth(Carport carport) {
		int widthMinusOverhang = carport.getWidth() - carport.getOverhangSides(); // Overhang 35cm either side
		return calcPostsInLine(widthMinusOverhang, carport.getMaxPostDistanceWidth());
	}

	public int calcPostsDepth(Carport carport) {
		int depthMinusOverhang = carport.getDepth() -
				(carport.getOverhangFront() + carport.getOverhangBack()); // Overhang 1m in front and 0.3m in back
		return calcPostsInLine(depthMinusOverhang, carport.getMaxPostDistanceDepth());
	}

	public int calcPostQuantity(Carport carport) {
		return calcPostsWidth(carport) * calcPostsDepth(carport);
	}

	public int calcPostLength(Carport carport) {
		// rafter's width is currently always 200mm.
		// If this changes, find rafter material's height and width and use the longer measurement
		int rafterWidth = 20;
		return carport.getHeight() + 90 - rafterWidth;
	}

	public double calcPurlinLength(Carport carport) {
		double[] sternDimensions = carport.getSternDimensions();
		return carport.getDepth() - (2 * sternDimensions[0]); // Do I round to nearest int?
	}
}
