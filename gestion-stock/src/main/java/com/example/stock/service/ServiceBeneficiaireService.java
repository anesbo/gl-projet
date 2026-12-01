package com.example.stock.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.stock.entity.ServiceBeneficiaire;
import com.example.stock.exception.MetierException;
import com.example.stock.exception.RessourceIntrouvableException;
import com.example.stock.repository.BonSortieRepository;
import com.example.stock.repository.ServiceBeneficiaireRepository;

@Service
@Transactional(readOnly = true)
public class ServiceBeneficiaireService {

    private final ServiceBeneficiaireRepository serviceRepository;
    private final BonSortieRepository bonSortieRepository;

    public ServiceBeneficiaireService(
            ServiceBeneficiaireRepository serviceRepository,
            BonSortieRepository bonSortieRepository) {
        this.serviceRepository = serviceRepository;
        this.bonSortieRepository = bonSortieRepository;
    }

    public List<ServiceBeneficiaire> listerTous() {
        return serviceRepository.findAllByOrderByNomAsc();
    }

    public ServiceBeneficiaire trouverParId(Long id) {
        return serviceRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Service bénéficiaire introuvable (id=" + id + ")."));
    }

    @Transactional
    public ServiceBeneficiaire ajouter(ServiceBeneficiaire service) {
        String nomNettoye = service.getNom().trim();
        service.setNom(nomNettoye);
        if (serviceRepository.existsByNomIgnoreCase(nomNettoye)) {
            throw new MetierException("Un service portant le nom « " + nomNettoye + " » existe déjà.");
        }
        return serviceRepository.save(service);
    }

    @Transactional
    public ServiceBeneficiaire modifier(Long id, ServiceBeneficiaire donnees) {
        ServiceBeneficiaire existant = trouverParId(id);
        String nomNettoye = donnees.getNom().trim();
        if (serviceRepository.existsByNomIgnoreCaseAndIdNot(nomNettoye, id)) {
            throw new MetierException("Un autre service porte déjà le nom « " + nomNettoye + " ».");
        }
        existant.setNom(nomNettoye);
        existant.setResponsable(donnees.getResponsable().trim());
        existant.setTelephone(donnees.getTelephone());
        return serviceRepository.save(existant);
    }

    @Transactional
    public void supprimer(Long id) {
        ServiceBeneficiaire existant = trouverParId(id);
        if (bonSortieRepository.existsByServiceBeneficiaireId(id)) {
            throw new MetierException(
                    "Impossible de supprimer le service « " + existant.getNom()
                            + " » : il est associé à au moins un bon de sortie.");
        }
        serviceRepository.delete(existant);
    }
}
