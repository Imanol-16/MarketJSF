package businessLogic;

import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Date;
import java.util.List;
import javax.imageio.ImageIO;
import dataAccess.HibernateDataAccess;
import domain.Comment;
import domain.Sale;
import domain.Seller;
import exceptions.MustBeLaterThanTodayException;
import exceptions.ParamNullException;
import exceptions.SaleAlreadyExistException;

public class BLFacadeImplementation implements BLFacade {
	private static final String basePath = "src/main/resources/images/";
	private HibernateDataAccess dbManager;

	public BLFacadeImplementation() {
		System.out.println("Creating BLFacadeImplementation instance with HibernateDataAccess");
		dbManager = new HibernateDataAccess();
	}

	public BLFacadeImplementation(HibernateDataAccess da) {
		System.out.println("Creating BLFacadeImplementation instance with HibernateDataAccess parameter");
		dbManager = da;
	}

	@Override
	public Sale createSale(String title, String description, int status, float price, Date pubDate, String sellerEmail,
			File file) throws ParamNullException, MustBeLaterThanTodayException, SaleAlreadyExistException {
		dbManager.open();
		Sale product = dbManager.createSale(title, description, status, price, pubDate, sellerEmail, file);
		dbManager.close();
		return product;
	}

	@Override
	public List<Sale> getSales(String desc) {
		dbManager.open();
		List<Sale> sales = dbManager.getSales(desc);
		dbManager.close();
		return sales;
	}

	@Override
	public Seller login(String email, String password) {
		dbManager.open();
		Seller seller = dbManager.login(email, password);
		dbManager.close();
		return seller;
	}

	@Override
	public Seller register(String email, String name, String password) {
		dbManager.open();
		Seller seller = dbManager.register(email, name, password);
		dbManager.close();
		return seller;
	}

	@Override
	public List<Sale> getPublishedSales(String desc, Date pubDate) {
		dbManager.open();
		List<Sale> sales = dbManager.getPublishedSales(desc, pubDate);
		dbManager.close();
		return sales;
	}
	
	@Override
	public List<Sale> getSalesByStatus(int status){
		dbManager.open();
		List<Sale> sales = dbManager.getSalesByStatus(status);
		dbManager.close();
		return sales;
	}

	public BufferedImage getFile(String fileName) {
		return dbManager.getFile(fileName);
	}

	@Override
	public void initializeBD() {
		dbManager.open();
		dbManager.initializeDB();
		dbManager.close();
	}

	@Override
	public Comment addComment(Integer saleNumber, String authorEmail, String text) {
		dbManager.open();
		Comment comment = dbManager.addComment(saleNumber, authorEmail, text);
		dbManager.close();
		return comment;
	}

	@Override
	public List<Comment> getCommentsBySale(Integer saleNumber) {
		dbManager.open();
		List<Comment> comments = dbManager.getCommentsBySale(saleNumber);
		dbManager.close();
		return comments;
	}

	@Override
	public boolean deleteComment(Integer commentId, String requesterEmail) {
		dbManager.open();
		boolean deleted = dbManager.deleteComment(commentId, requesterEmail);
		dbManager.close();
		return deleted;
	}

	@Override
	public Image downloadImage(String imageName) {
		File image = new File(basePath + imageName);
		try {
			return ImageIO.read(image);
		} catch (IOException e) {
			e.printStackTrace();
		}
		return null;
	}
}