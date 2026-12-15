package es.ercilla.persistencia.dao;

import java.util.UUID;

import org.mindrot.jbcrypt.BCrypt;

import es.ercilla.persistencia.modelo.Usuario;
import es.ercilla.util.JpaUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

public class UsuarioDAO {

	public Usuario buscarOCrearGoogle(String googleId, String email, String nombreUsuario) {
		EntityManager em = JpaUtil.getEntityManager();
		EntityTransaction transaction = em.getTransaction();
		String emailNormalizado = email.trim().toLowerCase();

		try {
			transaction.begin();

			Usuario usuario = em.createQuery(
							"SELECT u FROM Usuario u WHERE u.googleId = :googleId",
							Usuario.class)
					.setParameter("googleId", googleId)
					.getResultList()
					.stream()
					.findFirst()
					.orElse(null);

			if (usuario == null) {
				// Evitar apropiarse de una cuenta local existente con ese mismo email
				if (em.find(Usuario.class, emailNormalizado) != null) {
					transaction.commit();
					return null;
				}

				String password = BCrypt.hashpw(
						UUID.randomUUID().toString(),
						BCrypt.gensalt(12));

				String nombreFinal = (nombreUsuario != null && !nombreUsuario.isBlank())
						? nombreUsuario.trim()
						: emailNormalizado.split("@")[0];

				usuario = new Usuario(emailNormalizado, nombreFinal, password, "PENDIENTE");
				usuario.setGoogleId(googleId);

				em.persist(usuario);
			}

			transaction.commit();
			return usuario;

		} catch (Exception e) {
			if (transaction.isActive()) {
				transaction.rollback();
			}
			throw e;
		} finally {
			em.close();
		}
	}

	public Usuario buscar(String email) {
		EntityManager entityManager = JpaUtil.getEntityManager();
		EntityTransaction transaction = entityManager.getTransaction();
		Usuario usuario = null;
		try {
			transaction.begin();
			usuario = entityManager.find(Usuario.class, email.trim().toLowerCase());
			transaction.commit();
		} catch (Exception e) {
			if (transaction.isActive()) {
				transaction.rollback();
			}
			e.printStackTrace();
		} finally {
			entityManager.close();
		}
		return usuario;
	}

	public Usuario registrar(String email, String nombreUsuario, String passwordPlana, String rol) {
		EntityManager em = JpaUtil.getEntityManager();
		EntityTransaction transaction = em.getTransaction();
		String emailNormalizado = email.trim().toLowerCase();

		try {
			transaction.begin();

			if (em.find(Usuario.class, emailNormalizado) != null) {
				transaction.commit();
				return null;
			}

			String hash = BCrypt.hashpw(passwordPlana, BCrypt.gensalt(12));
			Usuario nuevo = new Usuario(emailNormalizado, nombreUsuario.trim(), hash, rol);
			em.persist(nuevo);

			transaction.commit();
			return nuevo;
		} catch (Exception e) {
			if (transaction.isActive()) {
				transaction.rollback();
			}
			throw e;
		} finally {
			em.close();
		}
	}

	public void crearAdmin(String adminPassword) {
		EntityManager entityManager = JpaUtil.getEntityManager();
		EntityTransaction transaction = entityManager.getTransaction();
		try {
			transaction.begin();
			long total = entityManager.createQuery("SELECT COUNT(u) FROM Usuario u", Long.class)
					.getSingleResult();
			if (total == 0) {
				entityManager.persist(new Usuario(
						"admin@eventplace.es",
						"admin",
						BCrypt.hashpw(adminPassword, BCrypt.gensalt(12)),
						"ADMIN"));
			}
			transaction.commit();
		} catch (Exception e) {
			if (transaction.isActive()) {
				transaction.rollback();
			}
			e.printStackTrace();
		} finally {
			entityManager.close();
		}
	}

	public Usuario actualizarPerfil(String email, String nuevoNombre, String nuevoRol) {
		EntityManager em = JpaUtil.getEntityManager();
		EntityTransaction transaction = em.getTransaction();
		String emailNormalizado = email.trim().toLowerCase();

		try {
			transaction.begin();

			Usuario usuario = em.find(Usuario.class, emailNormalizado);
			if (usuario != null) {
				usuario.setUsuario(nuevoNombre.trim());
				usuario.setRol(nuevoRol);
				// JPA sincroniza los cambios automáticamente al hacer commit
			}

			transaction.commit();
			return usuario;

		} catch (Exception e) {
			if (transaction.isActive()) {
				transaction.rollback();
			}
			throw e;
		} finally {
			em.close();
		}
	}

}