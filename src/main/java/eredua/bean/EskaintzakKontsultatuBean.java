package eredua.bean;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import businessLogic.BLFacade;
import domain.Comment;
import domain.Sale;

@Named("eskaintzakKontsultatu")
@SessionScoped
public class EskaintzakKontsultatuBean implements Serializable {
	private static final long serialVersionUID = 1L;

	private String bilaketaTestua;
	private List<Sale> eskaintzak;
	private Sale aukeratutakoEskaintza;

	private String iruzkinBerria;
	private List<Comment> iruzkinak;

	@Inject
	private LoginBean loginBean;
	private String jatorria = "eskaintzakKontsultatu";

	public EskaintzakKontsultatuBean() {
	}

	public String getBilaketaTestua() {
		return bilaketaTestua;
	}

	public void setBilaketaTestua(String bilaketaTestua) {
		this.bilaketaTestua = bilaketaTestua;
	}

	public List<Sale> getEskaintzak() {
		return eskaintzak;
	}

	public void setEskaintzak(List<Sale> eskaintzak) {
		this.eskaintzak = eskaintzak;
	}

	public Sale getAukeratutakoEskaintza() {
		return aukeratutakoEskaintza;
	}

	public void setAukeratutakoEskaintza(Sale aukeratutakoEskaintza) {
		this.aukeratutakoEskaintza = aukeratutakoEskaintza;
	}

	public String getIruzkinBerria() {
		return iruzkinBerria;
	}

	public void setIruzkinBerria(String iruzkinBerria) {
		this.iruzkinBerria = iruzkinBerria;
	}

	public List<Comment> getIruzkinak() {
		if (iruzkinak == null && aukeratutakoEskaintza != null) {
			kargatuIruzkinak();
		}
		return iruzkinak;
	}

	public void setIruzkinak(List<Comment> iruzkinak) {
		this.iruzkinak = iruzkinak;
	}

	public String bilatu() {
		try {
			this.aukeratutakoEskaintza = null;
			BLFacade facadeBL = FacadeBean.getBusinessLogic();
			eskaintzak = facadeBL.getSales(bilaketaTestua);

			if (eskaintzak == null || eskaintzak.isEmpty()) {
				FacesContext.getCurrentInstance().addMessage(null, new FacesMessage("Ez da eskaintzarik aurkitu"));
			}
		} catch (Exception e) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage("Errorea eskaintzak bilatzean: " + e.getMessage()));
		}
		return null;
	}

	public String ikusi(Sale eskaintza) {
		this.jatorria = "eskaintzakKontsultatu";
		this.aukeratutakoEskaintza = eskaintza;
		this.iruzkinBerria = "";
		kargatuIruzkinak();
		return "ikusi";
	}

	public String ikusiEgoeratik(Sale eskaintza) {
		ikusi(eskaintza);
		this.jatorria = "egoerazBilatu";
		return "ikusi";
	}

	public String itxi() {
		return this.jatorria;
	}

	private void kargatuIruzkinak() {
		if (aukeratutakoEskaintza != null) {
			this.iruzkinak = FacadeBean.getBusinessLogic().getCommentsBySale(aukeratutakoEskaintza.getSaleNumber());
		} else {
			this.iruzkinak = new ArrayList<>();
		}
	}

	public String gehituIruzkina() {
		if (loginBean == null || !loginBean.isLogeatuta()) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage("Saioa hasi behar duzu iruzkin bat idazteko."));
			return null;
		}
		if (iruzkinBerria == null || iruzkinBerria.isBlank()) {
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage("Errorea: idatzi iruzkinaren testua."));
			return null;
		}

		BLFacade facadeBL = FacadeBean.getBusinessLogic();
		Comment sortua = facadeBL.addComment(aukeratutakoEskaintza.getSaleNumber(),
				loginBean.getUnekoSaltzailea().getEmail(), iruzkinBerria.trim());

		if (sortua != null) {
			this.iruzkinBerria = "";
			kargatuIruzkinak();
		} else {
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage("Ezin izan da iruzkina gorde."));
		}
		return null;
	}

	public String ezabatuIruzkina(Comment iruzkina) {
		if (loginBean == null || !loginBean.isLogeatuta() || iruzkina == null) {
			return null;
		}

		BLFacade facadeBL = FacadeBean.getBusinessLogic();
		boolean ezabatuta = facadeBL.deleteComment(iruzkina.getId(), loginBean.getUnekoSaltzailea().getEmail());

		if (ezabatuta) {
			kargatuIruzkinak();
		} else {
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage("Ezin izan da iruzkina ezabatu."));
		}
		return null;
	}

	public String getEgoeraTestua() {
		if (aukeratutakoEskaintza == null) {
			return "";
		}
		switch (aukeratutakoEskaintza.getStatus()) {
		case 0:
			return "Berria";
		case 1:
			return "Oso ona";
		case 2:
			return "Ona";
		case 3:
			return "Nahikoa";
		case 4:
			return "Hondatuta";
		default:
			return String.valueOf(aukeratutakoEskaintza.getStatus());
		}
	}

	public String getIrudiaBase64() {
		if (aukeratutakoEskaintza == null || aukeratutakoEskaintza.getFile() == null) {
			return "";
		}
		try {
			java.io.File fitxategia = new java.io.File("src/main/resources/images", aukeratutakoEskaintza.getFile());
			if (!fitxategia.exists()) {
				fitxategia = new java.io.File("src/main/resources", aukeratutakoEskaintza.getFile());
			}
			if (fitxategia.exists()) {
				byte[] bytes = java.nio.file.Files.readAllBytes(fitxategia.toPath());
				String base64 = java.util.Base64.getEncoder().encodeToString(bytes);
				return "data:image/png;base64," + base64;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return "";
	}
}