package repository;
import models.Client;
import models.User;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ClientRepository {
	
	public ClientRepository () {
	}
	
	private static final ClientRepository instance = new ClientRepository ();
	
	public static ClientRepository getInstance () {
		return instance;
	}
	
	List<Client> clientList = new ArrayList<> ();
	
	public List<Client> getClientList () {
		return clientList;
	}
	
	public Optional<Client> getClientById (String id){
		return clientList.stream().filter (client -> client.getClientId ().equalsIgnoreCase (id)).findFirst ();
	}
}
