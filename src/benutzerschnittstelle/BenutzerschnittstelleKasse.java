package benutzerschnittstelle;

import java.awt.Color;
import java.awt.EventQueue;
import java.awt.event.ActionEvent;
import java.io.IOException;
import java.sql.SQLException;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.BorderFactory;
import javax.swing.InputMap;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JTextField;
import javax.swing.JWindow;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTable;

import steuerung.Steuerung;

public class BenutzerschnittstelleKasse extends JFrame {
	
	public static void main(String[] args)
	{
		EventQueue.invokeLater(new Runnable()
		{
			public void run()
			{
				try
				{
					BenutzerschnittstelleKasse frame = new BenutzerschnittstelleKasse();
					frame.setVisible(true);
				}
				catch (Exception e)
				{
					e.printStackTrace();
				}
			}
		});
	}
	public BenutzerschnittstelleKasse() throws IOException {
		
		setTitle("Kassensystem");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(400, 400, 1000, 500);
		JPanelKasse dasPanelKasse = new JPanelKasse();
		JPanelProduktsuche dasPanelProduktsuche = new JPanelProduktsuche();
		dasPanelKasse.getNavigationsbutton().addActionListener(e -> wechsleZumPanel(dasPanelProduktsuche));
		dasPanelProduktsuche.getNavigationsbutton().addActionListener(e -> wechsleZumPanel(dasPanelKasse));
		
		dasPanelProduktsuche.setJPanelKasse(dasPanelKasse);
		
		setContentPane(dasPanelKasse);
	}
	
	private void wechsleZumPanel(JPanelKassensoftware pJPanel) {
		JPanel contentPaneLokal = (JPanel) this.getContentPane();
		contentPaneLokal.revalidate(); 
		setContentPane(pJPanel);
		pJPanel.getTxtSuchleiste().requestFocusInWindow();
	};
}
