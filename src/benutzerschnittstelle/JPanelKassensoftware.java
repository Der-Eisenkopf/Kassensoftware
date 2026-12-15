package benutzerschnittstelle;

import java.awt.Color;
import java.awt.event.ActionEvent;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;

import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.BorderFactory;
import javax.swing.InputMap;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JWindow;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import steuerung.Steuerung;

public abstract class JPanelKassensoftware extends JPanel {

	private static final long serialVersionUID = 1L;
	
	protected JTextField txtSuchleiste;
	private JLabel lblSuchleiste;
	protected JButton btnEingabetaste;
	protected JButton btnNavigationsbutton;
	
	protected JLabel lblKeineEintraege;
	
	protected JTable tblTabelle;
	protected DefaultTableModel mdlDefaultTableModel;
	protected JScrollPane scrollTabelle;
	
	protected InputMap InputMap;
	protected ActionMap ActionMap;
	
	private int boxPaddingLeft = 60;
	private int boxPaddingTop = 50;
	
	private int linkeSpalteBreite = 600;
	private int SpaltenGap = 25;
	private int rechteSpalteBreite = 205;
	
	protected int boxBreite = linkeSpalteBreite + SpaltenGap + rechteSpalteBreite; 
	protected int boxHoehe = 395;
	
	protected int lblHoehe = 20;
	protected int btnHoehe = 30;
	protected int tblHoehe = 345;
	
	protected static Steuerung dieSteuerung;

	public JPanelKassensoftware() {
		this.setLayout(null);
		
		richtePrimaereWidgetsEin();
		richtePrimaereEventsEin();
		
		try {
			dieSteuerung = new Steuerung();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			JOptionPane.showMessageDialog(null, e.getMessage(), "Kassensystem – Startfehler", JOptionPane.ERROR_MESSAGE);
		}
		
	}
	
	private void richtePrimaereWidgetsEin() {
		lblSuchleiste = new JLabel();
		txtSuchleiste = new JTextField();
		btnEingabetaste = new JButton("Buchen"); 
		lblKeineEintraege = new JLabel();
		btnNavigationsbutton = new JButton();
		mdlDefaultTableModel = new DefaultTableModel() {
        	@Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
		tblTabelle = new JTable(mdlDefaultTableModel);
		scrollTabelle = new JScrollPane(tblTabelle);
	}
	protected abstract void richteSekundaereWidgetsEin();
	
    private void richtePrimaereEventsEin() {
    	
    	btnEingabetaste.addActionListener(e -> geklicktEingabetaste());
    	
    	InputMap = this.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
    	ActionMap = this.getActionMap();
    	
    	tblTabelle.getSelectionModel().addListSelectionListener(e -> {
            txtSuchleiste.requestFocusInWindow();
        });
    	
    	InputMap.put(KeyStroke.getKeyStroke("released ENTER"), "enterReleased");
        ActionMap.put("enterReleased", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
            	geklicktEingabetaste();
            }
        });
        
