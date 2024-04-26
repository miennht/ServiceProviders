package com.fms.utility;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.logging.ConsoleHandler;
import java.util.logging.ErrorManager;
import java.util.logging.FileHandler;
import java.util.logging.Filter;
import java.util.logging.Formatter;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogManager;
import java.util.logging.LogRecord;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;
import java.util.logging.StreamHandler;

public class MyLogger_NOTINUSE {
	static private final int 		LOG_FILE_LIMIT = 1024 * 1024;
	static private final int 		LOG_FILE_COUNT = 10;
	static private final boolean 	LOG_FILE_APPEND = true;
    static private FileHandler 		fileTxt;
    static private SimpleFormatter 	formatterTxt;

    static private FileHandler fileHTML;
    static private Formatter formatterHTML;

    static public void setup(String fileDir, String subDir, String fileName) throws IOException {
    	
        //Get the global logger to configure it
        Logger logger = Logger.getLogger(Logger.GLOBAL_LOGGER_NAME);

        // suppress the logging output to the console
        Logger rootLogger 	= Logger.getLogger("");
        Handler[] handlers 	= rootLogger.getHandlers();
        if (handlers[0] instanceof ConsoleHandler) {
            rootLogger.removeHandler(handlers[0]);
        }
        logger.setLevel(Level.INFO);
        //Determine if the log file exists for today
        File directory = new File(fileDir + "\\" + subDir);    
        if (!directory.exists()){
            directory.mkdirs();            
        }
        else{        	
        	System.out.println("Inside MyLogger, subdir exists, append the content.");
        } 
        
        if (fileTxt != null || fileHTML != null) {
        	System.out.println("Both fileTxt are fileHTML are not null");
            logger.removeHandler(fileTxt);
            logger.removeHandler(fileHTML);
            fileTxt.close(); //Release any file lock.
            fileTxt.close();   
        }

        fileTxt 	= new FileHandler(directory + "\\" + fileName + ".%u.%g.txt", LOG_FILE_LIMIT, LOG_FILE_COUNT, LOG_FILE_APPEND);
        fileHTML 	= new FileHandler(directory + "\\" + fileName + ".%u.%g.html", LOG_FILE_LIMIT, LOG_FILE_COUNT, LOG_FILE_APPEND);
        
        //fileTxt 	= rotate(directory + "\\" + fileName + ".%u.%g.txt", LOG_FILE_LIMIT, LOG_FILE_COUNT, LOG_FILE_APPEND);
        //fileHTML 	= rotate(directory + "\\" + fileName + ".%u.%g.html", LOG_FILE_LIMIT, LOG_FILE_COUNT, LOG_FILE_APPEND);
        
        // create a TXT formatter
        formatterTxt = new SimpleFormatter();
        fileTxt.setFormatter(formatterTxt);
        fileTxt.setFilter(new MyLogFilter_NOTINUSE());
        logger.addHandler(fileTxt);

        // create an HTML formatter
        formatterHTML = new MyHtmlFormatter_NOTINUSE();
        fileHTML.setFormatter(formatterHTML);
        fileHTML.setFilter(new MyLogFilter_NOTINUSE());
        logger.addHandler(fileHTML);
        
    }
    /*
    private static FileHandler rotate(String pattern, int limit, int count, boolean append) throws IOException {
        if (pattern == null) {
            LogManager m = LogManager.getLogManager();
            String p = FileHandler.class.getName();
            pattern = m.getProperty(p + ".pattern");
            if (pattern == null) {
                pattern = "%h/java%u.log";
            }
        }

        new FileHandler(pattern, 0, count, false).close(); //Trigger rotate.
        return new FileHandler(pattern, limit, count, append);
    }
    */
    private static FileHandler rotate(String pattern, int limit, int count, boolean append) {
        
        try {
            
            FileHandler rotate = new FileHandler(pattern, 0, count, false);
            rotate.setFormatter(new SimpleFormatter()); //empty tail.
            rotate.close();

            return new FileHandler(pattern, limit, count, true);

        } catch (RuntimeException | IOException e) {
            e.printStackTrace();
        }
        return null;
    }

}