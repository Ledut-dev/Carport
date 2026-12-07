package app.services;

import app.entities.Carport;
import app.entities.Material;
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
	public Carport createCarport(int depth, int width, int height, boolean hasShed, int shedWidth) throws DatabaseException {

		Carport carport = new Carport(depth, width, height);
		carport.setNumberOfPosts(calcPostQuantity(carport));
		carport.setPostLength(calcPostLength(carport));
		carport.setPurlinLength(calcPurlinLength(carport));
		carport.setNumberOfPurlins(calcPurlinQuantity(carport));
		carport.setNumberOfRafters(calcRafterQuantity(carport));
		carport.setRafterLength(calcRafterLength(carport));
		carport.setFrontSternLength(width); // Front stern spans entire width of carport
		carport.setBackSternLength(carport.getRafterLength()); // Back stern is the same length as a rafter board
		carport.setSideSternLength(calcSideSternLength(carport));

		if (hasShed) {
			carport.setShedWidth(shedWidth);
			carport.setShedHeight(calcShedHeight(carport));
			addShedPosts(carport);
			carport.setCladdingQuantity(calcCladdingQuantity(carport));
		}

		//This method should call addPartsToPartsList, as far as I remember us talking about, meaning that when OrderService calls CarportService.createCarport,
		//it creates the carport from the dimensions passed as arguments, does the calculations for length and quantity, then adds the needed PartLines to the Carports partsList array.
		try {
			addPartsToPartsList(carport);
		} catch (DatabaseException e) {
            // Handle exception here
        }
		return carport;
	}

    public void addPartsToPartsList(Carport carport) throws DatabaseException {
        //Numbers are placeholders for the type_variant_id used for the specific part
        carport.getPartsList().add(getPartLine((int) Math.ceil(carport.getPostLength()), 101, carport.getNumberOfPosts()));
        carport.getPartsList().add(getPartLine(carport.getFrontSternLength(), 102, carport.getNumberOfFrontSterns()));
        carport.getPartsList().add(getPartLine(carport.getBackSternLength(), 102, carport.getNumberOfBackSterns()));
        carport.getPartsList().add(getPartLine((int) Math.ceil(carport.getSideSternLength()), 102, carport.getNumberOfSideSterns()));
        carport.getPartsList().add(getPartLine(carport.getRafterLength(), 201, carport.getNumberOfRafters()));
        carport.getPartsList().add(getPartLine(carport.getPurlinLength(), 201, carport.getNumberOfPurlins()));
        carport.getPartsList().add(newPartLine((int) Math.ceil(carport.getPostLength()), 101, carport.getPostQuantity()));
        carport.getPartsList().add(newPartLine(carport.getFrontSternLength(), 102, carport.getFrontSternQuantity()));
        carport.getPartsList().add(newPartLine(carport.getBackSternLength(), 102, carport.getBackSternQuantity()));
        carport.getPartsList().add(newPartLine((int) Math.ceil(carport.getSideSternLength()), 102, carport.getSideSternQuantity()));
        carport.getPartsList().add(newPartLine(carport.getRafterLength(), 201, carport.getRafterQuantity()));
        carport.getPartsList().add(newPartLine(carport.getPurlinLength(), 201, carport.getPurlinQuantity()));
		if (carport.getShedWidth != null) {
			carport.getPartsList().add(newPartLine(carport.getShedHeight(), 301, carport.getCladdingQuantity()));
			// Eventuelt en stolpe til døren og et Z til bag døren
		}
    }

    private PartLine newPartLine(int intendedLength, int typeVariantId, int quantity) throws DatabaseException {
        List<Material> materials = carportMapper.getMaterialsByTypeVariantId(typeVariantId);

        int multiples = 0; // Multiples are repeatedly increased in order to try with more materials if none are long enough, so it needs to start at 0

        // Get materials that are long enough
        List<Material> longEnoughMaterials = new ArrayList<>();

        while (longEnoughMaterials.isEmpty()) {                 // If no materials were long enough, try again with higher multiples
            multiples++;
            int newintendedLength = (intendedLength)/ multiples;  // Divide original intended length with new multiples
            longEnoughMaterials = getLongEnoughMaterials(materials, newintendedLength); // Try again with new intended length
        }

        // Get shortest of remaining materials
        Material optimal = null;
        for (Material material : longEnoughMaterials) {
            if (material.getLength() < optimal.getLength()) {
                optimal = material;
            }
        }

        return new PartLine(optimal, multiples*quantity);
    }

	private List<Material> getLongEnoughMaterials(List<Material> materials, int intendedLength) {
		List<Material> longEnoughMaterials = new ArrayList<>();
		for (Material material : materials) {
			if (material.getLength() >= intendedLength) {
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

	private double calcShedHeight(Carport carport) {
		return carport.getHeight()-carport.getPurlinDimensions()[0]-carport.getRafterDimensions()[0];
	}

	private void addShedPosts(Carport carport) {
		int depthMinusOverhang = carport.getDepth() -
				(carport.getOverhangFront() + carport.getOverhangBack());

		if (depthMinusOverhang / (calcPostsDepth(carport)-1) - carport.getShedWidth > carport.getPostSideLength() / 2 + carport.getCladdingDimensions()[0]) {
			carport.setPostQuantity(carport.getPostQuantity()+calcPostsWidth(carport));
		}
	}

	private int calcCladdingQuantity(Carport carport) {
		double boardWidth = carport.getCladdingDimensions()[1];
		double overlay = carport.getCladdingOverlay();
		int shedDepth = carport.getWidth() - carport.getOverhangSides();
		int shedWidth = carport.getShedWidth();
		int numberOfBoardsDepth = (int) Math.ceil((shedDepth - overlay) / (boardWidth - overlay));
		int numberOfBoardsWidth = (int) Math.ceil((shedWidth - overlay) / (boardWidth - overlay));
		return numberOfBoardsDepth * 2 + numberOfBoardsWidth *2;
	}
}