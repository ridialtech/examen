package org.example.service.impl;

import org.example.model.Paiement;
import org.example.model.Contrat;
import org.example.repository.PaiementRepository;
import org.example.service.PaiementService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.io.ByteArrayOutputStream;

import com.itextpdf.text.Document;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfWriter;

@Service
public class PaiementServiceImpl implements PaiementService {
    private final PaiementRepository repository;

    public PaiementServiceImpl(PaiementRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<Paiement> findAll() {
        return repository.findAll();
    }

    @Override
    public Paiement findById(Long id) {
        return repository.findById(id).orElse(null);
    }

    @Override
    public List<Paiement> findByContratIn(List<Contrat> contrats) {
        return repository.findByContratIn(contrats);
    }

    @Override
    public List<Paiement> findByContrat(Contrat contrat) {
        return repository.findByContrat(contrat);
    }

    @Override
    public Paiement save(Paiement paiement) {
        return repository.save(paiement);
    }

    @Override
    public void delete(Long id) {
        repository.deleteById(id);
    }

    @Override
    public byte[] generateReceipt(Long paiementId) {
        Paiement paiement = findById(paiementId);
        if (paiement == null) {
            return null;
        }
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            Document document = new Document();
            PdfWriter.getInstance(document, out);
            document.open();
            document.add(new Paragraph("Reçu de paiement"));
            document.add(new Paragraph("Date : " + paiement.getDatePaiement()));
            document.add(new Paragraph("Montant : " + paiement.getMontant()));
            document.add(new Paragraph("Statut : " + paiement.getStatut()));
            document.close();
            return out.toByteArray();
        } catch (Exception e) {
            return null;
        }
    }

}
