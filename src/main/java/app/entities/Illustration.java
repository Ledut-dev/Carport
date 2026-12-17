package app.entities;

public class Illustration {

    private final double viewboxDepth = 1000;

    private double viewboxWidth;
    private double svgWidth;
    private double svgHeight;
    private double ratio;

    private double backSternPlacement;

    private Carport carport;

    // Carportens mål
    private double width;
    private double depth;

    //skur mål
    private boolean hasShed;
    private double shedDepth;
    private double shedWidth;

    // Antal stolper
    private int numberOfPostsWidth;
    private int numberOfPostsDepth;

    // Afstand mellem stolper
    private double spaceBetweenWidthPosts;
    private double spaceBetweenDepthPosts;

    // Stolpernes dimensioner og placeringer
    private double postDimensions;
    private double leftPostsX;
    private double frontPostsY;
    private double rightPostsX;
    private double backPostsY;

    // Udhæng
    private double overhangFront;
    private double overhangBack;
    private double overhangSides;

    // Spær, stern og rem
    private double sternDimensions;
    private double purlinDimensions;
    private double rafterDimensions;
    private double rafterLength;
    private double backPurlinY;
    private double rightPurlinX;
    private double spaceBetweenRafters;
    private int numberOfRafters;

    // Afstand mellem hjørnestolper
    private double spaceBetweenCornerPostsDepth;
    private double spaceBetweenCornerPostsWidth;


    public Illustration(Carport carport, int svgWidth, int svgHeight) {

        this.carport = carport;
        this.svgWidth = svgWidth;
        this.svgHeight = svgHeight;

        // Grundlæggende mål
        this.ratio = calculateRatio();
        this.width = calculateWidth();
        this.viewboxWidth = width;

        // Udhæng
        this.overhangFront = calculateOverhangFront();
        this.overhangBack = calculateOverhangBack();
        this.overhangSides = calculateOverhangSides();

        // Stolper
        this.postDimensions = calculatePostDimensions();
        this.numberOfPostsDepth = calculateNumberOfPostsDepth();
        this.numberOfPostsWidth = calculateNumberOfPostsWidth();

        this.spaceBetweenCornerPostsDepth = calculateSpaceBetweenCornerPostsDepth();

        this.spaceBetweenCornerPostsWidth = calculateSpaceBetweenCornerPostsWidth();

        this.spaceBetweenDepthPosts = calculateSpaceBetweenPostsDepth();

        this.spaceBetweenWidthPosts = calculateSpaceBetweenPostsWidth();

        this.leftPostsX = calculateLeftPostsX();
        this.frontPostsY = calculateFrontPostsY();
        this.rightPostsX = calculateRightPostsX();
        this.backPostsY = calculateBackPostsY();

        // Stern og rem
        this.sternDimensions = calculateSternDimensions();
        this.purlinDimensions = calculatePurlinDimensions();

        this.backPurlinY = calculateBackPurlinY();
        this.rightPurlinX = calculateRightPurlinX();

        // Spær
        this.numberOfRafters = calculateNumberOfRafters();
        this.rafterDimensions = calculateRafterDimensions();
        this.rafterLength = calculateRafterLength();
        this.spaceBetweenRafters = calculateSpaceBetweenRafters();

        // Placering af bageste stern
        this.backSternPlacement = calculateBackSternPlacement();
    }



    // PRIVATE CALCULATE METHODS

    private double calculateRatio() {
        return viewboxDepth / carport.getDepth();
    }

    private double calculateWidth() {
        return carport.getWidth() * ratio;
    }

    private double calculateOverhangFront() {return carport.getOverhangFront() * ratio;}

    private double calculateOverhangBack() {
        return carport.getOverhangBack() * ratio;
    }

    private double calculateOverhangSides() {
        return ((double)carport.getOverhangSides()/2) * ratio;
    }

    private double calculatePostDimensions() {
        return carport.getPostSideLength() * ratio;
    }

    private int calculateNumberOfPostsDepth() {
        return carport.getNumberOfPostsDepth();
    }

    private int calculateNumberOfPostsWidth() {
        return carport.getNumberOfPostsWidth();
    }

    private double calculateSpaceBetweenCornerPostsDepth() {
        return viewboxDepth-overhangFront-overhangBack;
    }

