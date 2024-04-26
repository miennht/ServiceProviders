package fantasticmassage.com;
import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.app.DialogFragment;
import android.content.Context;
import android.content.DialogInterface;

@SuppressLint("NewApi")
public class AlertDialogFragment extends DialogFragment{

	/*public AlertDialogFragment newInstance(){
		return new AlertDialogFragment();
	}*/
	
	/*@Override 
	public Dialog onCreateDialog (Bundle savedInstanceState){
		return new AlertDialog.Builder(getActivity())
					.setMessage("Do you really want to exit?")
					//User cannot dismiss dialog by hitting back button 
					.setCancelable(false)
					.setNegativeButton("No", new DialogInterface.OnClickListener() {
						
						public void onClick(DialogInterface dialog, int id) {
							// TODO Auto-generated method stub
							continueMethod(dialog, false);
						}
					})
					.setPositiveButton ("Yes", new DialogInterface.OnClickListener() {
						
						public void onClick(DialogInterface dialog, int id) {
							// TODO Auto-generated method stub
							continueMethod(dialog, true);
						}
					})
						
					.create();
	}
	
	private void continueMethod(DialogInterface dialog, Boolean shouldContinue){
		if (!shouldContinue){
			dialog.dismiss();
		} else{
			//Do something. Here, we want to call something from the mainActivity
		}
	}*/
	/*Since onCreateDialog(Bundle savedInstanceState) is a built-in method, we can't pass parameters from the main Activity
	 *In order to pass in the "Negative Method", "Possitive Method" from the main Activity, we should build a custom "onCreateDidlog" method*/
	public void getConfirmDialog(Context mContext, String title, String msg, String positiveBtnCaption, String negativeBtnCaption, Boolean isCancelable, final AlertInterface alertInterface){
		AlertDialog.Builder builder = new AlertDialog.Builder(mContext);
		//Get dialog image
		//int imageResource = android.R.drawable.<ic_dialog_alert>;
		//Drawable image = mContext.getResources().getDrawable(imageResource);
		//builder.setIcon(image);
		builder.setTitle(title);
		builder.setMessage(msg);
		//builder.setCancelable(isCancelable);
		builder.setPositiveButton(positiveBtnCaption, new DialogInterface.OnClickListener() {
			
			public void onClick(DialogInterface dialog, int which) {
				// Yes, exit the current screen
				alertInterface.positiveMethod(dialog, which);
			}
		});
		builder.setNegativeButton(negativeBtnCaption, new DialogInterface.OnClickListener() {
			
			public void onClick(DialogInterface dialog, int which) {
				// No, stay at the current screen
				alertInterface.negativeMethod(dialog, which);
			}
		});
		AlertDialog alertDialog = builder.create();
		alertDialog.setCancelable(isCancelable);
		alertDialog.show();
		
	}
}
