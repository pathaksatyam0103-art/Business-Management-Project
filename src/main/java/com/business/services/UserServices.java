package com.business.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.business.entities.Admin;
import com.business.entities.User;
import com.business.repositories.UserRepository;
@Component
public class UserServices 
{
	@Autowired
	private UserRepository userRepository;
		
	//Get All Users
	public List<User> getAllUser()
	{
		List<User> users = (List<User>) this.userRepository.findAll();
		return users;
	}
	
	//Get Single User
	public User getUser(int id)
	{
		Optional<User> optional = this.userRepository.findById(id);
		User user = optional.get();
		return user;
	}
	
	//Get Single User By Email
	public User getUserByEmail(String email)
	{
		if (email == null || email.trim().isEmpty()) {
			return null;
		}
		User user = this.userRepository.findUserByUemail(email);
		return user;
	}
	
	//Update
	public void updateUser(User user,int id)
	{
		user.setU_id(id);
		 this.userRepository.save(user);
	}
	
	//delete single User
	public void deleteUser(int id)
	{
		this.userRepository.deleteById(id);
	}

	//Add User
	public void addUser(User user)
	{
	this.userRepository.save(user);
	}
	
	public boolean validateLoginCredentials(String email, String password)
	{
		if (email == null || password == null || email.trim().isEmpty() || password.trim().isEmpty()) {
			return false;
		}
		
		// Get user by email directly (more efficient)
		User user = this.userRepository.findUserByUemail(email.trim());
		
		if (user != null && user.getUemail() != null && user.getUpassword() != null) {
			// Compare email and password (case-sensitive)
			return user.getUemail().trim().equals(email.trim()) && 
			       user.getUpassword().equals(password);
		}
		
		return false;
	}
	
	

}
