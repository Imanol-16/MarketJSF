package eredua.bean;

import java.io.Serializable;
import domain.Seller;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;

@Named("loginBean")
@SessionScoped
public class LoginBean implements Serializable {
	private static final long serialVersionUID = 1L;

	private String email;
	private String password;
	private Seller unekoSaltzailea;

	public String saioaHasi() {
		if (email == null || email.isBlank() || password == null || password.isBlank()) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Errorea: bete eremu guztiak.", null));
			return null;
		}

		Seller seller = FacadeBean.getBusinessLogic().login(email.trim(), password);
		if (seller != null) {
			this.unekoSaltzailea = seller;
			this.password = null;
			return "ok";
		} else {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Errorea: emaila edo pasahitza okerra da.", null));
			return null;
		}
	}

	public String saioaItxi() {
		this.unekoSaltzailea = null;
		this.email = null;
		this.password = null;
		return null;
	}

	public boolean isLogeatuta() {
		return unekoSaltzailea != null;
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

	public Seller getUnekoSaltzailea() {
		return unekoSaltzailea;
	}

	public void setUnekoSaltzailea(Seller unekoSaltzailea) {
		this.unekoSaltzailea = unekoSaltzailea;
	}
}