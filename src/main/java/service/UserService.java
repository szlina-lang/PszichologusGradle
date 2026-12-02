package service;

import models.Szerepkor;
import models.User;
import repository.UserRepository;

import java.util.ArrayList;
import java.util.List;

public class UserService {
	public UserRepository userRepository = new UserRepository ();
	
	public User createUser (String username, Szerepkor szerepkor){
		return new User (username, szerepkor);
	}
}
