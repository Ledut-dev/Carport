package app.services;

import app.configuration.ThymeleafConfig;
import app.entities.Carport;
import app.entities.Illustration;
import org.thymeleaf.context.Context;

public class CarportBuilder {

    public Carport buildCarportWithShed(int depth, int width, int height, int shedDepth, double shedWidthFactor) {
        // Make carport without shed
        Carport carport = buildCarport(depth, width, height);

        // Add shed
        ShedBuilder sb = new ShedBuilder();
        carport.setShed(sb.buildShed(carport, shedDepth, shedWidthFactor));
        carport.setSvgString(generateSvg(new Illustration(carport,500,500 )));

        return carport;
    }

    public Carport buildCarport(int depth, int width, int height) {
        Carport carport = new Carport(depth, width, height);
        carport.setNumberOfPostsWidth(calcPostsWidth(carport));
        carport.setNumberOfPostsDepth(calcPostsDepth(carport));
        carport.setNumberOfPosts(carport.getNumberOfPostsWidth() * carport.getNumberOfPostsDepth());
        carport.setPostLength(calcPostLength(carport));
        carport.setPurlinLength(calcPurlinLength(carport));
        carport.setNumberOfPurlins(calcPurlinQuantity(carport));
        carport.setNumberOfRafters(calcRafterQuantity(carport));
        carport.setRafterLength(calcRafterLength(carport));
        carport.setFrontSternLength(width); // Front stern spans entire width of carport
        carport.setBackSternLength(carport.getRafterLength()); // Back stern is the same length as a rafter board
        carport.setSideSternLength(calcSideSternLength(carport));
        carport.setSvgString(generateSvg(new Illustration(carport,500,500 )));
        return carport;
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

    private String generateSvg(Illustration illustration) { //for thymeleaf to process the template and return a string the illustration needs to be available in the thyemeleaf Context, different from javalins context.

        Context context = new Context();
        context.setVariable("illustration", illustration);

        return ThymeleafConfig.templateEngine()
                .process("carportSvg", context);
    }
}
