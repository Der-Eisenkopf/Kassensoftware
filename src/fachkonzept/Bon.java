package fachkonzept;

import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.io.File;
import java.io.FileOutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Locale;

import javax.print.PrintService;

import com.lowagie.text.Document;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;

public class Bon {
	
	Transaktion dieTransaktion;
	private String header; 
	private LocalDateTime zeitpunkt; 
	private String hauptbereich;
	private String steueruebersicht;
	private String footer;
	private String dateiname;
	
	public String erzeugeText() {
	    return header + "\n" + hauptbereich + "\n" + steueruebersicht + "\n" + footer;
	}
	
	private static NumberFormat format = NumberFormat.getNumberInstance(Locale.GERMANY);
	
	
    //0,7 wird zu 0,70)
	private static NumberFormat formatMitCent = NumberFormat.getNumberInstance(Locale.GERMANY);
	
	public Bon(Transaktion pTransaktion) {

	    formatMitCent.setMinimumFractionDigits(2);
	    formatMitCent.setMaximumFractionDigits(2);

	    zeitpunkt = LocalDateTime.now();
	    dieTransaktion = pTransaktion;
	    header = "Tante-Emma-Laden\nAn der Ecke 2\n72336 Balingen\n"
	             + zeitpunkt.format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss"));

	    String strich = "";
	    for (int i = 0; i < 90; i++) {
	        strich += "-";
	    }

	    // 11+22+10+12+9+11 = 90
	    String zeilenformat = "%-13s%-27s%12s%14s%11s%13s";

	    hauptbereich = String.format(zeilenformat,
	            "Menge", "Produkt", "Netto", "Steuersatz", "Steuer", "Brutto");
	    

	    for (int i = 0; i < dieTransaktion.ermittleGroesse(); i++) {

	        BigDecimal brutto = dieTransaktion.ermittleGebuchtenBetrag(i);
	        BigDecimal steuersatz = dieTransaktion.ermittleGebuchteUmsatzsteuer(i);

	        BigDecimal steuer = brutto.multiply(steuersatz)
	                .divide(steuersatz.add(new BigDecimal("100")), 2, RoundingMode.HALF_UP);
	        BigDecimal netto = brutto.subtract(steuer);

	        String menge = String.format(Locale.GERMANY, "%.3f", dieTransaktion.ermittleGebuchteMenge(i))
	                + " " + dieTransaktion.ermittleGebuchteEinheit(i);

	        String produkt = dieTransaktion.ermittleGebuchteBezeichnung(i);
	        if (produkt.length() > 21) {
	            produkt = produkt.substring(0, 21);
	        }

	        String satzText = String.format(Locale.GERMANY, "%.2f", steuersatz) + "%";

	        hauptbereich += "\n" + String.format(zeilenformat,
	                menge,
	                produkt,
	                formatMitCent.format(netto) + " €",
	                satzText,
	                formatMitCent.format(steuer) + " €",
	                formatMitCent.format(brutto) + " €");
	    }

	    String summenformat = "%-70s%-10s%11s";

	    hauptbereich += "\n\n" + String.format(summenformat, "", "Zu zahlen:",
	    		formatMitCent.format(dieTransaktion.ermittleGesamtbetrag()) + " €");

	    hauptbereich += "\n" + String.format(summenformat, "", "Gegeben:",
	    		formatMitCent.format(dieTransaktion.ermittleGezahlt()) + " €");

	    hauptbereich += "\n" + String.format(summenformat, "", "Zurück:",
	    		formatMitCent.format(dieTransaktion.ermittleRueckgeld()) + " €");

	    steueruebersicht = erzeugeSteueruebersicht(strich);
	    footer = "Alle Beträge in EUR.\n*** Vielen Dank für Ihren Einkauf! ***";
	    dateiname = "bon_" + zeitpunkt.format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
	}
	
