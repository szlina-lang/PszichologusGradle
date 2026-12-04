package repository;

import models.User;

import java.util.ArrayList;
import java.util.List;

public class UserRepository {
	
	public UserRepository () {
	}
	
	private static final UserRepository instance = new UserRepository ();
	
	public static UserRepository getInstance () {
		return instance;
	}
	
	public List<User> psychologistUserList = new ArrayList<> ();
	public List<User> clientUserList = new ArrayList<> ();
	
	
	public void addPsychologistUser (User user) {
		psychologistUserList.add (user);
	}
	
	public void addClientUser (User user) {
		clientUserList.add (user);
	}
	
	public List<User> getPsychologistUserList(){
		return psychologistUserList;
	}
	
	public List<User> getClientUserList(){
		return clientUserList;
	}
	
}
