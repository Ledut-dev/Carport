package app.services;

import app.entities.Carport;
import app.entities.Material;
import app.entities.PartLine;
import app.entities.Shed;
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
		carport.setNumberOfPosts(calcPostQuantity(carport));
		carport.setPostLength(calcPostLength(carport));
		carport.setPurlinLength(calcPurlinLength(carport));
		carport.setNumberOfPurlins(calcPurlinQuantity(carport));
		carport.setNumberOfRafters(calcRafterQuantity(carport));
		carport.setRafterLength(calcRafterLength(carport));
		carport.setFrontSternLength(width); // Front stern spans entire width of carport
		carport.setBackSternLength(carport.getRafterLength()); // Back stern is the same length as a rafter board
		carport.setSideSternLength(calcSideSternLength(carport));

		//This method should call addPartsToPartsList, as far as I remember us talking about, meaning that when OrderService calls CarportService.createCarport,
		//it creates the carport from the dimensions passed as arguments, does the calculations for length and quantity, then adds the needed PartLines to the Carports partsList array.
		try {
			addPartsToPartsList(carport);
		} catch (DatabaseException e) {
			// Handle exception here
		}
		return carport;
	}

	public Carport createCarport(int depth, int width, int height, int shedDepth, double shedWidthFactor) throws DatabaseException {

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

		carport.setShed(new Shed(shedDepth, (int) Math.ceil(calcShedWidth(carport)*shedWidthFactor), (int) Math.ceil(calcShedHeight(carport))));
		carport.getShed().setNumberOfShedPosts(calcNumberOfShedPosts(carport));
		carport.getShed().setNumberOfCladding(calcNumberOfCladding(carport));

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
        carport.getPartsList().add(newPartLine("Stolpe", (int) Math.ceil(carport.getPostLength()), 101, carport.getNumberOfPosts()));
        carport.getPartsList().add(newPartLine("Forstern", carport.getFrontSternLength(), 102, carport.getNumberOfFrontSterns()));
        carport.getPartsList().add(newPartLine("Bagstern", carport.getBackSternLength(), 102, carport.getNumberOfBackSterns()));
        carport.getPartsList().add(newPartLine("Sidestern", (int) Math.ceil(carport.getSideSternLength()), 102, carport.getNumberOfSideSterns()));
        carport.getPartsList().add(newPartLine("Spær", carport.getRafterLength(), 201, carport.getNumberOfRafters()));
        carport.getPartsList().add(newPartLine("Rem", carport.getPurlinLength(), 201, carport.getNumberOfPurlins()));
		if (carport.getShed() != null) {
			carport.getPartsList().add(newPartLine("Belægning til skur", carport.getShedHeight(), 301, carport.getNumberOfCladding()));
			carport.getPartsList().add(newPartLine("Stolpe til skur", (int) Math.ceil(carport.getPostLength()), 101, carport.getNumberOfShedPosts()));
			carport.getPartsList().add(newPartLine("Stolpe til dør", 300, 101, 1));
			// Z til dør
		}
    }

    private PartLine newPartLine(String purpose, int intendedLength, int typeVariantId, int quantity) throws DatabaseException {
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

        return new PartLine(purpose, optimal, multiples*quantity);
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

	private double calcShedWidth(Carport carport) {
		return carport.getWidth() - carport.getOverhangSides();
	}

	private double calcShedHeight(Carport carport) {
		return carport.getHeight()-carport.getRafterDimensions()[0];
	}

	private int calcNumberOfShedPosts(Carport carport) {
		int depthMinusOverhang = carport.getDepth() -
				(carport.getOverhangFront() + carport.getOverhangBack());
		double distanceBetweenPosts = (double) depthMinusOverhang / (calcPostsDepth(carport)-1);

		if (distanceBetweenPosts - carport.getShedDepth() <= carport.getPostSideLength() / 2 + carport.getCladdingDimensions()[0]) {
			return 0;
		} else {
			return 2;
		}
	}

	private int calcNumberOfCladding(Carport carport) {
		double boardWidth = carport.getCladdingDimensions()[1];
		double overlay = carport.getCladdingOverlay();
		int numberOfBoardsWidth = (int) Math.ceil((carport.getShedWidth() - overlay) / (boardWidth - overlay));
		int numberOfBoardsDepth = (int) Math.ceil((carport.getShedDepth() - overlay) / (boardWidth - overlay));
		return numberOfBoardsWidth * 2 + numberOfBoardsDepth *2;
	}

	public int postsDepth(Carport carport){ //used in drawing
		return calcPostsDepth(carport);
	}
	public int postsWidth(Carport carport){ //used in drawing
		return calcPostsWidth(carport);
	}

}