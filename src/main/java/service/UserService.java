package service;

import models.User;
import repository.UserRepository;

public class UserService {
	public UserRepository userRepository = new UserRepository ();
	
	public User createUser (String username, Szerepkor szerepkor){
		return new User (username, szerepkor);
	}
}
