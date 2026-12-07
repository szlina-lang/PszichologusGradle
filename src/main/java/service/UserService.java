package service;

import models.Client;
import models.Psychologist;
import models.User;
import repository.ClientRepository;
import repository.PsychologistRepository;
import repository.UserRepository;

import java.util.List;

public class UserService {
	public UserRepository userRepository = UserRepository.getInstance ();
	public PsychologistRepository psychologistRepository = PsychologistRepository.getInstance ();
	public ClientRepository clientRepository = ClientRepository.getInstance ();
	
	public User createClientUser (Client client, String username) {
		String clientId = client.getClientId ();
		
		User clientUser = new User (username, clientId);
		
		userRepository.addClientUser (clientUser);
		return clientUser;
	}
	
	public User createPsychologistUser (Psychologist psychologist, String username) {
		String psychologistId = psychologist.getPsychologistId ();
		
		User psychologistUser = new User (username, psychologistId);
		psychologist.setUser (psychologistUser);
		userRepository.addPsychologistUser (psychologistUser);
		return psychologistUser;
	}
	public List<User> getAllPsychologistUser (){
		return userRepository.getPsychologistUserList ();
	}
	
	
}
