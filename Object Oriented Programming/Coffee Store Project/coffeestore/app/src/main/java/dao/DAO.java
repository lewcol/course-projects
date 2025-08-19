package dao;

import java.io.IOException;
import java.util.List;

/**
 * An interface for a Database Access Object
 * @author Leon Collins Lewsley
 */
public interface DAO {
    /**
     * Saves a List of Objects to the database.
     * @param objectList The List of Objects to be saved
     * @param filename The file to save to.
     * @throws IOException
     */
    public <T> void saveToDB(List<T> objectList, String filename) throws IOException;

    /**
     * Loads a List of Objects from the database.
     * @param filename The file to load from.
     * @return The List of Objects to load
     * @throws IOException
     * @throws InterruptedException 
     */
    public <T> List<T> loadFromDB(String filename) throws IOException;
}
