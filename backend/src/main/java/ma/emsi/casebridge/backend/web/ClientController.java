package ma.emsi.casebridge.backend.web;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import ma.emsi.casebridge.backend.dto.ClientRequest;
import ma.emsi.casebridge.backend.dto.ClientResponse;
import ma.emsi.casebridge.backend.service.ClientService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** US-03 : fiches clients (Agent de recouvrement). */
@RestController
@RequestMapping("/api/clients")
@RequiredArgsConstructor
public class ClientController {

    private final ClientService clientService;

    @GetMapping
    public List<ClientResponse> lister() {
        return clientService.lister();
    }

    @GetMapping("/{id}")
    public ClientResponse obtenir(@PathVariable("id") Long id) {
        return clientService.obtenir(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClientResponse creer(@Valid @RequestBody ClientRequest requete) {
        return clientService.creer(requete);
    }

    @PutMapping("/{id}")
    public ClientResponse modifier(@PathVariable("id") Long id, @Valid @RequestBody ClientRequest requete) {
        return clientService.modifier(id, requete);
    }
}
