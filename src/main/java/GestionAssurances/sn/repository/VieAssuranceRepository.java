package GestionAssurances.sn.repository;

import GestionAssurances.sn.entity.AssuranceAuto;
import GestionAssurances.sn.entity.AssuranceHabitat;
import GestionAssurances.sn.entity.AssuranceVie;
import GestionAssurances.sn.entity.ContratStatut;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface VieAssuranceRepository extends JpaRepository<AssuranceVie, Long> {
        boolean existsByEmail(String email);
        long countByStatus(ContratStatut status);
    @Query("SELECT COALESCE(SUM(a.prime), 0) FROM AssuranceVie a")
    double sumPrimes();
    List<AssuranceVie> findByEmail(String email);
}
