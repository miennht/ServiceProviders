package fantasticmassage.com;

import android.content.Context;
import android.graphics.Bitmap;
import android.os.AsyncTask;
import android.os.Build;

import androidx.annotation.RequiresApi;

import java.text.ParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import utility.GMailSender;
import utility.Utils;

public class SendEmailsAsync_WithEmbbedBanner extends AsyncTask<ArrayList, Void, String> {
    private static final String EMAIL_COMPLETE_MESSAGE = "An email is sent to your email address!";
    private static final String EMAIL_INCOMPLETE_MESSAGE = "Sending email exception. Please contact administrator!";
    public SendEmailAsyncResponseInterface delegate = null;
    android.content.Context mContext;
    String  mSenderUsername;
    String  mSenderPassword;
    public SendEmailsAsync_WithEmbbedBanner(Context _mContext,
                                            String _mSenderUsername,
                                            String _mSenderPassword) throws ParseException {
        mContext = _mContext;
        mSenderUsername = _mSenderUsername;
        mSenderPassword = _mSenderPassword;
    }
    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    protected String doInBackground(ArrayList... params) {
        String resultString = null;
        ArrayList param = params[0];
        GMailSender sender = new GMailSender(mContext,mSenderUsername, mSenderPassword);
        ArrayList<HashMap<String, Bitmap>> attachments = (ArrayList<HashMap<String, Bitmap>>) param.get(4);
        String bannerAttachmentFileName = null;
        Bitmap bannerAttachmentBitmap = null;
        if(attachments.size()>0) {
            HashMap<String, Bitmap> map = attachments.get(0);//The email banner is the first attachment
            for (Map.Entry<String, Bitmap> entry : map.entrySet()) {
                bannerAttachmentFileName = entry.getKey();
                bannerAttachmentBitmap = entry.getValue();
            }
            try {
                sender.sendMailWithEmbbededBanner(param.get(0).toString(),//Subject
                        param.get(1).toString(),//Body
                        param.get(2).toString(),//Sender
                        param.get(3).toString(),//Receipient
                        bannerAttachmentFileName,//attachmentFileName
                        bannerAttachmentBitmap);//attachmentBitmap
                resultString = Utils.constructJSON("SendEMail", true, EMAIL_COMPLETE_MESSAGE);
            } catch (Exception e) {
                resultString = Utils.constructJSON("SendEMail", false, EMAIL_INCOMPLETE_MESSAGE);
            }
        }
        else{
            try {
                sender.sendMail(param.get(0).toString(),//Subject
                        param.get(1).toString(),//Body
                        param.get(2).toString(),//Sender
                        param.get(3).toString());//Receipient
                resultString = Utils.constructJSON("SendEMail", true, EMAIL_COMPLETE_MESSAGE);
            } catch (Exception e) {
                e.printStackTrace();
                resultString = Utils.constructJSON("SendEMail", true, EMAIL_COMPLETE_MESSAGE);
            }
        }
        return resultString;
    }
    @Override
    protected void onPostExecute(String result) {
        delegate.processSendEmailFinish(result);
    }
    @Override
    protected void onPreExecute() {
    }
    @Override
    protected void onProgressUpdate(Void... values) {
    }

}

