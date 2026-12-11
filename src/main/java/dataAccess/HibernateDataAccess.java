package dataAccess;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.ResourceBundle;
import javax.imageio.ImageIO;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import configuration.UtilDate;
import domain.Sale;
import domain.Seller;
import domain.Comment;
import exceptions.MustBeLaterThanTodayException;
import exceptions.ParamNullException;
import exceptions.SaleAlreadyExistException;

public class HibernateDataAccess {
	private EntityManager db;
	private static final int baseSize = 160;
	private static final String basePath = "src/main/resources/images/";

	public HibernateDataAccess() {
		open();
		initializeDB();
		close();
	}

	public HibernateDataAccess(EntityManager db) {
		this.db = db;
	}

	public void open() {
		db = JPAUtil.getEntityManager();
		System.out.println("HibernateDataAccess opened");
	}

	public void close() {
		if (db != null && db.isOpen()) {
			db.close();
			System.out.println("HibernateDataAccess closed");
		}
	}

	public void initializeDB() {
		try {
			db.getTransaction().begin();

			//Soilik hasieratuko da datu basea hutsa baldin badago
			if (db.find(Seller.class, "seller1@gmail.com") == null) {
				Seller seller1 = new Seller("seller1@gmail.com", "Aitor Fernandez", "1234");
				Seller seller2 = new Seller("seller22@gmail.com", "Ane Gaztañaga", "1234");
				Seller seller3 = new Seller("seller3@gmail.com", "Test Seller", "1234");

				Date today = UtilDate.trim(new Date());

				seller1.addSale("futbol baloia", "oso polita, gutxi erabilita", 10, 2, today, null);
				seller1.addSale("salomon mendiko botak", "44 zenbakia, 3 ateraldi", 20, 2, today, null);
				seller1.addSale("samsung 42\" telebista", "berria, erabili gabe", 175, 1, today, null);

				seller2.addSale("imac 27", "7 urte, dena ondo dabil", 1, 200, today, null);
				seller2.addSale("iphone 17", "oso gutxi erabilita", 2, 400, today, null);
				seller2.addSale("orbea mendiko bizikleta", "29\" 10 urte, mantenua behar du", 3, 225, today, null);
				seller2.addSale("polar kilor erlojua", "Vantage M, ondo dago", 3, 30, today, null);

				seller3.addSale("sukaldeko mahaia", "1.8*0.8, 4 aulkiekin. Prezio finkoa", 3, 45, today, null);

				db.persist(seller1);
				db.persist(seller2);
				db.persist(seller3);

				System.out.println("MariaDB initialized with initial sellers and sales");
			}

			db.getTransaction().commit();
		} catch (Exception e) {
			if (db.getTransaction().isActive()) {
				db.getTransaction().rollback();
			}
			e.printStackTrace();
		}
	}

	public Sale createSale(String title, String description, int status, float price, Date pubDate, String sellerEmail,
			File file) throws ParamNullException, MustBeLaterThanTodayException, SaleAlreadyExistException {

		System.out.println(">> HibernateDataAccess: createSale => title=" + title + " seller=" + sellerEmail);
		if (title == null || description == null || pubDate == null || sellerEmail == null) {
			throw new ParamNullException(
					ResourceBundle.getBundle("Etiquetas").getString("DataAccess.ParamNullException"));
		}

		if (pubDate.before(UtilDate.trim(new Date()))) {
			throw new MustBeLaterThanTodayException(
					ResourceBundle.getBundle("Etiquetas").getString("DataAccess.ErrorSaleMustBeLaterThanToday"));
		}

		try {
			db.getTransaction().begin();

			Seller seller = db.find(Seller.class, sellerEmail);
			if (seller == null) {
				db.getTransaction().rollback();
				return null;
			}

			if (seller.doesSaleExists(title)) {
				db.getTransaction().rollback();
				throw new SaleAlreadyExistException(
						ResourceBundle.getBundle("Etiquetas").getString("DataAccess.SaleAlreadyExist"));
			}

			Sale sale = seller.addSale(title, description, status, price, pubDate, file);
			db.persist(sale);

			db.getTransaction().commit();
			System.out.println("Sale stored in MariaDB: " + sale);
			return sale;
		} catch (SaleAlreadyExistException e) {
			throw e;
		} catch (Exception e) {
			if (db.getTransaction().isActive()) {
				db.getTransaction().rollback();
			}
			e.printStackTrace();
			return null;
		}
	}

	public Seller login(String email, String password) {
		System.out.println(">> HibernateDataAccess: login => email=" + email);
		Seller res = null;
		try {
			db.getTransaction().begin();
			TypedQuery<Seller> query = db.createQuery("SELECT s FROM Seller s WHERE s.email = :email AND s.password = :password", Seller.class);
			query.setParameter("email", email);
			query.setParameter("password", password);
			res = query.getSingleResult();
			db.getTransaction().commit();
		} catch (jakarta.persistence.NoResultException e) {
			if (db.getTransaction().isActive()) {
				db.getTransaction().rollback();
			}
			res = null;
		} catch (Exception e) {
			if (db.getTransaction().isActive()) {
				db.getTransaction().rollback();
			}
			e.printStackTrace();
		}
		return res;
	}

