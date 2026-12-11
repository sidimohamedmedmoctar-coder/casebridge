package ma.emsi.casebridge.backend.repository;

import ma.emsi.casebridge.backend.entity.CabinetAvocat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CabinetAvocatRepository extends JpaRepository<CabinetAvocat, Long> {

    boolean existsByNomCabinetIgnoreCase(String nomCabinet);

    boolean existsByNomCabinetIgnoreCaseAndIdNot(String nomCabinet, Long id);

    List<CabinetAvocat> findAllByOrderByNomCabinetAsc();
}
