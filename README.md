Source code and SQL Scripts (in the database folder): https://github.com/Hasita-M/PlantStore_EcommercePlatform.  

Instructions using Docker
Git clone the HTTPS clone link from github
Run with Docker
Install Docker Desktop and make sure it is running.
Open a terminal in the project folder.
Copy .env.example into new.env file and put in your passwords for MYSQL_ROOT_PASSWORD=, MYSQL_PASSWORD=
Run: docker compose up --build
Once the application has started here are the links you can visit
Storefront http://localhost:8080/products
Login http://localhost:8080/login
Profile http://localhost:8080/profile
Admin http://localhost:5173/admin
Backend Health http://localhost:8080/api/health
Ctr C to Stop and run: docker compose down

Instructions using local host
Install Java 17 and Docker Desktop.
Start the database by running: docker compose up mysql
Run these in new terminal: 
cd backend   
./mvnw spring-boot:run
You can visit these links
Storefront http://localhost:8080/products
Login http://localhost:8080/login
Profile http://localhost:8080/profile
Admin http://localhost:5173/admin
Backend Health http://localhost:8080/api/health

Admin credentials: 
Username: admin@plantstore.com
Password: plantstore_dev
