package steuerung;
import java.awt.print.PrinterException;
import java.io.FileInputStream;
import java.math.RoundingMode;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Properties;

import fachkonzept.Transaktion;
import fachkonzept.Waage;
import fachkonzept.Geldschublade;
import fachkonzept.Produkt;
import datenspeicherung.db.ProduktSpeicher;


public class Steuerung {
	
	private static final String KASSEN_KONFIG = "kasse.properties";
	private static NumberFormat format = NumberFormat.getNumberInstance(Locale.GERMANY);
	private static NumberFormat formatGeld = NumberFormat.getCurrencyInstance(Locale.GERMANY);
	private static NumberFormat formatKilo = NumberFormat.getNumberInstance(Locale.GERMANY);
	private Transaktion dieTransaktion;
	private ProduktSpeicher derProduktSpeicher;
	private final Geldschublade geldschublade;
	private static final String WAAGE_PFAD = "/uc3/getlifeweight";
	private final Waage waage;
	private ArrayList<Produkt> ProdukteNachBezeichnung;
	private final String bonDrucker;
	
	public Steuerung() throws IOException
	{
		Properties konfig = ladeKonfig();
		dieTransaktion = new Transaktion();
		derProduktSpeicher = new ProduktSpeicher();
		geldschublade = erzeugeGeldschublade(konfig);
		waage = erzeugeWaage(konfig);
		
		formatKilo.setMinimumFractionDigits(3);
		bonDrucker = konfig.getProperty("bon.drucker", "").trim();
	}

	private static Geldschublade erzeugeGeldschublade(Properties props) throws IOException
	{
		String port = props.getProperty("schublade.com", "auto").trim();
		if (port.equalsIgnoreCase("aus"))
		{
			port = null;
		}
		else if (port.isEmpty() || port.equalsIgnoreCase("auto"))
		{
			port = ermittlePort();
		}

		try
		{
			int baud = Integer.parseInt(props.getProperty("schublade.baud", "9600").trim());
			return new Geldschublade(port, baud, Geldschublade.STANDARD_BEFEHL);
		}
		catch (IllegalArgumentException e)
		{
			throw new IOException("Fehler in " + KASSEN_KONFIG + ": " + e.getMessage(), e);
		}
	}

	private static String ermittlePort() throws IOException
	{
		List<String> ports = Geldschublade.findeSeriellePorts();
		if (ports.isEmpty())
		{
			return null; // kein Port -> Simulationsmodus
		}
		if (ports.size() == 1)
		{
			return ports.get(0);
		}
		throw new IOException("Mehrere serielle Ports gefunden " + ports
				+ ". Bitte schublade.com in " + KASSEN_KONFIG + " festlegen.");
	}
	
	private static Properties ladeKonfig() throws IOException
	{
		Properties props = new Properties();
		if (Files.exists(Paths.get(KASSEN_KONFIG)))
		{
			try (FileInputStream in = new FileInputStream(KASSEN_KONFIG))
			{
				props.load(in);
			}
		}
		return props;
	}

	// waage.adresse = IP; fehlt sie, gibt es keine Waage
	private static Waage erzeugeWaage(Properties pKonfig) throws IOException
	{
		String adresse = pKonfig.getProperty("waage.adresse", "").trim();
		if (adresse.isEmpty())
		{
			return null;
		}
		String port = pKonfig.getProperty("waage.port", "1122").trim();
		try
		{
			return new Waage("http://" + adresse + ":" + port + WAAGE_PFAD);
		}
		catch (IllegalArgumentException e)
		{
			throw new IOException("Fehler in " + KASSEN_KONFIG + ": ungültige Waagen-Adresse \"" + adresse + "\"", e);
		}
	}
		
	public int buchePosition(String pEAN) throws SQLException {
		return dieTransaktion.buchePosition(derProduktSpeicher.laden(pEAN));
	}
	public int buchePositionNachBezeichnung(int pIndex) {
		return dieTransaktion.buchePosition(ProdukteNachBezeichnung.get(pIndex));
	}
	public int buchePositionMitGewicht(String pEAN, BigDecimal pKg) throws SQLException
	{
		return dieTransaktion.bucheGewicht(derProduktSpeicher.laden(pEAN), pKg);
	}
	public int buchePositionMitGewichtNachBezeichnung(int pIndex, BigDecimal pKg) {
		return dieTransaktion.bucheGewicht(ProdukteNachBezeichnung.get(pIndex), pKg);
	}
	
