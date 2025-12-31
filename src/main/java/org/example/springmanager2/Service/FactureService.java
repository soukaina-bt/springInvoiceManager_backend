package org.example.springmanager2.Service;

import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import org.example.springmanager2.Entity.*;
import org.example.springmanager2.Entity.Enums.Etat;
import org.example.springmanager2.Entity.Enums.ROLES;
import org.example.springmanager2.Repository.ClientRepo;
import org.example.springmanager2.Repository.ComptableRepo;
import org.example.springmanager2.Repository.FactureRepo;
import org.example.springmanager2.Repository.ProduitRepo;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import jakarta.transaction.Transactional;

import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class FactureService {

    private final FactureRepo factureRepository;
    private final ProduitRepo produitRepository;
    private final ClientRepo clientRepository;
    private final ComptableRepo comptableRepository;

    // ============================================
    // INFOS ENTREPRISE FIXES
    // ============================================
    private static final String COMPANY_NAME = "BASE";
    private static final String COMPANY_EMAIL = "group9@gmail.com";
    private static final String COMPANY_PHONE = "0666666666";
    private static final String COMPANY_ADDRESS = "ENSA El Jadida, El Jadida, Maroc";

    public FactureService(FactureRepo factureRepository,
                          ProduitRepo produitRepository,
                          ClientRepo clientRepository,
                          ComptableRepo comptableRepository) {
        this.factureRepository = factureRepository;
        this.produitRepository = produitRepository;
        this.clientRepository = clientRepository;
        this.comptableRepository = comptableRepository;
    }

    public Facture creerFactureClient(String code, List<LigneFacture> produitsIdsQuantites) {
        Client client = clientRepository.findByClientCode(code);
        return creerFacture(client, produitsIdsQuantites);
    }

    public List<Facture> findByTypeFacture(ROLES typeFacture) {
        return factureRepository.findByTypeFacture(typeFacture);
    }


    public Facture creerFactureComptable(String code,List<LigneFacture> produitsIdsQuantites) {
        Comptable comptable = comptableRepository.findByComptableCode(code);
        return creerFacture(comptable, produitsIdsQuantites);
    }
    @Transactional
    private Facture creerFacture(Personne personne, List<LigneFacture> lignes) {

        if (personne == null) {
            throw new IllegalArgumentException("Personne invalide");
        }

        Facture facture = new Facture();

        switch (personne) {
            case Client c -> {
                facture.setTypeFacture(ROLES.CLIENT);
                facture.setCode(c.getClientCode());
            }
            case Comptable c -> {
                facture.setTypeFacture(ROLES.COMPTABLE);
                facture.setCode(c.getComptableCode());
            }
            default -> throw new IllegalArgumentException("Personne invalide");
        }

        facture.setEtat(Etat.ATTENTE);

        // 🔥 VERY IMPORTANT
        for (LigneFacture ligne : lignes) {
            ligne.setFacture(facture);
        }

        facture.setProduitCommandes(lignes);

        double total = lignes.stream()
                .mapToDouble(l -> l.getQuantiteCommandes() * l.getProduit().getPrixUnitaire())
                .sum();

        facture.setPrixFacture(total);

        return factureRepository.save(facture);
    }


    public List<Facture> getFacturesClient(String codeClient) {

        return factureRepository.findByCodeAndTypeFacture(codeClient, ROLES.CLIENT);
    }

    public List<Facture> getFacturesComptable(String codeComptable) {
        return factureRepository.findByCodeAndTypeFacture(codeComptable, ROLES.COMPTABLE);
    }
    public List<Facture> findByCodeAndTypeFacture(String code, ROLES typeFacture)
    {
        return factureRepository.findByCodeAndTypeFacture(code,typeFacture);
    }

    // ============================================
    // GÉNÉRATION PDF AVEC JASPER REPORTS
    // ============================================
    public byte[] genererPDF(Facture facture) throws Exception {
        // Charger le template JRXML
        Resource resource = new ClassPathResource("facture_template.jrxml");
        InputStream jrxmlStream = resource.getInputStream();

        // Compiler le rapport
        JasperReport jasperReport = JasperCompileManager.compileReport(jrxmlStream);

        // Préparer les données pour le tableau des produits
        List<Map<String, Object>> produitsData = facture.getProduitCommandes().stream()
                .map(ligne -> {
                    Map<String, Object> data = new HashMap<>();
                    data.put("product_id", ligne.getProduit().getIdProduit());
                    data.put("product_name", ligne.getProduit().getName());
                    data.put("amount", ligne.getQuantiteCommandes());
                    data.put("unit_price", ligne.getProduit().getPrixUnitaire());
                    data.put("line_total", ligne.getQuantiteCommandes() * ligne.getProduit().getPrixUnitaire());
                    return data;
                })
                .collect(Collectors.toList());

        // Créer une source de données Bean
        JRDataSource dataSource = new JRBeanCollectionDataSource(produitsData);

        // Paramètres pour le rapport
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("companyName", COMPANY_NAME);
        parameters.put("companyAddress", COMPANY_ADDRESS);
        parameters.put("companyPhone", COMPANY_PHONE);
        parameters.put("companyEmail", COMPANY_EMAIL);
        parameters.put("invoiceNumber", "FAC-" + facture.getIdFacture());
        parameters.put("invoiceDate", new SimpleDateFormat("dd/MM/yyyy").format(facture.getCreatedAt()));
        parameters.put("clientCode", facture.getCode());
        parameters.put("invoiceType", facture.getTypeFacture().toString());
        parameters.put("totalAmount", facture.getPrixFacture());

        // Remplir le rapport avec les données
        JasperPrint jasperPrint = JasperFillManager.fillReport(
                jasperReport,
                parameters,
                dataSource
        );

        // Exporter en PDF
        return JasperExportManager.exportReportToPdf(jasperPrint);
    }

    // Méthode pour sauvegarder le PDF dans un fichier
    public void genererEtSauvegarderPDF(Facture facture, String cheminFichier) throws Exception {
        byte[] pdfBytes = genererPDF(facture);
        java.nio.file.Files.write(
                java.nio.file.Paths.get(cheminFichier),
                pdfBytes
        );
    }
    public Facture findById(Integer idFacture)
    {
        return factureRepository.findById(idFacture).orElse(null);
    }

}