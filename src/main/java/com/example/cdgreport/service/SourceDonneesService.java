package com.example.cdgreport.service;

import com.example.cdgreport.entity.SourceDonnees;
import com.example.cdgreport.repository.SourceDonneesRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SourceDonneesService {

    private final SourceDonneesRepository sourceDonneesRepository;

    public SourceDonneesService(SourceDonneesRepository sourceDonneesRepository){
        this.sourceDonneesRepository = sourceDonneesRepository;
    }

    //retourne toutes les sources de données triées par nom
    @Transactional(readOnly = true)//lecture seule
    public List<SourceDonnees> trouverToutesLesSources(){
        return sourceDonneesRepository.findAllByOrderByNomSourceAsc();
    }
}
