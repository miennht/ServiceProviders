package com.fms.utility;

import java.util.UUID;

import org.apache.logging.log4j.ThreadContext;

public class FMSThreadContextConfigutation {

	public static void setLogParams(String ipAddress, String hostName, String methodName, String loginId, String customerId, String orderId, String transactionId) {
		ThreadContext.put("id", UUID.randomUUID().toString());
	    ThreadContext.put("ipAddress", ipAddress);
	    ThreadContext.put("hostName", hostName);
	    ThreadContext.put("methodName", methodName);
	    ThreadContext.put("loginId", loginId);
	    ThreadContext.put("customerId", customerId);
	    ThreadContext.put("orderId", orderId);
	    ThreadContext.put("transactionId", transactionId);
	}
	public static void clearLogParams(){
		ThreadContext.clearAll();
	}
}
