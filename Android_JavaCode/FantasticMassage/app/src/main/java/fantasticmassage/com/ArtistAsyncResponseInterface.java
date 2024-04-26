package fantasticmassage.com;

import java.util.List;

import DAO.Artist;

/**
 * Created by mien.nguyen on 5/15/2017.
 */

public interface ArtistAsyncResponseInterface {
    void processLoadArtistsFinish(List<Artist> list);
    void processSaveCustLatLngFinish(List<Artist> list);
}
