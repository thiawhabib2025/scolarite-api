package sn.edu.ept.milia.ScolariteApi.init;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import sn.edu.ept.milia.ScolariteApi.entities.Etudiant;
import sn.edu.ept.milia.ScolariteApi.entities.Genre;
import sn.edu.ept.milia.ScolariteApi.repositories.EtudiantRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Slf4j
@Order(4)
@Profile({"dev", "test"})
@RequiredArgsConstructor
@Component
public class InitEtudiant implements CommandLineRunner {
    @Value("${tests.nbEtudiants}")
    private Integer nbEtudiantsToCreate;
    @Value("${tests.tauxHomme}")
    private Double tauxHomme;
    @Value("${tests.taux_sn}")
    private Double tauxSN;


    private final EtudiantRepository etudiantRepository;

    @Override
    public void run(String... args) throws Exception {
        log.debug("Début initialisation des étudiants");

        long nbEtudiants=etudiantRepository.count();
        log.info("le nombre d'etudiants en base est : {}", nbEtudiants);
        if(nbEtudiants==0) {
            log.warn("Pas d'étudiant en base de données");
            log.warn("Début creation automatique de {} étudiants",nbEtudiantsToCreate);
            for (int i = 0; i < nbEtudiantsToCreate; i++) {
                Etudiant e=generateEtudiant();
                etudiantRepository.save(e);
                log.info("etudiant genere : {}",e);
            }
        }else{
            log.warn("Il existe deja des etudiant en base, pas d'initialisation");
        }
    }

    private Etudiant generateEtudiant() {
        log.debug("Creation aleatoire d'un etudiant");
        Etudiant e = new Etudiant();
        String[] nomsTab;
        String[] prenomsTab;
        Genre genre;
        if(Math.random()<tauxSN){
            e.setIsSenegalais(true);
            nomsTab=DataGenUtils.NOMS_SN;
            if(Math.random()<tauxHomme){
                prenomsTab=DataGenUtils.PRENOMS_H_SN;
                genre=Genre.MASCULIN;
            }else{
                prenomsTab=DataGenUtils.PRENOMS_F_SN;
                genre=Genre.FEMININ;
            }
        }else{
            e.setIsSenegalais(false);
            nomsTab=DataGenUtils.NOMS_AFR;
            if(Math.random()<tauxHomme){
                prenomsTab=DataGenUtils.PRENOMS_H_AFR;
                genre=Genre.MASCULIN;
            }else{
                prenomsTab=DataGenUtils.PRENOMS_F_AFR;
                genre=Genre.FEMININ;
            }
        }
        String prenom=randomValue(prenomsTab);
        e.setPrenom(prenom);
        String nom = randomValue(nomsTab);
        e.setNom(nom);
        e.setGenre(genre);
        e.setDateNaissance(genererDateNaissance());
        e.setEmail(genererEmail(nom,prenom));
        e.setMotDePasse(genererMotDePasse());
        return e;
    }

    private String randomValue(String[] tab){
        Random random=new Random();
        int pos=random.nextInt(tab.length);
        return tab[pos];
    }

    private LocalDate genererDateNaissance() {
        Random random= new Random();

        LocalDate aujourdHui = LocalDate.now();

        LocalDate dateDebut = aujourdHui.minusYears(35).plusDays(1);
        LocalDate dateFin = aujourdHui.minusYears(22);

        long min = dateDebut.toEpochDay();
        long max = dateFin.toEpochDay();

        long jourAleatoire = min + random.nextLong(max - min + 1);

        return LocalDate.ofEpochDay(jourAleatoire);
    }

    private List<String> emails = new ArrayList<>();

    private String genererEmail(String nom, String prenom) {
        String champs1 = prenom.substring(0, 1) + nom;
        champs1 = champs1.replaceAll("\\s+", "").toLowerCase();
        String email = champs1 + "@ept.edu.sn";
        int i = 1;
        while (emails.contains(email)) {
            email = champs1 + i + "@ept.edu.sn";
            i++;
        }
        emails.add(email);
        return email;
    }

    private String genererMotDePasse() {
        String password = "";
        String caracteres = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";

        for (int i = 0; i < 5; i++) {
            int index = (int) (Math.random() * caracteres.length());
            password += caracteres.charAt(index);
        }

        return password;
    }
}
