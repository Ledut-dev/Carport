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

    public CarportService(ConnectionPool connectionPool) {
        this.connectionPool = connectionPool;
        this.carportMapper = new CarportMapper(connectionPool);
    }

    public void addPartsToPartsList(Carport carport) throws DatabaseException {
        //Numbers are placeholders for the type_variant_id used for the specific part
        carport.getPartsList().add(getPartLine(carport.getPostLength(), 101, carport.getPostQuantity()));
        carport.getPartsList().add(getPartLine(carport.getDepthSternLength(), 102, carport.getDepthSternQuantity()));
        carport.getPartsList().add(getPartLine(carport.getWidthSternLength(), 102, carport.getWidthSternQuantity()));
        carport.getPartsList().add(getPartLine(carport.getRafterLength(), 201, carport.getRafterQuantity()));
        carport.getPartsList().add(getPartLine(carport.getPurlinLength(), 201, carport.getPurlinQuantity()));
    }

    private PartLine getPartLine(int fittedLength, int typeVariantID, int quantity) throws DatabaseException {
        List<Material> materials = carportMapper.getMaterialsByTypeVariantID(typeVariantID);

        int multiples = 0; // Multiples are repeatedly increased in order to try with more materials if none are long enough, so it needs to start at 0

        // Get materials that are long enough
        List<Material> longEnoughMaterials = new ArrayList<>();

        while (longEnoughMaterials.isEmpty()) {                 // If no materials were long enough, try again with higher multiples
            multiples++;
            int newFittedLength = (fittedLength)/ multiples;  // Divide original fitted length with new multiples
            longEnoughMaterials = getLongEnoughMaterials(materials, newFittedLength); // Try again with new fitted length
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

    private List<Material> getLongEnoughMaterials(List<Material> materials, int fittedLength) {
        List<Material> longEnoughMaterials = new ArrayList<>();
        for (Material material : materials) {
            if (material.getLength() >= fittedLength) {
                longEnoughMaterials.add(material);
            }
        }
        return longEnoughMaterials;
    }
}