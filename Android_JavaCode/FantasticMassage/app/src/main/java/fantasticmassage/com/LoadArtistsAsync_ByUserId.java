package fantasticmassage.com;

import android.content.Context;
import android.os.AsyncTask;

import org.apache.commons.io.IOUtils;
import org.json.JSONArray;

import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

import DAO.Artist;
import utility.Params;

public class LoadArtistsAsync_ByUserId extends AsyncTask<String,Void, List<Artist>> {
    public static final String URL_LOAD_ARTISTS = "http://" + Params.FMS_IP + Params.FMS_PORT + "/" + Params.FMS_WEBSERVICE_PACKAGENAME + "/artist/getartistsbyuserid";
    String resultString = "";
    android.content.Context mContext;
    public LoadArtistsAsync_ByUserId(Context _mContext) {
        mContext = _mContext;
    }
    @Override
    public List<Artist> doInBackground(String... params){
        List<Artist> artistList = new ArrayList<Artist>();
        String param = params[0];
        String finalUrl = this.URL_LOAD_ARTISTS;
        //Artist Loading criteria
        finalUrl += "?userid=" + param;
        try {
            URL url = new URL(finalUrl);
            HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
            httpURLConnection.connect();
            String result = IOUtils.toString(httpURLConnection.getInputStream(), "UTF-8");
            try {
                JSONArray jsonArr = new JSONArray(result);
                String artists = jsonArr.toString();
                artistList = (ArrayList<Artist>) Artist.fromJsonToJava(artists);
            } catch (Exception e) {
                e.printStackTrace();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return artistList;
    }

    @Override
    public void onPostExecute(List<Artist> artistList){
        super.onPostExecute(artistList);
    }

}

