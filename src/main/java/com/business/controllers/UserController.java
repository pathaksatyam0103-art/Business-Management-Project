package com.business.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.business.entities.User;
import com.business.services.UserServices;

@Controller
public class UserController
{
	@Autowired
	private UserServices services;

	@PostMapping("/addingUser")
	public String  addUser(@ModelAttribute User user)
	{
		System.out.println(user);
		this.services.addUser(user);
		return "redirect:/admin/services";
	}
	
	@PostMapping("/register")
	public String registerUser(@ModelAttribute User user, 
	                          @RequestParam(value = "unumber", required = false) String phoneNumberStr,
	                          Model model)
	{
		try {
			// Validate required fields
			if (user.getUname() == null || user.getUname().trim().isEmpty()) {
				model.addAttribute("error", "Name is required.");
				return "Register";
			}
			if (user.getUemail() == null || user.getUemail().trim().isEmpty()) {
				model.addAttribute("error", "Email is required.");
				return "Register";
			}
			if (user.getUpassword() == null || user.getUpassword().trim().isEmpty()) {
				model.addAttribute("error", "Password is required.");
				return "Register";
			}
			
			// Handle phone number conversion
			if (phoneNumberStr != null && !phoneNumberStr.trim().isEmpty()) {
				try {
					Long phoneNumber = Long.parseLong(phoneNumberStr.trim());
					user.setUnumber(phoneNumber);
				} catch (NumberFormatException e) {
					model.addAttribute("error", "Invalid phone number format. Please enter 10 digits.");
					return "Register";
				}
			} else {
				model.addAttribute("error", "Phone number is required.");
				return "Register";
			}
			
			// Check if user already exists
			User existingUser = this.services.getUserByEmail(user.getUemail());
			if (existingUser != null) {
				model.addAttribute("error", "Email already registered. Please login instead.");
				return "Register";
			}
			
			// Initialize orders list to null to avoid issues
			user.setOrders(null);
			
			this.services.addUser(user);
			model.addAttribute("success", "Registration successful! Please login.");
			return "redirect:/login?registered=true";
		} catch (Exception e) {
			e.printStackTrace(); // Log the exception
			String errorMsg = e.getMessage();
			if (errorMsg == null || errorMsg.isEmpty()) {
				errorMsg = "An unexpected error occurred";
			}
			model.addAttribute("error", "Registration failed: " + errorMsg + ". Please try again.");
			return "Register";
		}
	}

	@GetMapping("/updatingUser/{id}")
	public String updateUser(@ModelAttribute User user, @PathVariable("id") int id)
	{
		this.services.updateUser(user, id);
		return "redirect:/admin/services";
	}

	@GetMapping("/deleteUser/{id}")
	public String deleteUser(@PathVariable("id" )int id)
	{
		this.services.deleteUser(id);
		return "redirect:/admin/services";
	}



}
