package com.facturation.service;

import com.facturation.model.Facture;
import com.facturation.model.LigneFacture;

import java.awt.*;
import java.awt.print.*;

public class ImprimanteService implements Printable {

    private Facture facture;
    private String nomBoutique;

    public ImprimanteService(Facture facture, String nomBoutique) {
        this.facture = facture;
        this.nomBoutique = nomBoutique;
    }

    // methode principale a appeler pour imprimer
    public void imprimer() {
        PrinterJob job = PrinterJob.getPrinterJob();
        job.setPrintable(this);

        // on lance directement sans boite de dialogue
        try {
            job.print();
        } catch (PrinterException e) {
            System.out.println("Erreur impression : " + e.getMessage());
        }
    }

    // cette methode est appelee automatiquement par l'imprimante
    // elle dessine le contenu du recu page par page
    @Override
    public int print(Graphics graphics, PageFormat pageFormat, int pageIndex)
            throws PrinterException {

        // on n'a qu'une seule page
        if (pageIndex > 0) {
            return NO_SUCH_PAGE;
        }

        Graphics2D g = (Graphics2D) graphics;

        // se positionner dans la zone imprimable
        g.translate(pageFormat.getImageableX(), pageFormat.getImageableY());

        int largeur = (int) pageFormat.getImageableWidth();
        int y = 0;  // position verticale courante
        int ligneHauteur = 18; // hauteur d'une ligne de texte

        // police normale et police en gras
        Font fontNormale = new Font("Monospaced", Font.PLAIN, 11);
        Font fontGras    = new Font("Monospaced", Font.BOLD, 12);
        Font fontTitre   = new Font("Monospaced", Font.BOLD, 14);

        // separateur
        String sep = "================================";

        // --- EN-TETE ---
        g.setFont(fontTitre);
        y += ligneHauteur;
        dessinerCentre(g, nomBoutique, y, largeur);

        g.setFont(fontNormale);
        y += ligneHauteur;
        dessinerCentre(g, sep, y, largeur);

        y += ligneHauteur;
        g.drawString("Date    : " + facture.getDateFormatee(), 0, y);

        y += ligneHauteur;
        g.drawString("Caissier: " + facture.getCaissier().getNom(), 0, y);

        y += ligneHauteur;
        dessinerCentre(g, "--------------------------------", y, largeur);

        // --- LIGNES DE LA FACTURE ---
        for (LigneFacture ligne : facture.getLignes()) {
            y += ligneHauteur;

            String nom = ligne.getProduit().getNom();
            // tronquer le nom si trop long
            if (nom.length() > 14) {
                nom = nom.substring(0, 14);
            }

            String qte       = String.valueOf((int) ligne.getQuantite());
            String sousTotal = String.format("%.0f F", ligne.getSousTotal());

            // formater la ligne sur 32 caracteres
            String ligneTexte = String.format("%-14s %3s %10s", nom, qte, sousTotal);
            g.drawString(ligneTexte, 0, y);
        }

        // --- TOTAL ---
        y += ligneHauteur;
        dessinerCentre(g, "--------------------------------", y, largeur);

        g.setFont(fontGras);

        y += ligneHauteur;
        String totalTexte = String.format("%-16s %10s",
                "TOTAL",
                String.format("%.0f FCFA", facture.getTotal()));
        g.drawString(totalTexte, 0, y);

        y += ligneHauteur;
        String recuTexte = String.format("%-16s %10s",
                "Recu",
                String.format("%.0f FCFA", facture.getMontantRecu()));
        g.drawString(recuTexte, 0, y);

        y += ligneHauteur;
        String monnaieTexte = String.format("%-16s %10s",
                "MONNAIE",
                String.format("%.0f FCFA", facture.getMonnaie()));
        g.drawString(monnaieTexte, 0, y);

        g.setFont(fontNormale);

        y += ligneHauteur;
        dessinerCentre(g, sep, y, largeur);

        y += ligneHauteur;
        dessinerCentre(g, "Merci de votre visite !", y, largeur);

        y += ligneHauteur;
        dessinerCentre(g, sep, y, largeur);

        return PAGE_EXISTS;
    }

    // methode utilitaire pour centrer un texte
    private void dessinerCentre(Graphics2D g, String texte, int y, int largeur) {
        FontMetrics fm = g.getFontMetrics();
        int x = (largeur - fm.stringWidth(texte)) / 2;
        if (x < 0) x = 0;
        g.drawString(texte, x, y);
    }
}