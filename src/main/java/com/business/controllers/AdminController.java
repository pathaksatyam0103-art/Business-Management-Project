package com.business.controllers;

import java.security.Principal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpSession;

import com.business.basiclogics.Logic;
import com.business.entities.Admin;
import com.business.entities.Orders;
import com.business.entities.Product;
import com.business.entities.User;
import com.business.loginCredentials.AdminLogin;
import com.business.loginCredentials.UserLogin;
import com.business.services.AdminServices;
import com.business.services.OrderServices;
import com.business.services.ProductServices;
import com.business.services.UserServices;

import jakarta.validation.Valid;

@Controller
public class AdminController {
	@Autowired
	private UserServices services;
	@Autowired
	private AdminServices adminServices;
	@Autowired
	private ProductServices productServices;	
	@Autowired
	private OrderServices orderServices;

	// Validating login 
	@GetMapping("/adminLogin")
	public String  getAllData(  @ModelAttribute("adminLogin") AdminLogin login, Model model)
	{
		String email=login.getEmail();
		String password=login.getPassword();
		if(adminServices.validateAdminCredentials(email, password))
		{
			return "redirect:/admin/services";
		}
		else {
			model.addAttribute("error", "Invalid email or password");
			return "Login";
		}

	}

	@PostMapping("/userlogin")
	public String userLogin(@ModelAttribute("userLogin") UserLogin login, Model model, HttpSession session)
	{
		try {
			String email = login.getUserEmail();
			String password = login.getUserPassword();
			
			// Validate input
			if (email == null || email.trim().isEmpty() || password == null || password.trim().isEmpty()) {
				model.addAttribute("error2", "Email and password are required");
				return "Login";
			}
			
			// Trim whitespace
			email = email.trim();
			password = password.trim();
			
			if(services.validateLoginCredentials(email, password))
			{
				User user = this.services.getUserByEmail(email);
				if (user != null) {
					// Store user in session
					session.setAttribute("user", user);
					session.setAttribute("userEmail", email);
					
					List<Orders> orders = this.orderServices.getOrdersForUser(user);
					List<Product> allProducts = this.productServices.getAllProducts();
					model.addAttribute("orders", orders);
					model.addAttribute("products", allProducts);
					model.addAttribute("name", user.getUname());
					return "BuyProduct";
				} else {
					model.addAttribute("error2", "User not found");
					return "Login";
				}
			}
			else
			{
				model.addAttribute("error2", "Invalid email or password");
				return "Login";
			}
		} catch (Exception e) {
			e.printStackTrace();
			model.addAttribute("error2", "Login failed: " + e.getMessage());
			return "Login";
		}
	}
	//Searching Product By Name
	@PostMapping("/product/search")
	public String seachHandler(@RequestParam("productName") String name, Model model, HttpSession session)
	{
		User user = (User) session.getAttribute("user");
		if (user == null) {
			return "redirect:/login";
		}

		Product product = this.productServices.getProductByName(name);
		List<Orders> orders = this.orderServices.getOrdersForUser(user);
		List<Product> allProducts = this.productServices.getAllProducts();
		
		model.addAttribute("orders", orders);
		model.addAttribute("products", allProducts);
		model.addAttribute("name", user.getUname());
		
		if(product == null)
		{
			model.addAttribute("message", "SORRY...!  Product Unavailable");
			model.addAttribute("product", null);
			return "BuyProduct";
		}
		
		model.addAttribute("product", product);
		return "BuyProduct";
	}

	//Providing services 
	@GetMapping("/admin/services")
	public String returnBack(Model model)
	{
		List<User> users= this.services.getAllUser();
		List<Admin>admins=this.adminServices.getAll(); 
		List<Product>products=this.productServices.getAllProducts();
		List<Orders> orders = this.orderServices.getOrders();
		model.addAttribute("users",users);
		model.addAttribute("admins", admins);
		model.addAttribute("products", products);
		model.addAttribute("orders", orders);

		return "Admin_Page";
	}

	//Invoking addAdmin Page
	@GetMapping("/addAdmin")
	public String addAdminPage()
	{
		return "Add_Admin";
	}

	//Handling AddAdmin
	@PostMapping("addingAdmin")
	public String addAdmin( @ModelAttribute Admin admin)
	{

		this.adminServices.addAdmin(admin);
		return "redirect:/admin/services";

	}

	//invoking updateAdmin Page
	@GetMapping("/updateAdmin/{adminId}")
	public String update(@PathVariable("adminId") int id,Model model)
	{
		Admin admin = this.adminServices.getAdmin(id);
		model.addAttribute("admin", admin);
		return "Update_Admin";
	}

	//Handling Update Page
	@GetMapping("/updatingAdmin/{id}")
	public String updateAdmin(@ModelAttribute Admin admin,@PathVariable("id") int id)
	{
		this.adminServices.update(admin, id);
		return "redirect:/admin/services";
	}

	//IHandling delete operation
	@GetMapping("/deleteAdmin/{id}")
	public String deleteAdmin(@PathVariable("id") int id)
	{
		this.adminServices.delete(id);
		return "redirect:/admin/services";
	}

	//Invoking AddProduct Page
	@GetMapping("/addProduct")
	public String addProduct()
	{
		return "Add_Product";
	}

	//Invoking Update Product Page
	@GetMapping("/updateProduct/{productId}")
	public String updateProduct(@PathVariable("productId") int id,Model model)
	{
		Product product=this.productServices.getProduct(id);
		System.out.println(product);
		model.addAttribute("product", product);
		return "Update_Product";
	}

	//Invoking AddUser Page
	@GetMapping("/addUser")
	public String addUser()
	{
		return "Add_User";
	}

	//Invoking UpdateUser Page
	@GetMapping("/updateUser/{userId}")
	public String updateUserPage(@PathVariable("userId") int id,Model model)
	{
		User user = this.services.getUser(id);
		model.addAttribute("user", user);
		return "Update_User";
	}
	//Placing  Order
	@PostMapping("/product/order")
	public String orderHandler(@ModelAttribute() Orders order, Model model, HttpSession session)
	{
		User user = (User) session.getAttribute("user");
		if (user == null) {
			return "redirect:/login";
		}
		
		try {
			double totalAmount = Logic.countTotal(order.getoPrice(), order.getoQuantity());
			order.setTotalAmmout(totalAmount);
			order.setUser(user);
			Date d = new Date();
			order.setOrderDate(d);
			this.orderServices.saveOrder(order);
			model.addAttribute("amount", totalAmount);
			return "Order_success";
		} catch (Exception e) {
			e.printStackTrace();
			model.addAttribute("error", "Order failed: " + e.getMessage());
			List<Orders> orders = this.orderServices.getOrdersForUser(user);
			List<Product> allProducts = this.productServices.getAllProducts();
			model.addAttribute("orders", orders);
			model.addAttribute("products", allProducts);
			model.addAttribute("name", user.getUname());
			return "BuyProduct";
		}
	}

	@GetMapping("/product/back")
	public String back(Model model, HttpSession session)
	{
		User user = (User) session.getAttribute("user");
		if (user == null) {
			return "redirect:/login";
		}
		
		List<Orders> orders = this.orderServices.getOrdersForUser(user);
		List<Product> allProducts = this.productServices.getAllProducts();
		model.addAttribute("orders", orders);
		model.addAttribute("products", allProducts);
		model.addAttribute("name", user.getUname());
		return "BuyProduct";
	}

}
