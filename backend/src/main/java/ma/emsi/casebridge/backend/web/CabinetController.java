package ma.emsi.casebridge.backend.web;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import ma.emsi.casebridge.backend.dto.CabinetRequest;
import ma.emsi.casebridge.backend.dto.CabinetResponse;
import ma.emsi.casebridge.backend.service.CabinetService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** US-16 : gestion des cabinets d'avocats (Administrateur). */
@RestController
@RequestMapping("/api/cabinets")
@RequiredArgsConstructor
public class CabinetController {

    private final CabinetService cabinetService;

    @GetMapping
    public List<CabinetResponse> lister() {
        return cabinetService.lister();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CabinetResponse creer(@Valid @RequestBody CabinetRequest requete) {
        return cabinetService.creer(requete);
    }

    @PutMapping("/{id}")
    public CabinetResponse modifier(@PathVariable("id") Long id, @Valid @RequestBody CabinetRequest requete) {
        return cabinetService.modifier(id, requete);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable("id") Long id) {
        cabinetService.supprimer(id);
    }
}
