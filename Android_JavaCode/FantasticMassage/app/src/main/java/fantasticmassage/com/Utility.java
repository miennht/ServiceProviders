package fantasticmassage.com;

import java.util.ArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

//import org.mindrot.jbcrypt.BCrypt;

import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;

public class Utility {
	private static Pattern pattern;
    private static Matcher matcher;
    //Email Pattern
    private static final String EMAIL_PATTERN = 
    		"^[_A-Za-z0-9-\\+]+(\\.[_A-Za-z0-9-]+)*@"
    				+ "[A-Za-z0-9-]+(\\.[A-Za-z0-9]+)*(\\.[A-Za-z]{2,})$";
	private static final int MAX_LENGTH = 4;
    //Phone Pattern
    /*
     * The regex code accepts a phone number between 10-25 chars length. 
     * The chars can be numbers, parentheses(), hypens, periods & may contain + sign in the beginning and can contain whitespaces in between.
	The valid phone numbers with the above regex validations are
	1) +33 (0)1 60 72 91 62 - Mary contact number
	2) 1-(802)-321-0361 - General sentiment contact number
	3) 080-41483223 - Indavest land line
	4) 1-(802)-321..0361 - Random contact number
     */
    private static final String PHONE_PATTERN = "^\\+?[0-9. ()-]{10,25}$";
	private static final int PASSWORD_LENGTH = 6;
    public static boolean isEmailValid(String email) {
        pattern = Pattern.compile(EMAIL_PATTERN);
        matcher = pattern.matcher(email);
        return matcher.matches();
 
    }
    public static boolean isPhoneNumberValid(String phoneNumber){
       Pattern pattern = Pattern.compile(PHONE_PATTERN);
       Matcher matcher = pattern.matcher(phoneNumber);
       return matcher.matches();
    }
	public static boolean isNotNull(String txt){
		return txt!=null && txt.trim().length()>0 ? true: false;
	}
	public static String random4Digits(){
		//generate a 4 digit integer 1000 <10000
		int randomPIN = (int)(Math.random()*9000)+1000;
		//Store integer in a string
		return String.valueOf(randomPIN);
	}
	public static String getCardType(String cardNo){

		String cardType = "";
	    ArrayList<String> listOfPattern=new ArrayList<String>();
		//Card Pattern
	    String ptVisa = "^4[0-9]{6,}$";
	    listOfPattern.add(ptVisa);
	    String ptMasterCard = "^5[1-5][0-9]{5,}$";
	    listOfPattern.add(ptMasterCard);
	    String ptAmeExp = "^3[47][0-9]{5,}$";
	    listOfPattern.add(ptAmeExp);
	    String ptDinClb = "^3(?:0[0-5]|[68][0-9])[0-9]{4,}$";
	    listOfPattern.add(ptDinClb);
	    String ptDiscover = "^6(?:011|5[0-9]{2})[0-9]{3,}$";
	    listOfPattern.add(ptDiscover);
	    String ptJcb = "^(?:2131|1800|35[0-9]{3})[0-9]{3,}$";
	    listOfPattern.add(ptJcb);
		
	    for (int i = 0; i<listOfPattern.size(); i++)
	        if(cardNo.matches(listOfPattern.get(i))){
	           System.out.println ("This is matched at position i = " + i);
	           switch(i) {
	           
		           case 0: 	cardType = "VISA";
		           			break;
		           case 1: 	cardType = "MASTER";
		           			break;
		           case 2: 	cardType = "AMEX";
		           			break;
		           case 3: 	cardType = "DINCLUB";
		           			break;
		           case 4: 	cardType = "DISCOVER";
		           			break;
		           case 5: 	cardType = "JBC";
		           			break;
		           default:	cardType = "";
		           			break;
	           }
	           
	        }
	     
		return cardType;
	}
	public static boolean isValidCCNumber(String n) {
		try {
	      /*
	      ** known as the LUHN Formula (mod10)
	      */
	      int j = n.length();
	      String [] s1 = new String[j];
	      for (int i=0; i < n.length(); i++) s1[i] = "" + n.charAt(i);
	  
	      int checksum = 0;         
	    
	      for (int i=s1.length-1; i >= 0; i-= 2) {
	        int k = 0;
	        
	        if (i > 0) {
	           k = Integer.valueOf(s1[i-1]).intValue() * 2;
	           if (k > 9) {
	              String s = "" + k;
	              k = Integer.valueOf(s.substring(0,1)).intValue() + 
	                  Integer.valueOf(s.substring(1)).intValue();
	           }
	              checksum += Integer.valueOf(s1[i]).intValue() + k;            
	        }
	        else
	           checksum += Integer.valueOf(s1[0]).intValue();            
	      }
	      return ((checksum % 10) == 0);
	    }
	    catch (Exception e) {
	      e.printStackTrace();
	      return false;
	    }
	}
	  /**
	   * Valid a Credit Card number
	   */
	public static boolean isValidCC(String number)
	    throws Exception{   
	    if ((getCardType(number)) != "")
	        return isValidCCNumber(number);
	    return false;
	}
	public static boolean isNumber(String n){
		try{
		      double d = Double.valueOf(n).doubleValue();
		      return true;
		}catch (NumberFormatException e){
		      e.printStackTrace();
		      return false;
		}
	}
	/**
	 * Formats the watched EditText to a credit card number
	 */
	public static class FourDigitCardFormatWatcher implements TextWatcher {
	    // Change this to what you want... ' ', '-' etc..
	    private static final char space = ' ';
	    @Override
	    public void onTextChanged(CharSequence s, int start, int before, int count) {
	    }
	    @Override
	    public void beforeTextChanged(CharSequence s, int start, int count, int after) {
	    }
		@Override
		public void afterTextChanged(Editable s) {
			// TODO Auto-generated method stub
			// Remove spacing char
	        if (s.length() > 0 && (s.length() % 5) == 0) {
	            final char c = s.charAt(s.length() - 1);
	            if (space == c) {
	                s.delete(s.length() - 1, s.length());
	            }
	        }
	        // Insert char where needed.
	        if (s.length() > 0 && (s.length() % 5) == 0) {
	            char c = s.charAt(s.length() - 1);
	            // Only if its a digit where there should be a space we insert a space
	            if (Character.isDigit(c) && TextUtils.split(s.toString(), String.valueOf(space)).length <= 3) {
	                s.insert(s.length() - 1, String.valueOf(space));
	            }
	        }
	        /*//validate the credit card number
	        try{
		        if(isValidCC(s.toString())==false){
		        	
		        }
	        }catch(Exception ex){
	        	ex.printStackTrace();
	        }*/

		}
	}
	//"1. A password must have at least eight characters.\n" +
	//"2. A password consists of only letters and digits.\n" +
	//"3. A password must contain at least two digits \n" +
	//"Input a password (You are agreeing to the above Terms and Conditions.): "
	public static boolean isPasswordValid(String password) {
		if (password.length() < PASSWORD_LENGTH) return false;
		int charCount = 0;
		int numCount = 0;
		for (int i = 0; i < password.length(); i++) {
			char ch = password.charAt(i);
			if (is_Numeric(ch)) numCount++;
			else if (is_Letter(ch)) charCount++;
			else return false;
		}
		return (charCount >= 2 && numCount >= 2);
	}
	public static boolean is_Letter(char ch) {
		ch = Character.toUpperCase(ch);
		return (ch >= 'A' && ch <= 'Z');
	}
	public static boolean is_Numeric(char ch) {
		return (ch >= '0' && ch <= '9');
	}
	// Define the BCrypt workload to use when generating password hashes. 10-31 is a valid value.
	/*private static final int workload = 12;
	public static String hashPassword(String password_plaintext) {
		String salt = BCrypt.gensalt(workload);
		String hashed_password = BCrypt.hashpw(password_plaintext, salt);

		return(hashed_password);
	}
	
	public static boolean checkPassword(String password_plaintext, String stored_hash) {
		boolean password_verified = false;

		if(null == stored_hash || !stored_hash.startsWith("$2a$"))
			throw new java.lang.IllegalArgumentException("Invalid hash provided for comparison");

		password_verified = BCrypt.checkpw(password_plaintext, stored_hash);

		return(password_verified);
	}*/
	/**
	  * Author: Ian Gallagher <igallagher@securityinnovation.com>
	  *
	  * This code utilizes jBCrypt, which you need installed to use.
	  * jBCrypt: http://www.mindrot.org/projects/jBCrypt/
	  */

