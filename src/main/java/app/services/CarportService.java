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
        Material postMaterial = getOptimalMaterial(calcPostLength(carport), 101);
        Material depthSternMaterial = getOptimalMaterial(calcDepthSternLength(carport), 102);
        Material widthSternMaterial = getOptimalMaterial(calcWidthSternLength(carport), 102);
        Material rafterMaterial = getOptimalMaterial(calcRafterLength(carport), 201);
        Material purlinMaterial = getOptimalMaterial(calcPurlinLength(carport), 201);

        carport.getPartsList().add(new PartLine(postMaterial, calcPostLength(carport), calcPostQuantity(carport)));
        carport.getPartsList().add(new PartLine(depthSternMaterial, calcDepthSternLength(carport), 2));
        carport.getPartsList().add(new PartLine(widthSternMaterial, calcWidthSternLength(carport), 2));
        carport.getPartsList().add(new PartLine(rafterMaterial, calcRafterLength(carport), calcRafterQuantity(carport)));
        carport.getPartsList().add(new PartLine(purlinMaterial, calcPurlinLength(carport), calcPurlinQuantity(carport)));
    }

    private Material getOptimalMaterial(int fittedLength, int typeVariantID) throws DatabaseException {
        List<Material> materials = carportMapper.getMaterialsByTypeVariantID(typeVariantID);

        int quantity = 0; // Quantity is repeatedly increased in order to try with more materials if none are long enough, so it needs to start at 0

        // Get materials that are long enough
        List<Material> longEnoughMaterials = new ArrayList<>();

        while (longEnoughMaterials.isEmpty()) {                 // If no materials were long enough, try again with higher quantity
            quantity++;
            int newFittedLength = (fittedLength)/quantity;  // Divide original fitted length with new quantity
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
}