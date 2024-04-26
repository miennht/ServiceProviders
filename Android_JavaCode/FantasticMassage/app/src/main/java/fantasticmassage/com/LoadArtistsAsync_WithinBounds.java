package fantasticmassage.com;

import android.content.Context;
import android.os.AsyncTask;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;

import org.apache.commons.io.IOUtils;
import org.json.JSONArray;

import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

import DAO.Artist;
import utility.Params;

/**
 * Created by mien.nguyen on 6/8/2017.
 */

public class LoadArtistsAsync_WithinBounds extends AsyncTask<ArrayList,Void,List<Artist>> {
    public static final String URL_LOAD_ARTISTS_WITHIN_BOUNDS = "http://" + Params.FMS_IP + Params.FMS_PORT + "/" + Params.FMS_WEBSERVICE_PACKAGENAME + "/artist/getartistswithinbounds";
    boolean isSuccess   = false;
    String resultString = "";
    public ArtistAsyncResponseInterface delegate = null;
    android.content.Context mContext;
    public LoadArtistsAsync_WithinBounds(Context _mContext) {
        mContext = _mContext;
    }
    @Override
    public List<Artist> doInBackground(ArrayList... params){
        List<Artist> artistList = new ArrayList<Artist>();
        ArrayList param = params[0];
        String finalUrl = this.URL_LOAD_ARTISTS_WITHIN_BOUNDS;
        try{
            //Artist Loading criteria
            finalUrl += "?productcat=" + param.get(0)
                + "&productstartprice=" + param.get(1)
                + "&productendprice=" + param.get(2)
                + "&nelat=" + URLEncoder.encode(param.get(3).toString(), "UTF-8")
                + "&nelng=" + URLEncoder.encode(param.get(4).toString(), "UTF-8")
                + "&swlat=" + URLEncoder.encode(param.get(5).toString(), "UTF-8")
                + "&swlng=" + URLEncoder.encode(param.get(6).toString(), "UTF-8");
            URL url = new URL(finalUrl);
            HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
            httpURLConnection.connect();
            String result = IOUtils.toString(httpURLConnection.getInputStream(), "UTF-8");
            System.out.println("Inside LoadArtistsAsync_WithinBounds, finalUrl: " + finalUrl);
            System.out.println("Inside LoadArtistsAsync_WithinBounds, result: " + result);
            try {
                JSONArray jsonArr = new JSONArray(result);
                String artists = jsonArr.toString();
                artistList = (ArrayList<Artist>) fromJasonToJava(artists);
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
        delegate.processLoadArtistsFinish(artistList);
    }

    private List<Artist> fromJasonToJava(String artistList) throws Exception {
        List<Artist> lst;
        try{
            JsonParser parser = new JsonParser();
            JsonArray array = parser.parse(artistList).getAsJsonArray();
            lst =  new ArrayList<Artist>();
            for(final JsonElement json: array){
                Artist entity = new Gson().fromJson(json, Artist.class);
                lst.add(entity);
            }
        }catch(Exception e){
            throw new Exception("Convert json to java error [fromJasonToJava()]", e);
        }

        return lst;
    }
}

