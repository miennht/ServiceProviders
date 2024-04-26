package fantasticmassage.com;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.DriverManager;

import android.util.Log;

public class ConnectionClass_TOBEDELETED {
	String className = "net.sourceforge.jtds.jdbc.Driver";
	String ip = "192.168.1.93";
	String db = "FMS";
	String userID = "FMSSERVICEACCOUNT";
	String pass = "service@3";
	
	public Connection CONN(){
		Connection conn = null;
		String connURL = null;
		try{
			Class.forName(className);
			connURL = "jdbc:jtds:sqlserver://" + ip + 
					  ";databaseName=" + db + ";user=" + userID + ";password=" + pass + ";";
			conn = DriverManager.getConnection(connURL);
		} catch (ClassNotFoundException ce){
			Log.e("ERORR", ce.getMessage());
		} catch (SQLException se) {
			Log.e("ERROR", se.getMessage());
		} catch (Exception ex) {
			Log.e("ERROR", ex.getMessage());
		}
		return conn;
	}
}