	public void aktualisiereProdukteNachBezeichnung(String pBezeichnung) {
		try {
			ProdukteNachBezeichnung = new ArrayList<Produkt>(derProduktSpeicher.ladeNachBezeichnung(pBezeichnung));
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
	
	public int ermittleAnzahlProdukteNachBezeichnung() {
		return ProdukteNachBezeichnung.size();
	}
	
	public Object[] ermittleProduktNachBezeichnungAlsTabellenzeile(int pIndex) {
		return new Object[] {
			ProdukteNachBezeichnung.get(pIndex).getEAN(),
			ProdukteNachBezeichnung.get(pIndex).getBezeichnung(),
			format.format(ProdukteNachBezeichnung.get(pIndex).getNettoPreis()) + " € pro " + ProdukteNachBezeichnung.get(pIndex).getBasiseinheit(),
			ProdukteNachBezeichnung.get(pIndex).getUmsatzsteuersatz() + " %"
		};
	}
	
	public void storniereGebuchtePosition(int pIndex) {
		dieTransaktion.storniereGebuchtePosition(pIndex);
	}
	
	public void verkleinereGebuchteMenge(int pIndex) {
		dieTransaktion.verkleinereGebuchteMenge(pIndex);
	}
	
	public void bearbeiteGebuchteMenge(int pIndex, String pMenge) {
		 try {
			 dieTransaktion.bearbeiteGebuchteMenge(pIndex, new BigDecimal(pMenge.replace(',', '.')));
		 } 
		 catch (NumberFormatException e) {
		     throw new IllegalArgumentException(
		    		 "Die eingegebene Menge \"" + pMenge + "\" ist ungültig. Bitte geben Sie eine gültige Zahl ein.", e
		        );
		 }
	}
	
	public void vergroessereGebuchteMenge(int pIndex) {
		dieTransaktion.vergroessereGebuchteMenge(pIndex);
	}
	
	public void erfasseZahlung(String pBetrag) throws IOException {
		BigDecimal betrag;
		try {
			betrag = new BigDecimal(pBetrag.trim().replace(',', '.'));
		}
		catch (NumberFormatException e) {
			throw new IllegalArgumentException(
					"Bitte einen gültigen Betrag eingeben.", e
			);
		}
		if (betrag.compareTo(dieTransaktion.ermittleGesamtbetrag()) < 0) {
			throw new IllegalArgumentException(
					"Zu wenig: " + format.format(betrag) + " € gegeben, " + ermittleGesamtbetragAlsString()
					+ " fällig. Bitte einen neuen Betrag eingeben."
			);
		}
		dieTransaktion.erfasseZahlung(betrag);
		geldschublade.oeffne();
	}
	
	public void setzeTransaktionZurueck() {
		dieTransaktion.setzeZurueck();
	}
	
	public void schliesseTransaktionAb() throws PrinterException
	{
		if (!dieTransaktion.genugGezahlt())
		{
			throw new IllegalStateException("Nur noch " + ermittleRueckgeldAlsStringOhneMinus() + " fällig.");
		}
		dieTransaktion.schliesseAb(bonDrucker);
	}
    
    public String ermittleGesamtbetragAlsString() {
    	return formatGeld.format(dieTransaktion.ermittleGesamtbetrag());
    }
    
    public String ermittleGezahltAlsString() {
    	return formatGeld.format(dieTransaktion.ermittleGezahlt());
    }
    
    public String ermittleRueckgeldAlsStringOhneMinus() {
    	return formatGeld.format(dieTransaktion.ermittleRueckgeld().abs());
    }
    
    public boolean genugGezahlt() {
    	return dieTransaktion.genugGezahlt();
    }
    
    public String ermittleGebuchteMengeAlsString(int pIndex) {
    	if (dieTransaktion.istGewichtsposition(pIndex)) {
    		return formatKilo.format(dieTransaktion.ermittleGebuchteMenge(pIndex)) + " " + dieTransaktion.ermittleGebuchteEinheit(pIndex);
    	}
    	else {
    		return format.format(dieTransaktion.ermittleGebuchteMenge(pIndex)) + " " + dieTransaktion.ermittleGebuchteEinheit(pIndex);
    	}
    }
	
	public Object[] ermittleGebuchtePositiondatenAlsTabellenzeile(int pIndex) {
		return new Object[] {
			dieTransaktion.ermittleGebuchteProduktnummer(pIndex),
			dieTransaktion.ermittleGebuchteBezeichnung(pIndex),
			format.format(dieTransaktion.ermittleGebuchtenPreis(pIndex)) + " € pro " + dieTransaktion.ermittleGebuchteEinheit(pIndex),
			dieTransaktion.ermittleGebuchteUmsatzsteuer(pIndex) + " %",
			ermittleGebuchteMengeAlsString(pIndex),
			format.format(dieTransaktion.ermittleGebuchtenBetrag(pIndex)) + " €"
		};
	}
	
	public int ermittleTransaktionGroesse() {
		return dieTransaktion.ermittleGroesse();
	}

	public BigDecimal leseGewicht() throws IOException, InterruptedException 
	{
	    if (waage == null)
	    {
	    	throw new IllegalStateException("Keine Waage eingerichtet (IP-Adresse in " + KASSEN_KONFIG + " fehlt).");
	    }
	    
	    double kg = waage.getGewicht();
	    
	    if (kg <= 0) 
	    {
	        throw new IllegalStateException("Kein Gewicht auf der Waage.");
	    }
	    return BigDecimal.valueOf(kg).setScale(3, RoundingMode.HALF_UP);
	}
	
	public boolean istGewichtsartikel(String pEAN) throws SQLException
	{
		return derProduktSpeicher.laden(pEAN).istGewichtsartikel();
	}
	public boolean istGewichtsartikel(int pIndex) throws SQLException
	{
		return ProdukteNachBezeichnung.get(pIndex).istGewichtsartikel();
	}

	public boolean istGewichtsposition(int pIndex)
	{
		return dieTransaktion.istGewichtsposition(pIndex);
	}
	
	
	public void bearbeiteGebuchteMenge(int pIndex, BigDecimal pMenge) 
	{
		dieTransaktion.bearbeiteGebuchteMenge(pIndex, pMenge);
	}

}
