package fantasticmassage.com;

import android.content.Context;
import android.os.AsyncTask;
import android.os.Build;

import java.text.ParseException;
import java.util.ArrayList;
import java.util.Map;

import androidx.annotation.RequiresApi;
import utility.GMailSender;
import utility.Utils;

public class SendEmailsAsync_WithEmbeddedImages extends AsyncTask<ArrayList, Void, String> {
    private static final String EMAIL_COMPLETE_MESSAGE = "An email is sent to your email address!";
    private static final String EMAIL_INCOMPLETE_MESSAGE = "Sending email exception. Please contact administrator!";
    public SendEmailAsyncResponseInterface delegate = null;
    android.content.Context mContext;
    String  mSenderUsername;
    String  mSenderPassword;
    public SendEmailsAsync_WithEmbeddedImages(Context _mContext,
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
        Map<String, String> attachments = (Map<String, String>) param.get(4);
        try {
            //sender.sendMailWithEmbeddedImages(param.get(0).toString(),//Subject
            sender.sendMailWithEmbeddedImages_ToDifferentReceipients(param.get(0).toString(),
                    param.get(1).toString(),//Body
                    param.get(2).toString(),//Sender
                    param.get(3).toString(),//Receipient
                    attachments);
            System.out.println("Inside SendEmailAsync, attachments: " + attachments.size());
            resultString = Utils.constructJSON("SendEMail", true, EMAIL_COMPLETE_MESSAGE);
        } catch (Exception e) {
            resultString = Utils.constructJSON("SendEMail", false, EMAIL_INCOMPLETE_MESSAGE);
        }
        System.out.println("Inside SendEmailAsync, resultString: " + resultString);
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


