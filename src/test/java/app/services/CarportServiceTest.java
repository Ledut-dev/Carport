package app.services;

import app.entities.Carport;
import app.entities.Order;
import app.entities.Shed;
import app.exceptions.DatabaseException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CarportServiceTest {
	private final CarportService carportService = new CarportService();
	private Carport carport;
	private Order order;

	@BeforeEach
	public void setUp() {
	}
/* ======= TESTING OF PRIVATE METHODS, NOT ACCESSIBLE ANYMORE =======

	// === calcPostsWidth() ===
	@Test
	public void calcPostsWidth300() {
		carport.setWidth(300);

		int expectedPosts = 2;
		assertEquals(expectedPosts, carportService.calcPostsWidth(carport));
	}

	@Test
	public void calcPostsWidth550() {
		carport.setWidth(550);

		int expectedPosts = 2;
		assertEquals(expectedPosts, carportService.calcPostsWidth(carport));
	}

	@Test
	public void calcPostsWidth600() {
		carport.setWidth(600);

		int expectedPosts = 3;
		assertEquals(expectedPosts, carportService.calcPostsWidth(carport));
	}

	@Test
	public void calcPostsWidth2100() {
		carport.setWidth(2100);

		int expectedPosts = 6;
		assertEquals(expectedPosts, carportService.calcPostsWidth(carport));
	}


	// === calcPostsDepth() ===
	@Test
	public void calcPostsDepth300() {
		carport.setDepth(300);

		int expectedPosts = 2;
		assertEquals(expectedPosts, carportService.calcPostsDepth(carport));
	}

	@Test
	public void calcPostsDepth620() {
		carport.setDepth(620);

		int expectedPosts = 3;
		assertEquals(expectedPosts, carportService.calcPostsDepth(carport));
	}

	@Test
	public void calcPostsDepth1500() {
		carport.setDepth(1500);

		int expectedPosts = 6;
		assertEquals(expectedPosts, carportService.calcPostsDepth(carport));
	}


	// === calcPostQuantity() ===
	@Test
	public void calcPostQuantityWidth300Depth400() {
		carport.setWidth(300);
		carport.setDepth(400);

		int expectedPosts = 4;
		assertEquals(expectedPosts, carportService.calcPostQuantity(carport));
	}

	@Test
	public void calcPostQuantityWidth300Depth600() {
		carport.setWidth(300);
		carport.setDepth(600);

		int expectedPosts = 6;
		assertEquals(expectedPosts, carportService.calcPostQuantity(carport));
	}

	@Test
	public void calcPostQuantityWidth300Depth1500() {
		carport.setWidth(300);
		carport.setDepth(1500);

		int expectedPosts = 12;
		assertEquals(expectedPosts, carportService.calcPostQuantity(carport));
	}

	// === calcPostLength() ===
	@Test
	public void calcPostLengthHeight210() {
		carport.setHeight(210);

		int expectedLength = 281;
		assertEquals(expectedLength, carportService.calcPostLength(carport));
	}

	@Test
	public void calcPostLengthHeight0() {
		carport.setHeight(0);

		int expectedLength = 71;
		assertEquals(expectedLength, carportService.calcPostLength(carport));
	}

	@Test
	public void calcPostLengthHeight1() {
		carport.setHeight(1);

		int expectedLength = 72;
		assertEquals(expectedLength, carportService.calcPostLength(carport));
	}

	// === calcPurlinLength() ===

	@Test
	public void calcPurlinLengthDepth200() {
		carport.setDepth(200);
		carport.setSternDimensions(new double[]{2.5, 20});

		int expectedLength = 195;
		assertEquals(expectedLength, carportService.calcPurlinLength(carport));
	}

	@Test
	public void calcPurlinLengthDepth0() {
		carport.setDepth(0);
		carport.setSternDimensions(new double[]{2.5, 20});

		int expectedLength = -5;
		assertEquals(expectedLength, carportService.calcPurlinLength(carport));
	}

	@Test
	public void calcPurlinLengthDepth1() {
		carport.setDepth(1);
		carport.setSternDimensions(new double[]{2.5, 20});

		int expectedLength = -4;
		assertEquals(expectedLength, carportService.calcPurlinLength(carport));
	}

	// === calcRafterLength() ===

	@Test
	public void calcRafterLengthWidth600() {
		carport.setWidth(600);
		carport.setSternDimensions(new double[]{2.5, 20});

		int expectedLength = 595;
		assertEquals(expectedLength, carportService.calcRafterLength(carport));
	}

	@Test
	public void calcRafterLengthWidth0() {
		carport.setWidth(0);
		carport.setSternDimensions(new double[]{2.5, 20});

		int expectedLength = -5;
		assertEquals(expectedLength, carportService.calcRafterLength(carport));
	}

	@Test
	public void calcRafterLengthWidth1() {
		carport.setWidth(1);
		carport.setSternDimensions(new double[]{2.5, 20});

		int expectedLength = -4;
		assertEquals(expectedLength, carportService.calcRafterLength(carport));
	}

	// === calcSideSternLength() ===
	@Test
	public void calcSideSternLengthDepth0() {
		carport.setDepth(0);
		carport.setSternDimensions(new double[]{2.5, 20});

		int expectedLength = -2;
		assertEquals(expectedLength, carportService.calcSideSternLength(carport));
	}

	@Test
	public void calcSideSternLengthDepth1() {
		carport.setDepth(1);
		carport.setSternDimensions(new double[]{2.5, 20});

		int expectedLength = -1;
		assertEquals(expectedLength, carportService.calcSideSternLength(carport));
	}

	@Test
	public void calcSideSternLengthDepth720() {
		carport.setDepth(720);
		carport.setSternDimensions(new double[]{2.5, 20});

		int expectedLength = 718;
		assertEquals(expectedLength, carportService.calcSideSternLength(carport));
	}

	@Test
	public void calcRafterQuantityDepth700() {
		carport.setDepth(700);
		// Rafter thickness is 4.5 cm

		int expectedQuantity = 13;
	}

	// === Shed calcs ===

	@Test
	public void calcShedDepth530() throws DatabaseException {
		carport = new Carport(700, 600, 210);
		Shed shed = new Shed(250, (int) Math.ceil(carportService.calcShedDepth(carport)),191);
		carport.setShed(shed);

		double resultDepth = carport.getShedDepth();
		double expectedDepth = 530;

		assertEquals(expectedDepth, resultDepth);
	}

	@Test
	public void calcShedHeight191() throws DatabaseException {
		carport = new Carport(700, 600, 210);
		Shed shed = new Shed(250, 530,(int) Math.ceil(carportService.calcShedHeight(carport)));
		carport.setShed(shed);

		double resultHeight = carport.getShedHeight();
		double expectedHeight = 191;

		assertEquals(expectedHeight, resultHeight);
	}

	@Test
	public void calcNumberOfShedPosts2() throws DatabaseException {
		carport = new Carport(700, 600, 210);
		Shed shed = new Shed(250, 530, 191);
		carport.setShed(shed);

		double resultQuantity = carportService.calcNumberOfShedPosts(carport);
		double expectedQuantity = 2;

		assertEquals(expectedQuantity, resultQuantity);
	}

	@Test
	public void calcNumberOfShedPosts0() throws DatabaseException {
		carport = new Carport(700, 600, 210);
		Shed shed = new Shed(285, 530, 191);
		carport.setShed(shed);

		double resultQuantity = carportService.calcNumberOfShedPosts(carport);
		double expectedQuantity = 0;

		assertEquals(expectedQuantity, resultQuantity);
	}

	@Test
	public void calcNumberOfCladding174() throws DatabaseException {
		carport = new Carport(700, 600, 210);
		Shed shed = new Shed(250, 530, 191);
		carport.setShed(shed);

		double resultQuantity = carportService.calcNumberOfCladding(carport);
		double expectedQuantity = 208;

		assertEquals(expectedQuantity, resultQuantity);
	}
	*/

	@Test
	public void createCarportD700W600H210() throws DatabaseException {
		carport = carportService.createCarport(700, 600, 210);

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
	public void createCarportD1100W360H270() throws DatabaseException {
		carport = carportService.createCarport(1100, 360, 270);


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
	public void createCarportD720W1080H240() throws DatabaseException {
		carport = carportService.createCarport(720, 1080, 240);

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


	@AfterEach
	public void tearDown() {
	}
}