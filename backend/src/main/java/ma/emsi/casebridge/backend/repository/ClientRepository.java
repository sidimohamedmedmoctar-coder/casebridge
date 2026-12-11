package ma.emsi.casebridge.backend.repository;

import ma.emsi.casebridge.backend.entity.Client;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ClientRepository extends JpaRepository<Client, Long> {

    boolean existsByCinOuICE(String cinOuICE);

    boolean existsByCinOuICEAndIdNot(String cinOuICE, Long id);

    List<Client> findAllByOrderByNomRaisonSocialeAsc();
}
