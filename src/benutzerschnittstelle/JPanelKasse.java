package benutzerschnittstelle;

import java.awt.event.ActionEvent;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;

import javax.swing.AbstractAction;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;

import steuerung.Steuerung;

public class JPanelKasse extends JPanelKassensoftware {

	private static final long serialVersionUID = 1L;
	
	private JLabel lblPositionKontrolle;
	private JButton btnPositionMengeMinus;
	private JButton btnPositionMenge;
	private JButton btnPositionMengePlus;
	private JButton btnPositionStornieren;
	
	private JLabel lblGesamtbetrag;
	private JLabel lblGesamtbetragWert;
	private JLabel lblGezahlt;
	private JLabel lblGezahltWert;
	private JLabel lblRueckgeld;
	private JLabel lblRueckgeldWert;
	
	private JButton btnTransaktionZuruecksetzen;
	private JButton btnZahlungErfassen;
	private JButton btnTransaktionAbschliessen;

	public JPanelKasse() {
		richteSekundaereWidgetsEin();
		richteSekundaereEventsEin();
        schalteSichtbarkeitUm(false);
	}
	
    protected void richteSekundaereWidgetsEin() {
		
		setLblSuchleiste("Produktnummer:");
		setTxtSuchleiste(110, 120);
		setBtnEingabetaste(240);
		setLblKeineEintraege("Scannen Sie ein Produkt, um mit der Kassiervorgang loszulegen.");
		setNavigationsbutton("Nach Bezeichnung suchen");
		
		String[] spalten = {
				"Produktnummer", 
				"Bezeichnung", 
				"Preis pro Einheit", 
				"Umst.",
				"Menge",
				"Betrag"
				};
		Integer[] spaltenBreiten = {114, 158, 127, 40, 70, 91};
		setTabelle(spalten, spaltenBreiten, 600);
		
		lblPositionKontrolle = new JLabel("Ausgewählte Position:");
		lblPositionKontrolle.setBounds(690, 100, 500, 20);
		this.add(lblPositionKontrolle);
		
		btnPositionMengeMinus = new JButton("-");
		btnPositionMengeMinus.setBounds(685, 120, 45, btnHoehe);
		this.add(btnPositionMengeMinus);
		
		btnPositionMenge = new JButton("9999.999");
		btnPositionMenge.setBounds(730, 120, 115, btnHoehe);
		this.add(btnPositionMenge);
		
		btnPositionMengePlus = new JButton("+");
		btnPositionMengePlus.setBounds(845, 120, 45, btnHoehe);
		this.add(btnPositionMengePlus);
		
		btnPositionStornieren = new JButton("Stornieren");
		btnPositionStornieren.setBounds(685, 150, 205, btnHoehe);
		this.add(btnPositionStornieren);
		
		lblGesamtbetrag = new JLabel("Gesamtbetrag:");
        lblGesamtbetrag.setBounds(530, 350, 260, btnHoehe);
        lblGesamtbetrag.setHorizontalAlignment(SwingConstants.RIGHT);
        this.add(lblGesamtbetrag);
        lblGesamtbetragWert = new JLabel("9999,99 €");
        lblGesamtbetragWert.setBounds(700, 350, 170, btnHoehe);
        lblGesamtbetragWert.setHorizontalAlignment(SwingConstants.RIGHT);
        this.add(lblGesamtbetragWert);
        
        lblGezahlt = new JLabel("Gezahlt:");
        lblGezahlt.setBounds(530, 370, 260, btnHoehe);
        lblGezahlt.setHorizontalAlignment(SwingConstants.RIGHT);
        this.add(lblGezahlt);
        lblGezahltWert = new JLabel("9999,99 €");
        lblGezahltWert.setBounds(700, 370, 170, btnHoehe);
        lblGezahltWert.setHorizontalAlignment(SwingConstants.RIGHT);
        this.add(lblGezahltWert);
        
        lblRueckgeld = new JLabel("Rückgeld:");
        lblRueckgeld.setBounds(530, 390, 260, 30);
        lblRueckgeld.setHorizontalAlignment(SwingConstants.RIGHT);
        this.add(lblRueckgeld);
        lblRueckgeldWert = new JLabel("9999,99 €");
        lblRueckgeldWert.setBounds(700, 390, 170, btnHoehe);
        lblRueckgeldWert.setHorizontalAlignment(SwingConstants.RIGHT);
        this.add(lblRueckgeldWert);
        
		btnTransaktionZuruecksetzen = new JButton("Transaktion zurücksetzen");
        btnTransaktionZuruecksetzen.setBounds(685, 220, 205, btnHoehe);
        this.add(btnTransaktionZuruecksetzen);
        
        btnZahlungErfassen = new JButton("Zahlung erfassen");
        btnZahlungErfassen.setBounds(685, 250, 205, btnHoehe);
        this.add(btnZahlungErfassen);
        
        btnTransaktionAbschliessen = new JButton("Transaktion abschließen");
        btnTransaktionAbschliessen.setBounds(685, 280, 205, btnHoehe);
        this.add(btnTransaktionAbschliessen);
	}
	
