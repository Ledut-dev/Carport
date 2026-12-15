package app.services;

import app.configuration.ThymeleafConfig;
import app.entities.Carport;
import app.entities.Illustration;
import app.entities.Material;
import app.entities.PartLine;
import app.exceptions.DatabaseException;
import app.persistence.CarportMapper;
import app.persistence.ConnectionPool;
import org.thymeleaf.context.Context;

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

		try {
			addPartsToPartsList(carport);
		} catch (DatabaseException e) {
            // Handle exception here
        }
		return carport;
	}

    public void addPartsToPartsList(Carport carport) throws DatabaseException {
        //Numbers are placeholders for the type_variant_id used for the specific part
        carport.getPartsList().add(newPartLine("Stolpe", (int) Math.ceil(carport.getPostLength()), 1, carport.getNumberOfPosts(),"Stolper nedgraves 90 cm i jord"));
        carport.getPartsList().add(newPartLine("Forstern", carport.getFrontSternLength(), 3, carport.getNumberOfFrontSterns(), "Sternbrædder til forenden"));
        carport.getPartsList().add(newPartLine("Bagstern", carport.getBackSternLength(), 3, carport.getNumberOfBackSterns(), "Sternbrædder til bagenden"));
        carport.getPartsList().add(newPartLine("Sidestern", (int) Math.ceil(carport.getSideSternLength()), 3, carport.getNumberOfSideSterns(), "Sternbrædder til siderne"));
        carport.getPartsList().add(newPartLine("Spær", carport.getRafterLength(), 2, carport.getNumberOfRafters(), "Spær monteres på rem"));
        carport.getPartsList().add(newPartLine("Rem", carport.getPurlinLength(), 2, carport.getNumberOfPurlins(), "Remme monteres i toppen af stolper"));
        carport.getPartsList().add(newPartLineRoofing(carport.getDepth(), 4, carport.getWidth(), "Tagplader monteres på spær"));
		if (carport.getShed() != null) {
			carport.getPartsList().add(newPartLine("Beklædning til skur", carport.getShedHeight(), 5, carport.getNumberOfCladding(), "Til beklædning af skur"));
			carport.getPartsList().add(newPartLine("Stolpe til skur", (int) Math.ceil(carport.getPostLength()), 1, carport.getNumberOfShedPosts(), "Stolper nedgraves 90 cm i jord"));
			carport.getPartsList().add(newPartLine("Stolpe til dør", 300, 1, 1, "Stolper nedgraves 90 cm i jord"));
			// Z til dør
		}
    }

    private PartLine newPartLine(String purpose, double intendedLength, int typeVariantId, int quantity, String helpText) throws DatabaseException {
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
            intendedLength = (intendedLength)/ multiples;  // Divide original intended length with new multiples
            longEnoughMaterials = getLongEnoughMaterials(materials, intendedLength); // Try again with new intended length
        }

        // Get shortest of long enough materials
        Material optimal = longEnoughMaterials.getFirst();
        for (Material material : longEnoughMaterials) {
            if (material.getLength() < optimal.getLength()) {
                optimal = material;
            }
        }
        return new PartLine(purpose, optimal, multiples*quantity, helpText, intendedLength);
    }

	private PartLine newPartLineRoofing(int depth, int typeVariantId, int width, String helpText) throws DatabaseException {
		List<Material> materials = carportMapper.getMaterialsByTypeVariantId(typeVariantId);

		int multiples = -1; // Multiples are repeatedly increased in order to try with more materials if none are long enough, so it cannot start at 1. It also cannot be zero, as the illustration methods gets confused.
		double length = 0;

		// Get materials that are long enough
		List<Material> longEnoughMaterials = new ArrayList<>();

		while (longEnoughMaterials.isEmpty()) {                 // If no materials were long enough, try again with higher multiples
			if (multiples > 0) {
				multiples++;
			} else {
				multiples = multiples*-1;
			}
			length = (double) (depth) / multiples;  // Divide depth with new multiples
			longEnoughMaterials = getLongEnoughMaterials(materials, length); // Try again with new length
		}

		// Get shortest of long enough materials
		Material optimal = longEnoughMaterials.getFirst();
		for (Material material : longEnoughMaterials) {
			if (material.getLength() < optimal.getLength()) {
				optimal = material;
			}
		}

		int quantity = width/optimal.getLength();
		if(quantity < 1){
			quantity++;
		}

		return new PartLine("Tagplade", optimal, quantity, helpText, length);
	}

	private List<Material> getLongEnoughMaterials(List<Material> materials, double intendedLength) {
		List<Material> longEnoughMaterials = new ArrayList<>();
		for (Material material : materials) {
			if (material.getLength() >= intendedLength) {
				longEnoughMaterials.add(material);
			}
		}
		return longEnoughMaterials;
	}

}