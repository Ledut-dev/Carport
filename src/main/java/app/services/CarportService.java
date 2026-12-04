package app.services;

import app.entities.Carport;
import app.entities.Material;
import app.entities.Order;
import app.entities.PartLine;
import app.exceptions.DatabaseException;
import app.persistence.CarportMapper;
import app.persistence.ConnectionPool;

import java.util.ArrayList;
import java.util.List;

public class CarportService {
	private ConnectionPool connectionPool;
	private CarportMapper carportMapper;

	// === Constructors ===
	public CarportService() {
	}

	public CarportService(ConnectionPool connectionPool) {
		this.connectionPool = connectionPool;
		this.carportMapper = new CarportMapper(connectionPool);
	}

	// === Methods ===
	public Carport createCarport(int depth, int width, int height) throws DatabaseException {

		Carport carport = new Carport(depth, width, height);
		carport.setPostQuantity(calcPostQuantity(carport));
		carport.setPostLength(calcPostLength(carport));
		carport.setPurlinLength(calcPurlinLength(carport));
		carport.setPurlinQuantity(calcPurlinQuantity(carport));
		carport.setRafterQuantity(calcRafterQuantity(carport));
		carport.setRafterLength(calcRafterLength(carport));
		carport.setFrontSternLength(width); // Front stern spans entire width of carport
		carport.setBackSternLength(carport.getRafterLength()); // Back stern is the same length as a rafter board
		carport.setSideSternLength(calcSideSternLength(carport));

		//This method should call addPartsToPartsList, as far as I remember us talking about, meaning that when OrderService calls CarportService.createCarport,
		//it creates the carport from the dimensions passed as arguments, does the calculations for length and quantity, then adds the needed PartLines to the Carports partsList array.
		addPartsToPartsList(carport);

		return carport;
	}

	public void addPartsToPartsList(Carport carport) throws DatabaseException {
		//Numbers are placeholders for the type_variant_id used for the specific part
		Material postMaterial = getOptimalMaterial((int) Math.ceil(carport.getPostLength()), 101);
		Material sideSternMaterial = getOptimalMaterial((int) Math.ceil(carport.getSideSternLength()), 102);
		Material frontSternMaterial = getOptimalMaterial(carport.getFrontSternLength(), 102);
		Material backSternMaterial = getOptimalMaterial(carport.getBackSternLength(), 102);
		Material rafterMaterial = getOptimalMaterial(carport.getRafterLength(), 201);
		Material purlinMaterial = getOptimalMaterial(carport.getPurlinLength(), 201);

		carport.getPartsList().add(new PartLine(postMaterial, carport.getPostQuantity()));
		carport.getPartsList().add(new PartLine(sideSternMaterial, carport.getSideSternQuantity()));
		carport.getPartsList().add(new PartLine(frontSternMaterial, carport.getFrontSternQuantity()));
		carport.getPartsList().add(new PartLine(backSternMaterial, carport.getBackSternQuantity()));
		carport.getPartsList().add(new PartLine(rafterMaterial, carport.getRafterQuantity()));
		carport.getPartsList().add(new PartLine(purlinMaterial, carport.getPurlinQuantity()));
	}

	private Material getOptimalMaterial(int fittedLength, int typeVariantID) throws DatabaseException {
		List<Material> materials = carportMapper.getMaterialsByTypeVariantID(typeVariantID);

		int quantity = 0; // Quantity is repeatedly increased in order to try with more materials if none are long enough, so it needs to start at 0

		// Get materials that are long enough
		List<Material> longEnoughMaterials = new ArrayList<>();

		while (longEnoughMaterials.isEmpty()) {                 // If no materials were long enough, try again with higher quantity
			quantity++;
			int newFittedLength = (fittedLength) / quantity;  // Divide original fitted length with new quantity
			longEnoughMaterials = getLongEnoughMaterials(materials, newFittedLength); // Try again with new fitted length
		}

		// Get shortest of remaining materials
		Material best = null;
		for (Material material : longEnoughMaterials) {
			if (material.getLength() < best.getLength()) {
				best = material;
			}
		}

		return best;
	}

	private List<Material> getLongEnoughMaterials(List<Material> materials, int fittedLength) {
		List<Material> longEnoughMaterials = new ArrayList<>();
		for (Material material : materials) {
			if (material.getLength() >= fittedLength) {
				longEnoughMaterials.add(material);
			}
		}
		return longEnoughMaterials;
	}

	// There has to be a more elegant solution, but this works for now
	private int calcMaterialsInLine(double distance, int maxMaterialDistance) {
		int materialsInLine = 2;
		double remainingDistance = distance;

		while (remainingDistance > maxMaterialDistance) {
			materialsInLine += 1;
			remainingDistance -= maxMaterialDistance;
		}
		return materialsInLine;
	}

	private int calcPostsWidth(Carport carport) {
		int widthMinusOverhang = carport.getWidth() - carport.getOverhangSides(); // Overhang 35cm either side
		return calcMaterialsInLine(widthMinusOverhang, carport.getMaxPostDistanceWidth());
	}

	private int calcPostsDepth(Carport carport) {
		int depthMinusOverhang = carport.getDepth() -
				(carport.getOverhangFront() + carport.getOverhangBack()); // Overhang 1m in front and 0.3m in back
		return calcMaterialsInLine(depthMinusOverhang, carport.getMaxPostDistanceDepth());
	}

	private int calcPostQuantity(Carport carport) {
		return calcPostsWidth(carport) * calcPostsDepth(carport);
	}

	private double calcPostLength(Carport carport) {
		double[] rafterDimensions = carport.getRafterDimensions();
		return carport.getHeight() + 90 - rafterDimensions[1]; // Rounding up
	}

	private int calcPurlinLength(Carport carport) {
		double[] sternDimensions = carport.getSternDimensions(); // Index 0 should be the thickness of the board
		return carport.getDepth() - ((int) (2 * sternDimensions[0])); // Will this always be an integer?
	}

	private int calcPurlinQuantity(Carport carport) {
		return calcPostsWidth(carport);
	}

	private int calcRafterLength(Carport carport) {
		double[] sternDimensions = carport.getSternDimensions(); // Index 0 should be the thickness of the board
		return carport.getWidth() - ((int) (2 * sternDimensions[0])); // Will this always be an integer?
	}

	private double calcSideSternLength(Carport carport) {
		double[] sternDimensions = carport.getSternDimensions(); // Index 0 should be the thickness of the board
		return carport.getDepth() - sternDimensions[0]; // Rounding up
	}

	private int calcRafterQuantity(Carport carport) {
		double distance = carport.getDepth() - carport.getRafterDimensions()[0];
		int maxRafterDistance = carport.getMaxRafterDistance();
		return calcMaterialsInLine(distance, maxRafterDistance);
	}
}