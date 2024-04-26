package fantasticmassage.com;

import android.content.DialogInterface;

public interface AlertInterface {
	public abstract void positiveMethod (DialogInterface dialog, int id);
	public abstract void negativeMethod (DialogInterface dialog, int id);
}