    private double calculateSpaceBetweenCornerPostsWidth() {return width -(2*overhangSides);}

    private double calculateSpaceBetweenPostsDepth() {
        return spaceBetweenCornerPostsDepth/(numberOfPostsDepth -1);
    }

    private double calculateSpaceBetweenPostsWidth() {
        return spaceBetweenCornerPostsWidth/(numberOfPostsWidth -1);
    }

    private double calculateLeftPostsX() {
        return overhangSides;
    }

    private double calculateFrontPostsY() {
        return overhangFront;
    }

    private double calculateRightPostsX() {
        return (width - overhangSides) - postDimensions;
    }

    private double calculateBackPostsY() {
        return (viewboxDepth - overhangBack) - postDimensions;
    }

    private double calculateSternDimensions() {
        return carport.getSternDimensions()[0] * ratio;
    }

    private double calculatePurlinDimensions() {
        return carport.getPurlinDimensions()[0] * ratio;
    }

    private double calculateBackPurlinY() {
        return (viewboxDepth - overhangBack) - purlinDimensions;
    }

    private double calculateRightPurlinX() {
        return (width - overhangSides) - purlinDimensions;
    }

    private int calculateNumberOfRafters() {return carport.getNumberOfRafters();}

    private double calculateRafterDimensions() {
        return carport.getRafterDimensions()[0] * ratio;
    }

    private double calculateRafterLength() {
        return width - (2 * sternDimensions);
    }

    private double calculateSpaceBetweenRafters() {
        double remainingSpace=(getViewboxDepth()-(2*getSternDimensions())-getRafterDimensions());
        double numberOfSpaces=getNumberOfRafters()-1;
        return remainingSpace/numberOfSpaces;
        }

    private double calculateBackSternPlacement() {
        return 15 * ratio;
    }

    private double calculateShedDepth() {return carport.getShedDepth()*ratio;}

    private double calculateShedWidth() {return carport.getShedWidth()*ratio;}


    // PUBLIC GETTERS

    public double getViewboxDepth() {
        return viewboxDepth;
    }

    public double getViewboxWidth() {return viewboxWidth;}

    public double getSvgWidth() {
        return svgWidth;
    }

    public double getSvgHeight() {
        return svgHeight;
    }

    public double getRatio() {
        return ratio;
    }

    public double getDepth() {
        return viewboxDepth;
    }

    public double getWidth() {
        return width;
    }

    public double getOverhangFront() {
        return overhangFront;
    }

    public double getOverhangBack() {
        return overhangBack;
    }

    public double getOverhangSides() {
        return overhangSides;
    }

    public double getPostDimensions() {
        return postDimensions;
    }

    public double getLeftPostsX() {return leftPostsX;}

    public double getFrontPostsY() {
        return frontPostsY;
    }

    public double getRightPostsX() {
        return rightPostsX;
    }

    public double getBackPostsY() {return backPostsY;}

    public double getSpaceBetweenCornerPostsDepth() {
        return spaceBetweenCornerPostsDepth;
    }

    public double getSpaceBetweenPostsDepth() {
        return spaceBetweenDepthPosts;
    }

    public int getNumberOfPostsDepth() {
        return carport.getNumberOfPostsDepth();
    }

    public double getSpaceBetweenCornerPostsWidth() {
        return spaceBetweenCornerPostsWidth;
    }

    public int getNumberOfPostsWidth() {
        return carport.getNumberOfPostsWidth();
    }

    public double getSpaceBetweenPostsWidth() {
        return spaceBetweenWidthPosts;
    }

    public double getSternDimensions() {
        return sternDimensions;
    }

    public double getPurlinDimensions() {
        return purlinDimensions;
    }

    public double getBackPurlinY() {
        return backPurlinY;
    }

    public double getRightPurlinX() {
        return rightPurlinX;
    }

    public double getSpaceBetweenRafters() {
        return spaceBetweenRafters;
    }

    public int getNumberOfRafters() {
        return numberOfRafters;
    }

    public double getRafterDimensions() {
        return rafterDimensions;
    }

    public double getRafterLength() {
        return rafterLength;
    }

    public double getBackSternPlacement() {
        return backSternPlacement;
    }

    public double getShedDepth(){return calculateShedDepth();}

    public double getShedWidth(){return calculateShedWidth();}

    public boolean isHasShed() {return carport.getShed() != null;}
}