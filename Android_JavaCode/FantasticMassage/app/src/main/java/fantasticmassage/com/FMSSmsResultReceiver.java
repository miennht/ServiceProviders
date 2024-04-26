package fantasticmassage.com;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.provider.Telephony;
import android.telephony.SmsManager;
import android.telephony.SmsMessage;

import androidx.annotation.RequiresApi;
import utility.Params;

public class FMSSmsResultReceiver extends BroadcastReceiver {
    private static FMSMessageListenerInterface mListener;
    @RequiresApi(api = Build.VERSION_CODES.M)
    @Override
    public void onReceive(Context context, Intent intent) {
        // A simple result Toast text.
        String result = null;

        // Get the result action. // Retrieve the recipient's number and message.
        String action = intent.getAction();
        String number = intent.getStringExtra(Params.SMS_EXTRA_NUMBER);
        String message = intent.getStringExtra(Params.SMS_EXTRA_MESSAGE);

        // This is the result for a send.
        if (Params.SMS_SENT_ACTION.equals(action)) {
            int resultCode = getResultCode();
            result = "Send result : " + translateSentResult(resultCode);

            // The current send is complete. Send the next one.
            FMSSmsManager.sendNextMessage();
            /*
            List<String> numberList = new ArrayList<>();
            List<String> msgList = new ArrayList<>();
            String artistReplyMsg = "YES";
            System.out.println("Inside SmsResultReceiver, message: " + message);
            if (message == "YES") {
                msgList.add("The Artist accepted your order, you are all set.");
                numberList.add(number);
                FMSSmsManager fmsSmsManager = FMSSmsManager.newInstance(context, numberList, msgList);
                fmsSmsManager.sendNextMessage();

            } else if (artistReplyMsg == "NO") {
                msgList.add("The Artist declined your order, please book another time or another server.");
                numberList.add(number);
                FMSSmsManager fmsSmsManager = FMSSmsManager.newInstance(context, numberList, msgList);
                fmsSmsManager.sendNextMessage();
            }
            */
        }
        // This is the result for a delivery.
        else if (Params.SMS_DELIVERED_ACTION.equals(action)) {
            SmsMessage sms = null;

            // A delivery result comes from the service
            // center as a simple SMS in a single PDU.
            byte[] pdu = intent.getByteArrayExtra("pdu");
            String format = intent.getStringExtra("format");

            // Construct the SmsMessage from the PDU.
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT && format != null) {
                sms = SmsMessage.createFromPdu(pdu, format);
            }
            else {
                sms = SmsMessage.createFromPdu(pdu);
            }
            // getResultCode() is not reliable for delivery results.
            // We need to get the status from the SmsMessage.
            result = "Delivery result : " + translateDeliveryStatus(sms.getStatus());

            //After creating message object we can get all information from this object and send back to UI(Any where you want)
            //For sending this information I am using listener called (MessageListener.java) interface.
            /*
            String deliveredMessage = "Sender : " + sms.getDisplayOriginatingAddress()
                                    + "Email From: " + sms.getEmailFrom()
                                    + "Emal Body: " + sms.getEmailBody()
                                    + "Display message body: " + sms.getDisplayMessageBody()
                                    + "Time in millisecond: " + sms.getTimestampMillis()
                                    + "Message: " + sms.getMessageBody();
            mListener.messageReceived(deliveredMessage);
            */

        }

        result = "To " + number + ", " + message + "\n" + result;
        System.out.println("Inside SmsResultReceiver, result: " + result);
        //Toast.makeText(context, result, Toast.LENGTH_LONG).show();//Instead of toasting here, we use the interface
        mListener.messageReceived(result);
    }
    public static void bindListener(FMSMessageListenerInterface listener){
        mListener = listener;
    }
    String translateSentResult(int resultCode) {
        switch (resultCode) {
            case Activity.RESULT_OK:
                return "Activity.RESULT_OK";
            case SmsManager.RESULT_ERROR_GENERIC_FAILURE:
                return "SmsManager.RESULT_ERROR_GENERIC_FAILURE";
            case SmsManager.RESULT_ERROR_RADIO_OFF:
                return "SmsManager.RESULT_ERROR_RADIO_OFF";
            case SmsManager.RESULT_ERROR_NULL_PDU:
                return "SmsManager.RESULT_ERROR_NULL_PDU";
            case SmsManager.RESULT_ERROR_NO_SERVICE:
                return "SmsManager.RESULT_ERROR_NO_SERVICE";
            default:
                return "Unknown error code";
        }
    }

    String translateDeliveryStatus(int status) {
        switch (status) {
            case Telephony.Sms.STATUS_COMPLETE:
                return "Sms.STATUS_COMPLETE";
            case Telephony.Sms.STATUS_FAILED:
                return "Sms.STATUS_FAILED";
            case Telephony.Sms.STATUS_PENDING:
                return "Sms.STATUS_PENDING";
            case Telephony.Sms.STATUS_NONE:
                return "Sms.STATUS_NONE";
            default:
                return "Unknown status code";
        }
    }

}
