package uk.ac.mmu.advprog.hackathon;

import java.io.Writer;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;


import java.time.LocalDateTime;
import org.json.*;

/**
 * Handles database access from within your web service
 * @author You, Mainly!
 */
public class DB implements AutoCloseable {

	//allows us to easily change the database used
	private static final String JDBC_CONNECTION_STRING = "jdbc:sqlite:./data/earthquakes.db";
	
	//allows us to re-use the connection between queries if desired
	private Connection connection = null;
	
	/**
	 * Creates an instance of the DB object and connects to the database
	 */
	public DB() {
		try {
			connection = DriverManager.getConnection(JDBC_CONNECTION_STRING);
		}
		catch (SQLException sqle) {
			error(sqle);
		}
	}
	
	/**
	 * Returns the number of entries in the database, by counting rows
	 * @return The number of entries in the database, or -1 if empty
	 */
	public int getNumberOfEntries() {
		int result = -1;
		try {
			Statement s = connection.createStatement();
			ResultSet results = s.executeQuery("SELECT COUNT(*) AS count FROM earthquakes");
			while(results.next()) { //will only execute once, because SELECT COUNT(*) returns just 1 number
				result = results.getInt(results.findColumn("count"));
			}
		}
		catch (SQLException sqle) {
			error(sqle);
			
		}
		return result;
	}
	
	/**
	 * Returns the number of earthquakes above a specified magnitude
	 * @param mag The magnitude to be checked
	 * @return The number of entries above the magnitude, or -1 if error
	 */
	
	public int getEarthquakesWithMagnitude(float mag) {
		int result = 0;
		try {
			PreparedStatement s = connection.prepareStatement("SELECT COUNT(*) AS Number FROM earthquakes WHERE mag >= ?");
			s.setFloat(1, mag);
			ResultSet results = s.executeQuery();
			while(results.next()) {
				result = results.getInt(1);
			}
		} catch(SQLException sqle) {
			return -1;
		}
		return result;
	}
	
	/**
	 * Returns the earthquakes within a certain year and above a set magnitude in JSON format
	 * @param year The year to search for
	 * @param mag The magnitude to search above
	 * @return JSONArray of all earthquakes in specified format
	 */
	
	public JSONArray getEarthquakesByYear(int year, float mag) {
		JSONArray result = null;
		JSONBuilder earthquakes = new JSONBuilder();
		try {
			PreparedStatement s = connection.prepareStatement("SELECT * FROM earthquakes WHERE time LIKE ? AND mag >= ? ORDER BY time ASC");
			s.setString(1, year + "%");
			s.setFloat(2, mag);
			ResultSet results = s.executeQuery();
			
			while(results.next()) { //Converts query results into variables to be used later by JSONBuilder
				LocalDateTime datetime = LocalDateTime.parse(results.getString(results.findColumn("time")));
				float magnitude = results.getFloat(results.findColumn("mag"));
				double latitude = results.getDouble(results.findColumn("latitude"));
				String description = results.getString(results.findColumn("place"));
				double longitude = results.getDouble(results.findColumn("longitude"));
				String id = results.getString(results.findColumn("id"));
				earthquakes.earthquakeYearToJSON(datetime, magnitude, longitude, latitude, description, id);
			}
			
			result = earthquakes.JSONReturn();
		} catch(SQLException sqle) {
			error(sqle);
		}

		return result;
	}
	
	/**
	 * Returns the first 10 earthquakes closest a specified location and of a higher or equal provided magnitude
	 * @param longi Longitude of location
	 * @param lat Latitude of location
	 * @param mag Magnitude that earthquakes have to be equal or higher than
	 * @return XML format of 10 earthquakes in specified format
	 */
	
	public Writer getEarthquakesByLocation(double longi, double lat, float mag) {
		Writer result = null;
     	XMLBuilder earthquakes = new XMLBuilder();
		try {
			PreparedStatement s = connection.prepareStatement("SELECT * FROM earthquakes WHERE mag >= ? "
					+ "ORDER BY (((? - latitude) * (? - latitude)) + 0.595 * ((? - longitude) * (? - longitude)))"
					+ "ASC LIMIT 10");
			s.setFloat(1, mag);
			s.setDouble(2, lat);
			s.setDouble(3, lat);
			s.setDouble(4, longi);
			s.setDouble(5, longi);
			
			ResultSet results = s.executeQuery();
			while(results.next()) { //Assigns query values into variables to be used in XMLBuilder
				LocalDateTime datetime = LocalDateTime.parse(results.getString(results.findColumn("time")));
				float magnitude = results.getFloat(results.findColumn("mag"));
				double latitude = results.getDouble(results.findColumn("latitude"));
				String description = results.getString(results.findColumn("place"));
				double longitude = results.getDouble(results.findColumn("longitude"));
				String id = results.getString(results.findColumn("id"));
				earthquakes.earthquakeLocationToXML(datetime, magnitude, longitude, latitude, description, id);
			}
			
			result = earthquakes.XMLReturn();
			
		} catch(SQLException sqle) {
			error(sqle);
		}
		
		return result;
	}
	
	/**
	 * Closes the connection to the database, required by AutoCloseable interface.
	 */
	@Override
	public void close() {
		try {
			if ( !connection.isClosed() ) {
				connection.close();
			}
		}
		catch(SQLException sqle) {
			error(sqle);
		}
	}
	
	/**
	 * Prints out the details of the SQL error that has occurred, and exits the programme
	 * @param sqle Exception representing the error that occurred
	 */
	private void error(SQLException sqle) {
		System.err.println("Problem Accessing Database! " + sqle.getClass().getName());
		sqle.printStackTrace();
		System.exit(1);
	}
	
	


}
