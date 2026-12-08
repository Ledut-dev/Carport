package app.entities;

import app.services.CarportService;

public class Drawing {
    private double viewboxDepth = 1000;
    private double viewboxWidth;

    private double svgWidth;
    private double svgHeight;

    private double ratio;

    private double backSternPlacement = 15;

    private Carport carport;
    private CarportService carportService;

    //carportens ydermål
    private double depth; //skal være 100%
    private double width; //den procentuelle størrelse ifht. depth

    //hvor mange stolper
    private int widthPosts; //hvor mange stolper på langsiden
    private int depthPosts; //hvor mange stolper på den korte side - if>2 gør noget

    //mellemrum mellem stolper
    private double spaceBetweenWidthPosts; //widthPosts-1
    private double spaceBetweenDepthPosts; //(depthPosts-2)+1  trække dem i hjørnet fra, og læggger 1 til for at have 2 mellemrum(hvis der er en midterstolpe)

    //hvor store stolper
    private double postDimensions; //fx. 97mm

    //stolper koordinater
    private double leftPostsX;
    private double leftPostsY;

    private double frontPostsX;
    private double backPostsY;

    //udhæng
    private double overhangFront;  //kan blive til x-værdi -- procentuelle størrelse ifht. depth
    private double overhangBack; // depth-overhangback-postdimensions kan blive til x-værdi -- procentuelle størrelse ifht. depth
    private double overhangSides; //kan blive y-værdi, width-overhangside-postdimensions kan blive til y værdi -- procentuelle størrelse ifht. width

    public Drawing(Carport carport, int svgWidth, int svgHeight, CarportService carportService) {
        this.carport = carport;
        this.svgWidth = svgWidth;
        this.svgHeight = svgHeight;
        this.carportService = carportService;
    }

    public double getViewboxDepth() {
        return viewboxDepth;
    }

    public double getViewboxWidth() {
        return ((double) carport.getWidth() * getRatio());
    }

    public double getSvgWidth() {return svgWidth;}

    public double getSvgHeight() {return svgHeight;}

    public double getRatio() {return (double) viewboxDepth / carport.getDepth();}

    public double getDepth() {
        return viewboxDepth;
    }

    public double getWidth() {
        return ((double) carport.getWidth() * getRatio());
    }

    public double getOverhangFront() {return ((double) carport.getOverhangFront() * getRatio());}

    public double getOverhangBack() {return ((double) carport.getOverhangBack() * getRatio());}

    public double getOverhangSides() {return ((double) carport.getOverhangSides() * getRatio());}

    public double getPostDimensions() {
        return (carport.getPostSideLength() * getRatio());
    }

    public double getLeftPostsX() {return getOverhangSides();}

    public double getFrontPostsY() {
        return getOverhangFront();
    }

    public double getRightPostsX() { //-70
        return (getWidth() - getOverhangSides()) - getPostDimensions();
    }

    public double getBackPostsY() {return (getDepth() - getOverhangBack()) - getPostDimensions();}

    public double spaceBetweenCornerPostsDepth() {
        return getDepth() - getOverhangFront() - getOverhangBack();
    }

    public double getSpaceBetweenPostsDepth() {
        return spaceBetweenCornerPostsDepth()/(getNumberOfPostsDepth()+1); //subtract one because of there is one less space between than there are posts
    }

    public int getNumberOfPostsDepth(){
        return carportService.postsDepth(carport)-2;
    }

    public double spaceBetweenCornerPostsWidth() {
        return getWidth()-(2*getOverhangSides());
    }

    public int getNumberOfPostsWidth(){
        return carportService.postsWidth(carport)-2;
    }

    public double getSpaceBetweenPostsWidth() {
        return spaceBetweenCornerPostsWidth()/(getNumberOfPostsWidth()+1); //subtract one because of there is one less space between than there are posts
    }






    public double getSternDimensions() {
        return carport.getSternDimensions()[0] * getRatio();
    }

    public double getPurlinDimensions() {
        return carport.getPurlinDimensions()[0] * getRatio();
    }

    public double getBackPurlinY() {
        return (getDepth() - getOverhangBack()) - getPurlinDimensions();
    }

    public double getRightPurlinX() {
        return (getWidth() - getOverhangSides()) - getPurlinDimensions();
    }


    public double getSpaceBetweenRafters() {
        return ((getDepth() - getRafterDimensions()) - getSternDimensions()) / (carport.getNumberOfRafters() - 1);
    } //-1 because there is one less spacebetween than there are rafters. subtract rafter dimensions to accomodate placement of last rafter. subtract sternDimensions to place rafters on the inside of the stern

    public int getNumberOfRafters() {
        return carport.getNumberOfRafters();
    }

    public double getRafterDimensions() {
        return carport.getRafterDimensions()[0] * getRatio();
    }

    public double getRafterlength() {
        return getWidth() - (2 * getSternDimensions());
    }

    public double getBackSternPlacement() {
        return backSternPlacement * getRatio();
    }


}
