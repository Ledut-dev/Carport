package app.services;

import app.entities.Carport;
import app.entities.Shed;

public class ShedBuilder {

    public Shed buildShed(Carport carport, int shedDepth, double shedWidthFactor) {
        Shed shed = new Shed(shedDepth, (int) Math.ceil(calcShedWidth(carport)*shedWidthFactor), (int) Math.ceil(calcShedHeight(carport)));
        shed.setNumberOfShedPosts(calcNumberOfShedPosts(carport, shed));
        shed.setNumberOfCladding(calcNumberOfCladding(carport, shed));
        return shed;
    }

    private double calcShedWidth(Carport carport) {
        return carport.getWidth() - carport.getOverhangSides();
    }

    private double calcShedHeight(Carport carport) {
        return carport.getHeight()-carport.getRafterDimensions()[0];
    }

    private int calcNumberOfShedPosts(Carport carport, Shed shed) {
        int depthMinusOverhang = carport.getDepth() -
                (carport.getOverhangFront() + carport.getOverhangBack());
        double distanceBetweenPosts = (double) depthMinusOverhang / ( carport.getNumberOfPostsDepth() - 1);

        if (distanceBetweenPosts - shed.getDepth() <= carport.getPostSideLength() / 2 + carport.getCladdingDimensions()[0]) {
            return 0;
        } else {
            return 2;
        }
    }

    private int calcNumberOfCladding(Carport carport, Shed shed) {
        double boardWidth = carport.getCladdingDimensions()[1];
        double overlay = carport.getCladdingOverlay();
        int numberOfBoardsWidth = (int) Math.ceil((shed.getWidth() - overlay) / (boardWidth - overlay));
        int numberOfBoardsDepth = (int) Math.ceil((shed.getDepth() - overlay) / (boardWidth - overlay));
        return numberOfBoardsWidth * 2 + numberOfBoardsDepth *2;
    }
}
