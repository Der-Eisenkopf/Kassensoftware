package benutzerschnittstelle;

import java.math.BigDecimal;
import java.sql.SQLException;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

public class JPanelProduktsuche extends JPanelKassensoftware {

	private static final long serialVersionUID = 1L;
	
	private JPanelKasse dasJPanelKasse;

	public JPanelProduktsuche() {
		richteSekundaereWidgetsEin();
		richteSekundaereEventsEin();
		schalteSichtbarkeitUm(true);
	}

	protected void richteSekundaereWidgetsEin() {
		setLblSuchleiste("Produkt-Bezeichnung:");
		setTxtSuchleiste(145, 355);
		setBtnEingabetaste(515);
		setLblKeineEintraege("Kein Produkt gefunden.");
		setNavigationsbutton("Zurück zur Kasse");
		
		String[] spalten = {
				"Produktnummer", 
				"Bezeichnung", 
				"Preis pro Einheit", 
				"Umst."
				};
		Integer[] spaltenBreiten = {150, 580, 150, 50};
		setTabelle(spalten, spaltenBreiten, boxBreite);
		
		zeigeTabelle(0, "");
	}

	@Override
	protected void richteSekundaereEventsEin() {
		txtSuchleiste.getDocument().addDocumentListener(new DocumentListener() {
		    public void insertUpdate(DocumentEvent e) { try {
				textChanged();
			} catch (SQLException e1) {
				// TODO Auto-generated catch block
				e1.printStackTrace();
			} }
		    public void removeUpdate(DocumentEvent e) { try {
				textChanged();
			} catch (SQLException e1) {
				// TODO Auto-generated catch block
				e1.printStackTrace();
			} }
		    public void changedUpdate(DocumentEvent e) {}

		    private void textChanged() throws SQLException {
		        zeigeTabelle(0, txtSuchleiste.getText());
		    }
		});
	}
	
	@Override
	protected void geklicktEingabetaste() {
		try
		{	int selectedRow = tblTabelle.getSelectedRow();
			int zeile;
			if (selectedRow >= 0) {
				if (dieSteuerung.istGewichtsartikel(selectedRow)) 
				{
				    BigDecimal kg = frageGewichtAb();
				    if (kg == null) 
				    {
				        return;
				    }
				    zeile = dieSteuerung.buchePositionMitGewichtNachBezeichnung(selectedRow, kg);
				} else 
				{
				    zeile = dieSteuerung.buchePositionNachBezeichnung(selectedRow);
				}
				txtSuchleiste.setText("");
				zeigeTabelle(zeile, "");
				dasJPanelKasse.zeigeTabelle(zeile);
				btnNavigationsbutton.doClick();
				dasJPanelKasse.getTxtSuchleiste().requestFocusInWindow();
			}
		}
		catch (Exception ex)
		{
			zeigeWarnmeldung(ex.getMessage());
		}
	}
	
	private void zeigeTabelle(int pZeileZumAuswaehlen, String pBezeichnung) {
		dieSteuerung.aktualisiereProdukteNachBezeichnung(pBezeichnung);
		mdlDefaultTableModel.setRowCount(0);
		if (dieSteuerung.ermittleAnzahlProdukteNachBezeichnung() > 0) {
			schalteSichtbarkeitUm(true);
			for (int i = 0; i < dieSteuerung.ermittleAnzahlProdukteNachBezeichnung(); i++) {
				mdlDefaultTableModel.addRow(dieSteuerung.ermittleProduktNachBezeichnungAlsTabellenzeile(i));
			}
			if (pZeileZumAuswaehlen >= 0) {
				tblTabelle.setRowSelectionInterval(pZeileZumAuswaehlen, pZeileZumAuswaehlen);
			}
		}
		else  {
			schalteSichtbarkeitUm(false);
		};
	}

	protected void schalteSichtbarkeitUm(boolean angezeigt) {
		lblKeineEintraege.setVisible(!angezeigt);
		scrollTabelle.setVisible(angezeigt);
	}
	
	public void setJPanelKasse(JPanelKasse pJPanelKasse) {
		dasJPanelKasse = pJPanelKasse;
	}
}