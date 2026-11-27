Inventory & Stock Management System
A web-based Inventory & Stock Management System developed to organize
and manage products, categories, suppliers, users, and stock-related
activities.

The project uses a Java Servlet backend with JDBC and MySQL, and an
HTML, CSS, and JavaScript frontend. The backend follows the MVC
(Model-View-Controller) architecture.
Features
- User registration and login
- Dashboard for accessing inventory operations
- Product management (add, view, update, and delete)
- Category management
- Supplier management
- Stock management
- Activity log records
- MySQL database connectivity
Features listed here should match the functionality implemented in the
current project version.

Technologies Used
Frontend
- HTML5
- CSS3
- JavaScript
- Bootstrap
Backend
- Core Java
- Java Servlets
- JDBC
- MVC Architecture
Database
- MySQL
Tools
- Eclipse IDE
- Visual Studio Code
- Apache Tomcat 9
- Git and GitHub
Project Structure
Inventory_Stock_Management_System/
├── BACKEND/
│   ├── src/
│   │   ├── com.model1/
│   │   ├── com.model2/
│   │   ├── com.model3/
│   │   ├── com.controller/
│   │   └── com.myconnection/
│   ├── WebContent/
│   └── WEB-INF/
├── css/
├── js/
├── index.html
├── login.html
├── dashboard.html
├── products.html
├── categories.html
├── suppliers.html
├── stock-management.html
├── activity-logs.html
└── README.md
The folder and file names above are illustrative. Refer to the actual
repository structure if it differs.
Backend Package Overview
- com.model1 -- Data/model classes.
- com.model2 -- Design interfaces.
- com.model3 -- Implementation classes.
- com.controller -- Servlet controllers that handle application
  requests.
- com.myconnection -- Database connection classes.
Database
The application is designed to use the following MySQL databases:
- inventory_db -- Inventory-related data.
- users_db -- User information.
- suppliers_db -- Supplier information.
Create the required databases and tables before running the application.
Use your project's actual table definitions and connection
configuration.
Requirements
- Java JDK
- Eclipse IDE
- Apache Tomcat 9
- MySQL Server
- MySQL JDBC driver
- Visual Studio Code (for frontend development)
Setup and Run
1. Clone the repository
git clone https://github.com/Shashivardhan424/Inventory-Stock-Management-System.git
2. Configure the database
1. Start MySQL Server.
2. Create the databases listed in the Database section.
3. Create the tables required by the application.
4. Configure the database connection settings in the backend.
5. Do not commit real database passwords or other credentials to
   GitHub.
3. Import and configure the backend
1. Open Eclipse.
2. Import the BACKEND project using the appropriate existing project
   format.
3. Configure Apache Tomcat 9 in Eclipse.
4. Ensure the MySQL JDBC driver is available to the application.
5. Verify the database connection settings.
4. Run the backend
Deploy the backend project to Tomcat 9 and start the server.
5. Run the frontend
Open the frontend folder in Visual Studio Code and serve the pages using
Live Server or another suitable local web server. Ensure the frontend
requests point to the correct backend URL and context path.
Application Architecture
The application follows the MVC pattern:
- View: HTML, CSS, and JavaScript pages provide the user
  interface.
- Controller: Java Servlets receive and process requests.
- Model: Java classes represent application data and business
  operations.
- Database layer: JDBC communicates with MySQL.
