package repository;

import java.io.*;
import java.util.List;

import com.google.gson.Gson;
import com.google.gson.JsonDeserializer;
import com.google.gson.stream.JsonReader;

import java.nio.charset.StandardCharsets;

public class DataSaver {
	
	private RootObject readJson () throws FileNotFoundException {
		
		Gson gson = new Gson ();
		
		String filename = "src/main/resources/PsychologistData.json";
		
		try (JsonReader reader = new JsonReader(new FileReader(filename, StandardCharsets.UTF_8))){
			
			return gson.fromJson(reader, RootObject.class);
		}
		catch (IOException e){
			throw new IllegalStateException ("Data loading was unsuccessful!", e);
		}
		
	}
	
	public void load() throws FileNotFoundException {
		RootObject data = readJson ();
		
		for (RootObject.Specialization specialization: data.getSpecializations ()){
			System.out.println (specialization.getSpecId ());
			System.out.println (specialization.getName ());
			System.out.println (specialization.getDescription ());
			System.out.println (specialization.isActive ());
		}
	}
	
}