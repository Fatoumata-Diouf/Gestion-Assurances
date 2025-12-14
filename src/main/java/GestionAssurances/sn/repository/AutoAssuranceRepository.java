package GestionAssurances.sn.repository;

import GestionAssurances.sn.entity.AssuranceAuto;
import GestionAssurances.sn.entity.ContratStatut;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface AutoAssuranceRepository extends JpaRepository<AssuranceAuto, Long> {
    boolean existsByEmail(String email);
    long countByStatus(ContratStatut status);
    @Query("SELECT COALESCE(SUM(a.prime), 0) FROM AssuranceAuto a")
    double sumPrimes();
    

}
