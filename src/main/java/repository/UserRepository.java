package repository;

import models.Psychologist;
import models.User;

import java.util.ArrayList;
import java.util.List;

public class UserRepository {
	public List<User> userList = new ArrayList<> ();
	
	public UserRepository () {
	}
	
	private static final UserRepository instance = new UserRepository ();
	
	public static UserRepository getInstance () {
		return instance;
	}
	
	public void add(User user){
		 userList.add (user);
	}
	
}
