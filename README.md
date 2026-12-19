SQL Scripts are in the database folder

Instructions using Docker
- Git clone the HTTPS clone link from github: git clone https://github.com/Hasita-M/PlantStore_EcommercePlatform.git
- Install Docker Desktop and make sure it is running.
- Go into the project: cd PlantStore_EcommercePlatform
- Copy .env.example into a file named .env by running: cp .env.example .env
- Run: docker compose up --build
- Once the application has started here are the links you can visit
  - Storefront http://localhost:8080/products
  - Login http://localhost:8080/login
  - Profile http://localhost:8080/profile
  - Admin http://localhost:5173/admin
  - Backend Health http://localhost:8080/api/health
- Ctrl C to Stop and run: docker compose down

Instructions using local host (without docker)
- Install Java 17, MySQL version 9 and Node.js
- Start MYSQL server
- Git clone the HTTPS clone link from github: git clone https://github.com/Hasita-M/PlantStore_EcommercePlatform.git
- Run: cd PlantStore_EcommercePlatform
- Open MYSQL server with the command: mysql -u root -p
  - Enter your root password
  - Enter these lines in the SQL shell
  ```
  CREATE DATABASE plantstore;
  CREATE USER 'plantstore_user'@'%' IDENTIFIED BY 'your_database_password';
  GRANT ALL ON plantstore.* TO 'plantstore_user'@'%';
  SOURCE database/schema.sql;
  SOURCE database/seed.sql;
  EXIT;
  ```
- Create the .env file: printf "MYSQL_PASSWORD=your_database_password\nDB_PORT=3306\n" > .env
- Start the app with these commands:
  cd frontend
  npm install
  cd ../backend
  sh mvnw spring-boot:run
- Keep that terminal running. In a new terminal, cd to the path where the PlantStore_EcommercePlatform lives
  cd frontend
  npm run dev
- You can visit these links
  - Storefront http://localhost:8080/products
  - Login http://localhost:8080/login
  - Profile http://localhost:8080/profile
  - Admin http://localhost:5173/admin
  - Backend Health http://localhost:8080/api/health
- Ctrl C both terminals to stop the processes

Admin credentials: 
- Username: admin@plantstore.com
- Password: plantstore_dev
