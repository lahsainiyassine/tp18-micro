package ma.projet.grpc.repositories;

import ma.projet.grpc.entities.Compte;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository Spring Data JPA pour l'accès aux comptes bancaires.
 */
public interface CompteRepository extends JpaRepository<Compte, String> {
}
