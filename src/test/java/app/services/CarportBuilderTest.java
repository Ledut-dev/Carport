package app.services;

import app.entities.Carport;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class CarportBuilderTest {
    private Carport carport;
    private CarportBuilder carportBuilder = new CarportBuilder();

    @CsvSource({"700,600,210,6", "1100,360,270,10", "720,1080,240,9"})
    @ParameterizedTest
    public void postQuantity(int depth, int width, int height, int expectedPostQuantity) {
        carport = carportBuilder.buildCarport(depth, width, height);
        assertEquals(expectedPostQuantity, carport.getNumberOfPosts());
    }

    @CsvSource({"700,600,210,280.5", "1100,360,270,340.5", "720,1080,240,310.5"})
    @ParameterizedTest
    public void postLength(int depth, int width, int height, double expectedPostLength) {
        carport = carportBuilder.buildCarport(depth, width, height);
        assertEquals(expectedPostLength, carport.getPostLength());
    }

    @CsvSource({"700,600,210,13", "1100,360,270,20", "720,1080,240,13"})
    @ParameterizedTest
    public void rafterQuantity(int depth, int width, int height, int expectedRafterQuantity) {
        carport = carportBuilder.buildCarport(depth, width, height);
        assertEquals(expectedRafterQuantity, carport.getNumberOfRafters());
    }

    @CsvSource({"700,600,210,595", "1100,360,270,355", "720,1080,240,1075"})
    @ParameterizedTest
    public void rafterLength(int depth, int width, int height, int expectedRafterLength) {
        carport = carportBuilder.buildCarport(depth, width, height);
        assertEquals(expectedRafterLength, carport.getRafterLength());
    }

    @CsvSource({"700,600,210,2", "1100,360,270,2", "720,1080,240,3"})
    @ParameterizedTest
    public void purlinQuantity(int depth, int width, int height, int expectedPurlinQuantity) {
        carport = carportBuilder.buildCarport(depth, width, height);
        assertEquals(expectedPurlinQuantity, carport.getNumberOfPurlins());
    }

    @CsvSource({"700,600,210,695", "1100,360,270,1095", "720,1080,240,715"})
    @ParameterizedTest
    public void purlinLength(int depth, int width, int height, int expectedPurlinLength) {
        carport = carportBuilder.buildCarport(depth, width, height);
        assertEquals(expectedPurlinLength, carport.getPurlinLength());
    }

    @CsvSource({"700,600,210,600", "1100,360,270,360", "720,1080,240,1080"})
    @ParameterizedTest
    public void frontSternLength(int depth, int width, int height, int expectedFrontSternLength) {
        carport = carportBuilder.buildCarport(depth, width, height);
        assertEquals(expectedFrontSternLength, carport.getFrontSternLength());
    }

    @CsvSource({"700,600,210,595", "1100,360,270,355", "720,1080,240,1075"})
    @ParameterizedTest
    public void backSternLength(int depth, int width, int height, int expectedBackSternLength) {
        carport = carportBuilder.buildCarport(depth, width, height);
        assertEquals(expectedBackSternLength, carport.getBackSternLength());
    }

    @CsvSource({"700,600,210,697.5", "1100,360,270,1097.5", "720,1080,240,717.5"})
    @ParameterizedTest
    public void sideSternLength(int depth, int width, int height, double expectedSideSternLength) {
        carport = carportBuilder.buildCarport(depth, width, height);
        assertEquals(expectedSideSternLength, carport.getSideSternLength());
    }
}