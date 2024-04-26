package fantasticmassage.com;

import java.util.Calendar;
import android.annotation.SuppressLint;
import android.app.DatePickerDialog;
import android.app.Dialog;
import android.app.DialogFragment;
import android.os.Bundle;
import android.widget.DatePicker;

@SuppressLint("NewApi")
public class DatePickerFragment extends DialogFragment implements DatePickerDialog.OnDateSetListener{
	@Override
	public Dialog onCreateDialog(Bundle savedInstanceState) {
	
		// Set the current date in the DatePickerFragment
		final Calendar c = Calendar.getInstance();
		int year = c.get(Calendar.YEAR);
		int month = c.get(Calendar.MONTH);
		int day = c.get(Calendar.DAY_OF_MONTH);
		System.out.println("Inside onCreateDialog");
		// Create a new instance of DatePickerDialog and return it
		return new DatePickerDialog(getActivity(), this, year, month, day);
	}
	
	//Note: MienNguyen 02/28/2017 The onDateSet method below was designated as a Callback method to DatePickerFragmentActivity.onDateSet() 
	//to update the UI. However, doing so is just for only one datetime field in the DatePickerFragmentActivity.
	//It doesn't show in which field the DatePickerDialog was called.
	//There are two solutions: 1)  Implement custom DialogFragment that takes some flag which lets me later to show for which field date is displayed
	//2) Do Override onDateSet method in the main activity to indicate the field for which the DialogFragment is shown (Refer to RegisterCustomerActivity for details) 
	@Override
	public void onDateSet(DatePicker view, int year, int monthOfYear, int dayOfMonth) {
	
		/*System.out.println ("Inside onDateSet");
		((OnDateSetListener) getActivity()).onDateSet(view, year,
				monthOfYear, dayOfMonth);
		*/
	}

}


