package com.fms.utility;

import javax.servlet.ServletContext;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;

public class MyServletContextListener implements ServletContextListener{

	@Override
	public void contextInitialized(ServletContextEvent sce) {
		// TODO Auto-generated method stub
		ServletContext ctx = sce.getServletContext(); 

		String url = ctx.getInitParameter("DBURL"); 
		String u = ctx.getInitParameter("DBUSER"); 
		String p = ctx.getInitParameter("DBPWD"); 

	    //create database connection from init parameters and set it to context 
	    //DatabaseManager dbManager = new DatabaseManager(url, u, p); 
	    //ctx.setAttribute("DBManager", dbManager); 
	    System.out.println("Database connection initialized for Application." + url + "/" + u + "/" + p); 
		
	}

	@Override
	public void contextDestroyed(ServletContextEvent sce) {
		// TODO Auto-generated method stub
		ServletContext ctx = sce.getServletContext(); 
	    //DatabaseManager dbManager = (DatabaseManager)ctx.getAttribute("DBManager"); 
	    //dbManager.closeConnection(); 
	    System.out.println("Database connection closed for Application."); 
	}
}
