# Object Oriented Programming Project - Coffee Store Application
## About
This is a GUI based CRUD application written in Java designed to assist in the management of a store that sells various kinds of coffee. The UI of the application is built using JavaFX. 

## Features
- Navigation between menus via tabs
- Custom layouts using JavaFX CSS
- Adding customers, orders, and products to the database via form controls with input validation
- Updating stock for products, automatically decrementing stock for a product when an order is placed
- Preventing orders being placed for out of stock products
- Displaying customer, order, product information in tables which can be sorted in ascending/descending order per field
- Option to display only recent orders (past 30 days)
- Calculating and displaying the total cost for products in an order
- Deleting customers, orders, products from the database
- Saving to/loading from the database at any time as well as saving on quit
- Graceful handling of fatal errors
- Support for MySQL database connectivity as well as saving data to files via serialization

## Design and Technical Overview
The application as a whole was designed to adhere to the MVC architecture. JavaFX was the GUI framework used to create the views of the application as well as update them to reflect updates to domain objects.

The app's entry point launches JavaFX and creates a main SystemUIController. This Controller handles the main view and logic of the app. It handles loading stylesheets, error handling, coordinating saving/loading and creation of the controllers which handle Customer, Order, and Product management.

Each of Customer, Order, and Product has associated domain objects as well as an associated controller. The Controller handles business logic and coordinates between the View and Model, updating the Model based on actions triggered by the View e.g. addition of a new Customer. The Model is populated with data from the database on app start and can save and load from the database at any time.

Database operations are performed through a Database Access Object interface to allow for implementations for different databases. One implementation serialises and saves data in files using Java's serialization interface. Another implementation allows for connectivity with a MySQL database via JDBC to store the records. This implementation executes database I/O on a separate thread, utilising a semaphore to prevent multiple threads from reading/writing to the database at once. Although there was not enough development time for true asynchronous I/O, these design decisions were made in consideration of its potential implementation.

Object Oriented Design patterns were considered throughout the project's creation. The use of the Singleton pattern ensured no unnecessary additional instances of utility objects such as the DAO were created. In consideration of the many fields associated with each domain object, Builder classes were created to separate the construction of these objects into defined steps and allow for future extensibility (e.g. new variations on domain objects).

Some unit-testing has been implemented using the JUnit Jupiter framework. Currently unit tests for the input validation of the Customer form and for the recent orders filter have been implemented.

## Running
A Gradle build file is provided preconfigured with the required dependencies. The application can be run with the command "gradlew run" in the command line ("./gradlew run" on Linux). Tests can be run using the "gradlew test" command.