    protected void richteSekundaereEventsEin() {
		
		btnPositionMengeMinus.addActionListener(e -> geklicktMengeMinus());
		btnPositionMenge.addActionListener(e -> geklicktMengeBearbeiten());
		btnPositionMengePlus.addActionListener(e -> geklicktMengePlus());
		btnPositionStornieren.addActionListener(e -> geklicktStornieren());
		btnTransaktionZuruecksetzen.addActionListener(e -> geklicktTransaktionZuruecksetzen());
		btnZahlungErfassen.addActionListener(e -> geklicktZahlungErfasssen());
		btnTransaktionAbschliessen.addActionListener(e -> geklicktTransaktionAbschliessen());
		
		tblTabelle.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = tblTabelle.getSelectedRow();
                if (selectedRow != -1) {
                	btnPositionMenge.setText(dieSteuerung.ermittleGebuchteMengeAlsString(selectedRow));
                }
                boolean stueckartikel = selectedRow >= 0 && !dieSteuerung.istGewichtsposition(selectedRow);
                btnPositionMengeMinus.setEnabled(stueckartikel);
                btnPositionMengePlus.setEnabled(stueckartikel);
            }
            txtSuchleiste.requestFocusInWindow();
        });
		
        InputMap.put(KeyStroke.getKeyStroke("released LEFT"), "leftReleased");
        ActionMap.put("leftReleased", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
            	geklicktMengeMinus();
            }
        });
        
        InputMap.put(KeyStroke.getKeyStroke("released RIGHT"), "rightReleased");
        ActionMap.put("rightReleased", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
            	geklicktMengePlus();
            }
        });
	}
	
	protected void geklicktEingabetaste() {
		String ean = txtSuchleiste.getText().trim();
		if (ean.isEmpty())
		{
			return;
		}
		try
		{	
			int zeile;
			if (dieSteuerung.istGewichtsartikel(ean)) 
			{
			    BigDecimal kg = frageGewichtAb();
			    if (kg == null) 
			    {
			        //txtSuchleiste.setText("");
			        return;
			    }
			    zeile = dieSteuerung.buchePositionMitGewicht(ean, kg);
			} else 
			{
			    zeile = dieSteuerung.buchePosition(ean);
			}
			
			txtSuchleiste.setText("");
			zeigeTabelle(zeile);
		}
		catch (Exception ex)
		{
			zeigeWarnmeldung(ex.getMessage());
		}
	}
	
	public void zeigeTabelle(int pZeileZumAuswaehlen) {
		mdlDefaultTableModel.setRowCount(0);
		if (dieSteuerung.ermittleTransaktionGroesse() > 0) {
			schalteSichtbarkeitUm(true);
			for (int i = 0; i < dieSteuerung.ermittleTransaktionGroesse(); i++) {
				mdlDefaultTableModel.addRow(dieSteuerung.ermittleGebuchtePositiondatenAlsTabellenzeile(i));
			}
			waehleZeile(pZeileZumAuswaehlen);
		}
		else  {
			schalteSichtbarkeitUm(false);
		}
		zeigeGesamtbetrag();
		zeigeGezahltUndRueckgeld();
		txtSuchleiste.requestFocusInWindow();
	}

	protected void schalteSichtbarkeitUm(boolean angezeigt) {
		lblKeineEintraege.setVisible(!angezeigt);
		scrollTabelle.setVisible(angezeigt);
		btnPositionMengeMinus.setVisible(angezeigt);
		btnPositionMenge.setVisible(angezeigt);
		btnPositionMengePlus.setVisible(angezeigt);
		btnPositionStornieren.setVisible(angezeigt);
		lblPositionKontrolle.setVisible(angezeigt);
		lblGesamtbetrag.setVisible(angezeigt);
		lblGesamtbetragWert.setVisible(angezeigt);
		lblGezahlt.setVisible(angezeigt);
		lblGezahltWert.setVisible(angezeigt);
		lblRueckgeld.setVisible(angezeigt);
		lblRueckgeldWert.setVisible(angezeigt);
		btnTransaktionZuruecksetzen.setVisible(angezeigt);
		btnZahlungErfassen.setVisible(angezeigt);
		btnTransaktionAbschliessen.setVisible(angezeigt);
	}
	
	private void geklicktStornieren() {
		dieSteuerung.storniereGebuchtePosition(tblTabelle.getSelectedRow());
		zeigeTabelle(-1);
		wechsleTabellenzeile(false);
	}
	
	private void geklicktMengeMinus() {
		try {
			int selectedRow = tblTabelle.getSelectedRow();
			if (selectedRow >= 0 && !dieSteuerung.istGewichtsposition(selectedRow)) {
				dieSteuerung.verkleinereGebuchteMenge(selectedRow);
				zeigeTabelle(selectedRow);
			}
		}
		catch (Exception ex)
		{
			zeigeWarnmeldung(ex.getMessage());
		}
	}
	
	private void geklicktMengePlus() {
		try {
			int selectedRow = tblTabelle.getSelectedRow();
			if (selectedRow >= 0 && !dieSteuerung.istGewichtsposition(selectedRow)) {
				dieSteuerung.vergroessereGebuchteMenge(selectedRow);
				zeigeTabelle(selectedRow);
			}
		}
		catch (Exception ex)
		{
			zeigeWarnmeldung(ex.getMessage());
		}
	}
	
	private void geklicktMengeBearbeiten() {
		int selectedRow = tblTabelle.getSelectedRow();
		if (selectedRow < 0) 
		{
			return;
		}
		try 
		{
			if (dieSteuerung.istGewichtsposition(selectedRow)) 
			{
				BigDecimal kg = frageGewichtAb();
				if (kg != null) 
				{
					dieSteuerung.bearbeiteGebuchteMenge(selectedRow, kg);
				}
			} else 
			{
				String neueMenge = JOptionPane.showInputDialog("Geben Sie den gewünschten Betrag in STK ein." + "\n" + "Verwenden Sie eine gültige Zahl ohne Sonderzeichen.");
				if (neueMenge != null && !neueMenge.equals("")) 
				{
					dieSteuerung.bearbeiteGebuchteMenge(selectedRow, neueMenge);
				}
			}
			zeigeTabelle(selectedRow);
		}
		catch (Exception ex)
		{
			zeigeWarnmeldung(ex.getMessage());
		}
		txtSuchleiste.requestFocusInWindow();
	}
	
	private void geklicktTransaktionAbschliessen() {
		try {
			int antwort = JOptionPane.showConfirmDialog(this, "Transaktion wirklich abschließen?", "Kassensystem",
					JOptionPane.YES_NO_OPTION);
			if (antwort == JOptionPane.YES_OPTION)
			{
				dieSteuerung.schliesseTransaktionAb();
				zeigeTabelle(-1);
				zeigeKurzmeldung("Die Transaktion erfolgreich abgeschlossen.");
			}
		}
		catch (Exception ex) {
			zeigeWarnmeldung("Nur noch " + dieSteuerung.ermittleRueckgeldAlsStringOhneMinus() + " fällig.");
		}
	}
	
	private void geklicktTransaktionZuruecksetzen() {
		int antwort = JOptionPane.showConfirmDialog(this, "Transaktion wirklich zurücksetzen?", "Kassensystem",
				JOptionPane.YES_NO_OPTION);
		if (antwort == JOptionPane.YES_OPTION)
		{
			dieSteuerung.setzeTransaktionZurueck();
			zeigeTabelle(-1);
		}
	}
	
	private void geklicktZahlungErfasssen() {
		while (true) {
			String neuerBetrag = JOptionPane.showInputDialog(this,
					"Fällig: " + dieSteuerung.ermittleGesamtbetragAlsString() + "\n"
					+ "Geben Sie den erhaltenen Betrag in € ein.");
			if (neuerBetrag == null || neuerBetrag.trim().isEmpty()) {
				break; // Abbrechen
			}
			try {
				dieSteuerung.erfasseZahlung(neuerBetrag);
				break; // Zahlung ok, Schublade offen
			}
			catch (IllegalArgumentException ex) {
				zeigeWarnmeldung(ex.getMessage()); // zu wenig oder ungültig: Dialog kommt erneut
			}
			catch (IOException ex) {
				zeigeWarnmeldung(ex.getMessage()); // Zahlung gebucht, Schublade nicht erreichbar
				break;
			}
		}
		zeigeGezahltUndRueckgeld();
		txtSuchleiste.requestFocusInWindow();
	}
	
	private void zeigeGesamtbetrag() {
		lblGesamtbetragWert.setText(dieSteuerung.ermittleGesamtbetragAlsString());
	}
	
	private void zeigeGezahltUndRueckgeld() {
		lblGezahltWert.setText(dieSteuerung.ermittleGezahltAlsString());
		lblRueckgeldWert.setText(dieSteuerung.ermittleRueckgeldAlsStringOhneMinus());
		
		String rueckgeldLabel = "Rückgeld: ";
		if (dieSteuerung.genugGezahlt()) {
			lblRueckgeld.setText("Rückgeld:");
		}
		else {
			lblRueckgeld.setText("Fällig:");
		}
	}

}
