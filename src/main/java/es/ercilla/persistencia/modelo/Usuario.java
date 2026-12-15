package es.ercilla.persistencia.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "USUARIOS")
public class Usuario {
	@Id
	@Column(name = "EMAIL", length = 120, nullable = false)
	private String email;

	@Column(name="USUARIO", length = 80, nullable = false)
	private String usuario;

	@Column(name = "PASSWORD", length = 60, nullable = false)
	private String password;

	@Column(name = "ROL", length = 30, nullable = false)
	private String rol;

	@Column(name = "GOOGLE_ID", length = 255, unique = true)
	private String googleId;

	protected Usuario() {
	}

	public Usuario(String email, String usuario, String password, String rol) {
		super();
		this.email = email;
		this.usuario = usuario;
		this.password = password;
		this.rol = rol;
	}

	public String getEmail() { return email; }
	public void setEmail(String email) { this.email = email; }

	public String getUsuario() { return usuario; }
	public void setUsuario(String usuario) { this.usuario = usuario; }

	public String getGoogleId() { return googleId; }
	public void setGoogleId(String googleId) { this.googleId = googleId; }

	public String getPassword() { return password; }
	public void setPassword(String password) { this.password = password; }

	public String getRol() { return rol; }
	public void setRol(String rol) { this.rol = rol; }

}
