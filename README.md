# Micro-finance (Chama) Management System

A comprehensive Spring Boot + Thymeleaf Maven system to manage multiple micro-finance organizations (Chamas) on a single platform.

## Features

- **Multi-tenancy**: Manage different Chamas on one platform.
- **Chama Registration & Approval**: Chamas register and are approved by the system admin.
- **Member Management**: Each Chama has separate members and settings.
- **Financial Transactions**:
  - Deposits (M-Pesa or Cash to Treasurer).
  - Withdrawals.
  - Inter-member transfers with transaction fees.
- **Loan Management**:
  - Members can apply for loans from Chama savings.
  - Admin approval for loans.
  - Loan repayment tracking.
- **Profit Distribution**: End-of-year profit distribution based on member savings.
- **Automated Penalties**: Mandatory weekly deposit checks with automated penalties for failures.
- **Dashboards**:
  - **Super Admin**: System-wide overview and Chama approvals.
  - **Chama Admin**: Member management, loan approvals, and profit distribution.
  - **Member Portal**: Personal savings, transactions, and loan applications.

## Tech Stack

- **Backend**: Spring Boot 3.2.3
- **Security**: Spring Security 6
- **Database**: JPA/Hibernate with H2 (can be switched to MySQL)
- **Frontend**: Thymeleaf, Bootstrap 5
- **Build Tool**: Maven

## Getting Started

1.  **Clone the project**.
2.  **Build the project**:
    ```bash
    mvn clean install
    ```
3.  **Run the application**:
    ```bash
    mvn spring-boot:run
    ```
4.  **Access the application**:
    - URL: `http://localhost:8080`
    - **Super Admin Login**:
      - Username: `admin`
      - Password: `admin123`

## Project Structure

- `src/main/java/com/chama/system/entity`: Domain models.
- `src/main/java/com/chama/system/service`: Business logic.
- `src/main/java/com/chama/system/controller`: Web controllers.
- `src/main/resources/templates`: Thymeleaf UI templates.
- `src/main/resources/application.properties`: Configuration.

## License

MIT License
