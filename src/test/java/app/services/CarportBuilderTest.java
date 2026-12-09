package app.services;

import app.entities.Carport;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CarportBuilderTest {
    private Carport carport;
    private CarportBuilder carportBuilder = new CarportBuilder();

    @Test
    public void createCarportD700W600H210() {
        carport = carportBuilder.buildCarport(700, 600, 210);

        int expectedPostQuantity = 6;
        double expectedPostLength = 280.5;
        int expectedRafterQuantity = 13;
        int expectedRafterLength = 595;
        int expectedPurlinQuantity = 2;
        int expectedPurlinLength = 695;
        int expectedFrontSternLength = 600;
        int expectedBackSternLength = 595;
        double expectedSideSternLength = 697.5;

        assertEquals(expectedPostQuantity, carport.getNumberOfPosts());
        assertEquals(expectedPostLength, carport.getPostLength());
        assertEquals(expectedRafterQuantity, carport.getNumberOfRafters());
        assertEquals(expectedRafterLength, carport.getRafterLength());
        assertEquals(expectedPurlinQuantity, carport.getNumberOfPurlins());
        assertEquals(expectedPurlinLength, carport.getPurlinLength());
        assertEquals(expectedFrontSternLength, carport.getFrontSternLength());
        assertEquals(expectedBackSternLength, carport.getBackSternLength());
        assertEquals(expectedSideSternLength, carport.getSideSternLength());
    }

    @Test
    public void createCarportD1100W360H270() {
        carport = carportBuilder.buildCarport(1100, 360, 270);


        int expectedPostQuantity = 10;
        double expectedPostLength = 340.5;
        int expectedRafterQuantity = 20;
        int expectedRafterLength = 355;
        int expectedPurlinQuantity = 2;
        int expectedPurlinLength = 1095;
        int expectedFrontSternLength = 360;
        int expectedBackSternLength = 355;
        double expectedSideSternLength = 1097.5;

        assertEquals(expectedPostQuantity, carport.getNumberOfPosts());
        assertEquals(expectedPostLength, carport.getPostLength());
        assertEquals(expectedRafterQuantity, carport.getNumberOfRafters());
        assertEquals(expectedRafterLength, carport.getRafterLength());
        assertEquals(expectedPurlinQuantity, carport.getNumberOfPurlins());
        assertEquals(expectedPurlinLength, carport.getPurlinLength());
        assertEquals(expectedFrontSternLength, carport.getFrontSternLength());
        assertEquals(expectedBackSternLength, carport.getBackSternLength());
        assertEquals(expectedSideSternLength, carport.getSideSternLength());
    }

    @Test
    public void createCarportD720W1080H240() {
        carport = carportBuilder.buildCarport(720, 1080, 240);

        int expectedPostQuantity = 9;
        double expectedPostLength = 310.5;
        int expectedRafterQuantity = 13;
        int expectedRafterLength = 1075;
        int expectedPurlinLength = 715;
        int expectedPurlinQuantity = 3;
        int expectedFrontSternLength = 1080;
        int expectedBackSternLength = 1075;
        double expectedSideSternLength = 717.5;

        assertEquals(expectedPostQuantity, carport.getNumberOfPosts());
        assertEquals(expectedPostLength, carport.getPostLength());
        assertEquals(expectedRafterQuantity, carport.getNumberOfRafters());
        assertEquals(expectedRafterLength, carport.getRafterLength());
        assertEquals(expectedPurlinLength, carport.getPurlinLength());
        assertEquals(expectedPurlinQuantity, carport.getNumberOfPurlins());
        assertEquals(expectedFrontSternLength, carport.getFrontSternLength());
        assertEquals(expectedBackSternLength, carport.getBackSternLength());
        assertEquals(expectedSideSternLength, carport.getSideSternLength());
    }

}