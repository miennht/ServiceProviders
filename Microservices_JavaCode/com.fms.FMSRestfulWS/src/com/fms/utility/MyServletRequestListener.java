package com.fms.utility;
import javax.servlet.ServletRequest;
import javax.servlet.ServletRequestEvent;
import javax.servlet.ServletRequestListener;

public class MyServletRequestListener implements ServletRequestListener {

	@Override
	public void requestInitialized(ServletRequestEvent sre) {
		// TODO Auto-generated method stub

        
        ServletRequest servletRequest = sre.getServletRequest(); 
        System.out.println("ServletRequest initialized. Remote IP=" + servletRequest.getRemoteAddr());
        
	}
	@Override
	public void requestDestroyed(ServletRequestEvent sre) {
		// TODO Auto-generated method stub
		
		ServletRequest servletRequest = sre.getServletRequest(); 
		System.out.println("ServletRequest destroyed. Remote IP="  + servletRequest.getRemoteAddr()); 
		
	}
	
}
