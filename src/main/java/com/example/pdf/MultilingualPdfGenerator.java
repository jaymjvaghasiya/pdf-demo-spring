package com.example.pdf;

import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.properties.Property;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.font.FontProvider;
import com.itextpdf.layout.font.FontSet;

import org.w3c.dom.Node;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.File;

public class MultilingualPdfGenerator {

	private static final String DEST = "output/multilingual_document.pdf";
	private static final String FONTS_DIR = "src/main/resources/fonts/";
	private static final String XML_DIR = "src/main/resources/xml/";
	private static final String LICENSE_FILE = "src/main/resources/itextkey.json";

	public static void main(String[] args) {
		try {
			new MultilingualPdfGenerator().createPdf();
			System.out.println("PDF created successfully at: " + DEST);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void createPdf() throws Exception {
		loadLicense();

		new File("output").mkdirs();

		final String[] sources = { "english.xml", "arabic.xml", "hindi.xml", "tamil.xml" };
		String demoText = "મારું નામ જય વઘાસીયા છે.";
		String demoText2 = "હેલ્લો દોસ્તો કેમ છો";
		
		final PdfWriter writer = new PdfWriter(DEST);
		final PdfDocument pdfDocument = new PdfDocument(writer);
		final Document document = new Document(pdfDocument);

		final FontSet set = new FontSet();

		set.addFont(FONTS_DIR + "NotoNaskhArabic-Regular.ttf");
        set.addFont(FONTS_DIR + "NotoSansTamil-Regular.ttf");
        set.addFont(FONTS_DIR + "NotoSansDevanagari-Regular.ttf");
        set.addFont(FONTS_DIR + "FreeSans.ttf");
        set.addFont(FONTS_DIR + "arial.ttf");

		document.setFontProvider(new FontProvider(set));
		document.setProperty(Property.FONT, new String[]{"MyFontFamilyName"});
//		document.setProperty(Property.FONT_SCRIPT, "auto");


		for (final String source : sources) {
			
			  	final File xmlFile = new File(XML_DIR + source);
	            final DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
	            final DocumentBuilder builder = factory.newDocumentBuilder();
	            final org.w3c.dom.Document doc = builder.parse(xmlFile);
	            final Node element = doc.getElementsByTagName("text").item(0);
	            final Paragraph paragraph = new Paragraph();
	            final Node textDirectionElement = element.getAttributes().getNamedItem("direction");
	            boolean rtl = textDirectionElement != null && textDirectionElement.getTextContent()
	                    .equalsIgnoreCase("rtl");
	            if (rtl) {
	                paragraph.setTextAlignment(TextAlignment.RIGHT);
	            }
	            paragraph.add(element.getTextContent());
	            document.add(paragraph);
		}
		
		Paragraph paragraph = new Paragraph(demoText);
	    paragraph.setTextAlignment(TextAlignment.LEFT); // or RIGHT if RTL text
	    document.add(paragraph);

		Paragraph paragraph2 = new Paragraph(demoText2);
		paragraph2.setTextAlignment(TextAlignment.LEFT); // or RIGHT if RTL text
	    document.add(paragraph2);
	
		document.close();
		pdfDocument.close();
		writer.close();
	}

	private void loadLicense() {
		try {
			File licenseFile = new File(LICENSE_FILE);
			if (licenseFile.exists()) {
				// Method 1: Load from JSON file
				System.out.println("loading from file");
				com.itextpdf.licensing.base.LicenseKey.loadLicenseFile(licenseFile);;
				System.out.println("License loaded successfully from: " + LICENSE_FILE);
			} 
		} catch (Exception e) {
			System.err.println("Failed to load license: " + e.getMessage());
			System.err.println("Running in unlicensed mode - watermarks will appear");
			// Don't throw exception - let it run in trial mode
		}
	}

}