		InputMap.put(KeyStroke.getKeyStroke("released UP"), "upReleased");
        ActionMap.put("upReleased", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
            	wechsleTabellenzeile(true);
            }
        });
        
        InputMap.put(KeyStroke.getKeyStroke("released DOWN"), "downReleased");
        ActionMap.put("downReleased", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
            	wechsleTabellenzeile(false);
            }
        });
        
	}
	protected abstract void richteSekundaereEventsEin();
    
    protected abstract void geklicktEingabetaste();
    
    protected void waehleZeile(int pZeile) 
    {
    	if (pZeile < 0 || pZeile >= tblTabelle.getRowCount()) 
    	{
    		return;
    	}
    	tblTabelle.setRowSelectionInterval(pZeile, pZeile);
    	tblTabelle.scrollRectToVisible(tblTabelle.getCellRect(pZeile, 0, true));
    }
    
    protected void wechsleTabellenzeile(boolean pNachOben) {
		int selectedRow = tblTabelle.getSelectedRow();
		int newSelectedRow;
		int tblPositionenSize = tblTabelle.getRowCount();
		if (tblPositionenSize > 0) {
			if (pNachOben) {
				newSelectedRow = selectedRow - 1;
				if (newSelectedRow < 0) {
					newSelectedRow = tblPositionenSize - 1;
				}
			}
			else {
				newSelectedRow = selectedRow + 1;
				if (newSelectedRow >= tblPositionenSize) {
					newSelectedRow = 0;
				}
			}
			waehleZeile(newSelectedRow);
		}
	}
	
	protected void setLblSuchleiste(String pText) {
		lblSuchleiste.setText(pText);
		lblSuchleiste.setBounds(boxPaddingLeft, boxPaddingTop + 5, 300, lblHoehe);
		this.add(lblSuchleiste);
	}
	
	protected void setTxtSuchleiste(int pPaddingLeft, int pBreite) {
		txtSuchleiste.setBounds(boxPaddingLeft + pPaddingLeft, boxPaddingTop, pBreite, btnHoehe);
		this.add(txtSuchleiste);
	}
	
	protected void setBtnEingabetaste(int pPaddingLeft) {
		btnEingabetaste.setBounds(boxPaddingLeft + pPaddingLeft, boxPaddingTop, 100, btnHoehe);
		this.add(btnEingabetaste);
	}
	
	protected void setLblKeineEintraege(String pText) {
		lblKeineEintraege.setText(pText);
		lblKeineEintraege.setBounds(boxPaddingLeft, boxPaddingTop * 2, 600, lblHoehe);
		this.add(lblKeineEintraege);
	}
	
	protected void setNavigationsbutton(String pText) {
		btnNavigationsbutton.setText(pText);
		btnNavigationsbutton.setBounds(boxPaddingLeft + 625, boxPaddingTop, rechteSpalteBreite, btnHoehe);
		this.add(btnNavigationsbutton);
	}
	
	protected void setTabelle(String[] pSpalten, Integer[] pSpaltenBreite, int pBreite) {
        mdlDefaultTableModel.setColumnIdentifiers(pSpalten);
        tblTabelle.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        for (int i = 0; i < pSpaltenBreite.length; i++) {
        	tblTabelle.getColumnModel().getColumn(i).setPreferredWidth(pSpaltenBreite[i]);
        }
        scrollTabelle.setBounds(boxPaddingLeft, boxPaddingTop * 2, pBreite, tblHoehe);
        this.add(scrollTabelle);
	}
	
	protected abstract void schalteSichtbarkeitUm(boolean angezeigt);
    
    protected void zeigeWarnmeldung(String pText)
	{
		JOptionPane.showMessageDialog(this, pText, "Kassensystem", JOptionPane.WARNING_MESSAGE);
	}
	
    protected void zeigeKurzmeldung(String pText)
	{
	    JWindow fenster = new JWindow();
	    JLabel lbl = new JLabel(pText, SwingConstants.CENTER);
	    lbl.setOpaque(true);
	    lbl.setBackground(new Color(220, 245, 220));
	    lbl.setBorder(BorderFactory.createCompoundBorder(
	            BorderFactory.createLineBorder(Color.GRAY),
	            new EmptyBorder(15, 30, 15, 30)));
	    fenster.add(lbl);
	    fenster.pack();
	    fenster.setLocationRelativeTo(this);
	    fenster.setFocusableWindowState(false);
	    fenster.setVisible(true);

	    Timer timer = new Timer(2000, e -> fenster.dispose()); // 2 Sekunden
	    timer.setRepeats(false);
	    timer.start();
	}
	
	public JTextField getTxtSuchleiste() {
		return txtSuchleiste;
	}
	public JButton getNavigationsbutton() {
		return btnNavigationsbutton;
	}
	
	protected BigDecimal frageGewichtAb() 
	{
	    while (true) {
	        int antwort = JOptionPane.showConfirmDialog(this,
	                "Artikel auf die Waage legen und mit OK übernehmen.",
	                "Wiegen", JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
	        if (antwort != JOptionPane.OK_OPTION) 
	        {
	            return null;
	        }
	        try 
	        {
	            return dieSteuerung.leseGewicht();
	        } catch (Exception ex) 
	        {
	            zeigeWarnmeldung(ex.getMessage()); 
	        }
	    }
	}

}
