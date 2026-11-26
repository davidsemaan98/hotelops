# HotelOps

HotelOps is a hotel guest request and operations management system designed to help hotels manage guest service requests more efficiently.

## Main Features

- Guest request submission through room-specific QR codes
- Role-based access for Manager, Supervisor, and Staff
- Request assignment and status tracking
- Room management
- User management
- Department-based request visibility
- Guest access session expiry
- REST API for request management
- MySQL database persistence
- Docker support
- Cloud deployment with Railway

## User Roles

### Manager
- View all requests
- Manage rooms
- Manage users
- Assign requests
- Monitor active and completed requests

### Supervisor
- View requests for their department
- Assign department requests to staff members
- Monitor request progress and completion

### Staff
- View requests assigned to them
- Update request status

## Guest Flow

1. Guest scans the QR code in the room.
2. HotelOps identifies the room.
3. Guest submits a request.
4. The request is routed to the appropriate department.
5. Staff process and complete the request.

Guest access currently expires 5 hours after scanning the QR code.

## Technology Stack

- Java 21
- Spring Boot
- Spring MVC
- Spring Data JPA
- Thymeleaf
- MySQL
- Docker
- Git / GitHub
- Railway
- REST API

## Live Demo

https://hotelops-demo.up.railway.app

## Deployment

The application is containerized using Docker and deployed on Railway.

The production environment uses:

- Railway application hosting
- Railway MySQL database
- Environment variables for database credentials
- HTTPS public access

## Future Improvements

- Check-in/check-out based guest access
- Integration with hotel PMS platforms
- Real-time staff notifications
- Operational dashboards and response-time reporting
- Audit logs for request activity
- Password reset and account-security features
- Multi-hotel / multi-tenant support

## Screenshots

### Login
![HotelOps Login](screenshots/Login.png)

### Manager Requests
![Manager Requests](screenshots/Requests.png)

### Room Details
![Room Details](screenshots/Room-Details.png)

### Room QR Access
![Room QR](screenshots/RoomQr.png)

### Guest Request
![Guest Request](screenshots/Guest-request.png)