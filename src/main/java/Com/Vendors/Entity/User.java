package Com.Vendors.Entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class User {
    @Id
    private String email;
    private String name;
    private String password;
    private String mobile;
    private int age;
    private String address;
    private String role; // 'admin' or 'vendor'
    
    
    
	public User() {
		super();
		// TODO Auto-generated constructor stub
	}
	public User(String email, String name, String password, String mobile, int age, String address, String role) {
		super();
		this.email = email;
		this.name = name;
		this.password = password;
		this.mobile = mobile;
		this.age = age;
		this.address = address;
		this.role = role;
	}
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getPassword() {
		return password;
	}
	public void setPassword(String password) {
		this.password = password;
	}
	public String getMobile() {
		return mobile;
	}
	public void setMobile(String mobile) {
		this.mobile = mobile;
	}
	public int getAge() {
		return age;
	}
	public void setAge(int age) {
		this.age = age;
	}
	public String getAddress() {
		return address;
	}
	public void setAddress(String address) {
		this.address = address;
	}
	public String getRole() {
		return role;
	}
	public void setRole(String role) {
		this.role = role;
	}
    
        
}
