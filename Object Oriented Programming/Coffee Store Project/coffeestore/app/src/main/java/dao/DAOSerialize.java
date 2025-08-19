package dao;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Semaphore;

/**
 * Class which implements the DAO interface to provide database access using serialized objects. I/O operations are handled in separate threads. 
 * This class makes use of the singleton pattern to enforce the existence of a single instance of the class.
 */
public class DAOSerialize implements DAO {

    /**
     * Inner class which handles loading a serialized object with a given filename in a separate thread. 
     * Has functionality to load from a file and allow the user to retrieve its contents.
     */
    private class DBLoader<T> extends Thread {
        private List<T> objectList;
        private File file;

        protected DBLoader(String filename) {
            super();
            file = new File(filename + ".ser");
        }

        /**
         * Loads a List of Objects from the database file into the objectList field.
         * @throws IOException
         * @throws ClassNotFoundException
         * @throws ClassCastException
         */
        @SuppressWarnings("unchecked")
        private void loadFromDB() throws IOException, ClassNotFoundException, ClassCastException {
            if (file.exists()) {
                objectList = null;
                try (FileInputStream fileInputStream = new FileInputStream(file);
                ObjectInputStream objectInputStream = new ObjectInputStream(fileInputStream)) {
                    objectList = (List<T>) objectInputStream.readObject();
                }
            }
            else {
                objectList = new ArrayList<>();
            }
        }

        /**
         * Getter method for objectList.
         * @return objectList
         */
        public List<T> getObjectList() {
            return objectList;
        }

        /**
         * Executes the thread, loading the objectList from the DB if the semaphore can be acquired. Releases the semaphore when finished.
         */
        @Override
        public void run() {
            try {
                s.acquire();
                loadFromDB();
            } catch (IOException e) {
                System.err.println("Error reading from file: ".concat(file.getName()));
                throw new RuntimeException(e.getStackTrace().toString());
            } catch (InterruptedException | ClassNotFoundException | ClassCastException e) {
                throw new RuntimeException(e.getStackTrace().toString());
            } 
             finally {
                s.release();
            }
        }
    }

    /**
     * Inner class which handles saving a serialized object with a given filename in a separate thread. 
     * Has functionality to save a List of Objects to a file.
     */
    private class DBSaver<T> extends Thread {
        private List<T> objectList;
        private File file;

        protected DBSaver(List<T> objectList, String filename) {
            super();
            this.objectList = objectList;
            file = new File(filename + ".ser");
        }

        /**
         * Saves the List of Objects to the file.
         * @param objectList A List of Objects
         * @throws IOException
         */
        private void saveToDB(List<T> objectList) throws IOException {
            try (FileOutputStream fileOutputStream = new FileOutputStream(file);
                ObjectOutputStream objectOutputStream = new ObjectOutputStream(fileOutputStream)) {
                objectOutputStream.writeObject(objectList);
                objectOutputStream.flush();
            }
        }
        /**
         * Executes the thread, saving the objectList to the DB if the semaphore can be acquired. Releases the semaphore when finished.
         */
        @Override
        public void run() {
            try {
                s.acquire();
                saveToDB(objectList);
            } catch (IOException e) {
                System.err.println("Error reading from file: ".concat(file.getName()));
                throw new RuntimeException(e.getStackTrace().toString());
            } catch (InterruptedException e) {
                throw new RuntimeException(e.getStackTrace().toString());
            } 
             finally {
                s.release();
            }
        }
    }

    private Semaphore s;
    private Thread.UncaughtExceptionHandler exHandler;
    private static DAOSerialize dao = new DAOSerialize();

    /**
     * Private constructor for the DAOSerialize class. Creates a Semaphore which permits 1 thread to access I/O. Creates an UncaughtExceptionHandler for exceptions in Threads.
     */
    private DAOSerialize() {
        s = new Semaphore(1);
        exHandler = new Thread.UncaughtExceptionHandler() {
            @Override
            public void uncaughtException(Thread t, Throwable ex) {
                ex.printStackTrace();
            }
        };
    }

    /**
     * Gets the instance of the DAO.
     * @return The instance of DAOSerialize
     */
    public static DAO getInstance() {
        return dao;
    }
    
    @Override
    public <T> void saveToDB(List<T> objectList, String filename) throws IOException {
        DBSaver<T> dbSaver = new DBSaver<>(objectList, filename);
        dbSaver.setUncaughtExceptionHandler(exHandler);
        dbSaver.start();
        try {
            dbSaver.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    @Override
    public <T> List<T> loadFromDB(String filename) throws IOException {
        DBLoader<T> dbLoader = new DBLoader<>(filename);
        dbLoader.setUncaughtExceptionHandler(exHandler);
        dbLoader.start();
        try {
            dbLoader.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        return dbLoader.getObjectList();
    }
}
