package GestionAssurances.sn.repository;

import GestionAssurances.sn.entity.AssuranceAuto;
import GestionAssurances.sn.entity.AssuranceHabitat;
import GestionAssurances.sn.entity.ContratStatut;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface HabitatAssuranceRepository extends JpaRepository<AssuranceHabitat, Long> {
    boolean existsByEmail(String email);
    long countByStatus(ContratStatut status);
    @Query("SELECT COALESCE(SUM(a.prime), 0) FROM AssuranceHabitat a")
    double sumPrimes();
    List<AssuranceHabitat> findByEmail(String email);
}
