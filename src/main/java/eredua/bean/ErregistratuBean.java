package eredua.bean;

import java.io.Serializable;
import domain.Seller;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named("erregistratuBean")
@RequestScoped
public class ErregistratuBean implements Serializable {
	private static final long serialVersionUID = 1L;

	private String name;
	private String email;
	private String password;

	@Inject
	private LoginBean loginBean;

	public String erregistratu() {
		if (name == null || name.isBlank() || email == null || email.isBlank() || password == null
				|| password.isBlank()) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Errorea: bete eremu guztiak.", null));
			return null;
		}

		Seller seller = FacadeBean.getBusinessLogic().register(email.trim(), name.trim(), password);
		if (seller != null) {
			loginBean.setUnekoSaltzailea(seller);
			return "ok";
		} else {
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
					"Errorea: email hori jada erregistratuta dago.", null));
			return null;
		}
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}
}