	/*public static class Password {
	  	// Define the BCrypt workload to use when generating password hashes. 10-31 is a valid value.
		private static final int workload = 12;

		/**
		 * This method can be used to generate a string representing an account password
		 * suitable for storing in a database. It will be an OpenBSD-style crypt(3) formatted
		 * hash string of length=60
		 * The bcrypt workload is specified in the above static variable, a value from 10 to 31.
		 * A workload of 12 is a very reasonable safe default as of 2013.
		 * This automatically handles secure 128-bit salt generation and storage within the hash.
		 * @param password_plaintext The account's plaintext password as provided during account creation,
		 *			     or when changing an account's password.
		 * @return String - a string of length 60 that is the bcrypt hashed password in crypt(3) format.
		 */
		/*public String hashPassword(String password_plaintext) {
			String salt = BCrypt.gensalt(workload);
			String hashed_password = BCrypt.hashpw(password_plaintext, salt);

			return(hashed_password);
		}*/

		/**
		 * This method can be used to verify a computed hash from a plaintext (e.g. during a login
		 * request) with that of a stored hash from a database. The password hash from the database
		 * must be passed as the second variable.
		 * @param password_plaintext The account's plaintext password, as provided during a login request
		 * @param stored_hash The account's stored password hash, retrieved from the authorization database
		 * @return boolean - true if the password matches the password of the stored hash, false otherwise
		 */
		/*public boolean checkPassword(String password_plaintext, String stored_hash) {
			boolean password_verified = false;

			if(null == stored_hash || !stored_hash.startsWith("$2a$"))
				throw new java.lang.IllegalArgumentException("Invalid hash provided for comparison");

			password_verified = BCrypt.checkpw(password_plaintext, stored_hash);

			return(password_verified);
		}*/

