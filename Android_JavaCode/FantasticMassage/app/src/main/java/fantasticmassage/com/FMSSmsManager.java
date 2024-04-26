package fantasticmassage.com;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.telephony.SmsManager;

import java.util.List;

import utility.Params;

public class FMSSmsManager{
    private static Context mContext;
    private static SmsManager mSmsManager;
    // Initialize our sample numbers list.
    private static List<String> mNumberList = null;
    // Initialize our sample message list.
    private static List<String> mMessageList = null;

    public static FMSSmsManager newInstance(Context context, List<String> numberList, List<String> messageList){
        mContext            = context;
        mNumberList         = numberList;
        mMessageList        = messageList;
        mSmsManager         = SmsManager.getDefault();

        FMSSmsManager fmsSmsManager = new FMSSmsManager();
        return fmsSmsManager;
    }
    public static void sendNextMessage() {

        // We're going to remove numbers and messages from
        // the lists as we send, so if the lists are empty, we're done.
        if (mNumberList.size() == 0) {
            return;
        }

        // The list size is a sufficiently unique request code,
        // for the PendingIntent since it decrements for each send.
        int requestCode = mNumberList.size();
        System.out.println("Inside FMSSmsManager, requestCode: " + requestCode);
        String number = mNumberList.get(0);
        String message = mMessageList.get(0);

        System.out.println("Inside FMSSmsManager, number: " + number);
        System.out.println("Inside FMSSmsManager, message: " + message);
        // The Intents must be implicit for this example,
        // as we're registering our Receiver dynamically.
        Intent sentIntent = new Intent(Params.SMS_SENT_ACTION);
        Intent deliveredIntent = new Intent(Params.SMS_DELIVERED_ACTION);

        // We attach the recipient's number and message to
        // the Intents for easy retrieval in the Receiver.
        sentIntent.putExtra(Params.SMS_EXTRA_NUMBER, number);
        sentIntent.putExtra(Params.SMS_EXTRA_MESSAGE, message);
        deliveredIntent.putExtra(Params.SMS_EXTRA_NUMBER, number);
        deliveredIntent.putExtra(Params.SMS_EXTRA_MESSAGE, message);

        // Construct the PendingIntents for the results.
        // FLAG_ONE_SHOT cancels the PendingIntent after use so we
        // can safely reuse the request codes in subsequent runs.
        PendingIntent sentPI = PendingIntent.getBroadcast(mContext,
                requestCode,
                sentIntent,
                PendingIntent.FLAG_ONE_SHOT);

        PendingIntent deliveredPI = PendingIntent.getBroadcast(mContext,
                requestCode,
                deliveredIntent,
                PendingIntent.FLAG_ONE_SHOT);

        // Send our message.
        mSmsManager.sendTextMessage(number, null, message, sentPI, deliveredPI);

        // Remove the number and message we just sent to from the lists.
        mNumberList.remove(0);
        mMessageList.remove(0);
        /*
        //Send MultimediaMessage Failed
        String imageId = "";
        String imagePath = "";
        File fileDir;
        //Populate banner image
        String fileName = mContext.getString(R.string.fms_email_banner_image_name);
        Bitmap bitmap = BitmapFactory.decodeResource(mContext.getResources(), R.drawable.fms_email_banner);
        AndroidFileUtils.requestReadExternalStoragePermission(mContext);
        if (!AndroidFileUtils.isExternalStorageReadOnly()) {
            //To access the directory: Download/AndroidSDK built for x86/Picture/FMSImages/
            fileDir = AndroidFileUtils.getAlbumStorageDir(mContext.getString(R.string.fms_image_sub_dir));
            System.out.println("fileDir:" + fileDir);
            imagePath = AndroidFileUtils.writeImage(bitmap, fileDir, fileName);
            System.out.println("imagePath:" + imagePath);
        }
        mSmsManager.sendMultimediaMessage(mContext, Uri.parse(imagePath), null, null, null);
        */
        //NOT WORKING
        //String uri = "https://www.google.com/maps/place/2998+S+Verbena+Way,+Denver,+CO+80231/@39.6637198,-104.8943783,17z/data=!3m1!4b1!4m5!3m4!1s0x876c8778a077ba3d:0x74a10f6cdeb8040d!8m2!3d39.6637198!4d-104.8921896";
        //StringBuffer smsBody = new StringBuffer();
        //smsBody.append(Uri.parse(uri));
        //messageList.add(smsBody.toString());
    }
}

