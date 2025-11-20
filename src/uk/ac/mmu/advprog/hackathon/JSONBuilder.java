package uk.ac.mmu.advprog.hackathon;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import org.json.*;

/**
 * Handles conversion of earthquake information into JSON
 * Constructor creates array that all methods put to to prevent repetitive code
 */

public class JSONBuilder {
	
	private JSONArray root;
	
	public JSONBuilder() {
		this.root = new JSONArray();
	}
	
	/**
	 * Creates JSON in format specified in assignment specification
	 * @param datetime Date and time variable which is split later
	 * @param mag Earthquake magnitude
	 * @param longi Earthquake longitude
	 * @param lat Earthquake latitude
	 * @param desc Earthquake description (place in sql database)
	 * @param id Earthquake ID
	 */
	
	public void earthquakeYearToJSON(LocalDateTime datetime, float mag, double longi, double lat, String desc, String id) {
		LocalDate date = datetime.toLocalDate();
		LocalTime time = datetime.toLocalTime();
		
		JSONObject location = new JSONObject();
		location.put("latitude", lat);
		location.put("description", desc);
		location.put("longitude", longi);		
		
		JSONObject quake = new JSONObject();
		quake.put("date", date);
		quake.put("magnitude", mag);
		quake.put("location", location);
		quake.put("id", id);
		quake.put("time", time);
		
		root.put(quake);
	}
	
	/**
	 * Returns JSONArray of earthquakes once the SQL query has been looped through
	 * @return JSONArray of JSONObjects in assignment specification
	 */
	public JSONArray JSONReturn() {
		return root;
	}
	
	
}