		/**
		  * A simple test case for the main method, verify that a pre-generated test hash verifies successfully
		  * for the password it represents, and also generate a new hash and ensure that the new hash verifies
		  * just the same.
		  */
		/*public static void main(String[] args) {
			String test_passwd = "abcdefghijklmnopqrstuvwxyz";
			String test_hash = "$2a$06$.rCVZVOThsIa97pEDOxvGuRRgzG64bvtJ0938xuqzv18d3ZpQhstC";

			System.out.println("Testing BCrypt Password hashing and verification");
			System.out.println("Test password: " + test_passwd);
			System.out.println("Test stored hash: " + test_hash);
			System.out.println("Hashing test password...");
			System.out.println();

			String computed_hash = hashPassword(test_passwd);
			System.out.println("Test computed hash: " + computed_hash);
			System.out.println();
			System.out.println("Verifying that hash and stored hash both match for the test password...");
			System.out.println();

			String compare_test = checkPassword(test_passwd, test_hash)
				? "Passwords Match" : "Passwords do not match";
			String compare_computed = checkPassword(test_passwd, computed_hash)
				? "Passwords Match" : "Passwords do not match";

			System.out.println("Verify against stored hash:   " + compare_test);
			System.out.println("Verify against computed hash: " + compare_computed);

		}*/

	//}
}