	public Seller register(String email, String name, String password) {
		System.out.println(">> HibernateDataAccess: register => email=" + email);
		try {
			db.getTransaction().begin();
			if (db.find(Seller.class, email) != null) {
				db.getTransaction().rollback();
				return null;
			}
			Seller newSeller = new Seller(email, name, password);
			db.persist(newSeller);
			db.getTransaction().commit();
			return newSeller;
		} catch (Exception e) {
			if (db.getTransaction().isActive()) {
				db.getTransaction().rollback();
			}
			e.printStackTrace();
			return null;
		}
	}

	public List<Sale> getSales(String desc) {
		System.out.println(">> HibernateDataAccess: getSales => desc=" + desc);
		String filter = (desc == null) ? "" : desc;

		List<Sale> res = new ArrayList<Sale>();
		try {
			db.getTransaction().begin();
			TypedQuery<Sale> query = db.createQuery("SELECT s FROM Sale s WHERE s.title LIKE :desc", Sale.class);
			query.setParameter("desc", "%" + filter + "%");
			res = query.getResultList();
			db.getTransaction().commit();
		} catch (Exception e) {
			if (db.getTransaction().isActive()) {
				db.getTransaction().rollback();
			}
			e.printStackTrace();
		}
		return res;
	}

	public List<Sale> getPublishedSales(String desc, Date pubDate) {
		System.out.println(">> HibernateDataAccess: getPublishedSales => desc=" + desc);
		String filter = (desc == null) ? "" : desc;

		List<Sale> res = new ArrayList<Sale>();
		try {
			db.getTransaction().begin();
			TypedQuery<Sale> query = db
					.createQuery("SELECT s FROM Sale s WHERE s.title LIKE :desc AND s.pubDate <= :pubDate", Sale.class);
			query.setParameter("desc", "%" + filter + "%");
			query.setParameter("pubDate", pubDate);
			res = query.getResultList();
			db.getTransaction().commit();
		} catch (Exception e) {
			if (db.getTransaction().isActive()) {
				db.getTransaction().rollback();
			}
			e.printStackTrace();
		}
		return res;
	}
	
	public List<Sale> getSalesByStatus(int status){
		List<Sale> res = new ArrayList<Sale>();
		try {
			TypedQuery<Sale> query = db.createQuery("SELECT s FROM Sale s WHERE s.status = :status", Sale.class);
			query.setParameter("status", status);
			res = query.getResultList();
		} catch (Exception e) {
			if (db.getTransaction().isActive()) {
				db.getTransaction().rollback();
			}
			e.printStackTrace();
		}
		return res;
	}
	
	

	public Comment addComment(Integer saleNumber, String authorEmail, String text) {
		System.out.println(">> HibernateDataAccess: addComment => sale=" + saleNumber + ", author=" + authorEmail);
		try {
			db.getTransaction().begin();
			Sale sale = db.find(Sale.class, saleNumber);
			Seller author = db.find(Seller.class, authorEmail);
			if (sale == null || author == null) {
				db.getTransaction().rollback();
				return null;
			}
			Comment comment = new Comment(text, new Date(), author, sale);
			db.persist(comment);
			db.getTransaction().commit();
			return comment;
		} catch (Exception e) {
			if (db.getTransaction().isActive()) {
				db.getTransaction().rollback();
			}
			e.printStackTrace();
			return null;
		}
	}

	public List<Comment> getCommentsBySale(Integer saleNumber) {
		System.out.println(">> HibernateDataAccess: getCommentsBySale => sale=" + saleNumber);
		List<Comment> res = new ArrayList<>();
		try {
			db.getTransaction().begin();
			TypedQuery<Comment> query = db.createQuery("SELECT c FROM Comment c WHERE c.sale.saleNumber = :saleNumber ORDER BY c.createdAt ASC", Comment.class);
			query.setParameter("saleNumber", saleNumber);
			res = query.getResultList();
			db.getTransaction().commit();
		} catch (Exception e) {
			if (db.getTransaction().isActive()) {
				db.getTransaction().rollback();
			}
			e.printStackTrace();
		}
		return res;
	}

	public boolean deleteComment(Integer commentId, String requesterEmail) {
		System.out.println(">> HibernateDataAccess: deleteComment => id=" + commentId);
		try {
			db.getTransaction().begin();
			Comment comment = db.find(Comment.class, commentId);
			if (comment == null || comment.getAuthor() == null || !comment.getAuthor().getEmail().equals(requesterEmail)) {
				db.getTransaction().rollback();
				return false;
			}
			db.remove(comment);
			db.getTransaction().commit();
			return true;
		} catch (Exception e) {
			if (db.getTransaction().isActive()) {
				db.getTransaction().rollback();
			}
			e.printStackTrace();
			return false;
		}
	}

	public BufferedImage getFile(String fileName) {
		File file = new File(basePath + fileName);
		BufferedImage targetImg = null;
		try {
			targetImg = rescale(ImageIO.read(file));
		} catch (IOException ex) {
		}
		return targetImg;
	}

	public BufferedImage rescale(BufferedImage originalImage) {
		BufferedImage resizedImage = new BufferedImage(baseSize, baseSize, BufferedImage.TYPE_INT_RGB);
		Graphics2D g = resizedImage.createGraphics();
		g.drawImage(originalImage, 0, 0, baseSize, baseSize, null);
		g.dispose();
		return resizedImage;
	}
}