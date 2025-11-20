package uk.ac.mmu.advprog.hackathon;
import static spark.Spark.get;
import static spark.Spark.port;

import java.io.Writer;

import org.json.JSONArray;

import spark.Request;
import spark.Response;
import spark.Route;

/**
 * Handles the setting up and starting of the web service
 * You will be adding additional routes to this class, and it might get quite large
 * You should push some of the work into additional child classes, like I did with DB
 * @author You, Mainly!
 */
public class EarthquakeWebService {
	
	/**
	 * Main program entry point, starts the web service
	 * @param args not used
	 */
	public static void main(String[] args) {		
		port(8088);	
		
		//You can check the web service is working by loading http://localhost:8088/test in your browser
		get("/test", new Route() {
			@Override
			public Object handle(Request request, Response response) throws Exception {
				try (DB db = new DB()) {
					return "Number of entries: " + db.getNumberOfEntries();
				}
			}
		});
		
		get("/quakecount", new Route() {
			@Override
			public Object handle(Request request, Response response) throws Exception {
				float mag;
				
				try { //If mag cannot be a float returns invalid, otherwise parses to one
					mag = Float.parseFloat(request.queryParams("magnitude"));
				} catch(NumberFormatException | NullPointerException e) {
					return "Invalid Magnitude";
				}
				
				try (DB db = new DB()) {
					
					//Makes sure query succeeded without errors then returns it
					int earthquakes = db.getEarthquakesWithMagnitude(mag);
					if(earthquakes >= 0 && mag != -1) {
						return db.getEarthquakesWithMagnitude(mag);
					} else {
						return "Invalid Magnitude";
					}
				}
			}
		});
		
		get("/quakesbyyear", new Route() {
			@Override
			public Object handle(Request request, Response response) throws Exception {
				
				int year;
				float mag;
				
				//Checks that year and mag are both valid and not null
				try {
					year = Integer.parseInt(request.queryParams("year"));
				} catch (NumberFormatException | NullPointerException e) {
					return "Invalid Year";
				}
				try {
					mag = Float.parseFloat(request.queryParams("magnitude"));
				} catch (NumberFormatException | NullPointerException e) {
					return "Invalid Magnitude";
				}
				
				response.type("application/json"); //Content-type header
				
				//Database interaction + JSON return
				try(DB db = new DB()) {					
					JSONArray earthquakes = db.getEarthquakesByYear(year, mag);
					return earthquakes;
				}
			}
		});
		
		get("/quakesbylocation", new Route() {
			@Override
			public Object handle(Request request, Response response) throws Exception {
				
				double lat;
				double longi;
				float mag;
				
				try {
					lat = Double.parseDouble(request.queryParams("latitude"));
				} catch (NumberFormatException | NullPointerException e) {
					return "Invalid Latitude";
				}
				try {
					longi = Double.parseDouble(request.queryParams("longitude"));
				} catch (NumberFormatException | NullPointerException e) {
					return "Invalid Longitude";
				}
				try {
					mag = Float.parseFloat(request.queryParams("magnitude"));
				} catch (NumberFormatException | NullPointerException e) {
					return "Invalid Magnitude";
				}
				
				response.type("application/xml");
				try(DB db = new DB()) {
					Writer earthquakes = db.getEarthquakesByLocation(longi, lat, mag);
					return earthquakes;
				}
			}
		});
		
		System.out.println("Web Service Started. Don't forget to kill it when done testing!");
	}
}
