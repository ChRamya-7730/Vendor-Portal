package Com.Vendors.Repo;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import Com.Vendors.Entity.User;

public interface UserRepository extends JpaRepository<User, String> {
	 Optional<User> findByEmailAndRole(String email, String role);
	 
	  List<User> findByRole(String role); 
}


