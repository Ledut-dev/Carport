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
	public Carport createCarport(int depth, int width, int height) throws DatabaseException {
		CarportBuilder cb = new CarportBuilder();
		Carport carport = cb.buildCarport(depth, width, height);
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

		CarportBuilder cb = new CarportBuilder();
		Carport carport = cb.buildCarportWithShed(depth, width, height, shedDepth, shedWidthFactor);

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
		carport.getPartsList().add(newPartLineRoofing(carport.getDepth(), 901, carport.getWidth()));
		if (carport.getShed() != null) {
			carport.getPartsList().add(newPartLine("Belægning til skur", carport.getShedHeight(), 301, carport.getNumberOfCladding()));
			carport.getPartsList().add(newPartLine("Stolpe til skur", (int) Math.ceil(carport.getPostLength()), 101, carport.getNumberOfShedPosts()));
			carport.getPartsList().add(newPartLine("Stolpe til dør", 300, 101, 1));
			// Z til dør
		}
    }

    private PartLine newPartLine(String purpose, int intendedLength, int typeVariantId, int quantity) throws DatabaseException {
        List<Material> materials = carportMapper.getMaterialsByTypeVariantId(typeVariantId);

        int multiples = -1; // Multiples are repeatedly increased in order to try with more materials if none are long enough, so it cannot start at 1. It also cannot be zero, as the illustration methods gets confused.

        // Get materials that are long enough
        List<Material> longEnoughMaterials = new ArrayList<>();

        while (longEnoughMaterials.isEmpty()) {                 // If no materials were long enough, try again with higher multiples
            if (multiples > 0) {
				multiples++;
			} else {
				multiples = multiples*-1;
			}
            int newintendedLength = (intendedLength)/ multiples;  // Divide original intended length with new multiples
            longEnoughMaterials = getLongEnoughMaterials(materials, newintendedLength); // Try again with new intended length
        }

        // Get shortest of long enough materials
        Material optimal = null;
        for (Material material : longEnoughMaterials) {
            if (material.getLength() < optimal.getLength()) {
                optimal = material;
            }
        }
        return new PartLine(purpose, optimal, multiples*quantity);
    }

	private PartLine newPartLineRoofing(int depth, int typeVariantId, int width) throws DatabaseException {
		List<Material> materials = carportMapper.getMaterialsByTypeVariantId(typeVariantId);

		int multiples = -1; // Multiples are repeatedly increased in order to try with more materials if none are long enough, so it cannot start at 1. It also cannot be zero, as the illustration methods gets confused.

		// Get materials that are long enough
		List<Material> longEnoughMaterials = new ArrayList<>();

		while (longEnoughMaterials.isEmpty()) {                 // If no materials were long enough, try again with higher multiples
			if (multiples > 0) {
				multiples++;
			} else {
				multiples = multiples*-1;
			}
			int length = (depth)/ multiples;  // Divide depth with new multiples
			longEnoughMaterials = getLongEnoughMaterials(materials, length); // Try again with new length
		}

		// Get shortest of long enough materials
		Material optimal = null;
		for (Material material : longEnoughMaterials) {
			if (material.getLength() < optimal.getLength()) {
				optimal = material;
			}
		}

		int quantity = width/optimal.getWidth();

		return new PartLine("Tagplade", optimal, quantity);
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
}