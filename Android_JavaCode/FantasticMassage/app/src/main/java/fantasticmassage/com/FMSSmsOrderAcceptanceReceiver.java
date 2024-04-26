package fantasticmassage.com;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.provider.Telephony;
import android.telephony.SmsMessage;
import android.widget.Toast;

import androidx.annotation.RequiresApi;

public class FMSSmsOrderAcceptanceReceiver extends BroadcastReceiver {

    @RequiresApi(api = Build.VERSION_CODES.M)
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        System.out.println("Inside FMSSmsOrderAcceptanceReceiver, action: " + action);
        if (action.equals(Telephony.Sms.Intents.SMS_RECEIVED_ACTION) && intent.getExtras() != null) {
            Object[] objects = (Object[]) intent.getExtras().get("pdus");
            String smsMessageStr = "";
            for (int i = 0; i < objects.length; ++i) {
                SmsMessage smsMessage = SmsMessage.createFromPdu((byte[]) objects[i]);

                String smsBody = smsMessage.getMessageBody();
                String address = smsMessage.getOriginatingAddress();

                smsMessageStr += "SMS From: " + address + " SMS Message: " + smsBody + "\n";
                System.out.println("smsMessageStr:" + smsMessageStr);
            }
            //MIEN NOTE 4/22/2021: Don't know why the smsMessageStr came out the for loop null
            Toast.makeText(context, smsMessageStr, Toast.LENGTH_SHORT).show();

            //this will update the UI with message
            //SmsActivity inst = SmsActivity.newIntance();
            //inst.updateList(smsMessageStr);

            // Start Application's  SmsActivity activity
            Intent smsIntent=new Intent(context, SmsActivity.class);
            smsIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            smsIntent.putExtra("sms_str", smsMessageStr);
            context.startActivity(smsIntent);
        }
    }
}