	// Erzeugt die Steuerübersicht: für jeden Steuersatz Netto, Steuer und Brutto.
	private String erzeugeSteueruebersicht(String pStrich) {

	    ArrayList<BigDecimal> steuersaetze = new ArrayList<BigDecimal>();
	    ArrayList<BigDecimal> bruttoSummen = new ArrayList<BigDecimal>();

	    //1: Alle Positionen durchgehen und nach Steuersatz sortieren
	    for (int i = 0; i < dieTransaktion.ermittleGroesse(); i++) {
	        BigDecimal steuersatz = dieTransaktion.ermittleGebuchteUmsatzsteuer(i);
	        BigDecimal brutto = dieTransaktion.ermittleGebuchtenBetrag(i);

	        int stelle = sucheSteuersatz(steuersaetze, steuersatz);
	        if (stelle == -1) {
	            steuersaetze.add(steuersatz);
	            bruttoSummen.add(brutto);
	        }
	        else {
	            bruttoSummen.set(stelle, bruttoSummen.get(stelle).add(brutto));
	        }
	    }

	    //2: Tabelle aufbauen
	    String zeilenformat = "%-12s%17s%17s%17s";
	    String text = String.format(zeilenformat, "Steuersatz", "Netto", "Steuer", "Brutto");

	    BigDecimal summeNetto = BigDecimal.ZERO;
	    BigDecimal summeSteuer = BigDecimal.ZERO;
	    BigDecimal summeBrutto = BigDecimal.ZERO;

	    for (int i = 0; i < steuersaetze.size(); i++) {
	        BigDecimal steuersatz = steuersaetze.get(i);
	        BigDecimal brutto = bruttoSummen.get(i);

	        BigDecimal steuer = brutto.multiply(steuersatz)
	                .divide(steuersatz.add(new BigDecimal("100")), 2, RoundingMode.HALF_UP);
	        BigDecimal netto = brutto.subtract(steuer);

	        summeNetto = summeNetto.add(netto);
	        summeSteuer = summeSteuer.add(steuer);
	        summeBrutto = summeBrutto.add(brutto);

	        String satzText = formatMitCent.format(steuersatz) + " %";
	        text += "\n" + String.format(zeilenformat, satzText,
	                formatMitCent.format(netto) + " €",
	                formatMitCent.format(steuer) + " €",
	                formatMitCent.format(brutto) + " €");
	    }

	    return text;
	}
	
	// Sucht einen Steuersatz in der Liste. Gibt die Stelle zurück oder -1, wenn er nicht vorkommt.
	// (compareTo statt equals, weil 7 und 7.00 sonst als verschieden gelten würden)
	private int sucheSteuersatz(ArrayList<BigDecimal> pListe, BigDecimal pSteuersatz) {
		for (int i = 0; i < pListe.size(); i++) {
			if (pListe.get(i).compareTo(pSteuersatz) == 0) {
				return i;
			}
		}
		return -1;
	}
	

	public void drucke(String pDrucker) throws PrinterException {

	    String contents = header + "\n\n"
	            + hauptbereich + "\n\n"
	            + steueruebersicht + "\n\n"
	            + footer;

	    try {
	        speichereAlsPdf("bons", dateiname, contents);
	        System.out.println("Bon als PDF gespeichert unter: bons/" + dateiname + ".pdf");
	    } catch (Exception e) {
	        e.printStackTrace();
	    }

	    if (!pDrucker.isEmpty()) {
	        druckeText(contents, pDrucker);
	    }
	}

	private void druckeText(String pText, String pDrucker) throws PrinterException {
	    PrinterJob job = PrinterJob.getPrinterJob();
	    job.setPrintService(findeDrucker(pDrucker));
	    job.setJobName(dateiname);
	    job.setPrintable((g, seitenformat, seite) -> {
	        if (seite > 0) {
	            return Printable.NO_SUCH_PAGE;
	        }
	        g.setFont(new java.awt.Font(java.awt.Font.MONOSPACED, java.awt.Font.PLAIN, 8));
	        int x = (int) seitenformat.getImageableX();
	        int y = (int) seitenformat.getImageableY() + 10;
	        for (String zeile : pText.split("\n")) {
	            g.drawString(zeile, x, y);
	            y += 10;
	        }
	        return Printable.PAGE_EXISTS;
	    });
	    job.print();
	}

	private static PrintService findeDrucker(String pName) throws PrinterException {
	    for (PrintService drucker : PrinterJob.lookupPrintServices()) {
	        if (drucker.getName().equalsIgnoreCase(pName)) {
	            return drucker;
	        }
	    }
	    throw new PrinterException("Bondrucker \"" + pName + "\" nicht gefunden. Name in kasse.properties prüfen.");
	}

	public void speichereAlsPdf(String ordner, String dateiname, String text) 
	        throws Exception {
	
	    new File(ordner).mkdirs();
	    Document doc = new Document(PageSize.A4, 40, 40, 40, 40);
	
	    try {
	        PdfWriter.getInstance(doc,new FileOutputStream(new File(ordner, dateiname + ".pdf")));
	        doc.open();
	        Font font = FontFactory.getFont(FontFactory.COURIER,9);
	        doc.add(new Paragraph(text, font));
	
	    } finally {
	        if (doc.isOpen()) {
	            doc.close();
	        }
	    }
	}

    
}