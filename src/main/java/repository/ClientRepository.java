package repository;
import models.Client;
import models.User;

import java.util.ArrayList;
import java.util.List;

public class ClientRepository {
	
	public ClientRepository () {
	}
	
	private static final ClientRepository instance = new ClientRepository ();
	
	public static ClientRepository getInstance () {
		return instance;
	}
	
	List<Client> clientList = new ArrayList<> ();
	public User user;
	
	
}
