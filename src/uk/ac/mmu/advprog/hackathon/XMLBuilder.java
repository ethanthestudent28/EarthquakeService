package uk.ac.mmu.advprog.hackathon;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import javax.xml.parsers.*;
import javax.xml.transform.*;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import java.io.*;

import org.w3c.dom.*;

/**
 * Provides all services required to convert the SQL query results into a XML format
 */

public class XMLBuilder {
	
	private Document root;
	private Element earthquakes;
	private Writer output;
	private Transformer transformer;
	
	public XMLBuilder() {
		try {
			DocumentBuilderFactory docfactory = DocumentBuilderFactory.newInstance();
			DocumentBuilder docbuilder = docfactory.newDocumentBuilder();
			
			//Creates document and root element
			this.root = docbuilder.newDocument();
			this.earthquakes = root.createElement("Earthquakes");
			root.appendChild(earthquakes);
			
			//Creates the transformer and writer to be used to convert the XML into a String later on
			this.transformer = TransformerFactory.newInstance().newTransformer();
			this.output = new StringWriter();
			transformer.setOutputProperty(OutputKeys.INDENT, "yes");
						
		} catch(ParserConfigurationException | TransformerConfigurationException e) {
			e.printStackTrace();
		}
		
	}
	
	/**
	 * Creates elements of all variables provided and assigns text, attributes or nothing according to assignment specification
	 * @param datetime LocalDateTime object to be split into date and time later
	 * @param mag Magnitude of earthquake
	 * @param longi Longitude of location
	 * @param lat Latitude of location
	 * @param desc Description of earthquake
	 * @param id Id of earthquake
	 */
	
	public void earthquakeLocationToXML(LocalDateTime datetime, float mag, double longi, double lat, String desc, String id) {
		LocalDate d = datetime.toLocalDate();
		LocalTime t = datetime.toLocalTime();
		
		Element earthquake = root.createElement("Earthquake");
		earthquake.setAttribute("id", id);
		earthquakes.appendChild(earthquake);
		
		Element date = root.createElement("Date");
		date.setTextContent(d.toString());
		earthquake.appendChild(date);
		
		Element time = root.createElement("Time");
		time.setTextContent(t.toString());
		earthquake.appendChild(time);
		
		Element magnitude = root.createElement("Magnitude");
		magnitude.setTextContent(Float.toString(mag));
		earthquake.appendChild(magnitude);
		
		Element location = root.createElement("Location");
		earthquake.appendChild(location);
		
		Element latitude = root.createElement("Latitude");
		latitude.setTextContent(Double.toString(lat));
		location.appendChild(latitude);
		
		Element longitude = root.createElement("Longitude");
		longitude.setTextContent(Double.toString(longi));
		location.appendChild(longitude);
		
		Element description = root.createElement("Description");
		description.setTextContent(desc);
		location.appendChild(description);
		
	}
	
	/**
	 * Returns all earthquakes currently stored in XML document
	 * @return Outputted XML document converted to String by Writer
	 */
	
	public Writer XMLReturn() {
		try {
			transformer.transform(new DOMSource(root), new StreamResult(output));
			} catch (TransformerException e) {
				System.out.println("Error: " + e);
			}
		return output;
	}
}
