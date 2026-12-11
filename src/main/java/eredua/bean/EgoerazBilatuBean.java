package eredua.bean;

import java.io.Serializable;
import java.util.List;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import businessLogic.BLFacade;
import domain.Sale;

@Named("egoerazBilatu")
@SessionScoped
public class EgoerazBilatuBean implements Serializable {
	private static final long serialVersionUID = 1L;

	private int egoera;
	private List<Sale> eskaintzak;

	public EgoerazBilatuBean() {
	}

	public int getEgoera() {
		return egoera;
	}

	public void setEgoera(int egoera) {
		this.egoera = egoera;
	}

	public List<Sale> getEskaintzak() {
		return eskaintzak;
	}

	public void setEskaintzak(List<Sale> eskaintzak) {
		this.eskaintzak = eskaintzak;
	}

	public String bilatu() {
		try {
			BLFacade facadeBL = FacadeBean.getBusinessLogic();
			eskaintzak = facadeBL.getSalesByStatus(egoera);

			if (eskaintzak == null || eskaintzak.isEmpty()) {
				FacesContext.getCurrentInstance().addMessage(null, new FacesMessage("Ez da eskaintzarik aurkitu"));
			}
		} catch (Exception e) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage("Errorea eskaintzak bilatzean: " + e.getMessage()));
		}
		return null;
	}
}